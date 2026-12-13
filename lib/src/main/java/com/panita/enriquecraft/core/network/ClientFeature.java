package com.panita.enriquecraft.core.network;

import java.util.Arrays;
import java.util.Optional;

/**
 * An enhancement the client companion can offer on top of the vanilla experience. The client
 * announces the ones it implements; the server only ever uses an enhancement the player announced.
 * <p>
 * Features travel as their {@link #id()}, never as an ordinal, so a client that knows a feature the
 * server does not (or the reverse) is handled by ignoring it.
 * <p>
 * Each feature records {@link #since()}, the first protocol version whose messages for it are exactly the current ones. A client
 * that speaks an older version still gets every feature whose messages did not change since then, so a new release does not
 * take away what an older companion can still do. When a change to a payload's layout bumps
 * {@link NetworkProtocol#VERSION}, the features that use that payload take the new version as their {@code since}.
 */
public enum ClientFeature {

    /** Server-described screens with buttons and inputs, instead of the vanilla chest. */
    CUSTOM_UI("custom_ui", 21),

    /** Images of the lines the server says come from Discord, drawn inside the chat. */
    MEDIA_PREVIEW("media_preview", 17),

    /** Sends a screenshot the player chose to share, in pieces, for the server to check and pass on. */
    SCREENSHOT_SHARE("screenshot_share", 17),

    /** Draws images inside lines of text (a rank, an emblem), which the server describes with a translation and announces once. */
    INLINE_ART("inline_art", 17),

    /** A button in the chat that lists the custom emojis of the Discord server and writes the one picked in the message. */
    EMOJI_PICKER("emoji_picker", 19),

    /** Puts the text of a command the player ran (their coordinates) in the clipboard, where everyone else gets a line to click. */
    CLIPBOARD("clipboard", 20);

    private final String id;
    private final int since;

    ClientFeature(String id, int since) {
        this.id = id;
        this.since = since;
    }

    public String id() {
        return id;
    }

    /** The oldest protocol version whose messages for this feature are the current ones. */
    public int since() {
        return since;
    }

    public static Optional<ClientFeature> byId(String id) {
        return Arrays.stream(values()).filter(feature -> feature.id.equals(id)).findFirst();
    }
}
