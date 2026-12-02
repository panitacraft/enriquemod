package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.staff.data.WandEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WandEffectsTest {

    private static final UUID ANA = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID BEA = UUID.fromString("66666666-7777-8888-9999-000000000000");

    @TempDir
    Path directory;

    private WandEffects effects;

    @BeforeEach
    void create() {
        WorldData worldData = new WorldData();
        worldData.attach(directory, MinecraftTestSupport.ops());
        effects = new WandEffects(worldData);
    }

    @Test
    void aPlayerWithNothingOnHasNoEffects() {
        assertFalse(effects.isMuted(ANA));
        assertFalse(effects.isNoPvp(ANA));
        assertTrue(effects.all().isEmpty());
    }

    @Test
    void eachEffectIsKeptApartPerPlayer() {
        effects.setMuted(ANA, "Ana", true);
        effects.setNoPvp(BEA, "Bea", true);

        assertTrue(effects.isMuted(ANA));
        assertFalse(effects.isNoPvp(ANA));
        assertTrue(effects.isNoPvp(BEA));
        assertFalse(effects.isMuted(BEA));
        assertEquals(2, effects.all().size());
    }

    @Test
    void severalEffectsOfOnePlayerShareOneRecordAndKeepTheLatestName() {
        effects.setMuted(ANA, "Ana", true);
        effects.setAdventure(ANA, "AnaNew", true);

        assertEquals(1, effects.all().size());
        WandEffect effect = effects.of(ANA).orElseThrow();
        assertTrue(effect.muted());
        assertTrue(effect.adventure());
        assertEquals("AnaNew", effect.name());
    }

    @Test
    void aRecordWithNothingLeftOnIsDropped() {
        effects.setMuted(ANA, "Ana", true);
        effects.setMuted(ANA, "Ana", false);

        assertTrue(effects.all().isEmpty());
    }

    @Test
    void theRestoreMarkMovesAnAdventurePlayerToWaitingAndIsTakenOnce() {
        effects.setAdventure(ANA, "Ana", true);

        effects.restoreSurvivalOnReturn(ANA, "Ana");

        WandEffect effect = effects.of(ANA).orElseThrow();
        assertFalse(effect.adventure());
        assertTrue(effect.restoreSurvival());
        assertTrue(effects.takeRestoreSurvival(ANA));
        assertFalse(effects.takeRestoreSurvival(ANA), "it is taken once");
        assertTrue(effects.all().isEmpty(), "nothing is left to keep");
    }

    @Test
    void takingARestoreThatWasNeverMarkedChangesNothing() {
        assertFalse(effects.takeRestoreSurvival(ANA));
        assertTrue(effects.all().isEmpty());
    }

    @Test
    void effectsSurviveARestart() {
        effects.setMuted(ANA, "Ana", true);
        effects.setNoPvp(ANA, "Ana", true);
        effects.restoreSurvivalOnReturn(BEA, "Bea");

        WorldData restarted = new WorldData();
        WandEffects reloaded = new WandEffects(restarted);
        restarted.attach(directory, MinecraftTestSupport.ops());

        assertTrue(reloaded.isMuted(ANA));
        assertTrue(reloaded.isNoPvp(ANA));
        assertTrue(reloaded.of(BEA).orElseThrow().restoreSurvival());
        assertEquals("Ana", reloaded.of(ANA).orElseThrow().name());
    }
}
