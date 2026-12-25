package com.panita.enriquecraft.vote.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.Vote;
import com.panita.enriquecraft.vote.message.VoteMessages;
import com.panita.enriquecraft.vote.service.Ballots;
import com.panita.enriquecraft.vote.service.VoteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.stream.IntStream;

/**
 * {@code /vote <team> <score>}: gives a team from 1 to 5 points, once the player confirms it in chat. It suggests the teams the player
 * can still vote for.
 */
@CommandSpec(name = "vote", description = VoteMessages.Command.VOTE_DESCRIPTION)
public final class VoteCommand implements ModCommand {

    private static final String SCORE_ARGUMENT = "score";
    private static final List<String> SCORES = IntStream.rangeClosed(Vote.MIN_SCORE, Vote.MAX_SCORE).mapToObj(String::valueOf).toList();

    private final PlayerOnly playerOnly;
    private final TeamService teams;
    private final VoteService votes;
    private final Ballots ballots;

    public VoteCommand(PlayerOnly playerOnly, TeamService teams, VoteService votes, Ballots ballots) {
        this.playerOnly = playerOnly;
        this.teams = teams;
        this.votes = votes;
        this.ballots = ballots;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).suggests(CommandSuggestions.forSource(this::teamsFor))
                .then(Commands.argument(SCORE_ARGUMENT, ServerCompat.get().integerArgument(Vote.MIN_SCORE, Vote.MAX_SCORE))
                        .suggests(CommandSuggestions.forServer(server -> SCORES))
                        .executes(playerOnly.executes((context, player) -> ballots.ask(player, TeamArgument.read(context),
                                IntegerArgumentType.getInteger(context, SCORE_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0))));
    }

    private List<String> teamsFor(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        return player == null ? List.of() : votes.teamsOpenTo(player.getUUID(), player.getGameProfile().name());
    }
}
