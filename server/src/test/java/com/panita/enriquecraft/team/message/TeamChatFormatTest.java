package com.panita.enriquecraft.team.message;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.message.Message;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeamChatFormatTest {

    private static final int ORANGE = 0xFF8800;

    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    private Component line() {
        return MinecraftTestSupport.formatter(directory).format(Message.plain(TeamMessages.Chat.FORMAT)
                .with("emblem", Component.literal("E "))
                .with("prank", Component.literal("P "))
                .with("sender", Component.literal("Alex").withColor(ORANGE))
                .with("emblems", Component.literal(" X Y"))
                .with("message", Component.empty().withColor(ORANGE).append(Component.literal("hola equipo"))));
    }

    @Test
    void aLineIsTheTeamEmblemThePrankLevelTheNameTheEmblemsAndTheMessage() {
        assertEquals("E P Alex X Y » hola equipo", line().getString());
    }

    @Test
    void theNameAndTheMessageKeepTheColorOfTheTeam() {
        List<String> colored = new ArrayList<>();
        line().visit((style, text) -> {
            if (style.getColor() != null && style.getColor().getValue() == ORANGE && !text.isBlank()) {
                colored.add(text);
            }
            return Optional.empty();
        }, Style.EMPTY);

        assertEquals(List.of("Alex", "hola equipo"), colored);
    }
}
