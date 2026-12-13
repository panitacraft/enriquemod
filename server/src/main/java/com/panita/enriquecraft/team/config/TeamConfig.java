package com.panita.enriquecraft.team.config;

import com.panita.enriquecraft.core.framework.config.ConfigSectionBuilder;
import com.panita.enriquecraft.core.framework.config.ConfigValue;
import com.panita.enriquecraft.core.framework.config.ModConfig;
import com.panita.enriquecraft.core.service.ConfiguredSounds;

import java.util.regex.Pattern;

/**
 * Settings of the team module, stored in the {@code team} section of the config file.
 */
public final class TeamConfig implements ModConfig {

    private static final Pattern PREFIX = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    public final ConfigValue<String> emblemPrefix;
    public final ConfigValue<Boolean> chatPlaySound;
    public final ConfigValue<String> chatSound;
    public final ConfigValue<Integer> chatPingCooldownSeconds;

    public TeamConfig(ConfigSectionBuilder builder) {
        emblemPrefix = builder.string("emblemPrefix", "enrique6_team_",
                "The start of the id of the emblem a team has on the website: the id of the team follows it, so the emblem of the team\n"
                        + "with the id lions is enrique6_team_lions. Only the players of a team may show its emblem, and the chat of the team\n"
                        + "always carries it. Its text-only look is an entry of profile.looks with that id.",
                value -> PREFIX.matcher(value).matches(), "must be 1 to 32 letters, digits, - or _");
        chatPlaySound = builder.bool("chat.playSound", true, "Plays a sound to the players of a team when a teammate writes in its chat.");
        chatSound = builder.string("chat.sound", "minecraft:block.note_block.bit",
                "The sound the players of a team hear when a teammate writes in its chat.",
                ConfiguredSounds::isValid, "must be the id of a sound of the game, such as minecraft:block.note_block.bit");
        chatPingCooldownSeconds = builder.intRange("chat.pingCooldownSeconds", 30, 0, 3_600,
                "Seconds a player goes without hearing the sound again after hearing it, whoever of the team wrote. The lines of the chat\n"
                        + "arrive either way. 0 plays it for every line.");
    }
}
