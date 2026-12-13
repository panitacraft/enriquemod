package com.panita.enriquecraft.core.compat;

import net.fabricmc.loader.api.FabricLoader;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Which Minecraft the mod is running on, for choosing the classes written for it. Only the first two numbers count, so a release
 * candidate or a snapshot of 26.4 is 26.4: what differs between versions is decided by them.
 */
public final class GameVersions {

    private static final Pattern NUMBERS = Pattern.compile("^(\\d+)\\.(\\d+)");
    private static final int[] RUNNING = parse(FabricLoader.getInstance().getModContainer("minecraft")
            .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse("0.0"));

    private GameVersions() {
    }

    /** Whether the running game is the given version or a later one, such as {@code 26.4}. */
    public static boolean isAtLeast(String version) {
        int[] wanted = parse(version);
        return RUNNING[0] != wanted[0] ? RUNNING[0] > wanted[0] : RUNNING[1] >= wanted[1];
    }

    /** The first two numbers of a version; a version that does not start with two numbers is 0.0. */
    static int[] parse(String version) {
        Matcher matcher = NUMBERS.matcher(version);
        return matcher.find() ? new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))} : new int[]{0, 0};
    }
}
