package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.staff.message.WandView;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/**
 * Keeps players the peace wand took out of the PvP out of it: they cannot hurt other players, and other players cannot hurt them. It
 * looks at who caused the damage, so an arrow counts as its shooter's. What no player is behind, such as lava or a mob, is not touched,
 * and neither is a player hurting themselves.
 */
public final class PvpGuard {

    /** Whether a player may hurt another, and if not, whose PvP is off. */
    public enum Verdict { ALLOWED, ATTACKER_OFF, VICTIM_OFF }

    private final WandEffects effects;
    private final WandView view;

    public PvpGuard(WandEffects effects, WandView view) {
        this.effects = effects;
        this.view = view;
    }

    public Verdict check(UUID attacker, UUID victim) {
        if (attacker.equals(victim)) {
            return Verdict.ALLOWED;
        }
        if (effects.isNoPvp(attacker)) {
            return Verdict.ATTACKER_OFF;
        }
        return effects.isNoPvp(victim) ? Verdict.VICTIM_OFF : Verdict.ALLOWED;
    }

    /**
     * @return whether the damage must not happen; the player who caused it is told why
     */
    public boolean blocks(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof ServerPlayer hurt) || !(source.getEntity() instanceof ServerPlayer attacker)) {
            return false;
        }
        Verdict verdict = check(attacker.getUUID(), hurt.getUUID());
        switch (verdict) {
            case ATTACKER_OFF -> view.pvpBlockedForAttacker(attacker);
            case VICTIM_OFF -> view.pvpBlockedForVictim(attacker, hurt.getGameProfile().name());
            case ALLOWED -> { }
        }
        return verdict != Verdict.ALLOWED;
    }
}
