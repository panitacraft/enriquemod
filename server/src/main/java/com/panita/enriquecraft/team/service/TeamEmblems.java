package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.team.config.TeamConfig;
import com.panita.enriquecraft.team.data.Team;

import java.util.Optional;

/**
 * The emblems of teams. A team's emblem is an emblem like any other of the website, told apart by its id, which is the prefix of the
 * config followed by the id of the team. Only the players of the team may show it.
 */
public final class TeamEmblems {

    private final TeamConfig config;
    private final TeamService teams;

    public TeamEmblems(TeamConfig config, TeamService teams) {
        this.config = config;
        this.teams = teams;
    }

    /** The id the emblem of the team has on the website. */
    public String idOf(Team team) {
        return config.emblemPrefix.get() + team.id();
    }

    /**
     * Whether the player with this Minecraft name may show the emblem. Every emblem that is not a team's is allowed; one of a team is
     * allowed to the players of that team only, so it is hidden from a player the website gave it to who is not in the team, and while
     * the team does not exist.
     */
    public boolean allows(String emblemId, String playerName) {
        String prefix = config.emblemPrefix.get();
        if (!emblemId.startsWith(prefix)) {
            return true;
        }
        Optional<Team> team = teams.find(emblemId.substring(prefix.length()));
        return team.isPresent() && team.get().hasMemberNamed(playerName);
    }
}
