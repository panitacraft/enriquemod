package com.panita.enriquecraft.core.service;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.List;
import java.util.Optional;

/**
 * Finds a statistic by what a player types: the short name of a general statistic ({@code deaths}, {@code play_time}) or the name the
 * scoreboard gives it ({@code minecraft.mined:minecraft.stone}), which is how every other statistic is written.
 */
public final class StatCatalog {

    private StatCatalog() {
    }

    public static Optional<Stat<?>> find(String text) {
        Optional<Stat<?>> byCriterion = ObjectiveCriteria.byName(text).filter(Stat.class::isInstance).map(criteria -> (Stat<?>) criteria);
        if (byCriterion.isPresent()) {
            return byCriterion;
        }
        Identifier id = Identifier.tryParse(text.contains(":") ? text : Identifier.DEFAULT_NAMESPACE + ":" + text);
        // The statistic is made of the identifier the registry holds, not of one with the same name
        Identifier registered = id == null ? null : BuiltInRegistries.CUSTOM_STAT.getValue(id);
        return registered == null ? Optional.empty() : Optional.of(Stats.CUSTOM.get(registered));
    }

    /** The short names of the general statistics, such as {@code deaths}, which is what is suggested while typing. */
    public static List<String> shortNames() {
        return BuiltInRegistries.CUSTOM_STAT.keySet().stream()
                .map(id -> id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? id.getPath() : id.toString())
                .sorted()
                .toList();
    }
}
