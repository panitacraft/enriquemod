package com.panita.enriquecraft.staff.service;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WandCooldownTest {

    private static final UUID ANA = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID BEA = UUID.fromString("66666666-7777-8888-9999-000000000000");

    private final WandCooldown cooldown = new WandCooldown();

    @Test
    void theFirstUseIsAllowed() {
        assertTrue(cooldown.tryUse(ANA, 100, 20));
    }

    @Test
    void aUseBeforeTheWaitIsOverIsRefusedAndDoesNotRestartTheWait() {
        cooldown.tryUse(ANA, 100, 20);

        assertFalse(cooldown.tryUse(ANA, 119, 20));
        assertTrue(cooldown.tryUse(ANA, 120, 20), "the wait ran from the allowed use, not from the refused one");
    }

    @Test
    void eachStaffMemberWaitsOnTheirOwn() {
        cooldown.tryUse(ANA, 100, 20);

        assertTrue(cooldown.tryUse(BEA, 101, 20));
    }

    @Test
    void aWaitOfZeroNeverRefuses() {
        cooldown.tryUse(ANA, 100, 0);

        assertTrue(cooldown.tryUse(ANA, 100, 0));
    }
}
