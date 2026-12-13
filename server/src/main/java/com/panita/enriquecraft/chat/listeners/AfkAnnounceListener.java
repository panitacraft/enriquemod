package com.panita.enriquecraft.chat.listeners;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.event.ChatEvents;
import com.panita.enriquecraft.chat.message.AfkView;
import com.panita.enriquecraft.core.framework.listener.ModListener;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Tells everyone in chat when a player becomes AFK or comes back, whether the timeout or the command changed it. Players on the PIN
 * screen receive nothing, as with chat.
 */
public final class AfkAnnounceListener implements ModListener {

    private final ChatConfig config;
    private final HeldPlayers held;
    private final AfkView view;

    public AfkAnnounceListener(ChatConfig config, HeldPlayers held, AfkView view) {
        this.config = config;
        this.held = held;
        this.view = view;
    }

    @Override
    public void register() {
        ChatEvents.AFK.register(this::announce);
    }

    private void announce(ServerPlayer player, boolean afk) {
        if (!(afk ? config.afkAnnounceAway : config.afkAnnounceBack).get()) {
            return;
        }
        List<ServerPlayer> readers = player.level().getServer().getPlayerList().getPlayers().stream()
                .filter(reader -> !held.isHeld(reader))
                .toList();
        view.announce(player, afk, readers);
    }
}
