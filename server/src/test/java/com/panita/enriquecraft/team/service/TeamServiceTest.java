package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.Teams;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamServiceTest {

    private static final UUID ALEX = UUID.nameUUIDFromBytes("alex".getBytes());
    private static final UUID BEA = UUID.nameUUIDFromBytes("bea".getBytes());

    private Teams stored;
    private TeamService service;

    @BeforeEach
    void create() {
        stored = Teams.EMPTY;
        service = new TeamService(() -> stored, teams -> stored = teams, Set.of("prank_0", "prank_1")::contains, () -> "prank_0");
    }

    @Test
    void aNewTeamStartsWhiteAtTheFirstPrankLevelWithNobodyIn() {
        assertEquals(TeamService.Outcome.DONE, service.create("lions", "  Los Leones "));

        Team team = service.find("lions").orElseThrow();
        assertEquals("Los Leones", team.displayName());
        assertEquals("#ffffff", team.color());
        assertEquals("prank_0", team.prank());
        assertEquals("", team.description());
        assertEquals(List.of(), team.members());
    }

    @Test
    void anIdThatIsUsedOrNotAllowedMakesNoTeam() {
        service.create("lions", "Leones");

        assertEquals(TeamService.Outcome.EXISTS, service.create("lions", "Otros"));
        assertEquals(TeamService.Outcome.INVALID, service.create("Los Leones", "Leones"));
        assertEquals(TeamService.Outcome.INVALID, service.create("tigers", "   "));
        assertEquals(1, service.all().size());
    }

    @Test
    void aPlayerIsInOneTeamAtMost() {
        service.create("lions", "Leones");
        service.create("tigers", "Tigres");

        assertEquals(TeamService.Outcome.DONE, service.add("lions", ALEX, "Alex"));
        assertEquals(TeamService.Outcome.ALREADY_MEMBER, service.add("lions", ALEX, "Alex"));
        assertEquals(TeamService.Outcome.IN_OTHER_TEAM, service.add("tigers", ALEX, "Alex"));
        assertEquals(Optional.of("lions"), service.teamOf(ALEX).map(Team::id));
        assertEquals(Optional.of("lions"), service.teamOfName("ALEX").map(Team::id));
    }

    @Test
    void aPlayerWhoLeavesCanJoinAnotherTeam() {
        service.create("lions", "Leones");
        service.create("tigers", "Tigres");
        service.add("lions", ALEX, "Alex");

        assertEquals(TeamService.Outcome.NOT_MEMBER, service.remove("lions", BEA));
        assertEquals(TeamService.Outcome.DONE, service.remove("lions", ALEX));
        assertEquals(TeamService.Outcome.DONE, service.add("tigers", ALEX, "Alex"));
    }

    @Test
    void deletingATeamFreesItsPlayers() {
        service.create("lions", "Leones");
        service.add("lions", ALEX, "Alex");

        assertEquals(TeamService.Outcome.DONE, service.delete("lions"));
        assertEquals(Optional.empty(), service.teamOf(ALEX));
        assertEquals(TeamService.Outcome.NO_TEAM, service.delete("lions"));
    }

    @Test
    void theDataOfATeamIsChangedAndCheckedOneFieldAtATime() {
        service.create("lions", "Leones");

        assertEquals(TeamService.Outcome.DONE, service.colorize("lions", "FF8800"));
        assertEquals(TeamService.Outcome.INVALID, service.colorize("lions", "naranja"));
        assertEquals(TeamService.Outcome.DONE, service.setPrank("lions", "prank_1"));
        assertEquals(TeamService.Outcome.INVALID, service.setPrank("lions", "prank_9"));
        assertEquals(TeamService.Outcome.DONE, service.describe("lions", "Cazan en grupo"));
        assertEquals(TeamService.Outcome.INVALID, service.describe("lions", "x".repeat(300)));
        assertEquals(TeamService.Outcome.DONE, service.rename("lions", "Leones Rojos"));

        Team team = service.find("lions").orElseThrow();
        assertEquals("#ff8800", team.color());
        assertEquals("prank_1", team.prank());
        assertEquals("Cazan en grupo", team.description());
        assertEquals("Leones Rojos", team.displayName());
        assertEquals("lions", team.id());
    }

    @Test
    void aChangeToATeamThatDoesNotExistSaysSoBeforeAnythingElse() {
        assertEquals(TeamService.Outcome.NO_TEAM, service.colorize("ghosts", "naranja"));
        assertEquals(TeamService.Outcome.NO_TEAM, service.rename("ghosts", "  "));
        assertEquals(TeamService.Outcome.NO_TEAM, service.add("ghosts", ALEX, "Alex"));
        assertEquals(TeamService.Outcome.NO_TEAM, service.setBase("ghosts", TeamService.BaseDimension.NETHER, Optional.empty()));
    }

    @Test
    void theBasesOfTheTwoDimensionsAreKeptApartAndCanBeTakenAway() {
        service.create("lions", "Leones");

        service.setBase("lions", TeamService.BaseDimension.OVERWORLD, Optional.of(new BlockPos(10, 64, -20)));
        service.setBase("lions", TeamService.BaseDimension.NETHER, Optional.of(new BlockPos(1, 70, -2)));
        assertEquals(Optional.of(new BlockPos(10, 64, -20)), service.find("lions").orElseThrow().overworldBase());
        assertEquals(Optional.of(new BlockPos(1, 70, -2)), service.find("lions").orElseThrow().netherBase());

        service.setBase("lions", TeamService.BaseDimension.NETHER, Optional.empty());
        assertEquals(Optional.empty(), service.find("lions").orElseThrow().netherBase());
        assertTrue(service.find("lions").orElseThrow().overworldBase().isPresent());
    }
}
