package com.panita.enriquecraft.staff.listeners;

import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.staff.service.PvpGuard;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/** Cancels the damage between players that the peace wand forbids. */
public final class PvpListener implements ModListener {

    private final PvpGuard guard;

    public PvpListener(PvpGuard guard) {
        this.guard = guard;
    }

    @Override
    public void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !guard.blocks(entity, source));
    }
}
