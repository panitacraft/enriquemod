package com.panita.enriquecraft.core.service;

import com.panita.enriquecraft.core.network.ClientCapabilities;
import com.panita.enriquecraft.core.network.ClientFeature;
import com.panita.enriquecraft.core.network.CopyTextS2C;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Puts a text in the clipboard of a player whose client companion offers it. Any other client cannot be reached, so the caller shows
 * the text as a line the player clicks to copy.
 */
public final class ClipboardCopier {

    private final ClientCapabilities capabilities;

    public ClipboardCopier(ClientCapabilities capabilities) {
        this.capabilities = capabilities;
    }

    /**
     * @return whether the client was asked to copy the text; false when the player has no such client or the text is too long
     */
    public boolean copy(ServerPlayer player, String text) {
        if (text.length() > CopyTextS2C.MAX_LENGTH || !capabilities.supports(player.getUUID(), ClientFeature.CLIPBOARD)
                || !ServerPlayNetworking.canSend(player, CopyTextS2C.TYPE)) {
            return false;
        }
        ServerPlayNetworking.send(player, new CopyTextS2C(text));
        return true;
    }
}
