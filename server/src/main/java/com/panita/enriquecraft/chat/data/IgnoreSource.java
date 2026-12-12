package com.panita.enriquecraft.chat.data;

import java.util.Locale;

/** Where the lines of an ignored player come from: the game, Discord or both, which is what a player is ignored for by default. */
public enum IgnoreSource {
    GLOBAL, DISCORD, MINECRAFT;

    public boolean coversMinecraft() {
        return this != DISCORD;
    }

    public boolean coversDiscord() {
        return this != MINECRAFT;
    }

    /** What the player types in the command. */
    public String keyword() {
        return name().toLowerCase(Locale.ROOT);
    }
}
