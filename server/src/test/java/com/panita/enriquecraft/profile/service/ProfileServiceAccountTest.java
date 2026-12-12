package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.core.framework.config.ConfigManager;
import com.panita.enriquecraft.link.client.LinkedPlayer;
import com.panita.enriquecraft.link.data.LinkedSnapshot;
import com.panita.enriquecraft.link.service.LinkedPlayers;
import com.panita.enriquecraft.profile.client.ApiEmblem;
import com.panita.enriquecraft.profile.client.EmblemCategory;
import com.panita.enriquecraft.profile.client.EmblemListApi;
import com.panita.enriquecraft.profile.client.ModProfile;
import com.panita.enriquecraft.profile.config.ProfileConfig;
import com.panita.enriquecraft.profile.data.CachedProfiles;
import com.panita.enriquecraft.profile.data.EmblemSelections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The emblems of a linked player found by name, which is all a Discord message says of its author. */
class ProfileServiceAccountTest {

    private static final Instant NOW = Instant.parse("2026-11-12T10:00:00Z");

    @TempDir
    Path directory;

    private final AtomicReference<CachedProfiles> cached = new AtomicReference<>(CachedProfiles.EMPTY);
    private final AtomicReference<EmblemSelections> selections = new AtomicReference<>(EmblemSelections.EMPTY);
    private ProfileCache cache;
    private ProfileService service;
    private EmblemListApi.Listing listing = new EmblemListApi.Listing.Failed("not asked");
    private EmblemCatalog catalog;

    private static ApiEmblem emblem(String id, int position) {
        return new ApiEmblem(id, "Titulo " + id, Optional.empty(), Optional.empty(), EmblemCategory.EMBLEM, position, Optional.of("enriquecraft6"));
    }

    @BeforeEach
    void bind() {
        ProfileConfig config = new ConfigManager(directory).bind("profile", ProfileConfig.class);
        cache = new ProfileCache(() -> NOW, cached::get, cached::set);
        LinkedSnapshot linked = new LinkedSnapshot(List.of(new LinkedPlayer(7, "Alex", Optional.empty(), "111")), Optional.empty());
        catalog = new EmblemCatalog((edition, prefix, etag) -> CompletableFuture.completedFuture(listing), () -> "enriquecraft6", () -> NOW);
        service = new ProfileService(cache, new EmblemResolver(config), catalog, new LinkedPlayers(() -> linked), selections::get, selections::set,
                () -> NOW, config.prankCooldownSeconds::get);
    }

    private static List<String> ids(List<EmblemView> views) {
        return views.stream().map(EmblemView::id).toList();
    }

    @Test
    void aLinkedPlayerHasTheEmblemsAndThePrankTheyChoseWhetherOrNotTheyAreOnline() {
        cache.put(UUID.randomUUID(), new ModProfile(7, Optional.of("Alex"), "alex", Optional.empty(), List.of(emblem("a", 1), emblem("b", 2), emblem("c", 3))));
        selections.set(EmblemSelections.EMPTY.with(7, List.of("c", "a")).withPrank(7, "enrique6_prank_2", NOW));

        PlayerEmblems emblems = service.emblemsOf("aLEX");

        assertEquals("enrique6_prank_2", emblems.prank().id());
        assertEquals(List.of("c", "a"), ids(emblems.chosen()));
        assertEquals(List.of("c", "a", "no_emblem"), ids(emblems.slots()));
    }

    @Test
    void anEmblemIsFoundWithTheFirstOfTheGivenPlayersWhoHoldsItAndAsTextWhenNoneDoes() {
        ApiEmblem team = new ApiEmblem("enrique6_team_lions", "Los Leones", Optional.of("Cazan"), Optional.of("https://res.cloudinary.com/x/lions.png"),
                EmblemCategory.LOCAL_EMBLEM, 1, Optional.of("enriquecraft6"));
        cache.put(UUID.randomUUID(), new ModProfile(7, Optional.of("Alex"), "alex", Optional.empty(), List.of(team)));

        EmblemView held = service.emblemHeldBy(List.of("Nadie", "alex"), "enrique6_team_lions", "Leones", Optional.empty());
        EmblemView text = service.emblemHeldBy(List.of("Nadie"), "enrique6_team_lions", "Leones", Optional.of("Cazan"));

        assertEquals(Optional.of("https://res.cloudinary.com/x/lions.png"), held.iconUrl());
        assertEquals("Los Leones", held.title());
        assertEquals(Optional.empty(), text.iconUrl());
        assertEquals("Leones", text.title());
    }

    @Test
    void thePrankLevelOfAnIdIsFoundAndAnUnknownOneIsTheFirst() {
        assertEquals("enrique6_prank_2", service.prankLevel("enrique6_prank_2").id());
        assertEquals("enrique6_prank_0", service.prankLevel("hero").id());
    }

    @Test
    void thereAreNoTeamsUntilAModuleSaysHowToFindThem() {
        assertEquals(Optional.empty(), service.teams().teamOf("Alex"));

        service.useTeams(new TeamDirectory() {
            @Override
            public Optional<Badge> teamOf(String playerName) {
                return Optional.of(new Badge("lions", "Leones", 0xFF8800, service.prankLevel("enrique6_prank_0")));
            }

            @Override
            public void open(net.minecraft.server.level.ServerPlayer viewer, String teamId, com.panita.enriquecraft.core.ui.UiMenu back) {
            }
        });

        assertEquals("lions", service.teams().teamOf("Alex").orElseThrow().id());
    }

    @Test
    void aLinkedPlayerTheApiHasToldNothingOfHasTheirPrankAndEmptyPlaces() {
        selections.set(EmblemSelections.EMPTY.withPrank(7, "enrique6_prank_1", NOW));

        PlayerEmblems emblems = service.emblemsOf("Alex");

        assertEquals("enrique6_prank_1", emblems.prank().id());
        assertEquals(List.of(), emblems.chosen());
        assertEquals(3, emblems.slots().size());
    }

    @Test
    void aNameNotOnTheListHasTheFirstPrankAndThreeEmptyPlaces() {
        PlayerEmblems emblems = service.emblemsOf("Stranger");

        assertEquals("enrique6_prank_0", emblems.prank().id());
        assertEquals(List.of(), emblems.chosen());
        assertEquals(3, emblems.slots().size());
    }

    @Test
    void anotherAccountsEmblemsAreNeverShown() {
        cache.put(UUID.randomUUID(), new ModProfile(99, Optional.of("Sam"), "sam", Optional.empty(), List.of(emblem("secret", 1))));

        assertEquals(List.of(), ids(service.emblemsOf("Alex").chosen()));
    }

    @Test
    void anEmblemNobodyHoldsHasItsImageFromTheCatalog() {
        ApiEmblem lions = new ApiEmblem("enrique6_team_lions", "Leones", Optional.of("Cazan"), Optional.of("https://res.cloudinary.com/x/lions.png"),
                EmblemCategory.LOCAL_EMBLEM, 1, Optional.of("enriquecraft6"));
        listing = new EmblemListApi.Listing.Found(List.of(lions), Optional.empty());
        catalog.refresh("enrique6_team_", new ProfileLoader.Freshness.Force()).join();

        EmblemView empty = service.emblemHeldBy(List.of(), "enrique6_team_lions", "Otro titulo", Optional.empty());

        assertEquals(Optional.of("https://res.cloudinary.com/x/lions.png"), empty.iconUrl());
        assertEquals("Leones", empty.title());
    }
}
