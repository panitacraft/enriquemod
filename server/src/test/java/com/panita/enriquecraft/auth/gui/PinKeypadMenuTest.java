package com.panita.enriquecraft.auth.gui;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.ui.PinKeys;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PinKeypadMenuTest {

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void theKeypadNeverSitsOnTheRealInventory() {
        PinKeypadMenu menu = new PinKeypadMenu(1, null, () -> { });

        assertEquals(PinKeypadLayout.SIZE, menu.slots.size());
        for (Slot slot : menu.slots) {
            assertFalse(slot.container instanceof Inventory);
        }
    }

    @Test
    void closingTheKeypadSendsTheRealInventoryAgain() {
        List<String> events = new ArrayList<>();
        PinKeypadMenu menu = new PinKeypadMenu(1, null, () -> events.add("removed"), player -> events.add("resync"));

        menu.removed(null);

        // The inventory is sent again before the screen reports it is gone
        assertEquals(List.of("resync", "removed"), events);
    }
}
