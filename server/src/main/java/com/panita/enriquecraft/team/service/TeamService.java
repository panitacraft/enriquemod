package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.profile.service.BioText;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.data.Teams;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Making and changing teams. A player is in one team at most. Every change is kept at once. Used from the server thread only.
 */
public final class TeamService {

    /** What asking for a change did. */
    public enum Outcome {
        DONE,
        /** There is no team with that id. */
        NO_TEAM,
        /** The value is not allowed, as {@link TeamRules} says. */
        INVALID,
        /** A team with that id exists already. */
        EXISTS,
        ALREADY_MEMBER,
        /** The player is in another team, which they must leave first. */
        IN_OTHER_TEAM,
        NOT_MEMBER
    }

    /** The two dimensions a team has a base in. */
    public enum BaseDimension {
        OVERWORLD,
        NETHER;

        public boolean matches(Level level) {
            return level.dimension().equals(this == OVERWORLD ? Level.OVERWORLD : Level.NETHER);
        }
    }

    private final Supplier<Teams> read;
    private final Consumer<Teams> write;
    private final Predicate<String> isPrank;
    private final Supplier<String> defaultPrank;

    /**
     * @param isPrank      whether an id is one of the prank levels
     * @param defaultPrank the prank level a new team starts with
     */
    public TeamService(Supplier<Teams> read, Consumer<Teams> write, Predicate<String> isPrank, Supplier<String> defaultPrank) {
        this.read = read;
        this.write = write;
        this.isPrank = isPrank;
        this.defaultPrank = defaultPrank;
    }

    public List<Team> all() {
        return read.get().entries();
    }

    public Optional<Team> find(String id) {
        return read.get().find(id);
    }

    public Optional<Team> teamOf(ServerPlayer player) {
        return read.get().teamOf(player.getUUID());
    }

    public Optional<Team> teamOf(UUID player) {
        return read.get().teamOf(player);
    }

    public Optional<Team> teamOfName(String name) {
        return read.get().teamOfName(name);
    }

    public Outcome create(String id, String rawName) {
        Optional<String> name = TeamRules.cleanName(rawName);
        if (!TeamRules.isValidId(id) || name.isEmpty()) {
            return Outcome.INVALID;
        }
        if (find(id).isPresent()) {
            return Outcome.EXISTS;
        }
        write.accept(read.get().with(new Team(id, name.get(), "", "#ffffff", defaultPrank.get(), Optional.empty(), Optional.empty(), List.of())));
        return Outcome.DONE;
    }

    public Outcome delete(String id) {
        if (find(id).isEmpty()) {
            return Outcome.NO_TEAM;
        }
        write.accept(read.get().without(id));
        return Outcome.DONE;
    }

    public Outcome rename(String id, String rawName) {
        Optional<String> name = TeamRules.cleanName(rawName);
        return name.isEmpty() ? checked(id, Outcome.INVALID) : change(id, team -> team.withDisplayName(name.get()));
    }

    public Outcome describe(String id, String raw) {
        Optional<String> text = BioText.clean(raw);
        return text.isEmpty() ? checked(id, Outcome.INVALID) : change(id, team -> team.withDescription(text.get()));
    }

    public Outcome colorize(String id, String raw) {
        Optional<String> color = TeamRules.normalizeColor(raw);
        return color.isEmpty() ? checked(id, Outcome.INVALID) : change(id, team -> team.withColor(color.get()));
    }

    public Outcome setPrank(String id, String level) {
        return isPrank.test(level) ? change(id, team -> team.withPrank(level)) : checked(id, Outcome.INVALID);
    }

    /** @param base where the base is; empty takes it away */
    public Outcome setBase(String id, BaseDimension dimension, Optional<BlockPos> base) {
        return change(id, team -> dimension == BaseDimension.OVERWORLD ? team.withOverworldBase(base) : team.withNetherBase(base));
    }

    public Outcome add(String id, UUID player, String name) {
        Optional<Team> team = find(id);
        if (team.isEmpty()) {
            return Outcome.NO_TEAM;
        }
        Optional<Team> current = read.get().teamOf(player);
        if (current.isPresent()) {
            return current.get().id().equals(id) ? Outcome.ALREADY_MEMBER : Outcome.IN_OTHER_TEAM;
        }
        write.accept(read.get().with(team.get().withMember(new TeamMember(player, name))));
        return Outcome.DONE;
    }

    public Outcome remove(String id, UUID player) {
        Optional<Team> team = find(id);
        if (team.isEmpty()) {
            return Outcome.NO_TEAM;
        }
        if (!team.get().hasMember(player)) {
            return Outcome.NOT_MEMBER;
        }
        write.accept(read.get().with(team.get().withoutMember(player)));
        return Outcome.DONE;
    }

    private Outcome change(String id, java.util.function.UnaryOperator<Team> update) {
        Optional<Team> team = find(id);
        if (team.isEmpty()) {
            return Outcome.NO_TEAM;
        }
        write.accept(read.get().with(update.apply(team.get())));
        return Outcome.DONE;
    }

    /** The outcome to report for a bad value: a team that does not exist is reported first. */
    private Outcome checked(String id, Outcome invalid) {
        return find(id).isPresent() ? invalid : Outcome.NO_TEAM;
    }
}
