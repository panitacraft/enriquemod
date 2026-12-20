package com.panita.enriquecraft.client.share;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.awt.GraphicsEnvironment;
import java.util.Locale;

/**
 * Keeps the system clipboard of the JDK usable, which the copy button of the share screen needs to copy a picture: the game's own
 * clipboard only holds text. The game makes the JDK headless as it starts, which takes the clipboard away, and the JDK reads that only
 * once, so this runs before the game (a pre-launch entrypoint) and has the JDK read it as not headless. macOS is left as the game wants
 * it, since its windowing toolkit cannot share the process with the game's window, and so is a Linux session with no display.
 */
public final class ClipboardAccess implements PreLaunchEntrypoint {

    @Override
    public void onPreLaunch() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        boolean linux = os.contains("linux") || os.contains("bsd");
        boolean display = System.getenv("DISPLAY") != null || System.getenv("WAYLAND_DISPLAY") != null;
        if (os.contains("windows") || linux && display) {
            System.setProperty("java.awt.headless", "false");
            // Read now, while it says false; the JDK keeps this answer for the whole session
            GraphicsEnvironment.isHeadless();
        }
    }
}
