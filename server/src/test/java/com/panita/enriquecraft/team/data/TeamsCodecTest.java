package com.panita.enriquecraft.team.data;

import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeamsCodecTest {

    @Test
    void teamsSurviveBeingWrittenAndRead() {
        UUID alex = UUID.nameUUIDFromBytes("alex".getBytes());
        Team full = new Team("lions", "Los Leones", "Cazan en grupo", "#ff8800", "prank_1", Optional.of(new BlockPos(10, 64, -20)),
                Optional.of(new BlockPos(1, 70, -2)), List.of(new TeamMember(alex, "Alex")));
        Team bare = new Team("tigers", "Tigres", "", "#ffffff", "prank_0", Optional.empty(), Optional.empty(), List.of());
        Teams teams = new Teams(List.of(full, bare));

        Teams read = Teams.CODEC.parse(JsonOps.INSTANCE, Teams.CODEC.encodeStart(JsonOps.INSTANCE, teams).getOrThrow()).getOrThrow();

        assertEquals(teams, read);
    }

    @Test
    void aTeamWrittenWithoutTheOptionalFieldsIsStillRead() {
        var json = com.google.gson.JsonParser.parseString("{entries:[{id:\"lions\",displayName:\"Leones\",color:\"#ffffff\",prank:\"prank_0\"}]}");

        Team team = Teams.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow().entries().getFirst();

        assertEquals("", team.description());
        assertEquals(List.of(), team.members());
        assertEquals(Optional.empty(), team.overworldBase());
    }
}
