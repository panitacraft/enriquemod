package com.panita.enriquecraft.chat.channel;

import net.minecraft.server.level.ServerPlayer;

/**
 * A channel that is not described in the config: another module decides who reads it and what its lines look like, such as the chat
 * of a team. A player writes in it after picking it with {@code /chat}, as with any channel, and then the module gets what they type.
 */
public interface RoutedChannel {

    /** The name that picks the channel; it must not be the name of a channel of the config. */
    String id();

    /** Whether the player may use the channel now, for instance because they belong to the team it is for. */
    boolean canUse(ServerPlayer player);

    /** Delivers what the player typed, exactly as they typed it. */
    void speak(ServerPlayer sender, String raw);
}
