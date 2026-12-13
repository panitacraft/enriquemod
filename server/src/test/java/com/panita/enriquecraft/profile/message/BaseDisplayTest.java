package com.panita.enriquecraft.profile.message;

import com.panita.enriquecraft.profile.data.ProfileDetails;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseDisplayTest {

    private static final ProfileDetails.Base OVERWORLD = new ProfileDetails.Base(Level.OVERWORLD, 800, 64, -400);
    private static final ProfileDetails.Base NETHER = new ProfileDetails.Base(Level.NETHER, 100, 70, -50);
    private static final ProfileDetails.Base END = new ProfileDetails.Base(Level.END, 10, 60, 20);

    @Test
    void aBaseIsShownAsItIsUntilItIsSwapped() {
        BaseDisplay.Shown shown = BaseDisplay.shown(OVERWORLD, false);

        assertEquals(Level.OVERWORLD, shown.dimension());
        assertEquals("800, 64, -400", shown.text());
        assertEquals("800 64 -400", shown.copy());
    }

    @Test
    void anOverworldBaseSwapsToItsEquivalentInTheNetherWithoutAHeight() {
        BaseDisplay.Shown shown = BaseDisplay.shown(OVERWORLD, true);

        assertEquals(Level.NETHER, shown.dimension());
        assertEquals("100, -50", shown.text());
        assertEquals("100 -50", shown.copy());
    }

    @Test
    void aNetherBaseSwapsToTheOverworld() {
        BaseDisplay.Shown shown = BaseDisplay.shown(NETHER, true);

        assertEquals(Level.OVERWORLD, shown.dimension());
        assertEquals("800, -400", shown.text());
    }

    @Test
    void theNextDimensionIsTheOneTheBaseIsNotShownInNow() {
        assertEquals(Level.NETHER, BaseDisplay.next(OVERWORLD, false));
        assertEquals(Level.OVERWORLD, BaseDisplay.next(OVERWORLD, true));
        assertEquals(Level.OVERWORLD, BaseDisplay.next(NETHER, false));
        assertEquals(Level.NETHER, BaseDisplay.next(NETHER, true));
    }

    @Test
    void aBaseInTheEndHasNoEquivalentAndIsShownAsItIsWhateverIsAsked() {
        assertFalse(BaseDisplay.canSwap(END));
        assertEquals("10, 60, 20", BaseDisplay.shown(END, true).text());
        assertEquals(Level.END, BaseDisplay.shown(END, true).dimension());
        assertTrue(BaseDisplay.canSwap(OVERWORLD));
        assertTrue(BaseDisplay.canSwap(NETHER));
    }
}
