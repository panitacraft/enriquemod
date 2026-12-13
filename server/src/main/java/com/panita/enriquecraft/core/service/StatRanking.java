package com.panita.enriquecraft.core.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Ranks the players of the world by a statistic, the ones online by their live counter and the others by the statistics file of the
 * world, read as the game writes it. Names of players who are away come from the server's own list of names it has seen
 * ({@code usercache.json}). A player with nothing counted for the statistic is not ranked. The full ranking of a statistic is kept for
 * a few seconds, so turning the pages of one does not read every file again.
 */
public final class StatRanking {

    /** The most places a ranking is asked for. */
    public static final int MAX_RESULTS = 100;

    private static final long KEEP_MILLIS = 15_000L;
    private static final String USER_CACHE = "usercache.json";

    /** A player and what they have counted. */
    public record Entry(String name, int value) {
    }

    private record Kept(long at, List<Entry> entries) {
    }

    private final Map<String, Kept> kept = new HashMap<>();

    /** The players with the most of the statistic, best first. */
    public synchronized List<Entry> top(MinecraftServer server, Stat<?> stat, int limit) {
        long now = System.currentTimeMillis();
        Kept known = kept.get(stat.getName());
        if (known == null || now - known.at() > KEEP_MILLIS) {
            known = new Kept(now, rank(server, stat));
            kept.put(stat.getName(), known);
        }
        return known.entries().subList(0, Math.min(limit, known.entries().size()));
    }

    private static List<Entry> rank(MinecraftServer server, Stat<?> stat) {
        Map<UUID, Integer> values = new HashMap<>();
        Path directory = server.getWorldPath(LevelResource.PLAYER_STATS_DIR);
        if (Files.isDirectory(directory)) {
            try (Stream<Path> files = Files.list(directory)) {
                files.filter(file -> file.getFileName().toString().endsWith(".json")).forEach(file -> readFile(stat, file, values));
            } catch (IOException e) {
                    // The ranking is then made of the players who are online
            }
        }
        // A player who is online has the newer counter, which the game saves only when they leave
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!BotPlayers.is(player)) {
                values.put(player.getUUID(), player.getStats().getValue(stat));
            }
        }
        Map<UUID, String> seen = namesSeenBy(server);
        List<Entry> entries = new ArrayList<>();
        values.forEach((id, value) -> {
            if (value > 0) {
                ServerPlayer online = server.getPlayerList().getPlayer(id);
                String name = online != null ? online.getGameProfile().name() : seen.getOrDefault(id, id.toString().substring(0, 8));
                entries.add(new Entry(name, value));
            }
        });
        entries.sort(Comparator.comparingInt(Entry::value).reversed().thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    /** Reads the value out of the file as the game writes it: {@code stats}, then the kind of statistic, then the one counted. */
    private static void readFile(Stat<?> stat, Path file, Map<UUID, Integer> values) {
        String name = file.getFileName().toString();
        try {
            UUID id = UUID.fromString(name.substring(0, name.length() - ".json".length()));
            JsonObject stats = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("stats");
            JsonObject kind = stats == null ? null : stats.getAsJsonObject(BuiltInRegistries.STAT_TYPE.getKey(stat.getType()).toString());
            JsonElement counted = kind == null ? null : kind.get(keyOf(stat).toString());
            values.put(id, counted == null ? 0 : counted.getAsInt());
        } catch (IOException | RuntimeException e) {
            // A file that is not a player's statistics, or that cannot be read, is not ranked
        }
    }

    private static <T> Identifier keyOf(Stat<T> stat) {
        return stat.getType().getRegistry().getKey(stat.getValue());
    }

    private static Map<UUID, String> namesSeenBy(MinecraftServer server) {
        Map<UUID, String> names = new HashMap<>();
        Path file = server.getServerDirectory().resolve(USER_CACHE);
        if (!Files.isRegularFile(file)) {
            return names;
        }
        try {
            JsonArray entries = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement element : entries) {
                JsonObject entry = element.getAsJsonObject();
                names.put(UUID.fromString(entry.get("uuid").getAsString()), entry.get("name").getAsString());
            }
        } catch (IOException | RuntimeException e) {
            // Without names the ranking shows the start of the id
        }
        return names;
    }
}
