package com.panita.enriquecraft.chat.channel;

import net.minecraft.server.level.ServerPlayer;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutedChannelsTest {

    private static RoutedChannel channel(String id) {
        return new RoutedChannel() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public boolean canUse(ServerPlayer player) {
                return true;
            }

            @Override
            public void speak(ServerPlayer sender, String raw) {
            }
        };
    }

    @Test
    void aChannelIsFoundByItsNameWhateverTheCase() {
        RoutedChannels channels = new RoutedChannels();
        RoutedChannel team = channel("team");
        channels.register(team);

        assertEquals(Optional.of(team), channels.find("Team"));
        assertEquals(Optional.empty(), channels.find("global"));
        assertTrue(channels.all().contains(team));
    }
}
