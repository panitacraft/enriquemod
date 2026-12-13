package com.panita.enriquecraft.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Tells the server which release of the client companion is installed, so it can say when a newer one is out. It is its own message
 * and not a field of {@link HelloC2S}, whose layout never changes: servers and clients of every release must keep decoding each
 * other's hello. A server that does not know this channel is never sent it, and a client that does not send it is an older release.
 * What it says is untrusted and only ever used to compare versions.
 *
 * @param version the version of the client jar, such as {@code 2.0.0}, at most {@link #MAX_LENGTH} characters
 */
public record ClientVersionC2S(String version) implements CustomPacketPayload {

    public static final int MAX_LENGTH = 32;

    public static final Type<ClientVersionC2S> TYPE = NetworkProtocol.type("client_version");

    public static final StreamCodec<ByteBuf, ClientVersionC2S> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MAX_LENGTH), ClientVersionC2S::version,
            ClientVersionC2S::new);

    @Override
    public Type<ClientVersionC2S> type() {
        return TYPE;
    }
}
