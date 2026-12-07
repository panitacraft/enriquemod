package com.panita.enriquecraft.chat.listeners;

import com.panita.enriquecraft.chat.service.TotemAlerts;
import com.panita.enriquecraft.core.event.CoreEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;

/**
 * Tells everyone when a totem saves a player.
 */
public final class TotemAlertListener implements ModListener {

    private final TotemAlerts alerts;

    public TotemAlertListener(TotemAlerts alerts) {
        this.alerts = alerts;
    }

    @Override
    public void register() {
        CoreEvents.TOTEM_USED.register(alerts::announce);
    }
}
