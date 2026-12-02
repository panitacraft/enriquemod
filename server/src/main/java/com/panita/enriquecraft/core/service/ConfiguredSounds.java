package com.panita.enriquecraft.core.service;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jspecify.annotations.Nullable;

/**
 * Plays a configured sound to one player, at their own position so they hear it at full volume wherever they are.
 */
public final class ConfiguredSounds {

    /** Half volume, for sounds that tell something (a ping, a wand) without taking over: there, but not in the way. */
    public static final float SOFT_VOLUME = 0.5f;

    private static final float VOLUME = 1.0f;
    private static final float PITCH = 1.0f;

    /** Whether the text is the id of a sound the game knows, which is what the settings accept. */
    public static boolean isValid(String id) {
        Identifier parsed = Identifier.tryParse(id);
        return parsed != null && BuiltInRegistries.SOUND_EVENT.containsKey(parsed);
    }

    /** Plays the sound to the player; a text that is not a known sound plays nothing. */
    public void play(ServerPlayer player, String id) {
        play(player, id, VOLUME);
    }

    /** Plays the sound to the player at the given volume (1 is full); a text that is not a known sound plays nothing. */
    public void play(ServerPlayer player, String id, float volume) {
        @Nullable Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) {
            return;
        }
        BuiltInRegistries.SOUND_EVENT.get(parsed).ifPresent(sound -> send(player, sound, volume));
    }

    /**
     * Plays the sound at a place, as the game plays its own: the players near it hear it, louder the closer they are. A text that is not
     * a known sound plays nothing.
     *
     * @param volume 1 is full
     */
    public void playAt(ServerLevel level, double x, double y, double z, String id, float volume) {
        @Nullable Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) {
            return;
        }
        BuiltInRegistries.SOUND_EVENT.get(parsed)
                .ifPresent(sound -> level.playSound(null, x, y, z, sound.value(), SoundSource.PLAYERS, volume, PITCH));
    }

    private static void send(ServerPlayer player, Holder<SoundEvent> sound, float volume) {
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(),
                volume, PITCH, player.getRandom().nextLong()));
    }
}
