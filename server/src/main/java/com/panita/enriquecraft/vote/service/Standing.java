package com.panita.enriquecraft.vote.service;

/**
 * Where a team stands in the leaderboard.
 *
 * @param place teams with the same points share it
 * @param team  the id of the team
 */
public record Standing(int place, String team, int points, int votes) {

    /** The points of an average vote; zero for a team nobody has voted for. */
    public double average() {
        return votes == 0 ? 0 : (double) points / votes;
    }
}
