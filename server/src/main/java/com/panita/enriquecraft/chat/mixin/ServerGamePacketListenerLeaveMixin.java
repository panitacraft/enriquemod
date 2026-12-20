package com.panita.enriquecraft.chat.mixin;

import com.panita.enriquecraft.chat.ChatHooks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tells the chat module which player the game is announcing as gone. The game names them only by name, and by then a mod may have
 * put a bot of the same name in their place (Unplugged-AFK), which a lookup by name would find instead.
 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerLeaveMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "removePlayerFromWorld", at = @At("HEAD"))
    private void enriquecraft$rememberTheLeavingPlayer(CallbackInfo callback) {
        ChatHooks hooks = ChatHooks.get();
        if (hooks != null) {
            hooks.leaveBegins(player);
        }
    }

    @Inject(method = "removePlayerFromWorld", at = @At("RETURN"))
    private void enriquecraft$forgetTheLeavingPlayer(CallbackInfo callback) {
        ChatHooks hooks = ChatHooks.get();
        if (hooks != null) {
            hooks.leaveEnds();
        }
    }
}
