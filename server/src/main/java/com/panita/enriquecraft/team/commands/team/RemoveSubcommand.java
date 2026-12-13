package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team remove <team> <player>}: takes a player out of a team, by the name they were added with, so it works while they
 * are away.
 */
@CommandSpec(name = "remove", parent = TeamSubcommand.class, description = TeamMessages.Command.REMOVE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class RemoveSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final TeamService teams;
    private final TeamEdits edits;

    public RemoveSubcommand(TeamService teams, TeamEdits edits) {
        this.teams = teams;
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forSource(source -> teams.all().stream().flatMap(team -> team.members().stream()).map(TeamMember::name).toList()))
                .executes(context -> edits.removePlayer(context.getSource(), TeamArgument.read(context),
                        StringArgumentType.getString(context, PLAYER_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0)));
    }
}
