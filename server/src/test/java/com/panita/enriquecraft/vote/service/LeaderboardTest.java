package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.vote.data.Vote;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaderboardTest {

    private static Vote vote(String team, int score) {
        return new Vote(UUID.randomUUID(), "Alex", team, score, Instant.EPOCH);
    }

    @Test
    void teamsGoFromTheMostPointsToTheFewestAndThoseWithoutVotesAreLast() {
        List<Standing> standings = Leaderboard.of(List.of("lions", "tigers", "bears"), List.of(vote("lions", 2), vote("tigers", 5), vote("lions", 1)));

        assertEquals(List.of(new Standing(1, "tigers", 5, 1), new Standing(2, "lions", 3, 2), new Standing(3, "bears", 0, 0)), standings);
        assertEquals(1.5, standings.get(1).average());
        assertEquals(0, standings.get(2).average());
    }

    @Test
    void teamsWithTheSamePointsShareThePlaceAndTheNextOneIsSkipped() {
        List<Standing> standings = Leaderboard.of(List.of("lions", "tigers", "bears"),
                List.of(vote("lions", 2), vote("lions", 2), vote("tigers", 4), vote("bears", 1)));

        assertEquals(List.of("tigers", "lions", "bears"), standings.stream().map(Standing::team).toList());
        assertEquals(List.of(1, 1, 3), standings.stream().map(Standing::place).toList());
    }

    @Test
    void aDeletedTeamKeepsItsPoints() {
        assertEquals(List.of(new Standing(1, "gone", 3, 1)), Leaderboard.of(List.of(), List.of(vote("gone", 3))));
    }
}
