package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.service.TickCooldown;
import net.minecraft.server.level.ServerPlayer;

/**
 * Plays a soft sound to the player who receives a private message, at most once in the time of the setting: the messages after the first
 * are delivered all the same, only without the sound. Server thread only.
 */
public final class PrivateMessagePings {

    private final ChatConfig config;
    private final ConfiguredSounds sounds;
    private final PingSounds pingSounds;
    private final TickCooldown cooldown = new TickCooldown();

    public PrivateMessagePings(ChatConfig config, ConfiguredSounds sounds, PingSounds pingSounds) {
        this.config = config;
        this.sounds = sounds;
        this.pingSounds = pingSounds;
    }

    public void ping(ServerPlayer receiver) {
        if (!config.privateMessagePlaySound.get() || !pingSounds.wants(receiver)) {
            return;
        }
        long tick = receiver.level().getServer().getTickCount();
        if (cooldown.tryUseSeconds(receiver.getUUID(), tick, config.privateMessageCooldownSeconds.get())) {
            sounds.play(receiver, config.privateMessageSound.get(), ConfiguredSounds.SOFT_VOLUME);
        }
    }
}
