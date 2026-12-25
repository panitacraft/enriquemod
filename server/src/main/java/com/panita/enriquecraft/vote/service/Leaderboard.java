package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.vote.data.Vote;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranks teams from the most points to the fewest. Teams with the same points share a place and are listed by their average.
 */
public final class Leaderboard {

    private static final Comparator<Standing> ORDER = Comparator.comparingInt(Standing::points)
            .thenComparingDouble(Standing::average).reversed()
            .thenComparing(Standing::team);

    private Leaderboard() {
    }

    /**
     * @param teams the ids of the teams, which are ranked even with no votes; a team that has votes and was deleted is ranked too
     */
    public static List<Standing> of(Collection<String> teams, Collection<Vote> votes) {
        Map<String, Standing> totals = new LinkedHashMap<>();
        teams.forEach(team -> totals.put(team, new Standing(0, team, 0, 0)));
        for (Vote vote : votes) {
            totals.merge(vote.team(), new Standing(0, vote.team(), vote.score(), 1),
                    (total, one) -> new Standing(0, total.team(), total.points() + one.points(), total.votes() + one.votes()));
        }

        List<Standing> ranked = new ArrayList<>();
        for (Standing standing : totals.values().stream().sorted(ORDER).toList()) {
            boolean tied = !ranked.isEmpty() && ranked.getLast().points() == standing.points();
            int place = tied ? ranked.getLast().place() : ranked.size() + 1;
            ranked.add(new Standing(place, standing.team(), standing.points(), standing.votes()));
        }
        return List.copyOf(ranked);
    }
}
