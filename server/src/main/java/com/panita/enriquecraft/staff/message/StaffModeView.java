package com.panita.enriquecraft.staff.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.service.StaffMode;
import net.minecraft.server.level.ServerPlayer;

/**
 * Tells a staff member whether they are in staff mode.
 */
public final class StaffModeView {

    private final Messenger messenger;

    public StaffModeView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void toggled(ServerPlayer player, StaffMode.Outcome outcome) {
        messenger.send(player, (switch (outcome) {
            case ENTERED -> Message.success(StaffMessages.Mode.ENTERED);
            case LEFT -> Message.success(StaffMessages.Mode.LEFT);
            case LEFT_HERE -> Message.warning(StaffMessages.Mode.LEFT_HERE);
            case DEAD -> Message.error(StaffMessages.Mode.DEAD);
        }).prefixed());
    }

    /** For a player who comes back still in staff mode, such as after the server stopped unexpectedly. */
    public void stillActive(ServerPlayer player) {
        messenger.send(player, Message.info(StaffMessages.Mode.STILL_ACTIVE).prefixed());
    }
}
