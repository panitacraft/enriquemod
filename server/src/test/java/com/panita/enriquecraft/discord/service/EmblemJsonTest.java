package com.panita.enriquecraft.discord.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.panita.enriquecraft.profile.client.EmblemCategory;
import com.panita.enriquecraft.profile.data.EmblemLook;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.PlayerEmblems;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EmblemJsonTest {

    private static final EmblemView PRANK = new EmblemView("prank_2", "Nivel 2", Optional.empty(),
            Optional.of("https://res.cloudinary.com/demo/prank_2.png#size=8"), EmblemCategory.SYSTEM, new EmblemLook("☠", "gold"));
    private static final EmblemView STAFF = new EmblemView("staff", "Staff", Optional.of("Del equipo"), Optional.empty(),
            EmblemCategory.EMBLEM, new EmblemLook("★", "#55ffff"));
    private static final EmblemView EMPTY = new EmblemView("no_emblem", "Vacío", Optional.empty(), Optional.empty(),
            EmblemCategory.SYSTEM, new EmblemLook("○", "dark_gray"));

    @Test
    void thePrankLevelAndTheChosenEmblemsAreSentWithoutTheEmptyPlaces() {
        JsonObject data = EmblemJson.of(new PlayerEmblems(Optional.empty(), PRANK, List.of(PRANK), List.of(STAFF), List.of(STAFF, EMPTY, EMPTY),
                List.of(STAFF)));

        JsonObject prank = data.getAsJsonObject("prank");
        assertEquals("prank_2", prank.get("id").getAsString());
        assertEquals("☠", prank.get("text").getAsString());
        assertEquals("#ffaa00", prank.get("color").getAsString());
        assertEquals("https://res.cloudinary.com/demo/prank_2.png", prank.get("image").getAsString());
        JsonArray shown = data.getAsJsonArray("shown");
        assertEquals(1, shown.size());
        assertEquals("Staff", shown.get(0).getAsJsonObject().get("title").getAsString());
        assertEquals("#55ffff", shown.get(0).getAsJsonObject().get("color").getAsString());
        assertFalse(shown.get(0).getAsJsonObject().has("image"));
    }
}
