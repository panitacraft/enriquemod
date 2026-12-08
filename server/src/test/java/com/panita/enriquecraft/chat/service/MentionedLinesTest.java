package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MentionedLinesTest {

    private static final UUID NAMED = UUID.randomUUID();

    @BeforeAll
    static void startMinecraft() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void theNamedPlayerGetsTheirOwnLineAndEveryoneElseTheLineAsWritten() {
        Mentions.Mentioned mentioned = new Mentions.Mentioned(Component.literal("hola Alex"), Map.of(NAMED, Component.literal("hola ALEX")));

        Mentions.Lines lines = mentioned.lines(text -> Component.literal("<Tez> ").append(text));

        assertEquals("<Tez> hola Alex", lines.plain().getString());
        assertEquals("<Tez> hola ALEX", lines.personal().get(NAMED).getString());
        assertEquals(1, lines.personal().size());
    }
}
