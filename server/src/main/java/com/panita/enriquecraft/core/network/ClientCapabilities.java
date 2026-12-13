package com.panita.enriquecraft.core.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Knows which enhancements each connected player's client offers. Every feature that has a
 * client-side version asks {@link #supports} before using it, and falls back to the vanilla
 * behavior when the answer is no. A player who never announced anything is vanilla.
 * <p>
 * What a client announces is untrusted: only for features this server knows, and only when its protocol version is one the
 * feature still works with. A client of an older release keeps every feature whose messages did not change since its version
 * ({@link ClientFeature#since()}), so an old companion still draws the images the server describes instead of showing blanks;
 * a client of a newer version than the server is vanilla, since the server cannot know what changed.
 */
public final class ClientCapabilities {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientCapabilities.class);

    private final Map<UUID, Set<ClientFeature>> features = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> protocols = new ConcurrentHashMap<>();

    /**
     * Decides what a client may use from what it announced.
     *
     * @return the announced features this server knows and whose messages the client's version still speaks, or an empty set when
     * the client is newer than the server
     */
    static Set<ClientFeature> negotiate(int protocolVersion, List<String> featureIds) {
        Set<ClientFeature> accepted = EnumSet.noneOf(ClientFeature.class);
        if (protocolVersion > NetworkProtocol.VERSION) {
            return accepted;
        }
        featureIds.forEach(id -> ClientFeature.byId(id).filter(feature -> protocolVersion >= feature.since()).ifPresent(accepted::add));
        return accepted;
    }

    /** Records what a player's client announced, replacing anything announced before. */
    public void accept(UUID player, HelloC2S hello) {
        Set<ClientFeature> accepted = negotiate(hello.protocolVersion(), hello.featureIds());
        if (hello.protocolVersion() != NetworkProtocol.VERSION) {
            LOGGER.info("Client protocol {} does not match {}; {} gets {} of the {} features it announced",
                    hello.protocolVersion(), NetworkProtocol.VERSION, player, accepted.size(), hello.featureIds().size());
        }
        protocols.put(player, hello.protocolVersion());
        features.put(player, Collections.unmodifiableSet(accepted));
    }

    /** Forgets a player, so a later connection starts as vanilla again. */
    public void forget(UUID player) {
        features.remove(player);
        protocols.remove(player);
    }

    /** The protocol version the player's client announced, or empty when it never did (a vanilla client). */
    public OptionalInt protocolOf(UUID player) {
        Integer version = protocols.get(player);
        return version == null ? OptionalInt.empty() : OptionalInt.of(version);
    }

    public boolean supports(UUID player, ClientFeature feature) {
        return features.getOrDefault(player, Set.of()).contains(feature);
    }
}
