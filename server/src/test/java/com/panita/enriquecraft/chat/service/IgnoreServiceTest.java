package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.core.framework.data.WorldData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IgnoreServiceTest {

    private static final UUID ANA = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID BEA = UUID.fromString("66666666-7777-8888-9999-000000000000");
    private static final UUID CAL = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");
    private static final int MAX = 50;

    @TempDir
    Path directory;

    private IgnoreService ignores;

    @BeforeEach
    void create() {
        WorldData worldData = new WorldData();
        worldData.attach(directory, MinecraftTestSupport.ops());
        ignores = new IgnoreService(worldData);
    }

    @Test
    void nobodyIsIgnoredAtFirst() {
        assertTrue(ignores.listOf(ANA).isEmpty());
        assertEquals(Optional.empty(), ignores.find(ANA, "Bea"));
    }

    @Test
    void ignoringAddsTheEntryWithTheChosenScope() {
        assertEquals(IgnoreService.Outcome.ADDED, ignores.ignore(ANA, BEA, "Bea", IgnoreScope.CHAT, MAX));

        IgnoreEntry entry = ignores.find(ANA, "bea").orElseThrow();
        assertEquals(BEA, entry.target());
        assertTrue(entry.chat());
        assertFalse(entry.privateMessages());
        assertEquals(IgnoreScope.CHAT, entry.scope());
    }

    @Test
    void ignoringAgainChangesWhatIsIgnoredInsteadOfAddingASecondEntry() {
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.CHAT, MAX);

        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, BEA, "Bea", IgnoreScope.PRIVATE, MAX));

        assertEquals(1, ignores.listOf(ANA).size());
        assertEquals(IgnoreScope.PRIVATE, ignores.listOf(ANA).get(0).scope());
    }

    @Test
    void theScopeRoundTripsThroughTheEntry() {
        for (IgnoreScope scope : IgnoreScope.values()) {
            assertEquals(scope, IgnoreEntry.of(BEA, "Bea", scope).scope());
        }
        assertTrue(IgnoreScope.ALL.coversChat() && IgnoreScope.ALL.coversPrivate());
        assertTrue(IgnoreScope.CHAT.coversChat() && !IgnoreScope.CHAT.coversPrivate());
        assertTrue(!IgnoreScope.PRIVATE.coversChat() && IgnoreScope.PRIVATE.coversPrivate());
    }

    @Test
    void eachPlayerHasTheirOwnList() {
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.ALL, MAX);

        assertTrue(ignores.listOf(CAL).isEmpty());
        assertEquals(1, ignores.listOf(ANA).size());
    }

    @Test
    void removingStopsIgnoringAndReportsWhetherThereWasAnEntry() {
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.ALL, MAX);

        assertTrue(ignores.unignore(ANA, BEA));
        assertFalse(ignores.unignore(ANA, BEA));
        assertTrue(ignores.listOf(ANA).isEmpty());
    }

    @Test
    void theLimitStopsNewPlayersButNotChangesToThoseAlreadyIgnored() {
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.ALL, 2);
        ignores.ignore(ANA, CAL, "Cal", IgnoreScope.ALL, 2);

        assertEquals(IgnoreService.Outcome.LIMIT, ignores.ignore(ANA, UUID.randomUUID(), "Dan", IgnoreScope.ALL, 2));
        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, BEA, "Bea", IgnoreScope.CHAT, 2));
        assertEquals(2, ignores.listOf(ANA).size());
    }

    @Test
    void theListIsSortedByNameIgnoringCase() {
        ignores.ignore(ANA, CAL, "cal", IgnoreScope.ALL, MAX);
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.ALL, MAX);

        assertEquals(List.of("Bea", "cal"), ignores.listOf(ANA).stream().map(IgnoreEntry::name).toList());
    }

    @Test
    void whoIsIgnoredSurvivesARestart() {
        ignores.ignore(ANA, BEA, "Bea", IgnoreScope.PRIVATE, MAX);
        ignores.ignore(CAL, BEA, "Bea", IgnoreScope.CHAT, MAX);

        WorldData restarted = new WorldData();
        IgnoreService reloaded = new IgnoreService(restarted);
        restarted.attach(directory, MinecraftTestSupport.ops());

        assertEquals(IgnoreScope.PRIVATE, reloaded.find(ANA, "Bea").orElseThrow().scope());
        assertEquals(IgnoreScope.CHAT, reloaded.find(CAL, "Bea").orElseThrow().scope());
    }
}
