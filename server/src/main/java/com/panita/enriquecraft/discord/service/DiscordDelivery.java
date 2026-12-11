package com.panita.enriquecraft.discord.service;

import com.panita.enriquecraft.chat.channel.ChannelDefinition;
import com.panita.enriquecraft.chat.channel.ChannelRegistry;
import com.panita.enriquecraft.chat.service.ChatService;
import com.panita.enriquecraft.chat.service.ExternalSpeaker;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.discord.config.DiscordConfig;
import com.panita.enriquecraft.discord.message.AuthorView;
import com.panita.enriquecraft.discord.message.MediaView;
import com.panita.enriquecraft.discord.protocol.InFrame;
import com.panita.enriquecraft.discord.protocol.MediaEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Shows in the game what linked Discord members write. The bot has already checked that the author is linked; the mod only
 * trusts the shape of the frame and shows the text as plain text, under the member's Minecraft name and a tag that tells
 * where it came from.
 */
public final class DiscordDelivery {

    private final ChatService chat;
    private final ChannelRegistry channels;
    private final DiscordConfig config;
    private final MediaView media;
    private final MediaPreviews previews;
    private final AuthorView authors;
    private final InlineArts arts;

    public DiscordDelivery(ChatService chat, ChannelRegistry channels, DiscordConfig config, MediaView media, MediaPreviews previews,
                           AuthorView authors, InlineArts arts) {
        this.chat = chat;
        this.channels = channels;
        this.config = config;
        this.media = media;
        this.previews = previews;
        this.authors = authors;
        this.arts = arts;
    }

    /** Called on the server thread. A message for a channel this server does not have, or with nothing to say, is dropped. */
    public void deliver(MinecraftServer server, InFrame.Chat frame) {
        Optional<ChannelDefinition> channel = channels.find(frame.channel());
        String text = PlainText.chat(frame.text());
        List<String> hosts = MediaLinks.hostsOf(config.mediaHosts.get());
        // The bot checks the addresses too, but the administrator decides where a link in the game may lead
        List<MediaEntry> allowed = frame.media().stream().filter(entry -> MediaLinks.allows(entry, hosts)).toList();
        List<Component> images = allowed.stream().map(media::link).toList();
        if (channel.isEmpty() || (text.isEmpty() && images.isEmpty())) {
            return;
        }
        // Whose message it answers goes between the name and the text, so the reply reads in one line
        Component sender = authors.sender(server, frame.ign(), config.showReplies.get() ? frame.reply() : Optional.empty());
        Map<String, Component> emojis = config.showEmojis.get() ? emojis(frame.emojis()) : Map.of();
        List<ServerPlayer> readers = chat.deliverExternal(server, channel.get(), new ExternalSpeaker(frame.discordId(), frame.ign()), sender, text, images, emojis);
        // The client companion draws the image itself, but only one from a host it trusts on its own
        previews.send(readers, allowed.stream().filter(MediaLinks::isTrusted).toList());
    }

    /**
     * Each custom emoji as its {@code :name:} with its picture drawn in its place for a client companion; every other client reads the
     * name. The address is built here from the id alone, so the bot never chooses where a client looks.
     */
    private Map<String, Component> emojis(List<InFrame.Emoji> emojis) {
        Map<String, Component> pictures = new HashMap<>();
        for (InFrame.Emoji emoji : emojis) {
            String written = ":" + emoji.name() + ":";
            pictures.putIfAbsent(written, arts.wrapEmoji(Component.literal(written), emojiUrl(emoji.id(), emoji.animated())));
        }
        return pictures;
    }

    /** The picture of a custom emoji on Discord's own host, a GIF when it is animated, large enough to scale down. */
    static String emojiUrl(String id, boolean animated) {
        return "https://cdn.discordapp.com/emojis/" + id + (animated ? ".gif" : ".png") + "?size=64";
    }
}
