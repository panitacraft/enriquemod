package com.panita.enriquecraft.chat.text;

import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Puts finished components in place of pieces of text, such as the custom emojis of a Discord message, which come with the message
 * and are not known in advance like the emojis of the settings. A part that can be clicked is left alone, as for those.
 */
public final class TextReplacements {

    private TextReplacements() {
    }

    /** @param byText the component for each exact piece of text; the longest piece wins where two start at the same place */
    public static Component replace(Component text, Map<String, Component> byText) {
        if (byText.isEmpty()) {
            return text;
        }
        Pattern pieces = Pattern.compile(byText.keySet().stream()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .map(Pattern::quote)
                .collect(Collectors.joining("|")));
        return TextRewriter.rewrite(text, pieces, byText::get, part -> part.getStyle().getClickEvent() != null);
    }
}
