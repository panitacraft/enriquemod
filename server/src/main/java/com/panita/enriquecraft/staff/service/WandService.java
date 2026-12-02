package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.service.BotPlayers;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.service.TickCooldown;
import com.panita.enriquecraft.moderation.service.VoiceChatService;
import com.panita.enriquecraft.staff.config.StaffConfig;
import com.panita.enriquecraft.staff.data.Dimensions;
import com.panita.enriquecraft.staff.message.WandView;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * What happens when a staff member hits a player with a wand: the voice chat is silenced or freed, or the player is sent to the
 * place of the config. Only a real wand in the hand of someone with the permission does anything; in any other hand it is an
 * ordinary stick or rod, and a hit with it is an ordinary hit.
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
    private final TickCooldown cooldown = new TickCooldown();

    public WandService(StaffConfig config, VoiceChatService voiceChat, WandView view, ConfiguredSounds sounds) {
        this.config = config;
        this.voiceChat = voiceChat;
        this.view = view;
        this.sounds = sounds;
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
        String name = target.getGameProfile().name();
        // Where the player was hit, which the teleport wand leaves behind
        ServerLevel level = target.level();
        Vec3 spot = target.position();
        boolean done = switch (wand) {
            case MUTE -> voiceChat.mute(attacker.createCommandSourceStack(), name) != 0;
            case UNMUTE -> voiceChat.unmute(attacker.createCommandSourceStack(), name) != 0;
            case TELEPORT -> teleport(attacker, target);
        };
        if (done && config.wandPlaySound.get()) {
            sounds.playAt(level, spot.x, spot.y, spot.z, soundOf(wand), ConfiguredSounds.SOFT_VOLUME);
        }
    }

    private String soundOf(StaffWand wand) {
        return switch (wand) {
            case MUTE -> config.wandSoundMute.get();
            case UNMUTE -> config.wandSoundUnmute.get();
            case TELEPORT -> config.wandSoundTeleport.get();
        };
    }

    /** @return whether the player was sent */
    private boolean teleport(ServerPlayer attacker, ServerPlayer target) {
        String dimensionId = config.wandTeleportDimension.get();
        Identifier id = Identifier.tryParse(dimensionId);
        ResourceKey<Level> dimension = id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
        int x = config.wandTeleportX.get();
        int y = config.wandTeleportY.get();
        int z = config.wandTeleportZ.get();
        if (dimension == null || Teleporter.teleport(target, dimension, x + BLOCK_CENTER, y, z + BLOCK_CENTER,
                target.getYRot(), target.getXRot()) == Teleporter.Result.DIMENSION_UNAVAILABLE) {
            view.dimensionUnavailable(attacker, dimensionId);
            return false;
        }
        view.teleported(attacker, target.getGameProfile().name(), x, y, z, Dimensions.displayName(dimension));
        return true;
    }

    private static boolean mayUse(ServerPlayer player) {
        return Permissions.check(player.createCommandSourceStack(), PERMISSION, FALLBACK);
    }
}
