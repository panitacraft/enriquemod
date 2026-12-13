package com.panita.enriquecraft.chat.listeners;

import com.panita.enriquecraft.auth.event.AuthEvents;
import com.panita.enriquecraft.chat.service.UpdateNotices;
import com.panita.enriquecraft.core.event.CoreEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/**
 * Hands the two moments the notice about an outdated client companion waits for to {@link UpdateNotices}.
 */
public final class UpdateNoticeListener implements ModListener {

    private final UpdateNotices notices;

    public UpdateNoticeListener(UpdateNotices notices) {
        this.notices = notices;
    }

    @Override
    public void register() {
        CoreEvents.CLIENT_ANNOUNCED.register(notices::onAnnounced);
        AuthEvents.PLAYER_READY.register(notices::onReady);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> notices.forget(handler.getPlayer().getUUID()));
    }
}
