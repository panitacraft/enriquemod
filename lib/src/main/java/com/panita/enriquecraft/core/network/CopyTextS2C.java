package com.panita.enriquecraft.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Puts a short text in the clipboard of a client that announced {@code ClientFeature.CLIPBOARD}. It is only ever the answer to a
 * command the player ran themselves, such as {@code /copycoords}; other players get the same text as a line they can click to copy.
 *
 * @param text what to copy, at most {@link #MAX_LENGTH} characters
 */
public record CopyTextS2C(String text) implements CustomPacketPayload {

    public static final int MAX_LENGTH = 128;

    public static final Type<CopyTextS2C> TYPE = NetworkProtocol.type("copy_text");

    public static final StreamCodec<ByteBuf, CopyTextS2C> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MAX_LENGTH), CopyTextS2C::text,
            CopyTextS2C::new);

    @Override
    public Type<CopyTextS2C> type() {
        return TYPE;
    }
}
