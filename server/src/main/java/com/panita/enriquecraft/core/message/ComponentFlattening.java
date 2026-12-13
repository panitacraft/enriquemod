package com.panita.enriquecraft.core.message;

import com.panita.enriquecraft.compat.ServerCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A text cut into one literal piece for each run of the same style, which the game used to offer as {@code Component.toFlatList}.
 * It was removed in 26.4, so the mod does it itself in the way that works in both versions.
 */
public final class ComponentFlattening {

    private ComponentFlattening() {
    }

    /** The pieces of the text with the styles they have once the style of the text applies on top of {@link Style#EMPTY}. */
    public static List<Component> toFlatList(Component component) {
        return toFlatList(component, Style.EMPTY);
    }

    /** The pieces of the text with the styles they have once the text is inside something with the given style. */
    public static List<Component> toFlatList(Component component, Style inherited) {
        List<Component> pieces = new ArrayList<>();
        ServerCompat.get().visit(component, inherited, (style, text) -> {
            if (!text.isEmpty()) {
                pieces.add(Component.literal(text).withStyle(style));
            }
            return Optional.empty();
        });
        return pieces;
    }
}
