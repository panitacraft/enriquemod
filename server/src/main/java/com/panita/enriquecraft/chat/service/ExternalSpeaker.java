package com.panita.enriquecraft.chat.service;

/**
 * Who wrote a line that came from outside the game, as far as ignoring goes.
 *
 * @param discordId their Discord account
 * @param name      their Minecraft name, to tell whether they are also a player online
 */
public record ExternalSpeaker(String discordId, String name) {
}
