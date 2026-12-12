package com.panita.enriquecraft.chat.service;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;

import java.util.Optional;
import java.util.UUID;

/**
 * Finds who a player means when they ignore somebody by a name: the real name or a nickname of someone online or on the whitelist,
 * who need not be online, and the Discord account linked to that name.
 */
public final class IgnoreResolver {

    /**
     * @param name      the real Minecraft name
     * @param id        their id in the game; empty for someone who is only known from Discord
     * @param discordId their Discord account, when they linked one
     */
    public record Person(String name, Optional<UUID> id, Optional<String> discordId) {
    }

    private final KnownPlayers known;
    private final NicknameService nicknames;
    private final DiscordDirectory discord;

    public IgnoreResolver(KnownPlayers known, NicknameService nicknames, DiscordDirectory discord) {
        this.known = known;
        this.nicknames = nicknames;
        this.discord = discord;
    }

    public Optional<Person> resolve(MinecraftServer server, String typed) {
        Optional<NameAndId> inGame = known.find(server, typed)
                .or(() -> nicknames.findByNickname(typed).map(profile -> new NameAndId(profile.id(), profile.name())));
        String name = inGame.map(NameAndId::name).orElse(typed);
        Optional<DiscordDirectory.Member> member = discord.byName(name);
        if (inGame.isEmpty() && member.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Person(inGame.map(NameAndId::name).orElseGet(() -> member.orElseThrow().name()),
                inGame.map(NameAndId::id), member.map(DiscordDirectory.Member::discordId)));
    }
}
