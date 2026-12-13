package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team set color <team> <#rrggbb>}: changes the color of the team in its chat. The color is read as the rest of the line, since a word argument does not take the hash.
 */
@CommandSpec(name = "color", parent = SetSubcommand.class, description = TeamMessages.Command.SET_COLOR_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetColorSubcommand implements ModCommand {

    private static final String COLOR_ARGUMENT = "color";

    private final TeamService teams;
    private final TeamEdits edits;

    public SetColorSubcommand(TeamService teams, TeamEdits edits) {
        this.teams = teams;
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(COLOR_ARGUMENT, ServerCompat.get().greedyStringArgument()).executes(context ->
                edits.colorize(context.getSource(), TeamArgument.read(context), StringArgumentType.getString(context, COLOR_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0)));
    }
}
