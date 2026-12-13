package com.panita.enriquecraft.core.config;

import com.panita.enriquecraft.core.framework.config.ConfigSectionBuilder;
import com.panita.enriquecraft.core.framework.config.ConfigValue;
import com.panita.enriquecraft.core.framework.config.ModConfig;
import com.panita.enriquecraft.core.service.ConfiguredSounds;

/**
 * Settings of the core module, stored in the {@code core} section of the config file.
 */
public final class CoreConfig implements ModConfig {

    /** The fanfare of a completed challenge: short, bright and recognizable as something that matters. */
    public static final String DEFAULT_BROADCAST_SOUND = "minecraft:ui.toast.challenge_complete";

    public final ConfigValue<Boolean> broadcastPlaySound;
    public final ConfigValue<String> broadcastSound;

    public CoreConfig(ConfigSectionBuilder builder) {
        broadcastPlaySound = builder.bool("broadcast.playSound", true, "Plays a sound to every player when /broadcast is used.");
        broadcastSound = builder.string("broadcast.sound", DEFAULT_BROADCAST_SOUND,
                "The sound every player hears at full volume when /broadcast is used.",
                ConfiguredSounds::isValid, "must be the id of a sound of the game, such as minecraft:ui.toast.challenge_complete");
    }
}
