package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.team.data.Teams;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.Vote;
import com.panita.enriquecraft.vote.data.VoteRound;
import com.panita.enriquecraft.vote.service.VoteService.Outcome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoteServiceTest {

    private static final UUID ALEX = UUID.nameUUIDFromBytes("alex".getBytes());
    private static final UUID BEA = UUID.nameUUIDFromBytes("bea".getBytes());
    private static final Instant NOW = Instant.parse("2026-12-25T18:30:00Z");

    private Teams storedTeams = Teams.EMPTY;
    private VoteRound stored = VoteRound.EMPTY;
    private VoteRound archived;
    private boolean archiveWorks = true;
    private VoteService votes;

    @BeforeEach
    void openARoundWithTwoTeams() {
        TeamService teams = new TeamService(() -> storedTeams, updated -> storedTeams = updated, level -> true, () -> "prank_0");
        teams.create("lions", "Leones");
        teams.create("tigers", "Tigres");
        teams.add("lions", ALEX, "Alex");
        votes = new VoteService(() -> stored, round -> stored = round, round -> {
            archived = round;
            return archiveWorks;
        }, teams, () -> NOW);
        votes.setOpen(true);
    }

    @Test
    void aVoteIsKeptWithTheMomentItWasCast() {
        assertEquals(Outcome.DONE, votes.vote(BEA, "Bea", "lions", 4));

        assertEquals(List.of(new Vote(BEA, "Bea", "lions", 4, NOW)), votes.votes());
    }

    @Test
    void aPlayerVotesOnceForEachTeam() {
        votes.vote(BEA, "Bea", "lions", 4);

        assertEquals(Outcome.ALREADY_VOTED, votes.vote(BEA, "Bea", "lions", 5));
        assertEquals(List.of("tigers"), votes.teamsOpenTo(BEA, "Bea"));
        assertEquals(Outcome.DONE, votes.vote(BEA, "Bea", "tigers", 5));
    }

    @Test
    void aPlayerWhoseIdChangedDoesNotVoteAgainNorForTheirOwnTeam() {
        votes.vote(BEA, "Bea", "lions", 4);

        assertEquals(Outcome.ALREADY_VOTED, votes.check(UUID.randomUUID(), "Bea", "lions"));
        assertEquals(Outcome.OWN_TEAM, votes.check(UUID.randomUUID(), "Alex", "lions"));
    }

    @Test
    void nobodyVotesForTheirOwnTeam() {
        assertEquals(Outcome.OWN_TEAM, votes.vote(ALEX, "Alex", "lions", 5));
        assertEquals(Outcome.DONE, votes.vote(ALEX, "Alex", "tigers", 5));
    }

    @Test
    void aClosedRoundAndAnUnknownTeamTakeNoVotes() {
        assertEquals(Outcome.NO_TEAM, votes.vote(BEA, "Bea", "bears", 5));
        votes.setOpen(false);
        assertEquals(Outcome.CLOSED, votes.vote(BEA, "Bea", "lions", 5));
        assertEquals(List.of(), votes.votes());
    }

    @Test
    void revokingTakesOneVoteOrAllOfThemAndLetsThePlayerVoteAgain() {
        votes.vote(BEA, "Bea", "lions", 4);
        votes.vote(BEA, "Bea", "tigers", 2);
        votes.vote(ALEX, "Alex", "tigers", 3);

        assertEquals(1, votes.revoke("bea", Optional.of("lions")).size());
        assertEquals(Outcome.DONE, votes.vote(BEA, "Bea", "lions", 1));
        assertEquals(2, votes.revoke("Bea", Optional.empty()).size());
        assertEquals(List.of("Alex"), votes.votes().stream().map(Vote::name).toList());
        assertEquals(0, votes.revoke("Bea", Optional.empty()).size());
    }

    @Test
    void aResetKeepsACopyAndLeavesAnEmptyClosedRound() {
        votes.vote(BEA, "Bea", "lions", 4);
        VoteRound finished = stored;

        assertTrue(votes.reset());

        assertEquals(finished, archived);
        assertEquals(VoteRound.EMPTY, stored);
    }

    @Test
    void nothingIsErasedWhenTheCopyCannotBeKept() {
        votes.vote(BEA, "Bea", "lions", 4);
        archiveWorks = false;

        assertFalse(votes.reset());

        assertEquals(1, votes.votes().size());
        assertTrue(votes.isOpen());
    }
}
