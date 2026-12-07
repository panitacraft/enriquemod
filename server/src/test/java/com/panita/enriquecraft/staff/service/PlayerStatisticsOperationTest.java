package com.panita.enriquecraft.staff.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerStatisticsOperationTest {

    @Test
    void setReplacesTheValue() {
        assertEquals(3, PlayerStatistics.Operation.SET.apply(10, 3));
    }

    @Test
    void addAndRemoveChangeTheValue() {
        assertEquals(12, PlayerStatistics.Operation.ADD.apply(10, 2));
        assertEquals(9, PlayerStatistics.Operation.REMOVE.apply(10, 1));
    }

    @Test
    void removeNeverGoesBelowZero() {
        assertEquals(0, PlayerStatistics.Operation.REMOVE.apply(1, 5));
    }

    @Test
    void addStopsAtTheLargestValue() {
        assertEquals(Integer.MAX_VALUE, PlayerStatistics.Operation.ADD.apply(Integer.MAX_VALUE - 1, 10));
    }
}
