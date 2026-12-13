package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoordinatesMessagesTest {

    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    private Component format(Message message) {
        return MinecraftTestSupport.formatter(directory).format(message);
    }

    @Test
    void aConvertedLineReadsFromTheOldPositionToTheNewOne() {
        var formatter = MinecraftTestSupport.formatter(directory);
        Component origin = formatter.format(Message.plain(ChatMessages.Coordinates.POSITION_XZ).with("x", 800).with("z", -400));
        Component result = formatter.format(Message.plain(ChatMessages.Coordinates.POSITION_XZ).with("x", 100).with("z", -50));

        Component line = format(Message.plain(ChatMessages.Coordinates.CONVERTED)
                .with("from", Dimensions.coloredName(Level.OVERWORLD)).with("origin", origin)
                .with("to", Dimensions.coloredName(Level.NETHER)).with("result", result));

        assertEquals("Overworld X: 800 Z: -400 » Nether X: 100 Z: -50", line.getString());
    }

    @Test
    void aFullPositionHasAllThreeAxes() {
        Component line = format(Message.plain(ChatMessages.Coordinates.POSITION_XYZ).with("x", 10).with("y", 64).with("z", -20));

        assertEquals("X: 10 Y: 64 Z: -20", line.getString());
    }
}
