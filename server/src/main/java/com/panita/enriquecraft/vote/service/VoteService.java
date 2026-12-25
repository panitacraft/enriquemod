package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.Vote;
import com.panita.enriquecraft.vote.data.VoteRound;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The rules of voting for teams: only while the round is open, once for each team and never for the team the player is in. Every change
 * is kept at once. Used from the server thread only.
 */
public final class VoteService {

    /** Whether a player may vote for a team, and if not, why. */
    public enum Outcome {
        DONE,
        CLOSED,
        NO_TEAM,
        OWN_TEAM,
        ALREADY_VOTED
    }

    private final Supplier<VoteRound> read;
    private final Consumer<VoteRound> write;
    private final Predicate<VoteRound> archive;
    private final TeamService teams;
    private final Supplier<Instant> clock;

    /** @param archive keeps a copy of a finished round and says whether it is safely kept */
    public VoteService(Supplier<VoteRound> read, Consumer<VoteRound> write, Predicate<VoteRound> archive, TeamService teams,
                       Supplier<Instant> clock) {
        this.read = read;
        this.write = write;
        this.archive = archive;
        this.teams = teams;
        this.clock = clock;
    }

    /** What voting for this team would do now; {@link Outcome#DONE} when the vote would count. */
    public Outcome check(UUID player, String name, String team) {
        if (!read.get().open()) {
            return Outcome.CLOSED;
        }
        if (teams.find(team).isEmpty()) {
            return Outcome.NO_TEAM;
        }
        if (isIn(team, player, name)) {
            return Outcome.OWN_TEAM;
        }
        return voteOf(player, name, team).isPresent() ? Outcome.ALREADY_VOTED : Outcome.DONE;
    }

    /** Casts a vote, after checking again that it may be cast. */
    public Outcome vote(UUID player, String name, String team, int score) {
        Outcome outcome = check(player, name, team);
        if (outcome == Outcome.DONE) {
            write.accept(read.get().with(new Vote(player, name, team, score, clock.get())));
        }
        return outcome;
    }

    public Optional<Vote> voteOf(UUID player, String name, String team) {
        return votes().stream().filter(vote -> vote.team().equals(team) && vote.isBy(player, name)).findFirst();
    }

    /** The ids of the teams the player can still vote for; none while the round is closed. */
    public List<String> teamsOpenTo(UUID player, String name) {
        return teams.all().stream().map(Team::id).filter(team -> check(player, name, team) == Outcome.DONE).toList();
    }

    /** @return whether that changed anything */
    public boolean setOpen(boolean open) {
        if (read.get().open() == open) {
            return false;
        }
        write.accept(read.get().withOpen(open));
        return true;
    }

    /**
     * Takes back the votes of a player, who can then vote again.
     *
     * @param team only the vote for this team; empty for all of them
     * @return the votes that were taken back
     */
    public List<Vote> revoke(String playerName, Optional<String> team) {
        Predicate<Vote> revoked = vote -> vote.isByName(playerName) && team.map(vote.team()::equals).orElse(true);
        List<Vote> removed = votes().stream().filter(revoked).toList();
        if (!removed.isEmpty()) {
            write.accept(read.get().without(revoked));
        }
        return removed;
    }

    /**
     * Starts a new round, closed and without votes, after keeping a copy of this one.
     *
     * @return false when the copy could not be kept, and then nothing changed
     */
    public boolean reset() {
        if (!votes().isEmpty() && !archive.test(read.get())) {
            return false;
        }
        write.accept(VoteRound.EMPTY);
        return true;
    }

    public List<Standing> leaderboard() {
        return Leaderboard.of(teams.all().stream().map(Team::id).toList(), votes());
    }

    public List<Vote> votes() {
        return read.get().votes();
    }

    public boolean isOpen() {
        return read.get().open();
    }

    private boolean isIn(String team, UUID player, String name) {
        return teams.teamOf(player).or(() -> teams.teamOfName(name)).filter(own -> own.id().equals(team)).isPresent();
    }
}
