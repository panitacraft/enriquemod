package com.panita.enriquecraft.chat.channel;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The channel each player writes in, one of the config or one a module added ({@link RoutedChannel}). Nothing is stored: a player who
 * has not chosen, or has left, writes in the default channel, and so does one whose channel was removed from the config or is no
 * longer open to them. Used from the server thread only.
 */
public final class ChannelSelection {

    private final ChannelRegistry channels;
    private final RoutedChannels routed;
    private final Map<UUID, String> chosen = new HashMap<>();

    public ChannelSelection(ChannelRegistry channels, RoutedChannels routed) {
        this.channels = channels;
        this.routed = routed;
    }

    /** The channel of the config the player writes in; the default one while they write in a routed channel. */
    public ChannelDefinition current(ServerPlayer player) {
        String id = chosen.get(player.getUUID());
        return channels.find(id == null ? "" : id)
                .filter(channel -> channel.canUse(player))
                .orElseGet(channels::defaultChannel);
    }

    /** The routed channel the player writes in, when they chose one and may still use it. */
    public Optional<RoutedChannel> routed(ServerPlayer player) {
        String id = chosen.get(player.getUUID());
        return routed.find(id == null ? "" : id).filter(channel -> channel.canUse(player));
    }

    /** The name of the channel the player writes in, whichever kind it is. */
    public String currentId(ServerPlayer player) {
        return routed(player).map(RoutedChannel::id).orElseGet(() -> current(player).id());
    }

    public void select(ServerPlayer player, ChannelDefinition channel) {
        chosen.put(player.getUUID(), channel.id());
    }

    public void select(ServerPlayer player, RoutedChannel channel) {
        chosen.put(player.getUUID(), channel.id());
    }

    /** Puts the player back in the default channel. */
    public void reset(ServerPlayer player) {
        chosen.remove(player.getUUID());
    }

    public void forget(UUID player) {
        chosen.remove(player);
    }
}
