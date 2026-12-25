package com.panita.enriquecraft.vote.data;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VoteRoundCodecTest {

    @Test
    void aRoundSurvivesBeingWrittenAndRead() {
        Vote vote = new Vote(UUID.nameUUIDFromBytes("alex".getBytes()), "Alex", "lions", 4, Instant.parse("2026-12-25T18:30:15.123Z"));
        VoteRound round = new VoteRound(true, List.of(vote));

        assertEquals(round, VoteRound.CODEC.parse(JsonOps.INSTANCE, VoteRound.CODEC.encodeStart(JsonOps.INSTANCE, round).getOrThrow()).getOrThrow());
    }
}
