package com.panita.enriquecraft.chat;

import com.mojang.authlib.GameProfile;
import com.panita.enriquecraft.chat.service.ChatService;
import com.panita.enriquecraft.chat.service.MotdService;
import com.panita.enriquecraft.chat.service.NicknameService;
import com.panita.enriquecraft.chat.service.PrivateMessages;
import com.panita.enriquecraft.chat.service.SystemMessages;
import com.panita.enriquecraft.chat.service.TabNames;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * The way the chat module's mixins reach its services. A mixin is instantiated by Mixin, not by the service registry,
 * so it cannot receive services through a constructor; this is the one static door, installed once when the module
 * loads. Without it every mixin leaves vanilla behavior untouched.
 */
public final class ChatHooks {

    private static volatile @Nullable ChatHooks instance;

    private final NicknameService nicknames;
    private final SystemMessages systemMessages;
    private final PrivateMessages privateMessages;
    private final ChatService chat;
    private final MotdService motd;
    private final TabNames tabNames;

    private ChatHooks(NicknameService nicknames, SystemMessages systemMessages, PrivateMessages privateMessages, ChatService chat,
                      MotdService motd, TabNames tabNames) {
        this.tabNames = tabNames;
        this.nicknames = nicknames;
        this.systemMessages = systemMessages;
        this.privateMessages = privateMessages;
        this.chat = chat;
        this.motd = motd;
    }

    static void install(NicknameService nicknames, SystemMessages systemMessages, PrivateMessages privateMessages, ChatService chat,
                        MotdService motd, TabNames tabNames) {
        instance = new ChatHooks(nicknames, systemMessages, privateMessages, chat, motd, tabNames);
    }

    /** The name of a player in the tab list, or null when the game's own entry stays. */
    public @Nullable Component tabNameOf(ServerPlayer player) {
        return tabNames.nameOf(player);
    }

    public static @Nullable ChatHooks get() {
        return instance;
    }

    /** The nickname of a player, or null when they have none or are not a player of this server. */
    public @Nullable Component nicknameOf(Player player) {
        return player instanceof ServerPlayer
                ? nicknames.nicknameOf(player.getUUID()).orElse(null)
                : null;
    }

    public void joinBegins(ServerPlayer player) {
        systemMessages.joinBegins(player);
    }

    public void joinEnds() {
        systemMessages.joinEnds();
    }

    public void leaveBegins(ServerPlayer player) {
        systemMessages.leaveBegins(player);
    }

    public void leaveEnds() {
        systemMessages.leaveEnds();
    }

    /** The profile a client is told a player has: the nickname as the name when they have one, with the same id and skin. */
    public GameProfile profileShownToClients(ServerPlayer player, GameProfile real) {
        return nicknames.plainNicknameOf(player.getUUID())
                .map(nickname -> new GameProfile(real.id(), nickname, real.properties()))
                .orElse(real);
    }

    /** The name clients know a score holder by: the nickname when the holder is the name of an online player who has one. */
    public String scoreOwnerShownToClients(PlayerList players, String owner) {
        ServerPlayer player = players.getPlayerByName(owner);
        return player == null ? owner : profileShownToClients(player, player.getGameProfile()).name();
    }

    /** The online player with this nickname, or null. */
    public @Nullable ServerPlayer playerWithNickname(PlayerList players, String nickname) {
        return nicknames.findByNickname(nickname).map(profile -> players.getPlayer(profile.id())).orElse(null);
    }

    /** A message the game is about to broadcast to everyone; true when the module took it over and the game must not send it. */
    public boolean systemMessage(MinecraftServer server, Component message) {
        return systemMessages.handle(server, message);
    }

    /** The text for the server list, or null when the game keeps its own. */
    public @Nullable Component motd(MinecraftServer server) {
        return motd.motd(server);
    }

    /** {@code /msg}: sends the message the way the module shows private messages. */
    public int privateMessage(CommandSourceStack source, Collection<ServerPlayer> targets, String typedTarget, String text) {
        return privateMessages.send(source, targets, typedTarget, text);
    }

    /** {@code /me}: says what the player does the way the module shows it. */
    public int emote(CommandSourceStack source, String text) {
        return chat.emote(source, text);
    }
}
