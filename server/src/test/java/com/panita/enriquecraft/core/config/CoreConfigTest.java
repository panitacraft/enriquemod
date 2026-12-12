package com.panita.enriquecraft.core.config;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.framework.config.ConfigManager;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreConfigTest {

    @TempDir
    Path directory;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void aBroadcastPlaysASoundOfTheGameByDefault() {
        CoreConfig config = new ConfigManager(directory).bind("core", CoreConfig.class);

        assertTrue(config.broadcastPlaySound.get());
        assertEquals("minecraft:ui.toast.challenge_complete", config.broadcastSound.get());
        assertTrue(ConfiguredSounds.isValid(config.broadcastSound.get()));
    }
}
