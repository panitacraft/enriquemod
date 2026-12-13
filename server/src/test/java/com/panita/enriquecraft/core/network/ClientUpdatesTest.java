package com.panita.enriquecraft.core.network;

import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ClientUpdatesTest {

    private static final UUID PLAYER = UUID.randomUUID();

    private final ClientCapabilities capabilities = new ClientCapabilities();
    private final ClientVersions versions = new ClientVersions();
    private final ClientUpdates updates = new ClientUpdates(capabilities, versions, version("2.0.0"));

    private static Version version(String text) {
        try {
            return Version.parse(text);
        } catch (VersionParsingException e) {
            throw new IllegalStateException(e);
        }
    }

    private void announce(int protocol) {
        capabilities.accept(PLAYER, new HelloC2S(protocol, EnumSet.of(ClientFeature.INLINE_ART).stream().map(ClientFeature::id).toList()));
    }

    @Test
    void aVanillaClientIsNeverTold() {
        assertTrue(updates.outdated(PLAYER).isEmpty());
    }

    @Test
    void aClientWithAnOlderVersionIsTold() {
        announce(NetworkProtocol.VERSION);
        versions.accept(PLAYER, "1.8.0");

        assertEquals(Optional.of(new ClientUpdates.Outdated("1.8.0", "2.0.0")), updates.outdated(PLAYER));
    }

    @Test
    void aPatchBehindIsTold() {
        announce(NetworkProtocol.VERSION);
        versions.accept(PLAYER, "1.9.9");

        assertEquals("1.9.9", updates.outdated(PLAYER).orElseThrow().installed());
    }

    @Test
    void aClientWithTheSameOrANewerVersionIsNotTold() {
        announce(NetworkProtocol.VERSION);

        versions.accept(PLAYER, "2.0.0");
        assertTrue(updates.outdated(PLAYER).isEmpty());

        versions.accept(PLAYER, "2.1.0");
        assertTrue(updates.outdated(PLAYER).isEmpty());
    }

    @Test
    void aClientThatSaidNothingIsKnownByItsProtocol() {
        announce(18);
        assertEquals("1.7.0", updates.outdated(PLAYER).orElseThrow().installed());

        announce(19);
        assertEquals("1.8.0", updates.outdated(PLAYER).orElseThrow().installed());
    }

    @Test
    void release200SpeaksTheCurrentProtocolWithoutSayingItsVersion() {
        announce(21);

        assertEquals("2.0.0", updates.outdated(PLAYER).orElseThrow().installed());
    }

    @Test
    void aBuildInDevelopmentWithNoVersionIsNotTold() {
        announce(20);

        assertTrue(updates.outdated(PLAYER).isEmpty());
    }

    @Test
    void aTextThatIsNotAVersionIsIgnoredAndTheProtocolDecides() {
        announce(19);
        versions.accept(PLAYER, "not a version");

        assertEquals("1.8.0", updates.outdated(PLAYER).orElseThrow().installed());
    }

    @Test
    void forgettingThePlayerForgetsTheVersion() {
        announce(20);
        versions.accept(PLAYER, "1.8.0");
        assertTrue(updates.outdated(PLAYER).isPresent());

        versions.forget(PLAYER);

        assertTrue(updates.outdated(PLAYER).isEmpty());
    }
}
