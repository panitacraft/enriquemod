package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team delete <team>}: removes a team. Its players are no longer in any team, so they can be added to another.
 */
@CommandSpec(name = "delete", parent = TeamSubcommand.class, description = TeamMessages.Command.DELETE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class DeleteSubcommand implements ModCommand {

    private final TeamService teams;
    private final TeamEdits edits;

    public DeleteSubcommand(TeamService teams, TeamEdits edits) {
        this.teams = teams;
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).executes(context -> edits.delete(context.getSource(), TeamArgument.read(context)) ? Command.SINGLE_SUCCESS : 0));
    }
}
