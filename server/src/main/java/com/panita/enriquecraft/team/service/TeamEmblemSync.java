package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.profile.service.EmblemCatalog;
import com.panita.enriquecraft.profile.service.ProfileLoader;
import com.panita.enriquecraft.team.config.TeamConfig;
import net.minecraft.server.MinecraftServer;

import java.time.Duration;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;

/**
 * Asks the Panita API for the emblems of the teams, all in one request, so a team's image is known while it has no players. It runs
 * when the server has started, when staff reload the mod, and when a screen about teams is first drawn and what is known is older than
 * {@code profile.cacheSeconds}; there is no timer. Nothing is asked when {@code link.autoFetch} is off.
 */
public final class TeamEmblemSync {

    private final EmblemCatalog catalog;
    private final TeamConfig config;
    private final IntSupplier cacheSeconds;
    private final BooleanSupplier autoFetch;

    public TeamEmblemSync(EmblemCatalog catalog, TeamConfig config, IntSupplier cacheSeconds, BooleanSupplier autoFetch) {
        this.catalog = catalog;
        this.config = config;
        this.cacheSeconds = cacheSeconds;
        this.autoFetch = autoFetch;
    }

    /** Asks the API whatever is known, for the moments staff expect fresh data. */
    public void refresh(MinecraftServer server) {
        run(server, new ProfileLoader.Freshness.Force(), Optional.empty());
    }

    /**
     * Asks the API only when what is known is older than {@code profile.cacheSeconds}.
     *
     * @param onChanged what to do, on the server thread, when the emblems turned out different, such as drawing a screen again
     */
    public void refreshIfStale(MinecraftServer server, Runnable onChanged) {
        run(server, new ProfileLoader.Freshness.AllowCached(Duration.ofSeconds(cacheSeconds.getAsInt())), Optional.of(onChanged));
    }

    private void run(MinecraftServer server, ProfileLoader.Freshness freshness, Optional<Runnable> onChanged) {
        if (!autoFetch.getAsBoolean()) {
            return;
        }
        catalog.refresh(config.emblemPrefix.get(), freshness).thenAccept(outcome -> {
            if (outcome instanceof EmblemCatalog.Outcome.Changed) {
                onChanged.ifPresent(server::execute);
            }
        });
    }
}
