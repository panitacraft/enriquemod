package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.framework.data.WorldData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PvpGuardTest {

    private static final UUID ANA = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID BEA = UUID.fromString("66666666-7777-8888-9999-000000000000");
    private static final UUID CAL = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    @TempDir
    Path directory;

    private WandEffects effects;
    private PvpGuard guard;

    @BeforeEach
    void create() {
        WorldData worldData = new WorldData();
        worldData.attach(directory, MinecraftTestSupport.ops());
        effects = new WandEffects(worldData);
        guard = new PvpGuard(effects, null);
    }

    @Test
    void playersWithThePvpOnCanHurtEachOther() {
        assertEquals(PvpGuard.Verdict.ALLOWED, guard.check(ANA, BEA));
    }

    @Test
    void aPlayerOutOfThePvpCannotHurtOthers() {
        effects.setNoPvp(ANA, "Ana", true);

        assertEquals(PvpGuard.Verdict.ATTACKER_OFF, guard.check(ANA, BEA));
    }

    @Test
    void aPlayerOutOfThePvpCannotBeHurtByOthers() {
        effects.setNoPvp(BEA, "Bea", true);

        assertEquals(PvpGuard.Verdict.VICTIM_OFF, guard.check(ANA, BEA));
    }

    @Test
    void whenBothAreOutTheAttackerIsTheOneTold() {
        effects.setNoPvp(ANA, "Ana", true);
        effects.setNoPvp(BEA, "Bea", true);

        assertEquals(PvpGuard.Verdict.ATTACKER_OFF, guard.check(ANA, BEA));
    }

    @Test
    void aPlayerOutOfThePvpCanStillHurtThemselves() {
        effects.setNoPvp(ANA, "Ana", true);

        assertEquals(PvpGuard.Verdict.ALLOWED, guard.check(ANA, ANA));
    }

    @Test
    void thePvpOfOthersIsNotAffected() {
        effects.setNoPvp(ANA, "Ana", true);

        assertEquals(PvpGuard.Verdict.ALLOWED, guard.check(BEA, CAL));
    }

    @Test
    void givingThePvpBackAllowsTheDamageAgain() {
        effects.setNoPvp(ANA, "Ana", true);
        effects.setNoPvp(ANA, "Ana", false);

        assertEquals(PvpGuard.Verdict.ALLOWED, guard.check(ANA, BEA));
        assertEquals(PvpGuard.Verdict.ALLOWED, guard.check(BEA, ANA));
    }
}
