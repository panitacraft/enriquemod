package com.panita.enriquecraft.discord.protocol;

/**
 * What the bot is told happened in the game. The first ten are about a player. {@code afk} and {@code back} are only sent when the
 * bot offers {@link Protocol#FEATURE_AFK}, and {@code coordinates} when it offers {@link Protocol#FEATURE_COORDINATES}; its text is
 * the position, such as {@code X: 10 Y: 64 Z: -20 (Overworld)}, as is the one of {@code totem}, sent when it offers {@link Protocol#FEATURE_TOTEM}. The text of {@code waypoint}, sent when it offers
 * {@link Protocol#FEATURE_WAYPOINT}, is the name a player gave a waypoint they shared from a map mod and its position, such as
 * {@code Shared Location - X: -4226 Y: 65 Z: -3056 (Overworld)}.
 */
public enum EventKind {
    JOIN("join", true),
    FIRST_JOIN("first_join", true),
    LEAVE("leave", true),
    DEATH("death", true),
    ADVANCEMENT("advancement", true),
    AFK("afk", true),
    BACK("back", true),
    COORDINATES("coordinates", true),
    TOTEM("totem", true),
    WAYPOINT("waypoint", true),
    BROADCAST("broadcast", false),
    STARTED("started", false),
    STOPPING("stopping", false);

    private final String id;
    private final boolean aboutPlayer;

    EventKind(String id, boolean aboutPlayer) {
        this.id = id;
        this.aboutPlayer = aboutPlayer;
    }

    public String id() {
        return id;
    }

    public boolean aboutPlayer() {
        return aboutPlayer;
    }
}
