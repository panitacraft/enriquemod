package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.service.BotPlayers;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.service.TickCooldown;
import com.panita.enriquecraft.moderation.service.VoiceChatService;
import com.panita.enriquecraft.staff.config.StaffConfig;
import com.panita.enriquecraft.staff.data.Dimensions;
import com.panita.enriquecraft.staff.message.WandView;
import com.panita.enriquecraft.core.framework.permission.Permissions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

/**
 * What happens when a staff member hits a player with a wand. Only a real wand in the hand of someone with the permission does
 * anything; in any other hand it is an ordinary item, and a hit with it is an ordinary hit.
 * <p>
 * The voice, game mode and peace wands toggle: the effect is the opposite of what the player has now. What a player has is what the
 * wands recorded ({@link WandEffects}), except for the game mode, which is read from the player.
 */
public final class WandService {

    /** Who may use a wand. LuckPerms decides; without it, game masters, who are the ones who may take a wand from the menu. */
    static final String PERMISSION = "enriquecraft.staff.wand";
    private static final PermissionLevel FALLBACK = PermissionLevel.GAMEMASTERS;
    private static final double BLOCK_CENTER = 0.5;

    private final StaffConfig config;
    private final VoiceChatService voiceChat;
    private final WandView view;
    private final ConfiguredSounds sounds;
    private final WandEffects effects;
    private final WandReset reset;
    private final TickCooldown cooldown = new TickCooldown();

    public WandService(StaffConfig config, VoiceChatService voiceChat, WandView view, ConfiguredSounds sounds, WandEffects effects,
                       WandReset reset) {
        this.config = config;
        this.voiceChat = voiceChat;
        this.view = view;
        this.sounds = sounds;
        this.effects = effects;
        this.reset = reset;
    }

    /**
     * Uses the wand the attacker holds on the target, if they hold one and may.
     *
     * @return whether it was a wand use; the hit must then not hurt
     */
    public boolean use(ServerPlayer attacker, ServerPlayer target) {
        Optional<StaffWand> wand = WandItems.wandOf(attacker.getMainHandItem());
        // A spectator cannot attack, and the attack event comes before the game checks that
        if (wand.isEmpty() || attacker.isSpectator() || !mayUse(attacker)) {
            return false;
        }
        if (BotPlayers.is(target)) {
            view.botTarget(attacker);
            return true;
        }
        long tick = attacker.level().getServer().getTickCount();
        if (cooldown.tryUseSeconds(attacker.getUUID(), tick, config.wandCooldownSeconds.get())) {
            run(wand.get(), attacker, target);
        }
        return true;
    }

    private void run(StaffWand wand, ServerPlayer attacker, ServerPlayer target) {
        // Where the player was hit, which the teleport wand leaves behind
        ServerLevel level = target.level();
        Vec3 spot = target.position();
        Optional<WandOutcome> outcome = switch (wand) {
            case VOICE -> toggleVoice(attacker, target);
            case GAME_MODE -> toggleGameMode(attacker, target);
            case PVP -> togglePvp(attacker, target);
            case RESET -> reset.run(attacker);
            case TELEPORT -> teleport(attacker, target);
        };
        if (outcome.isPresent() && config.wandPlaySound.get()) {
            sounds.playAt(level, spot.x, spot.y, spot.z, soundOf(outcome.get()), ConfiguredSounds.SOFT_VOLUME);
        }
    }

    private Optional<WandOutcome> toggleVoice(ServerPlayer attacker, ServerPlayer target) {
        UUID id = target.getUUID();
        String name = target.getGameProfile().name();
        boolean muted = effects.isMuted(id);
        // Quietly: the staff member and the player are told by the wand, not by the feedback of a command
        int sent = muted ? voiceChat.unmuteQuietly(attacker.createCommandSourceStack(), name)
                : voiceChat.muteQuietly(attacker.createCommandSourceStack(), name);
        if (sent == 0) {
            return Optional.empty();
        }
        effects.setMuted(id, name, !muted);
        view.voiceChanged(attacker, name, !muted);
        view.voiceChangedForPlayer(target, !muted);
        return Optional.of(muted ? WandOutcome.UNMUTED : WandOutcome.MUTED);
    }

    private Optional<WandOutcome> toggleGameMode(ServerPlayer attacker, ServerPlayer target) {
        String name = target.getGameProfile().name();
        GameType current = target.gameMode();
        Optional<GameType> next = GameModeToggle.next(current);
        if (next.isEmpty()) {
            view.gameModeUnchanged(attacker, name, current);
            return Optional.empty();
        }
        target.setGameMode(next.get());
        effects.setAdventure(target.getUUID(), name, next.get() == GameType.ADVENTURE);
        view.gameModeChanged(attacker, name, next.get());
        view.gameModeChangedForPlayer(target, next.get());
        return Optional.of(next.get() == GameType.ADVENTURE ? WandOutcome.ADVENTURE : WandOutcome.SURVIVAL);
    }

    private Optional<WandOutcome> togglePvp(ServerPlayer attacker, ServerPlayer target) {
        String name = target.getGameProfile().name();
        boolean disabled = !effects.isNoPvp(target.getUUID());
        effects.setNoPvp(target.getUUID(), name, disabled);
        view.pvpChanged(attacker, name, disabled);
        view.pvpChangedForPlayer(target, disabled);
        return Optional.of(disabled ? WandOutcome.PVP_OFF : WandOutcome.PVP_ON);
    }

    private Optional<WandOutcome> teleport(ServerPlayer attacker, ServerPlayer target) {
        String dimensionId = config.wandTeleportDimension.get();
        Identifier id = Identifier.tryParse(dimensionId);
        ResourceKey<Level> dimension = id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
        int x = config.wandTeleportX.get();
        int y = config.wandTeleportY.get();
        int z = config.wandTeleportZ.get();
        if (dimension == null || Teleporter.teleport(target, dimension, x + BLOCK_CENTER, y, z + BLOCK_CENTER,
                target.getYRot(), target.getXRot()) == Teleporter.Result.DIMENSION_UNAVAILABLE) {
            view.dimensionUnavailable(attacker, dimensionId);
            return Optional.empty();
        }
        view.teleported(attacker, target.getGameProfile().name(), x, y, z, Dimensions.displayName(dimension));
        view.teleportedForPlayer(target);
        return Optional.of(WandOutcome.TELEPORTED);
    }

    private String soundOf(WandOutcome outcome) {
        return switch (outcome) {
            case MUTED -> config.wandSoundMute.get();
            case UNMUTED -> config.wandSoundUnmute.get();
            case ADVENTURE -> config.wandSoundAdventure.get();
            case SURVIVAL -> config.wandSoundSurvival.get();
            case PVP_OFF -> config.wandSoundPvpOff.get();
            case PVP_ON -> config.wandSoundPvpOn.get();
            case TELEPORTED -> config.wandSoundTeleport.get();
            case RESET -> config.wandSoundReset.get();
        };
    }

    private static boolean mayUse(ServerPlayer player) {
        return Permissions.check(player.createCommandSourceStack(), PERMISSION, FALLBACK);
    }
}
