package com.panita.enriquecraft.team.service;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamRulesTest {

    @Test
    void anIdIsLowercaseLettersDigitsAndUnderscoresOfTheRightLength() {
        assertTrue(TeamRules.isValidId("lions"));
        assertTrue(TeamRules.isValidId("team_7"));
        assertTrue(TeamRules.isValidId("ab"));
        assertFalse(TeamRules.isValidId("a"));
        assertFalse(TeamRules.isValidId("Lions"));
        assertFalse(TeamRules.isValidId("los leones"));
        assertFalse(TeamRules.isValidId("a".repeat(25)));
        assertTrue(TeamRules.isValidId("a".repeat(24)));
    }

    @Test
    void aNameIsStrippedAndRefusedWhenBlankLongOrFormatted() {
        assertEquals(Optional.of("Los Leones"), TeamRules.cleanName("  Los Leones "));
        assertEquals(Optional.empty(), TeamRules.cleanName("   "));
        assertEquals(Optional.empty(), TeamRules.cleanName("x".repeat(33)));
        assertEquals(Optional.empty(), TeamRules.cleanName("Los §cLeones"));
        assertEquals(Optional.empty(), TeamRules.cleanName("Los\nLeones"));
        assertEquals(Optional.empty(), TeamRules.cleanName("Los\u202ELeones"));
    }

    @Test
    void aColorIsSixHexDigitsWithOrWithoutTheHashAndKeptAsLowercase() {
        assertEquals(Optional.of("#ff8800"), TeamRules.normalizeColor("#FF8800"));
        assertEquals(Optional.of("#ff8800"), TeamRules.normalizeColor("ff8800"));
        assertEquals(Optional.empty(), TeamRules.normalizeColor("#fff"));
        assertEquals(Optional.empty(), TeamRules.normalizeColor("red"));
        assertEquals(Optional.empty(), TeamRules.normalizeColor("#gg0000"));
    }
}
