package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.message.UpdateNoticeView;
import com.panita.enriquecraft.core.network.ClientUpdates;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tells a player whose client companion is older than the release of the server that a newer one is out, once per connection. The
 * notice needs two things that arrive in either order: the client's hello (which comes a little after joining) and the player being
 * let in (a player on the PIN screen is not shown chat yet), so each is remembered until the other happens.
 */
public final class UpdateNotices {

    private final ChatConfig config;
    private final ClientUpdates updates;
    private final UpdateNoticeView view;
    private final Set<UUID> announced = ConcurrentHashMap.newKeySet();
    private final Set<UUID> ready = ConcurrentHashMap.newKeySet();
    private final Set<UUID> told = ConcurrentHashMap.newKeySet();

    public UpdateNotices(ChatConfig config, ClientUpdates updates, UpdateNoticeView view) {
        this.config = config;
        this.updates = updates;
        this.view = view;
    }

    public void onAnnounced(ServerPlayer player) {
        announced.add(player.getUUID());
        tell(player);
    }

    public void onReady(ServerPlayer player) {
        ready.add(player.getUUID());
        tell(player);
    }

    /** Forgets a player, so their next connection is told again. */
    public void forget(UUID player) {
        announced.remove(player);
        ready.remove(player);
        told.remove(player);
    }

    private void tell(ServerPlayer player) {
        UUID id = player.getUUID();
        if (!config.updateNotice.get() || !announced.contains(id) || !ready.contains(id) || told.contains(id)) {
            return;
        }
        updates.outdated(id).ifPresent(outdated -> {
            told.add(id);
            view.send(player, outdated);
        });
    }
}
