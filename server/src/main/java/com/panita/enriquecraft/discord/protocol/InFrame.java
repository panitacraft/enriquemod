package com.panita.enriquecraft.discord.protocol;

import java.util.List;
import java.util.Optional;

/**
 * A frame the bot sends to the server. Whatever it says has been through {@link FrameCodec}, which checked its shape.
 */
public sealed interface InFrame {

    /**
     * The answer to the hello.
     *
     * @param channels the chat channels of the server the bot bridges
     * @param features the optional features the bot offers, such as {@link Protocol#FEATURE_MEDIA}
     */
    record Welcome(int protocol, List<String> channels, List<String> features) implements InFrame {

        public Welcome {
            channels = List.copyOf(channels);
            features = List.copyOf(features);
        }
    }

    /**
     * The custom emojis of the Discord server, which the bot sends to a mod that announced {@link Protocol#FEATURE_EMOJI_LIST}, after
     * the welcome and whenever they change. Each replaces the whole list.
     */
    record EmojiList(List<Emoji> emojis) implements InFrame {

        public EmojiList {
            emojis = List.copyOf(emojis);
        }
    }

    /**
     * A message of a linked Discord member for a chat channel.
     *
     * @param discordId     the Discord account of the author
     * @param ign           their Minecraft name, which is what the message is shown under
     * @param text          what they wrote; empty only when there are images
     * @param media         the images that passed the shape checks, at most {@link Protocol#MAX_MEDIA}
     * @param rejectedMedia how many entries were left out because they were invalid or too many
     * @param reply         the message this one answers, when the member replied to one
     * @param emojis        the custom emojis written in the text as {@code :name:}, when the mod announced {@link Protocol#FEATURE_EMOJIS}
     */
    record Chat(String channel, String discordId, String ign, String text, List<MediaEntry> media, int rejectedMedia, Optional<Reply> reply,
                List<Emoji> emojis)
            implements InFrame {

        public Chat {
            media = List.copyOf(media);
            emojis = List.copyOf(emojis);
        }
    }

    /**
     * Whose message a Discord reply answers, as plain text. Cosmetic, so a reply that is not valid is left out and the message is
     * still shown.
     */
    record Reply(String author) {
    }

    /**
     * A custom emoji of a Discord message: the name it is written with in the text, between colons, and the id of its picture on
     * Discord, and whether the emoji is animated, which only changes the file its picture is read from. Cosmetic, so an entry that is not
     * valid is left out and the text keeps its {@code :name:}.
     */
    record Emoji(String name, String id, boolean animated) {
    }

    /** A question about the server, to be answered with a reply of the same id. {@code player} is the name asked about, for {@code playerinfo}. */
    record Query(String id, QueryKind what, Optional<String> player) implements InFrame {
    }

    /** The bot is unhappy about something it received; it closes the connection right after. */
    record Error(String code, String message) implements InFrame {
    }
}
