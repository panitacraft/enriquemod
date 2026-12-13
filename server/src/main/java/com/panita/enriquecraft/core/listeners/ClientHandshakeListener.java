package com.panita.enriquecraft.core.listeners;

import com.panita.enriquecraft.core.event.CoreEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.core.network.ClientCapabilities;
import com.panita.enriquecraft.core.network.ClientVersionC2S;
import com.panita.enriquecraft.core.network.ClientVersions;
import com.panita.enriquecraft.core.network.HelloC2S;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Receives the hello and the version of players who run the client companion and forgets them when they leave.
 * The payload types themselves are registered by {@code NetworkProtocol.registerPayloads}. A client sends its version before its
 * hello, so what listens to {@link CoreEvents#CLIENT_ANNOUNCED} already knows it.
 */
public final class ClientHandshakeListener implements ModListener {

    private final ClientCapabilities capabilities;
    private final ClientVersions versions;

    public ClientHandshakeListener(ClientCapabilities capabilities, ClientVersions versions) {
        this.capabilities = capabilities;
        this.versions = versions;
    }

    @Override
    public void register() {
        ServerPlayNetworking.registerGlobalReceiver(ClientVersionC2S.TYPE,
                (message, context) -> versions.accept(context.player().getUUID(), message.version()));
        ServerPlayNetworking.registerGlobalReceiver(HelloC2S.TYPE,
                (hello, context) -> {
                    capabilities.accept(context.player().getUUID(), hello);
                    CoreEvents.CLIENT_ANNOUNCED.invoker().onClientAnnounced(context.player());
                });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            capabilities.forget(handler.getPlayer().getUUID());
            versions.forget(handler.getPlayer().getUUID());
        });
    }
}
