package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.message.TotemAlertView;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Tells every player, and the console, that a totem saved someone and where, with a soft sound, as the alert of Tezzlar III did. It
 * is news about a player like a death, so ignoring the player does not hide it; players on the PIN screen receive nothing, as with
 * chat.
 */
public final class TotemAlerts {

    private final ChatConfig config;
    private final HeldPlayers held;
    private final TotemAlertView view;
    private final ConfiguredSounds sounds;

    public TotemAlerts(ChatConfig config, HeldPlayers held, TotemAlertView view, ConfiguredSounds sounds) {
        this.config = config;
        this.held = held;
        this.view = view;
        this.sounds = sounds;
    }

    public void announce(ServerPlayer player) {
        if (!config.totemAlertEnabled.get()) {
            return;
        }
        List<ServerPlayer> readers = player.level().getServer().getPlayerList().getPlayers().stream()
                .filter(reader -> !held.isHeld(reader))
                .toList();
        view.alert(player, readers);
        if (config.totemAlertPlaySound.get()) {
            readers.forEach(reader -> sounds.play(reader, config.totemAlertSound.get(), ConfiguredSounds.SOFT_VOLUME));
        }
    }
}
