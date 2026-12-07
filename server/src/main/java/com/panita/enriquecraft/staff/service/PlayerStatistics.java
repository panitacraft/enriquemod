package com.panita.enriquecraft.staff.service;

import com.google.gson.JsonParser;
import com.panita.enriquecraft.core.framework.io.AtomicFiles;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.scores.ScoreHolder;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Changes a statistic of a player, online or not. A player who is online has their counter in memory, which the game saves when they
 * leave; one who is not has only the file of the world, which is read and written with the game's own counter, so its format is the
 * game's. Scoreboard objectives that follow the statistic get the same value, as when the game counts it.
 */
public final class PlayerStatistics {

    private static final String DRAFT_SUFFIX = ".draft";

    /** How a statistic is changed. */
    public enum Operation {
        SET,
        ADD,
        REMOVE;

        /** The new value, kept between 0 and the largest value a statistic holds. */
        public int apply(int current, int amount) {
            long result = switch (this) {
                case SET -> amount;
                case ADD -> (long) current + amount;
                case REMOVE -> (long) current - amount;
            };
            return (int) Math.clamp(result, 0, Integer.MAX_VALUE);
        }
    }

    /** What a change did to one player. */
    public sealed interface Outcome {

        /** The statistic went from one value to the other. */
        record Changed(int before, int after) implements Outcome {
        }

        /** The player is not online and the world has no statistics of them, so they never played here. */
        record NoRecord() implements Outcome {
        }

        /** The file of the player could not be read; it is left as it is rather than replaced by a file with one statistic. */
        record Unreadable() implements Outcome {
        }

        /** The file of the player could not be written. */
        record NotSaved() implements Outcome {
        }
    }

    public Outcome change(MinecraftServer server, NameAndId target, Stat<?> stat, Operation operation, int amount) {
        @Nullable ServerPlayer online = server.getPlayerList().getPlayer(target.id());
        if (online != null) {
            Outcome.Changed changed = apply(online.getStats(), online, stat, operation, amount);
            server.getScoreboard().forAllObjectives(stat, online, score -> score.set(changed.after()));
            return changed;
        }
        Path file = server.getWorldPath(LevelResource.PLAYER_STATS_DIR).resolve(target.id() + ".json");
        if (!Files.isRegularFile(file)) {
            return new Outcome.NoRecord();
        }
        if (!readable(file)) {
            return new Outcome.Unreadable();
        }
        Path draft = file.resolveSibling(file.getFileName() + DRAFT_SUFFIX);
        Outcome.Changed changed;
        try {
            // The game writes its file in place and only logs a failure, so its counter works on a draft that then replaces the
            // file at once; a draft that is missing after saving means the save failed
            Files.copy(file, draft, StandardCopyOption.REPLACE_EXISTING);
            ServerStatsCounter counter = new ServerStatsCounter(server, draft);
            changed = apply(counter, null, stat, operation, amount);
            Files.delete(draft);
            counter.save();
            AtomicFiles.write(file, Files.readString(draft, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new Outcome.NotSaved();
        } finally {
            deleteQuietly(draft);
        }
        server.getScoreboard().forAllObjectives(stat, ScoreHolder.forNameOnly(target.name()), score -> score.set(changed.after()));
        return changed;
    }

    /** @param player the player the counter belongs to; the game does not use it when it sets a value, so it is null for one who is away */
    private static Outcome.Changed apply(StatsCounter counter, @Nullable ServerPlayer player, Stat<?> stat, Operation operation, int amount) {
        int before = counter.getValue(stat);
        int after = operation.apply(before, amount);
        counter.setValue(player, stat, after);
        return new Outcome.Changed(before, after);
    }

    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            // A draft left behind is only an extra file next to the statistics; the next change replaces it
        }
    }

    /** Whether the file is JSON; the game would otherwise start from nothing and save only the changed statistic over it. */
    private static boolean readable(Path file) {
        try {
            JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
