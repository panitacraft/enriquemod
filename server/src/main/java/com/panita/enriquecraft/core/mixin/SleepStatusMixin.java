package com.panita.enriquecraft.core.mixin;

import com.panita.enriquecraft.core.service.BotPlayers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Leaves bots out when the game counts who must sleep to skip the night ({@code players_sleeping_percentage}): they neither raise how
 * many are needed nor count as asleep. The game has no event for this; it already leaves spectators out in the same place.
 */
@Mixin(SleepStatus.class)
abstract class SleepStatusMixin {

    @ModifyVariable(method = {"update", "areEnoughDeepSleeping"}, at = @At("HEAD"), argsOnly = true)
    private List<ServerPlayer> enriquecraft$onlyPeople(List<ServerPlayer> players) {
        return BotPlayers.peopleOf(players);
    }
}
