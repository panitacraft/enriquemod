package com.panita.enriquecraft.discord.network;

import com.panita.enriquecraft.core.network.NetworkProtocol;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/**
 * The custom emojis of the Discord server, for the picker of a client that announced {@code ClientFeature.EMOJI_PICKER}: what each is
 * written as in a message and the id of its picture on Discord, from which the client builds the address itself, so the server never
 * chooses where a client looks. Replaces whatever list the client had.
 */
public record EmojiListS2C(List<Entry> emojis) implements CustomPacketPayload {

    /** More than the bot sends; a list longer than this is refused by the codec. */
    public static final int MAX_EMOJIS = 200;
    public static final int MAX_NAME = 32;
    public static final int MAX_ID = 24;

    /**
     * @param name     what it is written as between colons
     * @param id       the id of its picture on Discord
     * @param animated whether the picture is a GIF
     */
    public record Entry(String name, String id, boolean animated) {

        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_NAME), Entry::name,
                ByteBufCodecs.stringUtf8(MAX_ID), Entry::id,
                ByteBufCodecs.BOOL, Entry::animated,
                Entry::new);
    }

    public static final Type<EmojiListS2C> TYPE = NetworkProtocol.type("emoji_list");

    public static final StreamCodec<ByteBuf, EmojiListS2C> STREAM_CODEC = Entry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_EMOJIS))
            .map(EmojiListS2C::new, EmojiListS2C::emojis);

    public EmojiListS2C {
        emojis = List.copyOf(emojis);
    }

    @Override
    public Type<EmojiListS2C> type() {
        return TYPE;
    }
}
