package com.panita.enriquecraft.staff.service;

import net.minecraft.world.level.GameType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameModeToggleTest {

    @Test
    void survivalGoesToAdventureAndBack() {
        assertEquals(Optional.of(GameType.ADVENTURE), GameModeToggle.next(GameType.SURVIVAL));
        assertEquals(Optional.of(GameType.SURVIVAL), GameModeToggle.next(GameType.ADVENTURE));
    }

    @Test
    void creativeAndSpectatorAreLeftAlone() {
        assertEquals(Optional.empty(), GameModeToggle.next(GameType.CREATIVE));
        assertEquals(Optional.empty(), GameModeToggle.next(GameType.SPECTATOR));
    }
}
