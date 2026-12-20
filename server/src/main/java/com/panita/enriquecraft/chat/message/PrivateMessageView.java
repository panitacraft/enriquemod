package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Builds and sends private messages and reports about them. Presentation only.
 */
public final class PrivateMessageView {

    private final Messenger messenger;
    private final SenderNameView names;

    private final InlineArts arts;

    public PrivateMessageView(Messenger messenger, SenderNameView names, InlineArts arts) {
        this.messenger = messenger;
        this.names = names;
        this.arts = arts;
    }

    /** What the one who receives the message sees; the sender can be the console. */
    public void incoming(CommandSourceStack source, ServerPlayer target, Component text) {
        Component sender = source.getPlayer() == null ? Component.literal(source.getTextName()) : names.tagged(source.getPlayer());
        Component line = messenger.format(Message.plain(ChatMessages.Format.PRIVATE_INCOMING).with("sender", sender).with("message", text), target);
        // The pictures in it (emojis, emblems) are only drawn by a client that was told where they are
        arts.announce(List.of(target), line);
        messenger.deliver(List.of(target), line);
    }

    /**
     * What the one who writes the message sees. The name of the player they wrote to is the one they used: the real name when
     * they addressed them by it, the nickname otherwise.
     *
     * @param byRealName whether the sender addressed the player by their real name
     */
    public void outgoing(CommandSourceStack source, ServerPlayer target, Component text, boolean byRealName) {
        Component name = names.tagged(target, byRealName ? names.ofRealName(target) : names.of(target));
        if (source.getPlayer() != null) {
            arts.announce(List.of(source.getPlayer()), Component.empty().append(name).append(text));
        }
        // Placeholders are resolved for the target, since the line is about them (the sender is not necessarily a player).
        messenger.send(source, Message.plain(ChatMessages.Format.PRIVATE_OUTGOING).with("target", name).with("message", text), target);
    }

    public void notAvailable(CommandSourceStack source) {
        messenger.send(source, Message.error(ChatMessages.Private.NOT_AVAILABLE).prefixed());
    }

    public void nobodyToReplyTo(CommandSourceStack source) {
        messenger.send(source, Message.warning(ChatMessages.Private.NOBODY_TO_REPLY_TO).prefixed());
    }
}
