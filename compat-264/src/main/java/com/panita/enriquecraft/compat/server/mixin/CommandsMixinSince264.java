package com.panita.enriquecraft.compat.server.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ResultConsumer;
import com.panita.enriquecraft.compat.server.CommandTree;
import com.panita.enriquecraft.core.CoreHooks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The 26.4 form of {@code CommandsMixinUntil264}: runs at the end of the construction of the game's command tree, after the mods that add
 * commands in it, which is when the game gives the tree a consumer and builds its boxes from it. The mixin has a higher priority number
 * than the default so that it runs after the ones that add theirs at the same point (Carpet does).
 */
@Mixin(value = Commands.class, priority = 2000)
public abstract class CommandsMixinSince264 {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/CommandDispatcher;setConsumer(Lcom/mojang/brigadier/ResultConsumer;)V"))
    private void enriquecraft$claimOverriddenCommands(CommandDispatcher<CommandSourceStack> dispatcher, ResultConsumer<CommandSourceStack> consumer,
                                                       Operation<Void> original) {
        original.call(dispatcher, consumer);
        CommandTree.built(dispatcher);
        CoreHooks hooks = CoreHooks.get();
        if (hooks != null) {
            hooks.commandsBuilt(dispatcher);
        }
    }
}
