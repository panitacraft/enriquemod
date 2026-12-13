package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamView;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * What staff ask of a team, from a command or from the staff menu: it changes the team and tells whoever asked what happened, or why not.
 * Every method returns whether the change was made.
 */
public final class TeamEdits {

    private final TeamService teams;
    private final TeamEmblems emblems;
    private final ProfileService profiles;
    private final KnownPlayers players;
    private final TeamView view;

    public TeamEdits(TeamService teams, TeamEmblems emblems, ProfileService profiles, KnownPlayers players, TeamView view) {
        this.teams = teams;
        this.emblems = emblems;
        this.profiles = profiles;
        this.players = players;
        this.view = view;
    }

    public boolean create(CommandSourceStack source, String id, String rawName) {
        switch (teams.create(id, rawName)) {
            case DONE -> {
                teams.find(id).ifPresent(team -> view.created(source, team, emblems.idOf(team)));
                return true;
            }
            case EXISTS -> view.exists(source, id);
            default -> view.invalid(source, TeamRules.isValidId(id) ? TeamView.Invalid.NAME : TeamView.Invalid.ID);
        }
        return false;
    }

    public boolean delete(CommandSourceStack source, String id) {
        if (teams.delete(id) == TeamService.Outcome.NO_TEAM) {
            view.noTeam(source, id);
            return false;
        }
        view.deleted(source, id);
        return true;
    }

    public boolean rename(CommandSourceStack source, String id, String name) {
        return report(source, id, teams.rename(id, name), TeamView.Invalid.NAME, () -> view.renamed(source, teams.find(id).orElseThrow()));
    }

    public boolean describe(CommandSourceStack source, String id, String text) {
        return report(source, id, teams.describe(id, text), TeamView.Invalid.TEXT, () -> view.described(source, teams.find(id).orElseThrow()));
    }

    public boolean colorize(CommandSourceStack source, String id, String color) {
        return report(source, id, teams.colorize(id, color), TeamView.Invalid.COLOR, () -> view.colored(source, teams.find(id).orElseThrow()));
    }

    public boolean setPrank(CommandSourceStack source, String id, String level) {
        switch (teams.setPrank(id, level)) {
            case DONE -> {
                view.prankSet(source, teams.find(id).orElseThrow(), profiles.prankLevel(level).title());
                return true;
            }
            case NO_TEAM -> view.noTeam(source, id);
            default -> view.badPrank(source, level);
        }
        return false;
    }

    /** @param base where the base is, in the Overworld; empty takes it away */
    public boolean setBase(CommandSourceStack source, String id, Optional<BlockPos> base) {
        if (teams.setBase(id, base) == TeamService.Outcome.NO_TEAM) {
            view.noTeam(source, id);
            return false;
        }
        Team team = teams.find(id).orElseThrow();
        base.ifPresentOrElse(position -> view.baseSet(source, team, position), () -> view.baseCleared(source, team));
        return true;
    }

    /** Makes the place where the staff member stands the base of the team, which only counts in the Overworld. */
    public boolean markBase(ServerPlayer staff, String id) {
        CommandSourceStack source = staff.createCommandSourceStack();
        if (!staff.level().dimension().equals(Level.OVERWORLD)) {
            view.wrongDimension(source);
            return false;
        }
        return setBase(source, id, Optional.of(staff.blockPosition()));
    }

    /** Puts a player in the team; the player is one who is online or on the whitelist, who need not be online. */
    public boolean addPlayer(CommandSourceStack source, String id, String name) {
        Optional<NameAndId> player = players.find(source.getServer(), name);
        if (player.isEmpty()) {
            view.unknownPlayer(source, name);
            return false;
        }
        switch (teams.add(id, player.get().id(), player.get().name())) {
            case DONE -> {
                view.added(source, teams.find(id).orElseThrow(), player.get().name());
                return true;
            }
            case NO_TEAM -> view.noTeam(source, id);
            case ALREADY_MEMBER -> view.alreadyMember(source, player.get().name(), teams.find(id).orElseThrow());
            default -> view.inOtherTeam(source, player.get().name(), teams.teamOf(player.get().id()).orElseThrow());
        }
        return false;
    }

    /** Takes a player out of the team by the name they were added with, so it works while they are away. */
    public boolean removePlayer(CommandSourceStack source, String id, String name) {
        Optional<Team> team = teams.find(id);
        if (team.isEmpty()) {
            view.noTeam(source, id);
            return false;
        }
        Optional<TeamMember> member = team.get().members().stream().filter(candidate -> candidate.name().equalsIgnoreCase(name)).findFirst();
        if (member.isEmpty()) {
            view.notMember(source, name, team.get());
            return false;
        }
        teams.remove(id, member.get().id());
        view.removed(source, team.get(), member.get().name());
        return true;
    }

    private boolean report(CommandSourceStack source, String id, TeamService.Outcome outcome, TeamView.Invalid invalid, Runnable done) {
        switch (outcome) {
            case DONE -> {
                done.run();
                return true;
            }
            case NO_TEAM -> view.noTeam(source, id);
            default -> view.invalid(source, invalid);
        }
        return false;
    }
}
