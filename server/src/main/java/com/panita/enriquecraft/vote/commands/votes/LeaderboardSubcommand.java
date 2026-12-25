package com.panita.enriquecraft.vote.commands.votes;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.vote.message.VoteMessages;
import com.panita.enriquecraft.vote.message.VoteView;
import com.panita.enriquecraft.vote.service.VoteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /votes leaderboard}: the teams from the most points to the fewest.
 */
@CommandSpec(name = "leaderboard", parent = VotesCommand.class, description = VoteMessages.Command.LEADERBOARD_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class LeaderboardSubcommand implements ModCommand {

    private final VoteService votes;
    private final VoteView view;

    public LeaderboardSubcommand(VoteService votes, VoteView view) {
        this.votes = votes;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(context -> {
            view.leaderboard(context.getSource(), votes.leaderboard(), votes.isOpen());
            return Command.SINGLE_SUCCESS;
        });
    }
}
