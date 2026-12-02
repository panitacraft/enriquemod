package com.panita.enriquecraft.chat.text;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Colors the names of players inside a finished text. A name is found only as a whole word, whatever its case, and never inside a
 * part that can be clicked, such as a link. Whether a player's name is colored is decided once for each text, so a name written twice is
 * colored twice or not at all.
 */
public final class MentionHighlighter {

    /** The text with the names colored, and the players whose name was colored in it. */
    public record Highlighted(Component text, Set<UUID> mentioned) {
    }

    private MentionHighlighter() {
    }

    /**
     * @param names   the names to look for, in lowercase, each with the player it stands for
     * @param allowed decides, once for each player named in the text, whether their name is colored; it may remember the decision
     */
    public static Highlighted highlight(Component text, Map<String, UUID> names, Predicate<UUID> allowed, TextColor color) {
        if (names.isEmpty()) {
            return new Highlighted(text, Set.of());
        }
        Map<UUID, Boolean> decisions = new HashMap<>();
        Component highlighted = TextRewriter.rewrite(text, pattern(names), found -> {
            UUID player = names.get(found.toLowerCase(Locale.ROOT));
            if (decisions.computeIfAbsent(player, allowed::test)) {
                return Component.literal(found).withStyle(style -> style.withColor(color));
            }
            return Component.literal(found);
        }, part -> part.getStyle().getClickEvent() != null);
        Set<UUID> mentioned = new HashSet<>();
        decisions.forEach((player, colored) -> {
            if (colored) {
                mentioned.add(player);
            }
        });
        return new Highlighted(highlighted, Set.copyOf(mentioned));
    }

    /** Longest names first, so a name that starts like a shorter one is not cut. */
    private static Pattern pattern(Map<String, UUID> names) {
        String alternatives = names.keySet().stream()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .map(Pattern::quote)
                .reduce((left, right) -> left + "|" + right)
                .orElseThrow();
        return Pattern.compile("(?<![\\p{L}\\p{N}_])(?:" + alternatives + ")(?![\\p{L}\\p{N}_])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}
