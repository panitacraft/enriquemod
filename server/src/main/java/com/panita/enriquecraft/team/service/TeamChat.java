package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.channel.RoutedChannel;
import com.panita.enriquecraft.chat.service.ChatService;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.chat.service.PingSounds;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.service.TickCooldown;
import com.panita.enriquecraft.moderation.service.MuteService;
import com.panita.enriquecraft.team.config.TeamConfig;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamChatView;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/**
 * The chat of a team: the channel {@code team}, which only the players of a team can use. What a player writes goes to the online
 * players of their team and to the console, and nobody else; it is never sent to Discord. A player on the PIN screen neither writes
 * nor reads, and a muted player cannot write. A teammate who writes makes the others hear a sound, at most once in the wait the config
 * sets for each of them.
 */
public final class TeamChat implements RoutedChannel {

    /** The name that picks the channel, in {@code /chat team}. */
    public static final String ID = "team";
    private static final String ALIAS = "t";

    private final TeamService teams;
    private final ChatService chat;
    private final TeamChatView view;
    private final HeldPlayers held;
    private final MuteService mutes;
    private final IgnoreService ignores;
    private final PingSounds pingSounds;
    private final ConfiguredSounds sounds;
    private final TeamConfig config;
    private final TickCooldown pings = new TickCooldown();

    public TeamChat(TeamService teams, ChatService chat, TeamChatView view, HeldPlayers held, MuteService mutes, IgnoreService ignores,
                    PingSounds pingSounds, ConfiguredSounds sounds, TeamConfig config) {
        this.teams = teams;
        this.chat = chat;
        this.view = view;
        this.held = held;
        this.mutes = mutes;
        this.ignores = ignores;
        this.pingSounds = pingSounds;
        this.sounds = sounds;
        this.config = config;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public List<String> aliases() {
        return List.of(ALIAS);
    }

    @Override
    public boolean canUse(ServerPlayer player) {
        return teams.teamOf(player).isPresent();
    }

    @Override
    public void speak(ServerPlayer sender, String raw) {
        if (held.isHeld(sender)) {
            return;
        }
        Optional<Team> team = teams.teamOf(sender);
        if (team.isEmpty()) {
            view.notInTeam(sender);
            return;
        }
        if (mutes.blocks(sender)) {
            return;
        }
        Component text = chat.parse(sender, raw);
        if (text.getString().isBlank()) {
            return;
        }
        MinecraftServer server = sender.level().getServer();
        List<ServerPlayer> readers = server.getPlayerList().getPlayers().stream()
                .filter(reader -> team.get().hasMember(reader.getUUID()) && !held.isHeld(reader))
                .filter(reader -> reader == sender || !ignores.hidesChat(reader, sender))
                .toList();
        view.deliver(server, readers, view.line(sender, team.get(), text));
        readers.stream().filter(reader -> reader != sender).forEach(reader -> ping(server, reader));
    }

    /** Plays the sound to a reader, unless they heard it too recently or do not want it. */
    private void ping(MinecraftServer server, ServerPlayer reader) {
        if (config.chatPlaySound.get() && pingSounds.wants(reader)
                && pings.tryUseSeconds(reader.getUUID(), server.getTickCount(), config.chatPingCooldownSeconds.get())) {
            sounds.play(reader, config.chatSound.get(), ConfiguredSounds.SOFT_VOLUME);
        }
    }
}
