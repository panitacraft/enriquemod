package com.panita.enriquecraft.core.network;

import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * Tells whether a player's client companion is older than the release this server runs, which is the release the player should
 * have. Releases that say their version ({@link ClientVersions}) are compared with it; the older ones, which only announced their
 * protocol version, are told apart by that number, which is the best the server can know about them.
 */
public final class ClientUpdates {

    /**
     * The newest release that speaks each protocol version, for clients that did not say their version. Several releases spoke the
     * same version (1.2.0 to 1.7.0 all spoke 18, and 2.0.0 spoke 21 without sending its version), so a client of one of the older ones is shown the newest of the group: those releases
     * never sent their version, and the server cannot know it. Versions not listed are builds in development, which never get a notice.
     */
    private static final Map<Integer, String> LEGACY = Map.of(17, "1.1.0", 18, "1.7.0", 19, "1.8.0", 21, "2.0.0");

    private final ClientCapabilities capabilities;
    private final ClientVersions versions;
    private final Version latest;

    public ClientUpdates(ClientCapabilities capabilities, ClientVersions versions, Version latest) {
        this.capabilities = capabilities;
        this.versions = versions;
        this.latest = latest;
    }

    /**
     * What a player's client has and what the server has, as text, when the client is older. Empty for a vanilla client, for one that
     * is up to date or newer, and for one whose version cannot be told.
     */
    public Optional<Outdated> outdated(UUID player) {
        OptionalInt protocol = capabilities.protocolOf(player);
        if (protocol.isEmpty()) {
            return Optional.empty();
        }
        Optional<SemanticVersion> installed = versions.of(player);
        if (installed.isPresent()) {
            return installed.get().compareTo(latest) < 0
                    ? Optional.of(new Outdated(installed.get().getFriendlyString(), latest.getFriendlyString()))
                    : Optional.empty();
        }
        return Optional.ofNullable(LEGACY.get(protocol.getAsInt())).map(label -> new Outdated(label, latest.getFriendlyString()));
    }

    /** An outdated client: what it has installed and what it should have. */
    public record Outdated(String installed, String latest) {
    }
}
