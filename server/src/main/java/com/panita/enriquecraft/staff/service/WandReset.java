package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.moderation.service.VoiceChatService;
import com.panita.enriquecraft.staff.data.WandEffect;
import com.panita.enriquecraft.staff.message.WandView;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The restoration wand: takes back what the other wands did to every player. Players are freed in the voice chat, taken out of
 * adventure mode into survival and given their PvP back. A player who is away is freed and given their PvP at once, and put back in
 * survival when they are next let in, since their game mode is in their player data and cannot be changed while they are away.
 */
public final class WandReset {

    private final WandEffects effects;
    private final VoiceChatService voiceChat;
    private final WandView view;

    public WandReset(WandEffects effects, VoiceChatService voiceChat, WandView view) {
        this.effects = effects;
        this.voiceChat = voiceChat;
        this.view = view;
    }

    /** @return {@link WandOutcome#RESET} when something was taken back; empty when there was nothing to take back or nothing could be */
    public Optional<WandOutcome> run(ServerPlayer staff) {
        MinecraftServer server = staff.level().getServer();
        List<WandEffect> affected = effects.all();
        List<String> silenced = affected.stream().filter(WandEffect::muted).map(WandEffect::name).toList();
        // Nobody is marked as freed unless LuckPerms was sent the commands, or the next hit would silence them again
        boolean voiceFreed = !silenced.isEmpty() && voiceChat.unmuteQuietly(staff.createCommandSourceStack(), silenced) > 0;
        int freed = 0;
        int survival = 0;
        int pvp = 0;
        for (WandEffect effect : affected) {
            @Nullable ServerPlayer online = server.getPlayerList().getPlayer(effect.id());
            if (effect.muted() && voiceFreed) {
                effects.setMuted(effect.id(), effect.name(), false);
                freed++;
                if (online != null) {
                    view.voiceChangedForPlayer(online, false);
                }
            }
            if (effect.noPvp()) {
                effects.setNoPvp(effect.id(), effect.name(), false);
                pvp++;
                if (online != null) {
                    view.pvpChangedForPlayer(online, false);
                }
            }
            if (effect.adventure() && backToSurvival(online, effect)) {
                survival++;
            }
        }
        if (freed + survival + pvp == 0) {
            view.resetNothing(staff);
            return Optional.empty();
        }
        view.resetDone(staff, freed, survival, pvp);
        return Optional.of(WandOutcome.RESET);
    }

    /** Called when a player is let in: puts them back in survival if the restoration wand reached them while they were away. */
    public void onReady(ServerPlayer player) {
        if (effects.takeRestoreSurvival(player.getUUID()) && player.gameMode() == GameType.ADVENTURE) {
            player.setGameMode(GameType.SURVIVAL);
            view.restoredOnReturn(player);
        }
    }

    /** @return whether the player is, or will be when they return, in survival because of this */
    private boolean backToSurvival(@Nullable ServerPlayer online, WandEffect effect) {
        if (online == null) {
            effects.restoreSurvivalOnReturn(effect.id(), effect.name());
            return true;
        }
        effects.setAdventure(effect.id(), effect.name(), false);
        // Someone may have changed their mode since the wand, and that choice is left alone
        if (online.gameMode() != GameType.ADVENTURE) {
            return false;
        }
        online.setGameMode(GameType.SURVIVAL);
        view.gameModeChangedForPlayer(online, GameType.SURVIVAL);
        return true;
    }
}
