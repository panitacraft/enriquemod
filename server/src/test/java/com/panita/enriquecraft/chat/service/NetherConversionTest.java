package com.panita.enriquecraft.chat.service;

import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetherConversionTest {

    @Test
    void theOverworldIsDividedByEight() {
        NetherConversion.Result result = NetherConversion.convert(Level.OVERWORLD, 800, -400).orElseThrow();

        assertEquals(Level.OVERWORLD, result.from());
        assertEquals(Level.NETHER, result.to());
        assertEquals(100, result.toX());
        assertEquals(-50, result.toZ());
        assertEquals(800, result.fromX());
        assertEquals(-400, result.fromZ());
    }

    @Test
    void theOverworldRoundsDownLikeAPortalDoes() {
        NetherConversion.Result result = NetherConversion.convert(Level.OVERWORLD, -1, 15).orElseThrow();

        assertEquals(-1, result.toX());
        assertEquals(1, result.toZ());
    }

    @Test
    void theNetherIsMultipliedByEight() {
        NetherConversion.Result result = NetherConversion.convert(Level.NETHER, 100, -50).orElseThrow();

        assertEquals(Level.OVERWORLD, result.to());
        assertEquals(800, result.toX());
        assertEquals(-400, result.toZ());
    }

    @Test
    void theEndHasNoConversion() {
        assertTrue(NetherConversion.convert(Level.END, 0, 0).isEmpty());
    }
}
