package com.panita.enriquecraft.discord.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.PlayerEmblems;

/**
 * The emblems of a player as the bot is told about them: the prank level shown before the name and the emblems the player chose to
 * show after it, in order, without the places they left empty. Each is {@code {id, title, text, color, image?}}: what the game shows
 * to a player who sees only text (one or two characters in a {@code #rrggbb} color) and, when it has one, the https address of its
 * picture, which the bot may draw instead.
 */
public final class EmblemJson {

    private EmblemJson() {
    }

    public static JsonObject of(PlayerEmblems emblems) {
        JsonObject data = new JsonObject();
        data.add("prank", emblem(emblems.prank()));
        JsonArray shown = new JsonArray();
        emblems.chosen().forEach(emblem -> shown.add(emblem(emblem)));
        data.add("shown", shown);
        return data;
    }

    private static JsonObject emblem(EmblemView emblem) {
        JsonObject entry = new JsonObject();
        entry.addProperty("id", emblem.id());
        entry.addProperty("title", emblem.title());
        entry.addProperty("text", emblem.look().icon());
        entry.addProperty("color", String.format("#%06x", emblem.look().textColor().getValue() & 0xFFFFFF));
        // The fragment only tells the game's client how tall to draw the picture; the host never sees it
        emblem.iconUrl().map(url -> url.contains("#") ? url.substring(0, url.indexOf('#')) : url)
                .ifPresent(url -> entry.addProperty("image", url));
        return entry;
    }
}
