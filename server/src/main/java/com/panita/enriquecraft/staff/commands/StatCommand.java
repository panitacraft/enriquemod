package com.panita.enriquecraft.staff.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.staff.message.StaffMessages;
import com.panita.enriquecraft.staff.message.StatView;
import com.panita.enriquecraft.staff.service.PlayerStatistics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;
import net.minecraft.stats.Stat;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.Locale;

/**
 * {@code /stat <statistic> <set|add|remove> <players> <amount>}: changes a statistic of players who may be online or not, such as the
 * deaths of everyone a mistaken command killed. The statistic is named as a scoreboard criterion names it, such as
 * {@code minecraft.custom:minecraft.deaths}; a value never goes below zero.
 */
@CommandSpec(name = "stat", description = StaffMessages.Stats.DESCRIPTION, access = PermissionLevel.ADMINS)
public final class StatCommand implements ModCommand {

    private static final String STATISTIC = "statistic";
    private static final String TARGETS = "targets";
    private static final String AMOUNT = "amount";

    private final PlayerStatistics statistics;
    private final StatView view;

    public StatCommand(PlayerStatistics statistics, StatView view) {
        this.statistics = statistics;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        var statistic = Commands.argument(STATISTIC, ServerCompat.get().criteriaArgument());
        for (PlayerStatistics.Operation operation : PlayerStatistics.Operation.values()) {
            statistic.then(Commands.literal(operation.name().toLowerCase(Locale.ROOT))
                    .then(Commands.argument(TARGETS, ServerCompat.get().gameProfileArgument())
                            .then(Commands.argument(AMOUNT, ServerCompat.get().integerArgument(0))
                                    .executes(context -> change(context, operation)))));
        }
        builder.then(statistic);
    }

    private int change(CommandContext<CommandSourceStack> context, PlayerStatistics.Operation operation) throws CommandSyntaxException {
        ObjectiveCriteria criteria = ObjectiveCriteriaArgument.getCriteria(context, STATISTIC);
        if (!(criteria instanceof Stat<?> stat)) {
            view.notAStatistic(context.getSource(), criteria.getName());
            return 0;
        }
        int amount = IntegerArgumentType.getInteger(context, AMOUNT);
        int changed = 0;
        for (NameAndId target : GameProfileArgument.getGameProfiles(context, TARGETS)) {
            PlayerStatistics.Outcome outcome = statistics.change(context.getSource().getServer(), target, stat, operation, amount);
            view.outcome(context.getSource(), target, stat, outcome);
            if (outcome instanceof PlayerStatistics.Outcome.Changed) {
                changed++;
            }
        }
        return changed;
    }
}
