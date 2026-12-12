package com.panita.enriquecraft.core.network;

import java.util.Arrays;
import java.util.Optional;

/**
 * An enhancement the client companion can offer on top of the vanilla experience. The client
 * announces the ones it implements; the server only ever uses an enhancement the player announced.
 * <p>
 * Features travel as their {@link #id()}, never as an ordinal, so a client that knows a feature the
 * server does not (or the reverse) is handled by ignoring it.
 */
public enum ClientFeature {

    /** Server-described screens with buttons and inputs, instead of the vanilla chest. */
    CUSTOM_UI("custom_ui"),

    /** Images of the lines the server says come from Discord, drawn inside the chat. */
    MEDIA_PREVIEW("media_preview"),

    /** Sends a screenshot the player chose to share, in pieces, for the server to check and pass on. */
    SCREENSHOT_SHARE("screenshot_share"),

    /** Draws images inside lines of text (a rank, an emblem), which the server describes with a translation and announces once. */
    INLINE_ART("inline_art"),

    /** A button in the chat that lists the custom emojis of the Discord server and writes the one picked in the message. */
    EMOJI_PICKER("emoji_picker"),

    /** Puts the text of a command the player ran (their coordinates) in the clipboard, where everyone else gets a line to click. */
    CLIPBOARD("clipboard");

    private final String id;

    ClientFeature(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<ClientFeature> byId(String id) {
        return Arrays.stream(values()).filter(feature -> feature.id.equals(id)).findFirst();
    }
}
