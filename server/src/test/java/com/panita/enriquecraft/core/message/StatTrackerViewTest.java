package com.panita.enriquecraft.core.message;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatTrackerViewTest {

    @Test
    void tenPlayersFitOnePageAndTheEleventhStartsAnother() {
        assertEquals(1, StatTrackerView.pagesOf(1));
        assertEquals(1, StatTrackerView.pagesOf(10));
        assertEquals(2, StatTrackerView.pagesOf(11));
        assertEquals(10, StatTrackerView.pagesOf(100));
    }

    @Test
    void anEmptyRankingStillHasAFirstPage() {
        assertEquals(1, StatTrackerView.pagesOf(0));
    }
}
