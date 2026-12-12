package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.channel.ChannelDefinition;
import com.panita.enriquecraft.chat.channel.ChannelSelection;
import com.panita.enriquecraft.chat.event.ChatEvents;
import com.panita.enriquecraft.chat.message.ChatView;
import com.panita.enriquecraft.chat.text.ChatCapability;
import com.panita.enriquecraft.chat.text.ChatTextParser;
import com.panita.enriquecraft.chat.text.TextReplacements;
import com.panita.enriquecraft.moderation.service.MuteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import org.jspecify.annotations.Nullable;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * What happens when a player writes in a channel: their text is read as far as their permissions allow, and the line
 * goes to everyone who may read the channel. A player who has not entered their PIN yet neither writes nor reads, and a muted
 * player writes only in the staff channel.
 */
public final class ChatService {

    private final ChatTextParser parser;
    private final ChatView view;
    private final HeldPlayers held;
    private final ChannelSelection selection;
    private final MuteService mutes;
    private final Mentions mentions;
    private final IgnoreService ignores;
    private final ExternalEmojis externalEmojis;

    public ChatService(ChatTextParser parser, ChatView view, HeldPlayers held, ChannelSelection selection, MuteService mutes,
                       Mentions mentions, IgnoreService ignores, ExternalEmojis externalEmojis) {
        this.parser = parser;
        this.view = view;
        this.held = held;
        this.selection = selection;
        this.mutes = mutes;
        this.mentions = mentions;
        this.ignores = ignores;
        this.externalEmojis = externalEmojis;
    }

    /**
     * @param raw what the player typed, exactly as they typed it
     */
    public void speak(ServerPlayer sender, ChannelDefinition channel, String raw) {
        deliver(sender, channel, raw, (text, player) -> view.line(player, channel, text), false);
    }

    /**
     * {@code /me}: what the player does, said in the channel they write in. Only players can.
     *
     * @return how a command reports it: 1 when it was said
     */
    public int emote(CommandSourceStack source, String raw) {
        ServerPlayer sender = source.getPlayer();
        if (sender == null) {
            view.playersOnly(source);
            return 0;
        }
        return deliver(sender, selection.current(sender), raw, (text, player) -> view.emoteLine(player, text), true) ? 1 : 0;
    }

    /**
     * A line from outside the game, such as the message of a Discord member. It is plain text, it goes to whoever may read the
     * channel, and it does not fire {@link ChatEvents#MESSAGE}, so it can never be sent back out.
     *
     * @param speaker  who wrote it, to leave out the readers who ignore them
     * @param sender   how the line names who wrote it, already finished
     * @param attached finished parts shown after the text, such as links to images; the line may have only these
     * @param pictures finished parts that stand for exact pieces of the text, such as custom emojis written {@code :name:}
     * @return the players who read the line; empty when nothing was said
     */
    public List<ServerPlayer> deliverExternal(MinecraftServer server, ChannelDefinition channel, ExternalSpeaker speaker, Component sender,
                                              String plain, List<Component> attached, Map<String, Component> pictures) {
        Optional<Component> text = plainWithAttached(plain, attached).map(line -> TextReplacements.replace(line, pictures));
        if (text.isEmpty()) {
            return List.of();
        }
        ServerPlayer asPlayer = server.getPlayerList().getPlayerByName(speaker.name());
        List<ServerPlayer> readers = readersOf(server, channel, null).stream()
                .filter(reader -> !ignores.hidesExternal(reader, speaker.discordId(), asPlayer))
                .toList();
        view.deliver(server, readers, mentions.announce(server, text.get(), null, readers).lines(line -> view.externalLine(channel, sender, line)));
        return readers;
    }

    /**
     * A line of a player made of something they shared (a screenshot) and a caption. It is shown as the player's own line, with their
     * head, rank and emblems, but it is plain text, and it does not fire {@link ChatEvents#MESSAGE}: the bot has already posted it to
     * Discord, so announcing it again would repeat it there.
     *
     * @return the players who read the line; empty when nothing was said
     */
    public List<ServerPlayer> deliverShared(ServerPlayer sender, ChannelDefinition channel, String plainCaption, List<Component> attached) {
        Optional<Component> text = plainWithAttached(plainCaption, attached);
        if (text.isEmpty()) {
            return List.of();
        }
        MinecraftServer server = sender.level().getServer();
        List<ServerPlayer> readers = readersOf(server, channel, sender);
        view.deliver(server, readers, mentions.announce(server, text.get(), sender, readers).lines(line -> view.line(sender, channel, line)));
        return readers;
    }

    private Optional<Component> plainWithAttached(String plain, List<Component> attached) {
        Component typed = parser.parse(plain, Set.of());
        if (typed.getString().isBlank() && attached.isEmpty()) {
            return Optional.empty();
        }
        MutableComponent text = Component.empty();
        if (!typed.getString().isBlank()) {
            text.append(typed);
        }
        for (Component part : attached) {
            text.append(text.getSiblings().isEmpty() ? part : Component.literal(" ").append(part));
        }
        return Optional.of(text);
    }

    /**
     * Who reads a line of this channel: those who may use it, are not on the PIN screen and do not ignore the player who said it.
     * Those who ignore them are left out of the mentions and pings too, and the speaker is not told.
     *
     * @param speaker who said it, or null for a line from outside the game
     */
    private List<ServerPlayer> readersOf(MinecraftServer server, ChannelDefinition channel, @Nullable ServerPlayer speaker) {
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> channel.canUse(player) && !held.isHeld(player))
                .filter(player -> speaker == null || !ignores.hidesChat(player, speaker))
                .toList();
    }

    /**
     * What the player typed as a line shows it, as far as their permissions allow; those who may use emojis also get the emojis from
     * outside, such as those of Discord. Channels that other modules add read what players type through here too.
     */
    public Component parse(ServerPlayer sender, String raw) {
        Set<ChatCapability> capabilities = ChatPermissions.capabilitiesOf(sender);
        Component text = parser.parse(raw, capabilities);
        return capabilities.contains(ChatCapability.EMOJI) ? TextReplacements.replace(text, externalEmojis.pictures()) : text;
    }

    private boolean deliver(ServerPlayer sender, ChannelDefinition channel, String raw,
                            BiFunction<Component, ServerPlayer, Component> lineOf, boolean emote) {
        if (held.isHeld(sender)) {
            return false;
        }
        if (!channel.canUse(sender)) {
            view.channelDenied(sender, channel);
            return false;
        }
        // The staff channel stays open to a muted player: it is how they answer staff, and only staff can use it.
        if (!channel.id().equals(ChannelDefinition.STAFF) && mutes.blocks(sender)) {
            return false;
        }
        Component text = parse(sender, raw);
        if (text.getString().isBlank()) {
            return false;
        }
        MinecraftServer server = sender.level().getServer();
        List<ServerPlayer> readers = readersOf(server, channel, sender);
        // The event below keeps the plain text: coloring a name does not change what was said
        view.deliver(server, readers, mentions.announce(server, text, sender, readers).lines(line -> lineOf.apply(line, sender)));
        ChatEvents.MESSAGE.invoker().onMessage(new ChatEvents.ChatMessage(channel, sender, text.getString(), emote));
        return true;
    }
}
