package com.panita.enriquecraft.chat.config;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.framework.config.ConfigIssue;
import com.panita.enriquecraft.core.framework.config.ConfigManager;
import com.panita.enriquecraft.core.framework.config.ConfigReport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatConfigTest {

    @TempDir
    Path directory;

    /** The sound settings are checked against the game's registry, so it must exist whichever test runs first. */
    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void defaultsCarryTheStandardEmojis() {
        ConfigManager manager = new ConfigManager(directory);

        ChatConfig config = manager.bind("chat", ChatConfig.class);

        assertEquals("<red>❤", config.emojis.get().get(":heart:"));
        assertEquals("<red>❤", config.emojis.get().get("<3"));
        assertTrue(manager.reload().isClean());
    }

    @Test
    void mentionsAndPrivateMessagePingsDefaultToTheAgreedWaits() {
        ConfigManager manager = new ConfigManager(directory);

        ChatConfig config = manager.bind("chat", ChatConfig.class);

        assertTrue(config.mentionsEnabled.get());
        assertEquals("&6", config.mentionsColor.get());
        assertEquals(10, config.mentionsCooldownSeconds.get());
        assertEquals(5, config.privateMessageCooldownSeconds.get());
        assertEquals(50, config.ignoreMaxPerPlayer.get());
        assertTrue(manager.reload().isClean());
    }

    @Test
    void defaultsCarryTheGlobalAndTheStaffChannel() throws IOException {
        ConfigManager manager = new ConfigManager(directory);

        ChatConfig config = manager.bind("chat", ChatConfig.class);

        assertEquals(List.of("global", "staff"), List.copyOf(config.channels.get().keySet()));
        String file = Files.readString(directory.resolve("enriquecraft.json5"));
        assertTrue(file.contains("\"format\": \"%enriquecraft:emblems_system%%enriquecraft:rank%{sender}%luckperms:suffix%%enriquecraft:emblems_lore%<dark_gray> » <white>{message}\""), file);
        assertTrue(manager.reload().isClean());
    }

    @Test
    void channelsWithAMistakeFallBackToTheDefaultsAndTheReportNamesThePath() throws IOException {
        Files.writeString(directory.resolve("enriquecraft.json5"),
                "{ \"chat\": { \"channels\": { \"global\": { \"format\": \"x\", \"default\": true } } } }");
        ConfigManager manager = new ConfigManager(directory);

        ChatConfig config = manager.bind("chat", ChatConfig.class);
        ConfigReport report = manager.reload();

        assertEquals(List.of("global", "staff"), List.copyOf(config.channels.get().keySet()));
        assertEquals("chat.channels", report.issues().getFirst().path());
        assertEquals("the channel 'staff' is required", report.issues().getFirst().detail());
    }

    @Test
    void emojisWrittenByTheAdministratorReplaceTheDefaults() throws IOException {
        Files.writeString(directory.resolve("enriquecraft.json5"),
                "{ \"chat\": { \"emojis\": { \":ok:\": \"<green>✔\" } } }");

        ChatConfig config = new ConfigManager(directory).bind("chat", ChatConfig.class);

        assertEquals(Map.of(":ok:", "<green>✔"), config.emojis.get());
    }

    @Test
    void triggerWithSpacesIsRejectedAndTheDefaultsStay() throws IOException {
        Files.writeString(directory.resolve("enriquecraft.json5"),
                "{ \"chat\": { \"emojis\": { \"a b\": \"x\" } } }");
        ConfigManager manager = new ConfigManager(directory);

        ChatConfig config = manager.bind("chat", ChatConfig.class);
        ConfigReport report = manager.reload();

        assertEquals("<red>❤", config.emojis.get().get(":heart:"));
        assertEquals(ConfigIssue.Kind.INVALID_VALUE, report.issues().getFirst().kind());
        assertEquals("chat.emojis", report.issues().getFirst().path());
    }
}
