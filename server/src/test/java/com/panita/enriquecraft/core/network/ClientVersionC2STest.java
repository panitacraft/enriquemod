package com.panita.enriquecraft.core.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ClientVersionC2STest {

    @Test
    void survivesAnEncodeDecodeRoundTrip() {
        ClientVersionC2S message = new ClientVersionC2S("2.0.0");
        ByteBuf buffer = Unpooled.buffer();

        ClientVersionC2S.STREAM_CODEC.encode(buffer, message);

        assertEquals(message, ClientVersionC2S.STREAM_CODEC.decode(buffer));
    }

    @Test
    void refusesToEncodeAnOverlongVersion() {
        ClientVersionC2S overlong = new ClientVersionC2S("1".repeat(ClientVersionC2S.MAX_LENGTH + 1));

        assertThrows(RuntimeException.class, () -> ClientVersionC2S.STREAM_CODEC.encode(Unpooled.buffer(), overlong));
    }
}
