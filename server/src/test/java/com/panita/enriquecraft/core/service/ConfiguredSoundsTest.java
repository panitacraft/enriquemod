package com.panita.enriquecraft.core.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.core.framework.config.ConfigManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfiguredSoundsTest {

    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void aSoundOfTheGameIsValid() {
        assertTrue(ConfiguredSounds.isValid("minecraft:entity.player.levelup"));
    }

    @Test
    void anUnknownSoundOrATextThatIsNotAnIdIsNotValid() {
        assertFalse(ConfiguredSounds.isValid("minecraft:no.such.sound"));
        assertFalse(ConfiguredSounds.isValid("Not An Id"));
        assertFalse(ConfiguredSounds.isValid(""));
    }

    @Test
    void theDefaultsOfTheSettingsAreValidAndAnInvalidSoundFallsBackToTheDefault() throws Exception {
        java.nio.file.Files.writeString(directory.resolve("enriquecraft.json5"),
                "{ \"chat\": { \"shareCoordinates\": { \"soundPublic\": \"nope\" } } }");
        ConfigManager manager = new ConfigManager(directory);
        ChatConfig config = manager.bind("chat", ChatConfig.class);

        assertFalse(manager.reload().isClean());
        assertEquals("minecraft:entity.player.levelup", config.shareCoordinatesSoundPublic.get());
        assertEquals("minecraft:entity.player.levelup", config.shareCoordinatesSoundPrivate.get());
        assertTrue(config.shareCoordinatesEnabled.get());
    }
}
