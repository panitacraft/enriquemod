package com.panita.enriquecraft.chat.config;

import com.panita.enriquecraft.chat.channel.ChannelDefinition;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.chat.text.AfkColor;
import com.panita.enriquecraft.core.framework.config.ConfigSectionBuilder;
import com.panita.enriquecraft.core.framework.config.ConfigValue;
import com.panita.enriquecraft.core.framework.config.ModConfig;

import java.util.Map;

/**
 * Settings of the chat module, stored in the {@code chat} section of the config file.
 */
public final class ChatConfig implements ModConfig {

    private static final String SHARE_SOUND_RULE = "must be the id of a sound of the game, such as minecraft:entity.player.levelup";
    private static final String DEFAULT_SHARE_SOUND = "minecraft:entity.player.levelup";
    private static final String DEFAULT_TOTEM_SOUND = "minecraft:entity.vindicator.hurt";

    public final ConfigValue<Map<String, ChannelDefinition>> channels;
    public final ConfigValue<Map<String, String>> emojis;
    public final ConfigValue<Boolean> heads;
    public final ConfigValue<String> rankIconMeta;
    public final ConfigValue<String> rankTitleMeta;
    public final ConfigValue<String> rankDescriptionMeta;
    public final ConfigValue<Integer> tooltipWidth;
    public final ConfigValue<Integer> nicknameMinLength;
    public final ConfigValue<Integer> nicknameMaxLength;
    public final ConfigValue<Integer> nicknameCooldownSeconds;
    public final ConfigValue<Boolean> tabListEnabled;
    public final ConfigValue<Boolean> nameTagEnabled;
    public final ConfigValue<Boolean> afkEnabled;
    public final ConfigValue<Boolean> afkAnnounceAway;
    public final ConfigValue<Boolean> afkAnnounceBack;
    public final ConfigValue<Integer> afkTimeoutSeconds;
    public final ConfigValue<String> afkColor;
    public final ConfigValue<Boolean> mentionsEnabled;
    public final ConfigValue<String> mentionsColor;
    public final ConfigValue<Boolean> mentionsPlaySound;
    public final ConfigValue<String> mentionsSound;
    public final ConfigValue<Integer> mentionsCooldownSeconds;
    public final ConfigValue<Boolean> privateMessagePlaySound;
    public final ConfigValue<String> privateMessageSound;
    public final ConfigValue<Integer> privateMessageCooldownSeconds;
    public final ConfigValue<Integer> ignoreMaxPerPlayer;
    public final ConfigValue<Boolean> joinMessage;
    public final ConfigValue<Boolean> firstJoinMessage;
    public final ConfigValue<Boolean> leaveMessage;
    public final ConfigValue<Boolean> deathMessage;
    public final ConfigValue<Boolean> advancementMessage;
    public final ConfigValue<Boolean> welcomeMessage;
    public final ConfigValue<Boolean> updateNotice;
    public final ConfigValue<Boolean> motdEnabled;
    public final ConfigValue<Boolean> shareCoordinatesEnabled;
    public final ConfigValue<Boolean> shareCoordinatesPlaySound;
    public final ConfigValue<String> shareCoordinatesSoundPublic;
    public final ConfigValue<String> shareCoordinatesSoundPrivate;
    public final ConfigValue<Boolean> totemAlertEnabled;
    public final ConfigValue<Boolean> totemAlertPlaySound;
    public final ConfigValue<String> totemAlertSound;

    public ChatConfig(ConfigSectionBuilder builder) {
        channels = builder.custom("channels", DefaultChannels.table(),
                "The chat channels. A player listens to every channel they may use and writes in one, chosen with /chat.\n"
                        + "aliases: other names for the channel. format: a line of chat, where {sender}, {message} and {channel} are filled in\n"
                        + "and placeholders such as %luckperms:prefix% work. permission: the node needed, empty for everyone.\n"
                        + "fallbackLevel: the vanilla level needed when no permission manager decides (0 everyone, 2 game masters, 4 owners).\n"
                        + "default: the channel players start in. global and staff must exist: /ac and /sc send to them.",
                new ChannelsType());
        emojis = builder.stringMap("emojis", DefaultEmojis.table(),
                "Emojis players can write: the text they type and what it turns into. What it turns into accepts text tags.\n"
                        + "Use symbols the game's font draws. Remove every entry to turn emojis off.",
                trigger -> !trigger.isBlank() && trigger.length() <= 32 && trigger.strip().equals(trigger) && !trigger.contains(" "),
                "must be 1 to 32 characters long, without spaces");
        heads = builder.bool("heads", true,
                "Starts each line of a player in chat with their head, which any client draws at the size of the text. Players with the client\n"
                        + "mod see it beside the line instead. The messages about a player (joined, left, died, advancement) and lines\n"
                        + "of Discord members carry one too. Private messages have none.");
        rankIconMeta = builder.string("rankIconMeta", "rank_icon",
                "The LuckPerms meta key whose value is the https address of the image of a rank (set it on the group with\n"
                        + "/lp group <group> meta set <key> <address>). Players with the client mod see that image in place of the prefix of the\n"
                        + "group, and everyone else sees the prefix. Used by %enriquecraft:rank%.",
                value -> value.matches("[A-Za-z0-9_.-]{1,32}"), "must be 1 to 32 letters, digits, ., - or _");
        rankTitleMeta = builder.string("rankTitleMeta", "rank_title",
                "The LuckPerms meta key whose value is the title shown when pointing at a rank (set it on the group with\n"
                        + "/lp group <group> meta set <key> <title>). It is shown on its own, with the colors and styles it sets (legacy codes\n"
                        + "such as &a and text tags such as <bold>), independent of the color of the rank. Used by %enriquecraft:rank%.",
                value -> value.matches("[A-Za-z0-9_.-]{1,32}"), "must be 1 to 32 letters, digits, ., - or _");
        rankDescriptionMeta = builder.string("rankDescriptionMeta", "rank_description",
                "The LuckPerms meta key whose value is the description shown under the title when pointing at a rank. It accepts the same\n"
                        + "colors and styles as the title, and is gray where it sets none. A rank with neither shows nothing.",
                value -> value.matches("[A-Za-z0-9_.-]{1,32}"), "must be 1 to 32 letters, digits, ., - or _");
        tooltipWidth = builder.intRange("tooltipWidth", 40, 16, 120,
                "The most characters on a line of the description in the tooltip of a rank before it continues on the next line.");
        nicknameMinLength = builder.intRange("nickname.minLength", 3, 1, 32,
                "The fewest characters a nickname can have, not counting its colors and styles.");
        nicknameMaxLength = builder.intRange("nickname.maxLength", 16, 1, 16,
                "The most characters a nickname can have, not counting its colors and styles.");
        nicknameCooldownSeconds = builder.intRange("nickname.cooldownSeconds", 300, 0, 86_400,
                "Seconds a player must wait before changing their nickname again. 0 turns the wait off.");
        tabListEnabled = builder.bool("tabList.enabled", true,
                "Builds the name of each player in the tab list itself (prank level, rank, name, suffix, emblems), as in chat: players with the\n"
                        + "client mod see the images, everyone else the text. Its line is tabName in the messages file. Turn it off, or remove the\n"
                        + "tab name settings of a tab list mod, when that mod should decide the names instead.");
        nameTagEnabled = builder.bool("nameTag.enabled", false,
                "Dresses the name above the head of each player like their line in chat: the prank level and rank before the name, the suffix\n"
                        + "and emblems after it, as the nameTag format of the messages file says, with {name} where the name goes. A player the\n"
                        + "server already put in a team keeps that team and its name. Turn it off, or remove the nametag settings of a tab list mod, when that mod should decide.");
        afkEnabled = builder.bool("afk.enabled", true,
                "Shows a player who has been inactive, or who used /afk, in the AFK color, in place of the color of their rank (or of their\n"
                        + "name, when they have no rank). Activity is turning the view, speaking, and using or attacking something.");
        afkAnnounceAway = builder.bool("afk.announceAway", true,
                "Tells everyone in chat when a player becomes AFK, as the afk.on text of the messages file says.");
        afkAnnounceBack = builder.bool("afk.announceBack", true,
                "Tells everyone in chat when a player stops being AFK, as the afk.off text of the messages file says.");
        afkTimeoutSeconds = builder.intRange("afk.timeoutSeconds", 300, 10, 86_400,
                "Seconds without activity after which a player shows as AFK.");
        afkColor = builder.string("afk.color", AfkColor.DEFAULT,
                "The color of the rank and name of a player who is AFK: a color code such as &7, or a hex color such as #aaaaaa.",
                AfkColor::isValid, AfkColor.RULE);
        mentionsEnabled = builder.bool("mentions.enabled", true,
                "Colors the name of a player (the real name or the nickname, as a whole word) when someone writes it in chat, and plays a\n"
                        + "soft sound to that player. Nobody is pinged by writing their own name.");
        mentionsColor = builder.string("mentions.color", "&6",
                "The color of a name that is mentioned: a color code such as &6, or a hex color such as #ffaa00.",
                AfkColor::isValid, AfkColor.RULE);
        mentionsPlaySound = builder.bool("mentions.playSound", true, "Plays a sound to the player whose name is mentioned.");
        mentionsSound = builder.string("mentions.sound", "minecraft:block.note_block.chime",
                "The sound the mentioned player hears.", ConfiguredSounds::isValid, SHARE_SOUND_RULE);
        mentionsCooldownSeconds = builder.intRange("mentions.cooldownSeconds", 10, 0, 3_600,
                "Seconds a player's name goes without being colored and pinged after it was. A name written again in that time stays\n"
                        + "plain, so a flood of messages with the same name does not flood the player. 0 turns the wait off.");
        privateMessagePlaySound = builder.bool("privateMessages.playSound", true,
                "Plays a sound to a player who receives a private message (/msg, /tell, /w and /r).");
        privateMessageSound = builder.string("privateMessages.sound", "minecraft:block.note_block.bell",
                "The sound the receiver of a private message hears.", ConfiguredSounds::isValid, SHARE_SOUND_RULE);
        privateMessageCooldownSeconds = builder.intRange("privateMessages.cooldownSeconds", 5, 0, 3_600,
                "Seconds a player goes without hearing the sound of a private message after one. Messages in that time are still\n"
                        + "delivered, only without the sound. 0 turns the wait off.");
        ignoreMaxPerPlayer = builder.intRange("ignore.maxPerPlayer", 50, 1, 500,
                "How many players one player may ignore with /ignore. Players with the node enriquecraft.chat.ignore.exempt cannot be ignored.");
        joinMessage = builder.bool("events.join.enabled", true, "Shows a message in chat when a player joins.");
        firstJoinMessage = builder.bool("events.firstJoin.enabled", true,
                "Shows a message of its own when a player joins for the first time. When it is off that join gets the normal message.");
        leaveMessage = builder.bool("events.leave.enabled", true, "Shows a message in chat when a player leaves.");
        deathMessage = builder.bool("events.death.enabled", true, "Shows a message in chat when a player dies.");
        advancementMessage = builder.bool("events.advancement.enabled", true, "Shows a message in chat when a player makes an advancement.");
        welcomeMessage = builder.bool("welcome.enabled", true, "Sends the welcome message to a player once they are in.");
        updateNotice = builder.bool("updateNotice.enabled", true,
                "Tells a player whose client companion is older than this server's release that a newer one is out, once per connection.");
        motdEnabled = builder.bool("motd.enabled", true,
                "Shows the motd of the messages file in the server list, instead of the motd of server.properties. It is built again\n"
                        + "every few seconds, so placeholders such as %server:online% stay current.");
        shareCoordinatesEnabled = builder.bool("shareCoordinates.enabled", true,
                "Lets players use /sharecoordinates (also /c, /coords and /coordinateshare) to tell everyone, or one player, where they are.");
        shareCoordinatesPlaySound = builder.bool("shareCoordinates.playSound", true,
                "Plays a sound to the players who receive the coordinates.");
        shareCoordinatesSoundPublic = builder.string("shareCoordinates.soundPublic", DEFAULT_SHARE_SOUND,
                "The sound every player hears when someone shares their coordinates with everyone.",
                ConfiguredSounds::isValid, SHARE_SOUND_RULE);
        shareCoordinatesSoundPrivate = builder.string("shareCoordinates.soundPrivate", DEFAULT_SHARE_SOUND,
                "The sound the sender and the receiver hear when coordinates are shared with one player (or with oneself).",
                ConfiguredSounds::isValid, SHARE_SOUND_RULE);
        totemAlertEnabled = builder.bool("totemAlert.enabled", true,
                "Tells everyone when a totem saves a player, and where.");
        totemAlertPlaySound = builder.bool("totemAlert.playSound", true,
                "Plays a sound to everyone with the totem alert.");
        totemAlertSound = builder.string("totemAlert.sound", DEFAULT_TOTEM_SOUND,
                "The sound every player hears with the totem alert.", ConfiguredSounds::isValid, SHARE_SOUND_RULE);
    }
}
