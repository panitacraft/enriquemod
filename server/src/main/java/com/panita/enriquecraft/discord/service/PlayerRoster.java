package com.panita.enriquecraft.discord.service;

import com.google.gson.JsonArray;
import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.service.AfkService;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.service.BotPlayers;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.discord.message.DiscordMessages;
import com.panita.enriquecraft.discord.protocol.PlayerInfo;
import com.panita.enriquecraft.profile.service.ProfileService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteListEntry;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.storage.LevelResource;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

/**
 * Who is on the server and what it knows about each player, for the questions of the bot. A player who has not entered their
 * PIN yet is not counted, since they are not really in. The line the server shows for a player is the
 * {@link DiscordMessages.Players#ENTRY} text with the placeholders of that player (their rank prefix and suffix come from
 * LuckPerms through Placeholder API); one who is not online has only their name, since the rank is read from the connected
 * player.
 */
public final class PlayerRoster {

    private final PlayerInfos infos;
    private final HeldPlayers held;
    private final PlayerVisibility visibility;
    private final Messenger messenger;
    private final ProfileService profiles;
    private final AfkService afk;

    public PlayerRoster(PlayerInfos infos, HeldPlayers held, PlayerVisibility visibility, Messenger messenger, ProfileService profiles,
                        AfkService afk) {
        this.infos = infos;
        this.held = held;
        this.visibility = visibility;
        this.messenger = messenger;
        this.profiles = profiles;
        this.afk = afk;
    }

    /** The players who are in the game as far as anyone can tell: not on the PIN screen and not hidden by a vanish mod. */
    public List<Answers.Online> online(MinecraftServer server) {
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> !held.isHeld(player) && !visibility.isHidden(player))
                .map(player -> new Answers.Online(infos.of(player), player.connection.latency(), line(player), look(player)))
                .toList();
    }

    /** What the server knows about the player of that name: those online, then everyone on the whitelist. */
    public Optional<Answers.Info> info(MinecraftServer server, String name) {
        Optional<ServerPlayer> online = server.getPlayerList().getPlayers().stream()
                .filter(player -> !held.isHeld(player) && !visibility.isHidden(player) && player.getGameProfile().name().equalsIgnoreCase(name)).findFirst();
        if (online.isPresent()) {
            ServerPlayer player = online.get();
            long seconds = PlayTimes.secondsOfTicks(player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)));
            return Optional.of(new Answers.Info(infos.of(player), true, OptionalInt.of(player.connection.latency()), line(player), look(player),
                    OptionalLong.of(seconds)));
        }
        return whitelisted(server, name).map(user -> {
            PlayerInfo info = infos.offline(user.id(), user.name());
            return new Answers.Info(info, false, OptionalInt.empty(), plain(user.name()),
                    new Answers.Look(false, false, EmblemJson.of(profiles.emblemsOf(user.name()))),
                    PlayTimes.secondsOf(server.getWorldPath(LevelResource.PLAYER_STATS_DIR), user.id()));
        });
    }

    private Optional<NameAndId> whitelisted(MinecraftServer server, String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        for (UserWhiteListEntry entry : server.getPlayerList().getWhiteList().getEntries()) {
            NameAndId user = entry.getUser();
            if (user != null && user.name().toLowerCase(Locale.ROOT).equals(wanted)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    private Answers.Look look(ServerPlayer player) {
        return new Answers.Look(BotPlayers.is(player), afk.isAfk(player), EmblemJson.of(profiles.emblemsOf(player)));
    }

    /** The line of a player; one who is AFK has all of it in the AFK color, as the rank they show in chat is. */
    private JsonArray line(ServerPlayer player) {
        Component line = messenger.format(Message.plain(DiscordMessages.Players.ENTRY), player);
        return DisplayRuns.of(afk.isAfk(player) ? afk.shade(line) : line);
    }

    private static JsonArray plain(String name) {
        return DisplayRuns.of(Component.literal(name));
    }
}
