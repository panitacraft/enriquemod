package com.panita.enriquecraft.compat;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.concurrent.CompletableFuture;

/** What a command argument suggests, without the types of the game that differ between versions. */
@FunctionalInterface
public interface SuggestionFunction {

    CompletableFuture<Suggestions> suggest(SuggestionSource source, SuggestionsBuilder builder);
}
