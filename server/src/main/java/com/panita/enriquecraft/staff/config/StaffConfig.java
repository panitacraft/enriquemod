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
    public final ConfigValue<Integer> wandLoreWidth;
    public final ConfigValue<Boolean> wandPlaySound;
    public final ConfigValue<String> wandSoundMute;
    public final ConfigValue<String> wandSoundUnmute;
    public final ConfigValue<String> wandSoundAdventure;
    public final ConfigValue<String> wandSoundSurvival;
    public final ConfigValue<String> wandSoundPvpOff;
    public final ConfigValue<String> wandSoundPvpOn;
    public final ConfigValue<String> wandSoundReset;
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
        wandLoreWidth = builder.intRange("wands.loreWidth", 40, 16, 120,
                "The characters of a line of the description in the tooltip of a wand; a longer description goes on more lines.");
        wandPlaySound = builder.bool("wands.playSound", true,
                "Plays a sound where a player was hit when a wand does its job, so the players nearby notice it. Each thing a wand does has\n"
                        + "its own sound, set under wands.sound.");
        wandSoundMute = sound(builder, "mute", "minecraft:block.beacon.deactivate", "The sound of the voice wand when it silences a player.");
        wandSoundUnmute = sound(builder, "unmute", "minecraft:block.beacon.activate", "The sound of the voice wand when it gives a player their voice back.");
        wandSoundAdventure = sound(builder, "adventure", "minecraft:block.iron_trapdoor.close",
                "The sound of the game mode wand when it puts a player in adventure mode.");
        wandSoundSurvival = sound(builder, "survival", "minecraft:block.iron_trapdoor.open",
                "The sound of the game mode wand when it puts a player back in survival mode.");
        wandSoundPvpOff = sound(builder, "pvpOff", "minecraft:item.shield.block", "The sound of the peace wand when it takes a player out of the PvP.");
        wandSoundPvpOn = sound(builder, "pvpOn", "minecraft:item.shield.break", "The sound of the peace wand when it puts a player back in the PvP.");
        wandSoundReset = sound(builder, "reset", "minecraft:entity.player.levelup", "The sound of the restoration wand when it removes the effects of every wand.");
        wandSoundTeleport = sound(builder, "teleport", "minecraft:entity.enderman.teleport",
                "The sound of the teleport wand, played where the player was before they were sent away.");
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

    private static ConfigValue<String> sound(ConfigSectionBuilder builder, String key, String defaultId, String comment) {
        return builder.string("wands.sound." + key, defaultId, comment, ConfiguredSounds::isValid, SOUND_RULE);
    }
}
