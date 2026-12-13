package com.panita.enriquecraft.client.chat;

import com.panita.enriquecraft.client.art.InlineArtTextures;
import com.panita.enriquecraft.core.art.ArtLinks;
import com.panita.enriquecraft.discord.network.EmojiListS2C;

import java.util.List;

/**
 * The custom emojis of the Discord server the server told this client about, for the picker of the chat. Only an id comes from the
 * server; the address is built here, on Discord's own host, so the server never chooses where this client looks.
 */
public final class GuildEmojis {

    /** How tall the picker asks for the art to be drawn, in GUI pixels, which is the most {@link ArtLinks} allows. */
    static final int ART_HEIGHT = ArtLinks.MAX_SIZE;

    /**
     * How many pictures are fetched as soon as the list arrives, so the button and the first rows of the panel are ready when the chat
     * opens. The rest wait for the panel, and the cap keeps a long list from taking the room the art of the chat needs.
     */
    static final int PREFETCH = 96;

    private static List<Emoji> emojis = List.of();

    private GuildEmojis() {
    }

    /** One emoji of the list. */
    record Emoji(String name, String id, boolean animated) {

        /** The address of the picture as the art system reads it: the file, and the height it is drawn at after the fragment. */
        String artUrl() {
            return "https://cdn.discordapp.com/emojis/" + id + (animated ? ".gif" : ".png") + "?size=64#size=" + ART_HEIGHT;
        }

        String artId() {
            return ArtLinks.idOf(artUrl());
        }
    }

    public static void set(EmojiListS2C list) {
        emojis = list.emojis().stream().map(entry -> new Emoji(entry.name(), entry.id(), entry.animated())).toList();
        emojis.stream().limit(PREFETCH).forEach(emoji -> InlineArtTextures.expect(emoji.artId(), emoji.artUrl()));
    }

    public static void clear() {
        emojis = List.of();
    }

    static List<Emoji> all() {
        return emojis;
    }
}
