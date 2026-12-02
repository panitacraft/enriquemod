package com.panita.enriquecraft.staff.listeners;

import com.panita.enriquecraft.auth.event.AuthEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.staff.service.WandReset;

/**
 * Finishes what the restoration wand started for a player who was away. It waits for the player to be let in rather than for the
 * connection, since a player on the PIN screen gets their saved game mode back when they enter it.
 */
public final class WandReturnListener implements ModListener {

    private final WandReset reset;

    public WandReturnListener(WandReset reset) {
        this.reset = reset;
    }

    @Override
    public void register() {
        AuthEvents.PLAYER_READY.register(reset::onReady);
    }
}
