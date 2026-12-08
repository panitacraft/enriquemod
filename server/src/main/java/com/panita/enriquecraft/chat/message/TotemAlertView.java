package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

/**
 * The line that tells everyone a totem saved a player. The position is read when the line is built. Presentation only.
 */
public final class TotemAlertView {

    private final Messenger messenger;

    public TotemAlertView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void alert(ServerPlayer player, Collection<ServerPlayer> readers) {
        BlockPos position = player.blockPosition();
        Message message = Message.plain(ChatMessages.TotemAlert.MESSAGE).prefixed()
                .with("player", player.getDisplayName())
                .with("x", position.getX())
                .with("y", position.getY())
                .with("z", position.getZ())
                .with("dimension", Dimensions.displayName(player.level().dimension()));
        messenger.deliver(player.level().getServer(), readers, messenger.format(message, player));
    }
}
