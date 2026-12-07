package com.panita.enriquecraft.core.mixin;

import com.panita.enriquecraft.core.event.CoreEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tells the modules when a totem saves a player. Neither the game nor Fabric API has an event for it; the game's check answers true
 * exactly when a totem was used.
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityTotemMixin {

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void enriquecraft$announceTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && (Object) this instanceof ServerPlayer player) {
            CoreEvents.TOTEM_USED.invoker().onTotemUsed(player);
        }
    }
}
