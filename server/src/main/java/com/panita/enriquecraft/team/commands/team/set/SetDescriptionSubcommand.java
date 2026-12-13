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
 * {@code /staff team set description <team> <text>}: changes what the team is, in plain text.
 */
@CommandSpec(name = "description", parent = SetSubcommand.class, description = TeamMessages.Command.SET_TEXT_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetDescriptionSubcommand implements ModCommand {

    private static final String TEXT_ARGUMENT = "text";

    private final TeamService teams;
    private final TeamEdits edits;

    public SetDescriptionSubcommand(TeamService teams, TeamEdits edits) {
        this.teams = teams;
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(TEXT_ARGUMENT, ServerCompat.get().greedyStringArgument()).executes(context ->
                edits.describe(context.getSource(), TeamArgument.read(context), StringArgumentType.getString(context, TEXT_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0)));
    }
}
