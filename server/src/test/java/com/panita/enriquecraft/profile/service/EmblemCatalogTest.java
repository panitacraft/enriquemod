package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.profile.client.ApiEmblem;
import com.panita.enriquecraft.profile.client.EmblemCategory;
import com.panita.enriquecraft.profile.client.EmblemListApi;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmblemCatalogTest {

    private static final String PREFIX = "enrique6_team_";
    private static final ProfileLoader.Freshness FORCE = new ProfileLoader.Freshness.Force();
    private static final ProfileLoader.Freshness TEN_MINUTES = new ProfileLoader.Freshness.AllowCached(Duration.ofMinutes(10));

    private Instant now = Instant.parse("2026-12-12T12:00:00Z");
    private EmblemListApi.Listing answer = found("lions", "tigers");
    private final List<Optional<String>> askedWith = new ArrayList<>();
    private final List<String> askedPrefixes = new ArrayList<>();
    private final EmblemCatalog catalog = new EmblemCatalog((edition, prefix, etag) -> {
        askedPrefixes.add(edition + ":" + prefix);
        askedWith.add(etag);
        return CompletableFuture.completedFuture(answer);
    }, () -> "enriquecraft6", () -> now);

    private static ApiEmblem emblem(String id) {
        return new ApiEmblem(id, "Titulo " + id, Optional.empty(), Optional.of("https://res.cloudinary.com/x/" + id + ".png"),
                EmblemCategory.LOCAL_EMBLEM, 1, Optional.of("enriquecraft6"));
    }

    private static EmblemListApi.Listing found(String... teams) {
        return new EmblemListApi.Listing.Found(java.util.Arrays.stream(teams).map(team -> emblem(PREFIX + team)).toList(), Optional.of("\"v1\""));
    }

    @Test
    void theEmblemsOfThePrefixAreKnownAfterTheyAreRead() {
        assertInstanceOf(EmblemCatalog.Outcome.Changed.class, catalog.refresh(PREFIX, FORCE).join());

        assertEquals(Optional.of(emblem(PREFIX + "lions")), catalog.find(PREFIX + "lions"));
        assertEquals(Optional.empty(), catalog.find(PREFIX + "bears"));
        assertEquals(List.of("enriquecraft6:" + PREFIX), askedPrefixes);
    }

    @Test
    void anEmblemThatIsNotThereAnymoreIsForgotten() {
        catalog.refresh(PREFIX, FORCE).join();
        answer = found("lions");

        assertInstanceOf(EmblemCatalog.Outcome.Changed.class, catalog.refresh(PREFIX, FORCE).join());

        assertTrue(catalog.find(PREFIX + "tigers").isEmpty());
        assertTrue(catalog.find(PREFIX + "lions").isPresent());
    }

    @Test
    void theSameListIsNotAChange() {
        catalog.refresh(PREFIX, FORCE).join();

        assertInstanceOf(EmblemCatalog.Outcome.Unchanged.class, catalog.refresh(PREFIX, FORCE).join());
    }

    @Test
    void aRecentReadIsNotAskedAgainButAnOldOneIs() {
        catalog.refresh(PREFIX, TEN_MINUTES).join();
        now = now.plus(Duration.ofMinutes(9));
        catalog.refresh(PREFIX, TEN_MINUTES).join();
        now = now.plus(Duration.ofMinutes(2));
        catalog.refresh(PREFIX, TEN_MINUTES).join();

        assertEquals(2, askedPrefixes.size());
    }

    @Test
    void theTagOfTheLastListIsSentAndANotModifiedAnswerKeepsWhatWasKnown() {
        catalog.refresh(PREFIX, FORCE).join();
        answer = new EmblemListApi.Listing.NotModified();

        assertInstanceOf(EmblemCatalog.Outcome.Unchanged.class, catalog.refresh(PREFIX, FORCE).join());

        assertEquals(List.of(Optional.empty(), Optional.of("\"v1\"")), askedWith);
        assertTrue(catalog.find(PREFIX + "lions").isPresent());
    }

    @Test
    void aFailedReadKeepsWhatWasKnown() {
        catalog.refresh(PREFIX, FORCE).join();
        answer = new EmblemListApi.Listing.Failed("the API answered with status 500");

        EmblemCatalog.Outcome.Failed failed = assertInstanceOf(EmblemCatalog.Outcome.Failed.class, catalog.refresh(PREFIX, FORCE).join());

        assertEquals("the API answered with status 500", failed.reason());
        assertTrue(catalog.find(PREFIX + "lions").isPresent());
    }

    @Test
    void anotherPrefixIsNotTouchedByAReadOfThisOne() {
        catalog.refresh(PREFIX, FORCE).join();
        answer = new EmblemListApi.Listing.Found(List.of(emblem("other_a")), Optional.empty());
        catalog.refresh("other_", FORCE).join();

        assertTrue(catalog.find(PREFIX + "lions").isPresent());
        assertTrue(catalog.find("other_a").isPresent());
    }

    @Test
    void anEmblemOutsideThePrefixIsNotKept() {
        answer = new EmblemListApi.Listing.Found(List.of(emblem(PREFIX + "lions"), emblem("staff")), Optional.empty());

        catalog.refresh(PREFIX, FORCE).join();

        assertTrue(catalog.find("staff").isEmpty());
    }
}
