package com.panita.enriquecraft.chat.channel;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The channels other modules added next to the ones of the config. A module that loads after chat registers its own here.
 */
public final class RoutedChannels {

    private final List<RoutedChannel> channels = new CopyOnWriteArrayList<>();

    public void register(RoutedChannel channel) {
        channels.add(channel);
    }

    public List<RoutedChannel> all() {
        return channels;
    }

    /** The channel a name or an alias stands for, whatever its case. */
    public Optional<RoutedChannel> find(String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        return channels.stream().filter(channel -> channel.id().equals(wanted) || channel.aliases().contains(wanted)).findFirst();
    }
}
