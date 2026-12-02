package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.service.BotPlayers;
import com.panita.enriquecraft.moderation.service.VoiceChatService;
import com.panita.enriquecraft.staff.config.StaffConfig;
import com.panita.enriquecraft.staff.data.Dimensions;
import com.panita.enriquecraft.staff.message.WandView;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.Level;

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
    private static final int TICKS_PER_SECOND = 20;
    private static final double BLOCK_CENTER = 0.5;

    private final StaffConfig config;
    private final VoiceChatService voiceChat;
    private final WandView view;
    private final WandCooldown cooldown = new WandCooldown();

    public WandService(StaffConfig config, VoiceChatService voiceChat, WandView view) {
        this.config = config;
        this.voiceChat = voiceChat;
        this.view = view;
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
        if (cooldown.tryUse(attacker.getUUID(), tick, (long) config.wandCooldownSeconds.get() * TICKS_PER_SECOND)) {
            run(wand.get(), attacker, target);
        }
        return true;
    }

    private void run(StaffWand wand, ServerPlayer attacker, ServerPlayer target) {
        String name = target.getGameProfile().name();
        switch (wand) {
            case MUTE -> voiceChat.mute(attacker.createCommandSourceStack(), name);
            case UNMUTE -> voiceChat.unmute(attacker.createCommandSourceStack(), name);
            case TELEPORT -> teleport(attacker, target);
        }
    }

    private void teleport(ServerPlayer attacker, ServerPlayer target) {
        String dimensionId = config.wandTeleportDimension.get();
        Identifier id = Identifier.tryParse(dimensionId);
        ResourceKey<Level> dimension = id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
        int x = config.wandTeleportX.get();
        int y = config.wandTeleportY.get();
        int z = config.wandTeleportZ.get();
        if (dimension == null || Teleporter.teleport(target, dimension, x + BLOCK_CENTER, y, z + BLOCK_CENTER,
                target.getYRot(), target.getXRot()) == Teleporter.Result.DIMENSION_UNAVAILABLE) {
            view.dimensionUnavailable(attacker, dimensionId);
            return;
        }
        view.teleported(attacker, target.getGameProfile().name(), x, y, z, Dimensions.displayName(dimension));
    }

    private static boolean mayUse(ServerPlayer player) {
        return Permissions.check(player.createCommandSourceStack(), PERMISSION, FALLBACK);
    }
}
