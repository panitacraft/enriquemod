package com.panita.enriquecraft.staff.listeners;

import com.panita.enriquecraft.auth.event.AuthEvents;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.staff.message.StaffModeView;
import com.panita.enriquecraft.staff.service.StaffMode;

/**
 * Reminds a staff member who joins in staff mode that their own things are put away.
 */
public final class StaffModeListener implements ModListener {

    private final StaffMode mode;
    private final StaffModeView view;

    public StaffModeListener(StaffMode mode, StaffModeView view) {
        this.mode = mode;
        this.view = view;
    }

    @Override
    public void register() {
        AuthEvents.PLAYER_READY.register(player -> {
            if (mode.isActive(player)) {
                view.stillActive(player);
            }
        });
    }
}
