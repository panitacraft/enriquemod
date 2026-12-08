package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.text.AfkColor;
import com.panita.enriquecraft.chat.text.MentionHighlighter;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.service.TickCooldown;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Colors the name of a player when it is written in a line of chat and plays a soft sound to them. Only the players who read the line
 * are looked for, by real name and by nickname, and nobody is pinged by their own words. Each player's name is colored and pinged at most
 * once in the time of the setting, so a flood of lines with one name does not flood them. Server thread only.
 */
public final class Mentions {

    private final ChatConfig config;
    private final NicknameService nicknames;
    private final ConfiguredSounds sounds;
    private final PingSounds pingSounds;
    private final TickCooldown cooldown = new TickCooldown();

    public Mentions(ChatConfig config, NicknameService nicknames, ConfiguredSounds sounds, PingSounds pingSounds) {
        this.config = config;
        this.nicknames = nicknames;
        this.sounds = sounds;
        this.pingSounds = pingSounds;
    }

    /**
     * Marks the mentions in a line that is about to be delivered, and pings the players it names.
     *
     * @param sender  who wrote the line, or null when it comes from outside the game
     * @param readers who will read the line
     * @return the text to deliver
     */
    public Mentioned announce(MinecraftServer server, Component text, @Nullable ServerPlayer sender, List<ServerPlayer> readers) {
        if (!config.mentionsEnabled.get()) {
            return new Mentioned(text, Map.of());
        }
        Map<UUID, ServerPlayer> players = new HashMap<>();
        Map<String, UUID> names = new HashMap<>();
        for (ServerPlayer reader : readers) {
            if (sender != null && reader.getUUID().equals(sender.getUUID())) {
                continue;
            }
            players.put(reader.getUUID(), reader);
            names.put(reader.getGameProfile().name().toLowerCase(Locale.ROOT), reader.getUUID());
            nicknames.plainNicknameOf(reader.getUUID()).ifPresent(nickname -> names.putIfAbsent(nickname.toLowerCase(Locale.ROOT), reader.getUUID()));
        }
        long tick = server.getTickCount();
        Set<UUID> mentioned = MentionHighlighter.highlight(text, names,
                id -> cooldown.tryUseSeconds(id, tick, config.mentionsCooldownSeconds.get()), color()).mentioned();
        // Each named player sees only their own name colored; everyone else reads the line as it was written
        Map<UUID, Component> personal = new HashMap<>();
        for (UUID id : mentioned) {
            Map<String, UUID> own = new HashMap<>();
            names.forEach((name, owner) -> {
                if (owner.equals(id)) {
                    own.put(name, owner);
                }
            });
            personal.put(id, MentionHighlighter.highlight(text, own, owner -> true, color()).text());
        }
        if (config.mentionsPlaySound.get()) {
            mentioned.stream().map(players::get).filter(pingSounds::wants)
                    .forEach(player -> sounds.play(player, config.mentionsSound.get(), ConfiguredSounds.SOFT_VOLUME));
        }
        return new Mentioned(text, personal);
    }

    /**
     * A line as each reader gets it.
     *
     * @param plain    the text as written, for every reader who is not named in it and for the console
     * @param personal the text with their own name colored, for each player named in it
     */
    public record Mentioned(Component plain, Map<UUID, Component> personal) {

        public Mentioned {
            personal = Map.copyOf(personal);
        }

        /** The same line for everyone after turning each text into the line it goes in. */
        public Lines lines(UnaryOperator<Component> lineOf) {
            Map<UUID, Component> lines = new HashMap<>();
            personal.forEach((id, text) -> lines.put(id, lineOf.apply(text)));
            return new Lines(lineOf.apply(plain), lines);
        }
    }

    /** Whole lines, with the one of each player named in it. */
    public record Lines(Component plain, Map<UUID, Component> personal) {

        public Lines {
            personal = Map.copyOf(personal);
        }

        public Component of(ServerPlayer reader) {
            return personal.getOrDefault(reader.getUUID(), plain);
        }
    }

    private TextColor color() {
        return AfkColor.parse(config.mentionsColor.get()).orElse(TextColor.fromLegacyFormat(ChatFormatting.GOLD));
    }
}
