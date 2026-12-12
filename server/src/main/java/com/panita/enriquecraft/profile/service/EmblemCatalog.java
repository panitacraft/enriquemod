package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.profile.client.ApiEmblem;
import com.panita.enriquecraft.profile.client.EmblemListApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Emblems the Panita API described by themselves, whether or not any player holds them, which a profile cannot say: a team's emblem has
 * its image here even while the team has no players. They are asked for by id prefix, one request for all of them, and kept in memory
 * (there is no file: one request after a restart brings them back). A list the API says has not changed only renews the moment it was
 * read. A failed read keeps what was known.
 */
public final class EmblemCatalog {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmblemCatalog.class);

    /** How a read ended. */
    public sealed interface Outcome {
        /** The emblems of the prefix are different from what was known: screens that show them should be drawn again. */
        record Changed() implements Outcome {
        }

        /** The emblems are as they were, or were recent enough that the API was not asked. */
        record Unchanged() implements Outcome {
        }

        /** The API could not be asked or did not answer well; what was known is kept. The reason is for the console. */
        record Failed(String reason) implements Outcome {
        }
    }

    /** What was last read for one prefix. */
    private record Snapshot(Optional<String> etag, Instant readAt) {
    }

    private final EmblemListApi api;
    private final Supplier<String> editionId;
    private final Supplier<Instant> clock;
    private final Map<String, ApiEmblem> emblems = new ConcurrentHashMap<>();
    private final Map<String, Snapshot> snapshots = new ConcurrentHashMap<>();
    private final Set<String> running = ConcurrentHashMap.newKeySet();
    private volatile String lastProblem = "";

    public EmblemCatalog(EmblemListApi api, Supplier<String> editionId, Supplier<Instant> clock) {
        this.api = api;
        this.editionId = editionId;
        this.clock = clock;
    }

    /** The emblem with this id, if a read of a prefix that covers it brought it. */
    public Optional<ApiEmblem> find(String id) {
        return Optional.ofNullable(emblems.get(id));
    }

    /**
     * Reads the emblems whose ids start with the prefix.
     *
     * @param freshness whether an answer already known may stand; the same rule the profiles follow
     */
    public CompletableFuture<Outcome> refresh(String idPrefix, ProfileLoader.Freshness freshness) {
        Snapshot known = snapshots.get(idPrefix);
        if (freshness instanceof ProfileLoader.Freshness.AllowCached allow && known != null
                && Duration.between(known.readAt(), clock.get()).compareTo(allow.maxAge()) < 0) {
            return CompletableFuture.completedFuture(new Outcome.Unchanged());
        }
        if (!running.add(idPrefix)) {
            return CompletableFuture.completedFuture(new Outcome.Unchanged());
        }
        return api.emblems(editionId.get(), idPrefix, Optional.ofNullable(known).flatMap(Snapshot::etag))
                .<Outcome>thenApply(result -> answer(idPrefix, result))
                .exceptionally(error -> new Outcome.Failed("unexpected error ("
                        + (error.getCause() != null ? error.getCause() : error).getClass().getSimpleName() + ")"))
                .whenComplete((outcome, error) -> {
                    running.remove(idPrefix);
                    report(outcome);
                });
    }

    private Outcome answer(String idPrefix, EmblemListApi.Listing result) {
        return switch (result) {
            case EmblemListApi.Listing.Found found -> {
                snapshots.put(idPrefix, new Snapshot(found.etag(), clock.get()));
                yield replace(idPrefix, found.emblems()) ? new Outcome.Changed() : new Outcome.Unchanged();
            }
            case EmblemListApi.Listing.NotModified notModified -> {
                snapshots.computeIfPresent(idPrefix, (prefix, snapshot) -> new Snapshot(snapshot.etag(), clock.get()));
                yield new Outcome.Unchanged();
            }
            case EmblemListApi.Listing.Failed failed -> new Outcome.Failed(failed.reason());
        };
    }

    /** Puts the list in place of what was known for the prefix, which drops an emblem that was deleted on the website. */
    private synchronized boolean replace(String idPrefix, List<ApiEmblem> fresh) {
        Map<String, ApiEmblem> before = new HashMap<>();
        emblems.forEach((id, emblem) -> {
            if (id.startsWith(idPrefix)) {
                before.put(id, emblem);
            }
        });
        Map<String, ApiEmblem> after = new HashMap<>();
        fresh.stream().filter(emblem -> emblem.id().startsWith(idPrefix)).forEach(emblem -> after.put(emblem.id(), emblem));
        before.keySet().stream().filter(id -> !after.containsKey(id)).forEach(emblems::remove);
        emblems.putAll(after);
        return !before.equals(after);
    }

    /** Warns the first time a problem shows up, and again only when it is a different one; repeats go to the debug log. */
    private void report(Outcome outcome) {
        if (outcome instanceof Outcome.Failed failed) {
            if (failed.reason().equals(lastProblem)) {
                LOGGER.debug("Could not read the emblems from the Panita API: {}", failed.reason());
            } else {
                LOGGER.warn("Could not read the emblems from the Panita API: {}", failed.reason());
                lastProblem = failed.reason();
            }
        } else {
            lastProblem = "";
        }
    }
}
