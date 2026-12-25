package com.panita.enriquecraft.vote.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BallotsTest {

    @Test
    void onlyAClearYesConfirmsAVote() {
        List.of("confirmo", "Confirmo", "si", "SÍ", "yes").forEach(word -> assertTrue(Ballots.isConfirmation(word), word));
        List.of("", "no", "confirmo no", "hola").forEach(word -> assertFalse(Ballots.isConfirmation(word), word));
    }
}
