package com.panita.enriquecraft.discord.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscordDeliveryTest {

    @Test
    void anEmojiIsReadFromDiscordsOwnHostBuiltFromItsIdAlone() {
        assertEquals("https://cdn.discordapp.com/emojis/112233445566778899.png?size=64", DiscordDelivery.emojiUrl("112233445566778899", false));
    }

    @Test
    void anAnimatedEmojiIsReadAsAGif() {
        assertEquals("https://cdn.discordapp.com/emojis/112233445566778899.gif?size=64", DiscordDelivery.emojiUrl("112233445566778899", true));
    }
}
