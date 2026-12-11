package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.chat.data.IgnoreSource;
import com.panita.enriquecraft.core.framework.data.WorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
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

    private static IgnoreEntry minecraft(UUID target, String name, IgnoreScope scope) {
        return IgnoreEntry.of(Optional.of(target), name, Optional.empty(), IgnoreSource.MINECRAFT, scope);
    }

    @Test
    void nobodyIsIgnoredAtFirst() {
        assertTrue(ignores.listOf(ANA).isEmpty());
        assertEquals(Optional.empty(), ignores.find(ANA, "Bea"));
    }

    @Test
    void ignoringAddsTheEntryWithTheChosenScope() {
        assertEquals(IgnoreService.Outcome.ADDED, ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.CHAT), MAX));

        IgnoreEntry entry = ignores.find(ANA, "bea").orElseThrow();
        assertEquals(Optional.of(BEA), entry.target());
        assertTrue(entry.chat());
        assertFalse(entry.privateMessages());
        assertEquals(IgnoreScope.CHAT, entry.scope());
    }

    @Test
    void ignoringAgainChangesWhatIsIgnoredInsteadOfAddingASecondEntry() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.CHAT), MAX);

        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.PRIVATE), MAX));

        assertEquals(1, ignores.listOf(ANA).size());
        assertEquals(IgnoreScope.PRIVATE, ignores.listOf(ANA).get(0).scope());
    }

    @Test
    void theScopeRoundTripsThroughTheEntry() {
        for (IgnoreScope scope : IgnoreScope.values()) {
            assertEquals(scope, minecraft(BEA, "Bea", scope).scope());
        }
        assertTrue(IgnoreScope.ALL.coversChat() && IgnoreScope.ALL.coversPrivate());
        assertTrue(IgnoreScope.CHAT.coversChat() && !IgnoreScope.CHAT.coversPrivate());
        assertTrue(!IgnoreScope.PRIVATE.coversChat() && IgnoreScope.PRIVATE.coversPrivate());
    }

    @Test
    void eachPlayerHasTheirOwnList() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL), MAX);

        assertTrue(ignores.listOf(CAL).isEmpty());
        assertEquals(1, ignores.listOf(ANA).size());
    }

    @Test
    void removingStopsIgnoringAndReportsWhetherThereWasAnEntry() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL), MAX);

        assertTrue(ignores.unignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL)));
        assertFalse(ignores.unignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL)));
        assertTrue(ignores.listOf(ANA).isEmpty());
    }

    @Test
    void theLimitStopsNewPlayersButNotChangesToThoseAlreadyIgnored() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL), 2);
        ignores.ignore(ANA, minecraft(CAL, "Cal", IgnoreScope.ALL), 2);

        assertEquals(IgnoreService.Outcome.LIMIT, ignores.ignore(ANA, minecraft(UUID.randomUUID(), "Dan", IgnoreScope.ALL), 2));
        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.CHAT), 2));
        assertEquals(2, ignores.listOf(ANA).size());
    }

    @Test
    void theListIsSortedByNameIgnoringCase() {
        ignores.ignore(ANA, minecraft(CAL, "cal", IgnoreScope.ALL), MAX);
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL), MAX);

        assertEquals(List.of("Bea", "cal"), ignores.listOf(ANA).stream().map(IgnoreEntry::name).toList());
    }

    @Test
    void whoIsIgnoredSurvivesARestart() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.PRIVATE), MAX);
        ignores.ignore(CAL, minecraft(BEA, "Bea", IgnoreScope.CHAT), MAX);

        WorldData restarted = new WorldData();
        IgnoreService reloaded = new IgnoreService(restarted);
        restarted.attach(directory, MinecraftTestSupport.ops());

        assertEquals(IgnoreScope.PRIVATE, reloaded.find(ANA, "Bea").orElseThrow().scope());
        assertEquals(IgnoreScope.CHAT, reloaded.find(CAL, "Bea").orElseThrow().scope());
    }

    @Test
    void anEntryOfAnEarlierVersionIsOneOfTheGameOnly() {
        CompoundTag old = new CompoundTag();
        old.putString("target", BEA.toString());
        old.putString("name", "Bea");
        old.putBoolean("chat", true);
        old.putBoolean("privateMessages", false);

        IgnoreEntry entry = IgnoreEntry.CODEC.parse(NbtOps.INSTANCE, old).getOrThrow();

        assertEquals(Optional.of(BEA), entry.target());
        assertEquals(IgnoreSource.MINECRAFT, entry.source());
        assertEquals(Optional.empty(), entry.discordId());
        assertEquals(IgnoreScope.CHAT, entry.scope());
    }

    @Test
    void anEntryRoundTripsWithBothAccounts() {
        IgnoreEntry entry = IgnoreEntry.of(Optional.of(BEA), "Bea", Optional.of("1234"), IgnoreSource.GLOBAL, IgnoreScope.ALL);

        IgnoreEntry read = IgnoreEntry.CODEC.parse(NbtOps.INSTANCE, IgnoreEntry.CODEC.encodeStart(NbtOps.INSTANCE, entry).getOrThrow()).getOrThrow();

        assertEquals(entry, read);
        assertEquals(IgnoreSource.GLOBAL, read.source());
    }

    @Test
    void discordHasNoPrivateMessagesSoOnlyChatIsIgnoredThere() {
        IgnoreEntry entry = IgnoreEntry.of(Optional.empty(), "Bea", Optional.of("1234"), IgnoreSource.DISCORD, IgnoreScope.PRIVATE);

        assertTrue(entry.discord() && !entry.minecraft());
        assertTrue(entry.chat() && !entry.privateMessages());
        assertEquals(IgnoreSource.DISCORD, entry.source());
    }

    @Test
    void aPlayerWhoIsAwayCanBeIgnoredFromDiscordWithoutAnIdInTheGame() {
        IgnoreEntry entry = IgnoreEntry.of(Optional.empty(), "Bea", Optional.of("1234"), IgnoreSource.DISCORD, IgnoreScope.ALL);

        assertEquals(IgnoreService.Outcome.ADDED, ignores.ignore(ANA, entry, MAX));

        assertEquals(Optional.of("1234"), ignores.find(ANA, "bea").orElseThrow().discordId());
    }

    @Test
    void ignoringTheSamePersonAnotherWayReplacesTheEntryWhateverIdentifiesThem() {
        ignores.ignore(ANA, minecraft(BEA, "Bea", IgnoreScope.ALL), MAX);

        IgnoreEntry both = IgnoreEntry.of(Optional.of(BEA), "Bea", Optional.of("1234"), IgnoreSource.GLOBAL, IgnoreScope.ALL);
        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, both, MAX));
        IgnoreEntry discordOnly = IgnoreEntry.of(Optional.empty(), "Renamed", Optional.of("1234"), IgnoreSource.DISCORD, IgnoreScope.ALL);
        assertEquals(IgnoreService.Outcome.UPDATED, ignores.ignore(ANA, discordOnly, MAX));

        assertEquals(1, ignores.listOf(ANA).size());
        assertEquals(IgnoreSource.DISCORD, ignores.listOf(ANA).get(0).source());
    }

    @Test
    void removingAPersonIgnoredFromDiscordWorks() {
        IgnoreEntry entry = IgnoreEntry.of(Optional.empty(), "Bea", Optional.of("1234"), IgnoreSource.DISCORD, IgnoreScope.ALL);
        ignores.ignore(ANA, entry, MAX);

        assertTrue(ignores.unignore(ANA, ignores.find(ANA, "Bea").orElseThrow()));
        assertTrue(ignores.listOf(ANA).isEmpty());
    }
}
