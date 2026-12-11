package com.panita.enriquecraft.chat.text;

import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.world.level.Level;

import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A waypoint shared from Xaero's map, which the mod sends to chat as plain text such as
 * {@code xaero-waypoint:Shared Location:S:-4226:65:-3056:7:false:0:Internal-overworld}: name, initials, x, y, z, color, whether it is
 * temporary, rotation and dimension. Chat delivers that text as it is, since the clients that have the mod turn it into a waypoint
 * themselves; this only reads it for those who cannot, such as Discord. Nothing here trusts the text: a line that is not exactly
 * that shape is not a waypoint.
 *
 * @param name      what the player called it
 * @param y         empty when the waypoint has no height, which Xaero writes as {@code ~}
 * @param dimension the dimension as people read it, when the text names one
 */
public record XaeroWaypoint(String name, int x, OptionalInt y, int z, Optional<String> dimension) {

    private static final String[] PREFIXES = {"xaero-waypoint:", "xaero_waypoint_add:"};
    /** The fields up to z; the rest (color, temporary, rotation, dimension) is optional. */
    private static final int MIN_FIELDS = 5;
    private static final int DIMENSION_FIELD = 8;
    private static final int MAX_NAME = 48;
    /** The mod writes a colon in a name as this, since the colon separates the fields. */
    private static final String ESCAPED_COLON = "^col^";
    private static final String DIMENSION_PREFIX = "internal-";

    /** The waypoint the whole line is, or empty for any other text. */
    public static Optional<XaeroWaypoint> parse(String text) {
        String line = text.strip();
        for (String prefix : PREFIXES) {
            if (line.startsWith(prefix)) {
                return fields(line.substring(prefix.length()));
            }
        }
        return Optional.empty();
    }

    private static Optional<XaeroWaypoint> fields(String body) {
        String[] parts = body.split(":", -1);
        if (parts.length < MIN_FIELDS) {
            return Optional.empty();
        }
        try {
            int x = Integer.parseInt(parts[2]);
            int z = Integer.parseInt(parts[4]);
            OptionalInt y = parts[3].equals("~") ? OptionalInt.empty() : OptionalInt.of(Integer.parseInt(parts[3]));
            Optional<String> dimension = parts.length > DIMENSION_FIELD ? dimensionName(parts[DIMENSION_FIELD]) : Optional.empty();
            return Optional.of(new XaeroWaypoint(nameOf(parts[0]), x, y, z, dimension));
        } catch (NumberFormatException notANumber) {
            return Optional.empty();
        }
    }

    private static String nameOf(String written) {
        String name = written.replace(ESCAPED_COLON, ":").strip();
        return name.length() > MAX_NAME ? name.substring(0, MAX_NAME) : name;
    }

    /** Xaero's own ids for the three dimensions of the game by the names staff menus use; any other id as it was written. */
    private static Optional<String> dimensionName(String written) {
        String id = written.strip();
        if (id.toLowerCase(Locale.ROOT).startsWith(DIMENSION_PREFIX)) {
            id = id.substring(DIMENSION_PREFIX.length());
        }
        if (id.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(switch (id.toLowerCase(Locale.ROOT).replace('_', '-')) {
            case "overworld" -> Dimensions.displayName(Level.OVERWORLD);
            case "the-nether" -> Dimensions.displayName(Level.NETHER);
            case "the-end" -> Dimensions.displayName(Level.END);
            default -> id;
        });
    }

    /** The waypoint as one line, such as {@code Shared Location - X: -4226 Y: 65 Z: -3056 (Overworld)}. */
    public String describe() {
        StringBuilder text = new StringBuilder();
        if (!name.isEmpty()) {
            text.append(name).append(" - ");
        }
        text.append("X: ").append(x);
        y.ifPresent(height -> text.append(" Y: ").append(height));
        text.append(" Z: ").append(z);
        dimension.ifPresent(named -> text.append(" (").append(named).append(')'));
        return text.toString();
    }
}
