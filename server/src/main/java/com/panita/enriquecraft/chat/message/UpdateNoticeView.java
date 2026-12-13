package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.network.ClientUpdates;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * The notice that a newer release of the client companion is out.
 */
public final class UpdateNoticeView {

    private final Messenger messenger;

    public UpdateNoticeView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void send(ServerPlayer player, ClientUpdates.Outdated outdated) {
        messenger.deliver(List.of(player), messenger.format(Message.plain(ChatMessages.UpdateNotice.TEXT)
                .with("installed", outdated.installed()).with("latest", outdated.latest()), player));
    }
}
