package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

/**
 * The lines about a player who becomes AFK or comes back, with the player named as the global channel names its sender. Presentation
 * only.
 */
public final class AfkView {

    private final Messenger messenger;
    private final SenderNameView names;

    public AfkView(Messenger messenger, SenderNameView names) {
        this.messenger = messenger;
        this.names = names;
    }

    /** Tells every reader, and the console, that the player is AFK or is back. */
    public void announce(ServerPlayer player, boolean afk, Collection<ServerPlayer> readers) {
        Component line = messenger.format(Message.plain(afk ? ChatMessages.Afk.ON : ChatMessages.Afk.OFF)
                .with("player", names.tagged(player)), player);
        messenger.deliver(player.level().getServer(), readers, line);
    }

    public void unavailable(ServerPlayer player) {
        messenger.send(player, Message.error(ChatMessages.Afk.UNAVAILABLE).prefixed());
    }
}
