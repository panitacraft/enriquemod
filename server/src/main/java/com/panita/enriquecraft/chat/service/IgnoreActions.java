package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.chat.data.IgnoreSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * What {@code /ignore} does with the name a player typed: finds who it is, checks that they may be ignored for what was asked, and
 * records it. The command only reads the input and shows the result.
 */
public final class IgnoreActions {

    /** How an attempt to ignore somebody ended. */
    public sealed interface Result {
        record Added(IgnoreEntry entry, boolean updated) implements Result {
        }

        /** Nobody on the server or in the link list has that name. */
        record Unknown() implements Result {
        }

        record Self() implements Result {
        }

        /** Staff the permission manager exempts. */
        record Exempt(String name) implements Result {
        }

        /** The person is known, but has no Discord account linked, so there is nothing to ignore from Discord. */
        record NoDiscord(String name) implements Result {
        }

        record Limit(int max) implements Result {
        }
    }

    private final IgnoreResolver resolver;
    private final IgnoreService ignores;
    private final ChatConfig config;

    public IgnoreActions(IgnoreResolver resolver, IgnoreService ignores, ChatConfig config) {
        this.resolver = resolver;
        this.ignores = ignores;
        this.config = config;
    }

    public Result add(MinecraftServer server, ServerPlayer owner, String typed, IgnoreSource source, IgnoreScope scope) {
        Optional<IgnoreResolver.Person> found = resolver.resolve(server, typed);
        // Ignoring from the game needs the id the game knows; a name only the link list has can be ignored from Discord alone
        if (found.isEmpty() || (source == IgnoreSource.MINECRAFT && found.get().id().isEmpty())) {
            return new Result.Unknown();
        }
        IgnoreResolver.Person person = found.get();
        if (person.id().filter(owner.getUUID()::equals).isPresent()) {
            return new Result.Self();
        }
        if (source == IgnoreSource.DISCORD && person.discordId().isEmpty()) {
            return new Result.NoDiscord(person.name());
        }
        // Someone who is away cannot be asked for their permissions, so only those online are protected
        boolean exempt = person.id().map(id -> server.getPlayerList().getPlayer(id)).filter(ChatPermissions::isIgnoreExempt).isPresent();
        if (exempt) {
            return new Result.Exempt(person.name());
        }
        IgnoreEntry entry = IgnoreEntry.of(person.id(), person.name(), person.discordId(), source, scope);
        int max = config.ignoreMaxPerPlayer.get();
        IgnoreService.Outcome outcome = ignores.ignore(owner.getUUID(), entry, max);
        return outcome == IgnoreService.Outcome.LIMIT ? new Result.Limit(max) : new Result.Added(entry, outcome == IgnoreService.Outcome.UPDATED);
    }
}
