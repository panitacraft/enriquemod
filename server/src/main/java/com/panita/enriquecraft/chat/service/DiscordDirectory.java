package com.panita.enriquecraft.chat.service;

import java.util.Optional;

/**
 * Who the Discord members are that play here, as the link list knows them. Chat asks it by name and never learns where the answer
 * comes from; the link module registers after chat, so the answer is looked up when it is needed.
 */
@FunctionalInterface
public interface DiscordDirectory {

    /** A member of Discord who is linked to this Minecraft name, whatever its capitalization. */
    Optional<Member> byName(String minecraftName);

    /** @param name      the Minecraft name of the member
     *  @param discordId their Discord account */
    record Member(String name, String discordId) {
    }
}
