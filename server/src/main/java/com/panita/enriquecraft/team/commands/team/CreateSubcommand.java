package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team create <id> <name>}: makes a team. The id is what the team is picked by in commands and the end of the id of its
 * emblem on the website; the name is what players read.
 */
@CommandSpec(name = "create", parent = TeamSubcommand.class, description = TeamMessages.Command.CREATE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class CreateSubcommand implements ModCommand {

    private static final String ID_ARGUMENT = "id";
    private static final String NAME_ARGUMENT = "name";

    private final TeamEdits edits;

    public CreateSubcommand(TeamEdits edits) {
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(ID_ARGUMENT, ServerCompat.get().wordArgument())
                .then(Commands.argument(NAME_ARGUMENT, ServerCompat.get().greedyStringArgument()).executes(context ->
                        edits.create(context.getSource(), StringArgumentType.getString(context, ID_ARGUMENT), StringArgumentType.getString(context, NAME_ARGUMENT))
                                ? Command.SINGLE_SUCCESS : 0)));
    }
}
