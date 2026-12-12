package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.link.service.LinkedPlayers;
import com.panita.enriquecraft.profile.client.ModProfile;
import com.panita.enriquecraft.profile.data.EmblemSelections;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * What the rest of the mod asks about a player's profile: their emblems as this server shows them, who they are on Panitacraft,
 * and what they chose to show. It reads the cache and the choices; it never waits for the network.
 */
public final class ProfileService {

    /** What asking to change the prank level did. */
    public record PrankChange(Status status, Duration remaining) {

        public enum Status {
            CHANGED,
            /** The player is already at that level. */
            SAME,
            /** The id is not one of the levels. */
            UNKNOWN,
            /** The level is the starting one, which cannot be chosen, so a player who has left it cannot return. */
            LOCKED,
            /** The level is only for the players the config names, and this one is not among them. */
            RESTRICTED,
            /** The last change was too recent; {@code remaining} says how long is left. */
            COOLDOWN,
            /** The player has no Panita account to keep the choice under. */
            NOT_LINKED
        }

        static PrankChange of(Status status) {
            return new PrankChange(status, Duration.ZERO);
        }
    }

    private final ProfileCache cache;
    private final EmblemResolver resolver;
    private final EmblemCatalog catalog;
    private final LinkedPlayers linked;
    private final Supplier<EmblemSelections> read;
    private final Consumer<EmblemSelections> write;
    private final Supplier<Instant> clock;
    private final IntSupplier prankCooldownSeconds;
    private final List<Consumer<ServerPlayer>> updates = new CopyOnWriteArrayList<>();
    private volatile BiPredicate<String, String> emblemRule = (id, name) -> true;
    private volatile TeamDirectory teams = TeamDirectory.NONE;

    public ProfileService(ProfileCache cache, EmblemResolver resolver, EmblemCatalog catalog, LinkedPlayers linked, Supplier<EmblemSelections> read,
                          Consumer<EmblemSelections> write, Supplier<Instant> clock, IntSupplier prankCooldownSeconds) {
        this.cache = cache;
        this.resolver = resolver;
        this.catalog = catalog;
        this.linked = linked;
        this.read = read;
        this.write = write;
        this.clock = clock;
        this.prankCooldownSeconds = prankCooldownSeconds;
    }

    /** The emblems the API described by themselves, which a screen about something with an emblem of its own reads. */
    public EmblemCatalog catalog() {
        return catalog;
    }

    public Optional<ModProfile> profileOf(UUID player) {
        return cache.get(player);
    }

    /** What the API last said of the player with this Minecraft name, who may not be online; empty when they are not on the list. */
    public Optional<ModProfile> profileOf(String name) {
        return linked.byName(name).flatMap(account -> cache.byAccount(account.userId()));
    }

    /**
     * The emblems of the player as this server shows them. The prank level does not need the API, only the Panita account the player
     * is listed under; the emblems after the name need what the API said of them.
     */
    public PlayerEmblems emblemsOf(ServerPlayer player) {
        EmblemSelections selections = read.get();
        Optional<String> prank = accountOf(player).flatMap(selections::prankOf).map(EmblemSelections.Prank::level);
        String name = player.getGameProfile().name();
        return cache.get(player.getUUID())
                .map(profile -> resolver.resolve(profile, selections.of(profile.userId()), prank, id -> emblemRule.test(id, name)))
                .orElseGet(() -> resolver.withoutProfile(prank));
    }

    /**
     * Sets the rule that keeps an emblem from a player the API says holds it, such as the emblem of a team they are not in. It is asked
     * with the id of the emblem and the Minecraft name of the player, and every emblem is allowed until a module says otherwise.
     */
    public void decideEmblemsBy(BiPredicate<String, String> rule) {
        this.emblemRule = rule;
    }

    /** Says how to find the team of a player and how to show it, which the profile screens offer; there are none until a module does. */
    public void useTeams(TeamDirectory teams) {
        this.teams = teams;
    }

    public TeamDirectory teams() {
        return teams;
    }

    /**
     * An emblem as the player shows it whether or not they chose it, for a text that must carry it (the chat of a team). It is what the API
     * says of it when the player holds it, which has its image, and otherwise the title and description given, as text only.
     */
    public EmblemView emblemFor(ServerPlayer player, String emblemId, String fallbackTitle, Optional<String> fallbackDescription) {
        return cache.get(player.getUUID())
                .flatMap(profile -> profile.emblems().stream().filter(emblem -> emblem.id().equals(emblemId)).findFirst())
                .or(() -> catalog.find(emblemId))
                .map(resolver::view)
                .orElseGet(() -> resolver.fallbackView(emblemId, fallbackTitle, fallbackDescription));
    }

    /**
     * An emblem as the players with these Minecraft names hold it, who may not be online: what the API says of it for the first of them
     * who has it, which has its image, else what the catalog knows of it, and otherwise the title and description given, as text only. For a screen that shows something
     * with an emblem of its own, such as a team, whoever looks at it.
     */
    public EmblemView emblemHeldBy(List<String> holders, String emblemId, String fallbackTitle, Optional<String> fallbackDescription) {
        return holders.stream().map(this::profileOf).flatMap(Optional::stream)
                .flatMap(profile -> profile.emblems().stream()).filter(emblem -> emblem.id().equals(emblemId)).findFirst()
                .or(() -> catalog.find(emblemId))
                .map(resolver::view)
                .orElseGet(() -> resolver.fallbackView(emblemId, fallbackTitle, fallbackDescription));
    }

    /** The prank level with this id, or the first one when there is none, as a shown emblem. */
    public EmblemView prankLevel(String id) {
        List<EmblemView> levels = resolver.levels();
        return levels.stream().filter(level -> level.id().equals(id)).findFirst().orElse(levels.getFirst());
    }

    /**
     * The emblems of the player with this Minecraft name, who may not be online: what is known of their account, their prank level
     * and the emblems they chose. A name that is not on the list, or an account the API has told nothing of, has the first prank level
     * and nothing chosen.
     */
    public PlayerEmblems emblemsOf(String name) {
        EmblemSelections selections = read.get();
        Optional<Integer> account = linked.byName(name).map(player -> player.userId());
        Optional<String> prank = account.flatMap(selections::prankOf).map(EmblemSelections.Prank::level);
        return account.flatMap(cache::byAccount)
                .map(profile -> resolver.resolve(profile, selections.of(profile.userId()), prank, id -> emblemRule.test(id, name)))
                .orElseGet(() -> resolver.withoutProfile(prank));
    }

    /** The Panita account of a player, if they are on the list. */
    public Optional<Integer> accountOf(ServerPlayer player) {
        return linked.byName(player.getGameProfile().name()).map(account -> account.userId());
    }

    /** Every prank level, lowest first; the first is where players start and cannot be chosen. */
    public List<EmblemView> prankLevels() {
        return resolver.levels();
    }

    /** The levels the player may choose, lowest first: not the first, which is only where players start, and not those kept for other players. */
    public List<EmblemView> choosablePranks(ServerPlayer player) {
        return resolver.choosableLevels(player.getGameProfile().name());
    }

    /** Remembers which emblems the player wants shown, in order. Ids that are not selectable are dropped when read. */
    public void choose(ServerPlayer player, List<String> emblems) {
        accountOf(player).ifPresent(userId -> write.accept(read.get().with(userId, emblems)));
    }

    /** How long the player must still wait to change their prank level; empty when they may change it now (the bypass is not considered). */
    public Optional<Duration> prankWait(ServerPlayer player) {
        return accountOf(player).flatMap(userId -> read.get().prankOf(userId))
                .map(current -> Duration.between(clock.get(), current.changedAt().plusSeconds(prankCooldownSeconds.getAsInt())))
                .filter(Duration::isPositive);
    }

    /**
     * Changes the prank level of the player, unless the last change was less than the configured wait ago. The first change has no
     * wait. The first level is only where players start: nobody can choose it, and once a player has left it they cannot return,
     * not even with the wait ignored.
     *
     * @param bypass whether the wait is ignored
     */
    public PrankChange choosePrank(ServerPlayer player, String level, boolean bypass) {
        return accountOf(player).map(userId -> choosePrank(userId, player.getGameProfile().name(), level, bypass))
                .orElseGet(() -> PrankChange.of(PrankChange.Status.NOT_LINKED));
    }

    PrankChange choosePrank(int userId, String playerName, String level, boolean bypass) {
        EmblemSelections selections = read.get();
        Optional<EmblemSelections.Prank> current = selections.prankOf(userId);
        String shown = current.map(EmblemSelections.Prank::level).filter(resolver::isPrank).orElseGet(resolver::defaultPrankId);
        if (!resolver.isPrank(level)) {
            return PrankChange.of(PrankChange.Status.UNKNOWN);
        }
        if (shown.equals(level)) {
            return PrankChange.of(PrankChange.Status.SAME);
        }
        if (level.equals(resolver.defaultPrankId())) {
            return PrankChange.of(PrankChange.Status.LOCKED);
        }
        // Not even the bypass lets a player choose a level that is kept for others
        if (!resolver.mayChoose(level, playerName)) {
            return PrankChange.of(PrankChange.Status.RESTRICTED);
        }
        if (!bypass && current.isPresent()) {
            Duration remaining = Duration.between(clock.get(), current.get().changedAt().plusSeconds(prankCooldownSeconds.getAsInt()));
            if (remaining.isPositive()) {
                return new PrankChange(PrankChange.Status.COOLDOWN, remaining);
            }
        }
        write.accept(selections.withPrank(userId, level, clock.get()));
        return PrankChange.of(PrankChange.Status.CHANGED);
    }

    /** Called on the server thread, with the player, whenever their data was replaced by a newer read. */
    public void onUpdated(Consumer<ServerPlayer> listener) {
        updates.add(listener);
    }

    /** Tells the listeners the player's data changed. Call it on the server thread. */
    public void updated(ServerPlayer player) {
        updates.forEach(listener -> listener.accept(player));
    }
}
