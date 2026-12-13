package com.panita.enriquecraft.team.service;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * What a team may be called and how it is colored, as pure checks. The id is also the end of the id of the team's emblem on the
 * website, so it is lowercase letters, digits and underscores only.
 */
public final class TeamRules {

    public static final int ID_MIN = 2;
    public static final int ID_MAX = 24;
    public static final int NAME_MAX = 32;

    private static final Pattern ID = Pattern.compile("[a-z0-9_]{" + ID_MIN + "," + ID_MAX + "}");
    private static final Pattern COLOR = Pattern.compile("#?[0-9a-fA-F]{6}");

    private TeamRules() {
    }

    public static boolean isValidId(String id) {
        return ID.matcher(id).matches();
    }

    /**
     * @return the name without the spaces around it, or empty when it is blank, too long, or has the section sign, control
     *         characters or invisible formatting characters, which would change how the name reads
     */
    public static Optional<String> cleanName(String raw) {
        String name = raw.strip();
        boolean clean = name.codePoints().noneMatch(point -> point == '§' || Character.isISOControl(point) || Character.getType(point) == Character.FORMAT);
        return clean && !name.isEmpty() && name.length() <= NAME_MAX ? Optional.of(name) : Optional.empty();
    }

    /** @return the color as {@code #rrggbb} in lowercase, or empty when the text is not a six digit hexadecimal color */
    public static Optional<String> normalizeColor(String raw) {
        String text = raw.strip();
        return COLOR.matcher(text).matches() ? Optional.of((text.startsWith("#") ? text : "#" + text).toLowerCase(java.util.Locale.ROOT)) : Optional.empty();
    }
}
