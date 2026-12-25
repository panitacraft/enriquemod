package com.panita.enriquecraft.vote.commands.votes;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * {@code /votes revoke <player> [team]}: takes back every vote of a player, or only the one for a team. It goes by the name they voted
 * under, so it works while they are away.
 */
@CommandSpec(name = "revoke", parent = VotesCommand.class, description = VoteMessages.Command.REVOKE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class RevokeSubcommand implements ModCommand {

    private static final Logger LOGGER = LoggerFactory.getLogger(RevokeSubcommand.class);
    private static final String PLAYER_ARGUMENT = "player";

    private final VoteService votes;
    private final TeamService teams;
    private final VoteView view;

    public RevokeSubcommand(VoteService votes, TeamService teams, VoteView view) {
        this.votes = votes;
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forServer(server -> votes.votes().stream().map(Vote::name).distinct().toList()))
                .executes(context -> revoke(context, Optional.empty()))
                .then(TeamArgument.id(teams).executes(context -> revoke(context, Optional.of(TeamArgument.read(context))))));
    }

    private int revoke(CommandContext<CommandSourceStack> context, Optional<String> team) {
        String player = StringArgumentType.getString(context, PLAYER_ARGUMENT);
        List<Vote> removed = votes.revoke(player, team);
        removed.forEach(vote -> LOGGER.info("{} revoked the vote of {} for the team {} ({} points, cast at {})",
                context.getSource().getTextName(), vote.name(), vote.team(), vote.score(), vote.at()));
        view.revoked(context.getSource(), player, removed.size());
        return removed.size();
    }
}
