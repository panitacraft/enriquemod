package com.panita.enriquecraft.chat.service;

import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.message.PrivateMessageView;
import com.panita.enriquecraft.chat.text.ChatCapability;
import com.panita.enriquecraft.chat.text.ChatTextParser;
import com.panita.enriquecraft.moderation.service.MuteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Private messages: {@code /msg}, {@code /tell} and {@code /w} go through here, and so does {@code /r}. The text is read as
 * far as the sender's permissions allow, like chat, a player who has not entered their PIN yet receives nothing, and a muted
 * player sends nothing.
 */
public final class PrivateMessages {

    private final ChatTextParser parser;
    private final ExternalEmojis externalEmojis;
    private final PrivateMessageView view;
    private final ReplyTracker replies;
    private final HeldPlayers held;
    private final MuteService mutes;
    private final PrivateMessagePings pings;
    private final IgnoreService ignores;

    public PrivateMessages(ChatTextParser parser, ExternalEmojis externalEmojis, PrivateMessageView view, ReplyTracker replies, HeldPlayers held, MuteService mutes,
                           PrivateMessagePings pings, IgnoreService ignores) {
        this.parser = parser;
        this.externalEmojis = externalEmojis;
        this.view = view;
        this.replies = replies;
        this.held = held;
        this.mutes = mutes;
        this.pings = pings;
        this.ignores = ignores;
    }

    /**
     * @param source      the sender: a player, or the console
     * @param typedTarget what they wrote to say who the message is for, such as a name or a selector
     * @param raw         what they typed as the message
     * @return how many players the message reached, as a command reports
     */
    public int send(CommandSourceStack source, Collection<ServerPlayer> targets, String typedTarget, String raw) {
        ServerPlayer sender = source.getPlayer();
        if (sender != null && mutes.blocks(sender)) {
            return 0;
        }
        List<ServerPlayer> reachable = targets.stream().filter(target -> !held.isHeld(target)).toList();
        if (reachable.isEmpty()) {
            view.notAvailable(source);
            return 0;
        }
        Set<ChatCapability> capabilities = sender == null ? EnumSet.allOf(ChatCapability.class) : ChatPermissions.capabilitiesOf(sender);
        // The emojis of Discord too, as in a channel
        Component text = externalEmojis.applyTo(parser.parse(raw, capabilities), capabilities);
        if (text.getString().isBlank()) {
            return 0;
        }
        for (ServerPlayer target : reachable) {
            // A player who ignores the sender gets nothing, and the sender is not told: it looks delivered to them
            boolean ignored = sender != null && ignores.hidesPrivate(target, sender);
            if (!ignored) {
                view.incoming(source, target, text);
                // Writing to oneself is not worth a ping
                if (sender == null || !sender.getUUID().equals(target.getUUID())) {
                    pings.ping(target);
                }
            }
            view.outgoing(source, target, text, typedTarget.equalsIgnoreCase(target.getGameProfile().name()));
            if (sender != null) {
                if (ignored) {
                    replies.wroteTo(sender.getUUID(), target.getUUID());
                } else {
                    replies.exchanged(sender.getUUID(), target.getUUID());
                }
            }
        }
        return reachable.size();
    }

    /** What was written where the command asks for the player or players, such as a name or a selector. */
    public static String typedTarget(CommandContext<CommandSourceStack> context) {
        return context.getNodes().stream()
                .filter(node -> node.getNode().getName().equals("targets"))
                .map(node -> node.getRange().get(context.getInput()))
                .findFirst()
                .orElse("");
    }

    /** {@code /r}: answers the last player the sender exchanged a message with, if they are still here. */
    public int reply(CommandSourceStack source, ServerPlayer sender, String raw) {
        @Nullable ServerPlayer target = replies.lastContactOf(sender.getUUID())
                .map(id -> sender.level().getServer().getPlayerList().getPlayer(id))
                .orElse(null);
        if (target == null) {
            view.nobodyToReplyTo(source);
            return 0;
        }
        return send(source, List.of(target), "", raw);
    }
}
