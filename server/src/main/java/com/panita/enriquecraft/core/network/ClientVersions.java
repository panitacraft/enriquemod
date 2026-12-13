package com.panita.enriquecraft.core.network;

import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.VersionParsingException;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers which release of the client companion each player has installed, when their client said so ({@link ClientVersionC2S}).
 * Releases from before that message existed never say, and neither does a vanilla client. What a client sends is untrusted: a text
 * that is not a semantic version is ignored, and the version is only ever compared with the server's own.
 */
public final class ClientVersions {

    private final Map<UUID, SemanticVersion> versions = new ConcurrentHashMap<>();

    /** Records what a player's client said; a text that is not a version leaves the player as one who did not say. */
    public void accept(UUID player, String text) {
        try {
            versions.put(player, SemanticVersion.parse(text));
        } catch (VersionParsingException e) {
            versions.remove(player);
        }
    }

    /** Forgets a player, so a later connection starts without a version. */
    public void forget(UUID player) {
        versions.remove(player);
    }

    public Optional<SemanticVersion> of(UUID player) {
        return Optional.ofNullable(versions.get(player));
    }
}
