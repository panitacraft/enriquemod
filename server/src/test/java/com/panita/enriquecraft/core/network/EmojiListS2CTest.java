package com.panita.enriquecraft.core.network;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.discord.network.EmojiListS2C;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class EmojiListS2CTest {

    private static EmojiListS2C roundTrip(EmojiListS2C payload) {
        RegistryFriendlyByteBuf buffer = MinecraftTestSupport.buffer();
        EmojiListS2C.STREAM_CODEC.encode(buffer, payload);
        return EmojiListS2C.STREAM_CODEC.decode(buffer);
    }

    @Test
    void theListTravelsWithItsAnimatedFlags() {
        EmojiListS2C list = new EmojiListS2C(List.of(new EmojiListS2C.Entry("pepe", "112233445566778899", false),
                new EmojiListS2C.Entry("dance", "998877665544332211", true)));

        assertEquals(list, roundTrip(list));
    }

    @Test
    void aListLongerThanTheLimitIsRefusedOnTheWire() {
        EmojiListS2C tooLong = new EmojiListS2C(Collections.nCopies(EmojiListS2C.MAX_EMOJIS + 1, new EmojiListS2C.Entry("a", "1", false)));
        RegistryFriendlyByteBuf buffer = MinecraftTestSupport.buffer();

        assertThrows(RuntimeException.class, () -> EmojiListS2C.STREAM_CODEC.encode(buffer, tooLong));
    }

    @Test
    void aNameLongerThanTheLimitIsRefused() {
        EmojiListS2C overlong = new EmojiListS2C(List.of(new EmojiListS2C.Entry("n".repeat(EmojiListS2C.MAX_NAME + 1), "1", false)));
        RegistryFriendlyByteBuf buffer = MinecraftTestSupport.buffer();

        assertThrows(RuntimeException.class, () -> EmojiListS2C.STREAM_CODEC.encode(buffer, overlong));
    }

    @Test
    void theFeatureIsKnownByItsId() {
        assertEquals(ClientFeature.EMOJI_PICKER, ClientFeature.byId("emoji_picker").orElseThrow());
    }
}
