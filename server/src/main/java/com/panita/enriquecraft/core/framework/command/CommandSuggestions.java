package com.panita.enriquecraft.core.framework.command;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.compat.SuggestionFunction;
import net.minecraft.commands.CommandSourceStack;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.server.MinecraftServer;

/**
 * Reusable tab-completion providers for command arguments. The game's own helper for this moved in 26.4, so the mod has its own: it
 * offers the values that start with what the player typed, or that have a part starting with it after a dot, underscore or slash.
 */
public final class CommandSuggestions {

    private CommandSuggestions() {
    }

    /**
     * Suggests values that depend on who is typing, for example only the commands they may run.
     */
    public static SuggestionProvider<CommandSourceStack> forSource(
            Function<CommandSourceStack, Collection<String>> values) {
        return custom((source, builder) -> suggest(values.apply(source.stack()), builder));
    }

    /** Suggests values that depend only on the server, such as the names of its players. */
    public static SuggestionProvider<CommandSourceStack> forServer(Function<MinecraftServer, Collection<String>> values) {
        return custom((source, builder) -> suggest(values.apply(source.server()), builder));
    }

    /** A provider that writes its own suggestions. The game of 26.4 takes its own type here and not a lambda, which the compat layer makes. */
    public static SuggestionProvider<CommandSourceStack> custom(SuggestionFunction suggestions) {
        return ServerCompat.get().suggestions(suggestions);
    }

    public static CompletableFuture<Suggestions> suggest(String[] values, SuggestionsBuilder builder) {
        return suggest(Arrays.asList(values), builder);
    }

    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        String typed = builder.getRemainingLowerCase();
        for (String value : values) {
            if (matches(typed, value.toLowerCase(Locale.ROOT))) {
                builder.suggest(value);
            }
        }
        return builder.buildFuture();
    }

    private static boolean matches(String typed, String value) {
        for (int start = 0; start < value.length(); start++) {
            if (value.startsWith(typed, start)) {
                return true;
            }
            int separator = indexOfSeparator(value, start);
            if (separator < 0) {
                return false;
            }
            start = separator;
        }
        return typed.isEmpty();
    }

    private static int indexOfSeparator(String value, int from) {
        for (int index = from; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character == '.' || character == '_' || character == '/') {
                return index;
            }
        }
        return -1;
    }
}
