package com.panita.enriquecraft.staff.listeners;

import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.staff.service.WandService;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

/**
 * Turns a hit on a player with a staff wand into the wand's action. Everything else, hits with other items and on other
 * entities included, is left to the game.
 */
public final class WandListener implements ModListener {

    private final WandService wands;

    public WandListener(WandService wands) {
        this.wands = wands;
    }

    @Override
    public void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof ServerPlayer attacker && entity instanceof ServerPlayer target && wands.use(attacker, target)) {
                // The wand is the whole effect of the hit, so the target takes no damage and no knockback
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}
