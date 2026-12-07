package com.panita.enriquecraft.chat.service;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/**
 * Whether a player wants to hear the sound of a mention or a private message. Every player does until a later module, the profile
 * module where players choose it, says how to tell; the messages are delivered either way.
 */
public final class PingSounds {

    private volatile Predicate<ServerPlayer> wanted = player -> true;

    /** Sets how to tell whether a player wants the sound. */
    public void decideBy(Predicate<ServerPlayer> wanted) {
        this.wanted = wanted;
    }

    public boolean wants(ServerPlayer player) {
        return wanted.test(player);
    }
}
