package com.panita.enriquecraft.client.media;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The player's own choice about images of the chat, kept in {@code config/enriquecraft-client.properties}. The client fetches the
 * image itself from the host Discord uses, which sees the player's address, so the player can turn it off with
 * {@code chatImages=false}: the client then does not announce that it shows images, and the server treats it as a vanilla one (the
 * label opens the image on a map). It is read when the player joins a server. A missing file or key means on.
 */
public final class MediaImageSettings {

    private static final Logger LOGGER = LoggerFactory.getLogger(MediaImageSettings.class);
    private static final String FILE = "enriquecraft-client.properties";
    private static final String KEY = "chatImages";
    private static final String EMOJI_PICKER_KEY = "emojiPicker";

    private MediaImageSettings() {
    }

    public static boolean enabled() {
        return flag(KEY);
    }

    /** Whether the button that lists the emojis of the Discord server is shown in the chat; {@code emojiPicker=false} turns it off. */
    public static boolean emojiPicker() {
        return flag(EMOJI_PICKER_KEY);
    }

    private static boolean flag(String key) {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return true;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not read {}: {}", FILE, e.getMessage());
            return true;
        }
        return !"false".equalsIgnoreCase(properties.getProperty(key, "true").strip());
    }
}
