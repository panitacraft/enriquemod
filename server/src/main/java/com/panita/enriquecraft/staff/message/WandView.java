package com.panita.enriquecraft.staff.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

/**
 * Tells a staff member what their wand did, and the player it was used on what changed for them. Muting and freeing report through the
 * voice chat commands themselves.
 */
public final class WandView {

    private final Messenger messenger;

    public WandView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void teleported(ServerPlayer staff, String player, int x, int y, int z, String dimension) {
        messenger.send(staff, Message.success(StaffMessages.Wands.TELEPORTED).prefixed()
                .with("player", player).with("x", x).with("y", y).with("z", z).with("dimension", dimension));
    }

    public void teleportedForPlayer(ServerPlayer player) {
        messenger.send(player, Message.info(StaffMessages.Wands.TELEPORTED_FOR_PLAYER).prefixed());
    }

    /** @param muted whether the player is now silenced */
    public void voiceChanged(ServerPlayer staff, String player, boolean muted) {
        messenger.send(staff, Message.success(muted ? StaffMessages.Wands.VOICE_MUTED : StaffMessages.Wands.VOICE_UNMUTED).prefixed()
                .with("player", player));
    }

    public void voiceChangedForPlayer(ServerPlayer player, boolean muted) {
        messenger.send(player, Message.info(muted ? StaffMessages.Wands.VOICE_MUTED_FOR_PLAYER : StaffMessages.Wands.VOICE_UNMUTED_FOR_PLAYER)
                .prefixed());
    }

    public void dimensionUnavailable(ServerPlayer staff, String dimension) {
        messenger.send(staff, Message.error(StaffMessages.Wands.DIMENSION_UNAVAILABLE).prefixed().with("dimension", dimension));
    }

    public void botTarget(ServerPlayer staff) {
        messenger.send(staff, Message.error(StaffMessages.Wands.BOT_TARGET).prefixed());
    }

    public void gameModeChanged(ServerPlayer staff, String player, GameType mode) {
        messenger.send(staff, Message.success(StaffMessages.Wands.GAME_MODE_CHANGED).prefixed()
                .with("player", player).with("mode", modeName(mode)));
    }

    public void gameModeUnchanged(ServerPlayer staff, String player, GameType mode) {
        messenger.send(staff, Message.warning(StaffMessages.Wands.GAME_MODE_UNCHANGED).prefixed()
                .with("player", player).with("mode", modeName(mode)));
    }

    public void gameModeChangedForPlayer(ServerPlayer player, GameType mode) {
        messenger.send(player, Message.info(StaffMessages.Wands.GAME_MODE_CHANGED_FOR_PLAYER).prefixed().with("mode", modeName(mode)));
    }

    public void restoredOnReturn(ServerPlayer player) {
        messenger.send(player, Message.info(StaffMessages.Wands.RESTORED_ON_RETURN).prefixed());
    }

    /** @param disabled whether the player's PvP is now off */
    public void pvpChanged(ServerPlayer staff, String player, boolean disabled) {
        messenger.send(staff, Message.success(disabled ? StaffMessages.Wands.PVP_DISABLED : StaffMessages.Wands.PVP_ENABLED).prefixed()
                .with("player", player));
    }

    public void pvpChangedForPlayer(ServerPlayer player, boolean disabled) {
        messenger.send(player, Message.info(disabled ? StaffMessages.Wands.PVP_DISABLED_FOR_PLAYER : StaffMessages.Wands.PVP_ENABLED_FOR_PLAYER)
                .prefixed());
    }

    /** On the action bar, since a player who keeps swinging would otherwise fill the chat. */
    public void pvpBlockedForAttacker(ServerPlayer attacker) {
        messenger.sendActionBar(attacker, Message.error(StaffMessages.Wands.PVP_BLOCKED_ATTACKER));
    }

    public void pvpBlockedForVictim(ServerPlayer attacker, String victim) {
        messenger.sendActionBar(attacker, Message.error(StaffMessages.Wands.PVP_BLOCKED_VICTIM).with("player", victim));
    }

    public void resetDone(ServerPlayer staff, int muted, int adventure, int pvp) {
        messenger.send(staff, Message.success(StaffMessages.Wands.RESET_DONE).prefixed()
                .with("muted", muted).with("adventure", adventure).with("pvp", pvp));
    }

    public void resetNothing(ServerPlayer staff) {
        messenger.send(staff, Message.info(StaffMessages.Wands.RESET_NOTHING).prefixed());
    }

    /** Formatted as a template so the messages file can change the name. */
    private Component modeName(GameType mode) {
        return messenger.format(Message.plain(modeTemplate(mode)));
    }

    private static String modeTemplate(GameType mode) {
        return switch (mode) {
            case SURVIVAL -> StaffMessages.Wands.MODE_SURVIVAL;
            case ADVENTURE -> StaffMessages.Wands.MODE_ADVENTURE;
            case CREATIVE -> StaffMessages.Wands.MODE_CREATIVE;
            case SPECTATOR -> StaffMessages.Wands.MODE_SPECTATOR;
        };
    }
}
