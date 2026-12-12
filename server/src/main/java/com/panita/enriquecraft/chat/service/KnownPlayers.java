package com.panita.enriquecraft.chat.service;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteListEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The real names of everyone who plays here, whether they are online or not: those who are, and everyone on the whitelist,
 * which is every player the server lets in. No nickname can be any of them.
 */
public final class KnownPlayers {

    /** The player with this real name, whatever its capitalization: someone online, else someone on the whitelist. */
    public Optional<NameAndId> find(MinecraftServer server, String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getGameProfile().name().toLowerCase(Locale.ROOT).equals(wanted)) {
                return Optional.of(new NameAndId(player.getGameProfile()));
            }
        }
        for (UserWhiteListEntry entry : server.getPlayerList().getWhiteList().getEntries()) {
            NameAndId user = entry.getUser();
            if (user != null && user.name().toLowerCase(Locale.ROOT).equals(wanted)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public Collection<String> namesOn(MinecraftServer server) {
        List<String> names = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            names.add(player.getGameProfile().name());
        }
        for (UserWhiteListEntry entry : server.getPlayerList().getWhiteList().getEntries()) {
            NameAndId user = entry.getUser();
            if (user != null) {
                names.add(user.name());
            }
        }
        return names;
    }
}
