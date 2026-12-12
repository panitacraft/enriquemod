package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.core.framework.config.ConfigManager;
import com.panita.enriquecraft.team.config.TeamConfig;
import com.panita.enriquecraft.team.data.Teams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamEmblemsTest {

    @TempDir
    Path directory;

    private TeamEmblems emblems;
    private TeamService teams;
    private Teams stored = Teams.EMPTY;

    @BeforeEach
    void create() {
        TeamConfig config = new ConfigManager(directory).bind("team", TeamConfig.class);
        teams = new TeamService(() -> stored, value -> stored = value, Set.of("prank_0")::contains, () -> "prank_0");
        emblems = new TeamEmblems(config, teams);
        teams.create("lions", "Leones");
        teams.add("lions", UUID.nameUUIDFromBytes("alex".getBytes()), "Alex");
    }

    @Test
    void theEmblemOfATeamHasTheConfiguredPrefixAndTheIdOfTheTeam() {
        assertEquals("enrique6_team_lions", emblems.idOf(teams.find("lions").orElseThrow()));
    }

    @Test
    void onlyThePlayersOfATeamMayShowItsEmblem() {
        assertTrue(emblems.allows("enrique6_team_lions", "Alex"));
        assertTrue(emblems.allows("enrique6_team_lions", "alex"));
        assertFalse(emblems.allows("enrique6_team_lions", "Bea"));
    }

    @Test
    void theEmblemOfATeamThatDoesNotExistIsShownToNobody() {
        assertFalse(emblems.allows("enrique6_team_ghosts", "Alex"));
    }

    @Test
    void everyOtherEmblemIsLeftAlone() {
        assertTrue(emblems.allows("enriquecraft6_staff", "Bea"));
        assertTrue(emblems.allows("hero", "Bea"));
        assertEquals(Optional.of("lions"), teams.teamOfName("Alex").map(team -> team.id()));
    }
}
