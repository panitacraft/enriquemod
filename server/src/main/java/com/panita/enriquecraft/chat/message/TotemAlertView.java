package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.chat.service.ChatHeads;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

/**
 * The line that tells everyone a totem saved a player, like the other messages about players: it starts with their head and names
 * them as the global channel names its sender (rank, emblems, name), and carries no mod prefix. The position is read when the line
 * is built. Presentation only.
 */
public final class TotemAlertView {

    private final Messenger messenger;
    private final ChatHeads heads;
    private final SenderNameView names;

    public TotemAlertView(Messenger messenger, ChatHeads heads, SenderNameView names) {
        this.messenger = messenger;
        this.heads = heads;
        this.names = names;
    }

    public void alert(ServerPlayer player, Collection<ServerPlayer> readers) {
        BlockPos position = player.blockPosition();
        Message message = Message.plain(ChatMessages.TotemAlert.MESSAGE)
                .with("player", names.tagged(player))
                .with("x", position.getX())
                .with("y", position.getY())
                .with("z", position.getZ())
                .with("dimension", Dimensions.displayName(player.level().dimension()));
        Component line = messenger.format(message, player);
        messenger.deliver(player.level().getServer(), readers,
                heads.of(player).<Component>map(head -> Component.empty().append(head).append(line)).orElse(line));
    }
}
