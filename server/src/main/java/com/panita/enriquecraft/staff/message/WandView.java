package com.panita.enriquecraft.staff.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Tells a staff member what their wand did. Muting and freeing report through the voice chat commands themselves.
 */
public final class WandView {

    private final Messenger messenger;

    public WandView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void teleported(ServerPlayer staff, String player, int x, int y, int z, String dimension) {
        messenger.send(staff, Message.success(StaffMessages.Wands.TELEPORTED).prefixed()
                .with("player", player).with("x", x).with("y", y).with("z", z).with("dimension", dimension));
    }

    public void dimensionUnavailable(ServerPlayer staff, String dimension) {
        messenger.send(staff, Message.error(StaffMessages.Wands.DIMENSION_UNAVAILABLE).prefixed().with("dimension", dimension));
    }

    public void botTarget(ServerPlayer staff) {
        messenger.send(staff, Message.error(StaffMessages.Wands.BOT_TARGET).prefixed());
    }
}
