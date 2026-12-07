package com.panita.enriquecraft.staff.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.service.PlayerStatistics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.players.NameAndId;
import net.minecraft.stats.Stat;

/**
 * Tells staff what a change of a statistic did, one line for each player.
 */
public final class StatView {

    private final Messenger messenger;

    public StatView(Messenger messenger) {
        this.messenger = messenger;
    }

    public void notAStatistic(CommandSourceStack source, String criteria) {
        messenger.send(source, Message.error(StaffMessages.Stats.NOT_A_STATISTIC).prefixed().with("criteria", criteria));
    }

    public void outcome(CommandSourceStack source, NameAndId player, Stat<?> stat, PlayerStatistics.Outcome outcome) {
        Message message = switch (outcome) {
            case PlayerStatistics.Outcome.Changed changed -> Message.success(StaffMessages.Stats.CHANGED)
                    .with("stat", stat.getName())
                    .with("before", changed.before())
                    .with("after", changed.after());
            case PlayerStatistics.Outcome.NoRecord ignored -> Message.error(StaffMessages.Stats.NO_RECORD);
            case PlayerStatistics.Outcome.Unreadable ignored -> Message.error(StaffMessages.Stats.UNREADABLE);
            case PlayerStatistics.Outcome.NotSaved ignored -> Message.error(StaffMessages.Stats.NOT_SAVED);
        };
        messenger.send(source, message.prefixed().with("player", player.name()));
    }
}
