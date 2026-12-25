package com.panita.enriquecraft.vote.commands.votes;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.Vote;
import com.panita.enriquecraft.vote.message.VoteMessages;
import com.panita.enriquecraft.vote.message.VoteView;
import com.panita.enriquecraft.vote.service.VoteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.List;

/**
 * {@code /votes list [page]} and {@code /votes list <team> [page]}: who voted, for whom, how many points and when, oldest first.
 */
@CommandSpec(name = "list", parent = VotesCommand.class, description = VoteMessages.Command.LIST_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class ListSubcommand implements ModCommand {

    private static final String PAGE_ARGUMENT = "page";

    private final VoteService votes;
    private final TeamService teams;
    private final VoteView view;

    public ListSubcommand(VoteService votes, TeamService teams, VoteView view) {
        this.votes = votes;
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(context -> show(context, votes.votes(), 1))
                .then(page().executes(context -> show(context, votes.votes(), readPage(context))))
                .then(TeamArgument.id(teams).executes(context -> show(context, votesFor(context), 1))
                        .then(page().executes(context -> show(context, votesFor(context), readPage(context)))));
    }

    private int show(CommandContext<CommandSourceStack> context, List<Vote> shown, int page) {
        return view.list(context.getSource(), shown, page) ? Command.SINGLE_SUCCESS : 0;
    }

    private List<Vote> votesFor(CommandContext<CommandSourceStack> context) {
        String team = TeamArgument.read(context);
        return votes.votes().stream().filter(vote -> vote.team().equals(team)).toList();
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> page() {
        return Commands.argument(PAGE_ARGUMENT, ServerCompat.get().integerArgument(1));
    }

    private static int readPage(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, PAGE_ARGUMENT);
    }
}
