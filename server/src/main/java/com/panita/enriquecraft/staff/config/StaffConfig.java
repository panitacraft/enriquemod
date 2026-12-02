package com.panita.enriquecraft.staff.config;

import com.panita.enriquecraft.core.framework.config.ConfigSectionBuilder;
import com.panita.enriquecraft.core.framework.config.ConfigValue;
import com.panita.enriquecraft.core.framework.config.ModConfig;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import net.minecraft.resources.Identifier;

/**
 * Settings of the staff module, stored in the {@code staff} section of the config file.
 */
public final class StaffConfig implements ModConfig {

    /** The game's own limit for how far from the center of the world anything can be. */
    private static final int WORLD_LIMIT = 30_000_000;
    private static final String SOUND_RULE = "must be the id of a sound of the game, such as minecraft:entity.enderman.teleport";

    public final ConfigValue<Integer> maxDeathRecordsPerPlayer;

    public final ConfigValue<Integer> wandCooldownSeconds;
    public final ConfigValue<Boolean> wandPlaySound;
    public final ConfigValue<String> wandSoundMute;
    public final ConfigValue<String> wandSoundUnmute;
    public final ConfigValue<String> wandSoundTeleport;
    public final ConfigValue<String> wandTeleportDimension;
    public final ConfigValue<Integer> wandTeleportX;
    public final ConfigValue<Integer> wandTeleportY;
    public final ConfigValue<Integer> wandTeleportZ;

    public StaffConfig(ConfigSectionBuilder builder) {
        maxDeathRecordsPerPlayer = builder.intRange("deathRecords.maxPerPlayer", 20, 1, 200,
                "How many death inventories are kept for each player. When there are more, the oldest are deleted.");
        wandCooldownSeconds = builder.intRange("wands.cooldownSeconds", 1, 0, 60,
                "How long a staff member waits between two uses of a wand. 0 turns the wait off.");
        wandPlaySound = builder.bool("wands.playSound", true,
                "Plays a sound where a player was hit when a wand does its job, so the players nearby notice it. Each wand has its own sound.");
        wandSoundMute = builder.string("wands.sound.mute", "minecraft:block.beacon.deactivate",
                "The sound of the mute wand.", ConfiguredSounds::isValid, SOUND_RULE);
        wandSoundUnmute = builder.string("wands.sound.unmute", "minecraft:block.beacon.activate",
                "The sound of the unmute wand.", ConfiguredSounds::isValid, SOUND_RULE);
        wandSoundTeleport = builder.string("wands.sound.teleport", "minecraft:entity.enderman.teleport",
                "The sound of the teleport wand, played where the player was before they were sent away.",
                ConfiguredSounds::isValid, SOUND_RULE);
        wandTeleportDimension = builder.string("wands.teleport.dimension", "minecraft:overworld",
                "The dimension the teleport wand sends players to, such as minecraft:overworld, minecraft:the_nether or minecraft:the_end.",
                value -> Identifier.tryParse(value) != null, "must be a dimension id such as namespace:path");
        wandTeleportX = builder.intRange("wands.teleport.x", 0, -WORLD_LIMIT, WORLD_LIMIT,
                "The block the teleport wand sends players to. The default is only a placeholder: set it to a safe place, such as a jail.");
        wandTeleportY = builder.intRange("wands.teleport.y", 100, -2048, 2048,
                "The height of that block.");
        wandTeleportZ = builder.intRange("wands.teleport.z", 0, -WORLD_LIMIT, WORLD_LIMIT,
                "The Z coordinate of that block.");
    }
}
