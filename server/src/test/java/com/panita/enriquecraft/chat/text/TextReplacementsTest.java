package com.panita.enriquecraft.chat.text;

import com.panita.enriquecraft.MinecraftTestSupport;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TextReplacementsTest {

    @BeforeAll
    static void startMinecraft() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void everyPieceIsReplacedAndTheRestKept() {
        Component result = TextReplacements.replace(Component.literal("hola :pepe: y :pepe_big:"),
                Map.of(":pepe:", Component.literal("P"), ":pepe_big:", Component.literal("B")));

        assertEquals("hola P y B", result.getString());
    }

    @Test
    void aPartThatCanBeClickedIsLeftAlone() {
        Component link = Component.literal(":pepe:").withStyle(style -> style.withClickEvent(new ClickEvent.OpenUrl(URI.create("https://example.com"))));

        assertEquals(":pepe:", TextReplacements.replace(Component.empty().append(link), Map.of(":pepe:", Component.literal("P"))).getString());
    }

    @Test
    void nothingToReplaceGivesTheSameText() {
        Component text = Component.literal(":pepe:");

        assertSame(text, TextReplacements.replace(text, Map.of()));
    }
}
