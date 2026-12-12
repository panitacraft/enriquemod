package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team delete <team>}: removes a team. Its players are no longer in any team, so they can be added to another.
 */
@CommandSpec(name = "delete", parent = TeamSubcommand.class, description = TeamMessages.Command.DELETE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class DeleteSubcommand implements ModCommand {

    private final TeamService teams;
    private final TeamView view;

    public DeleteSubcommand(TeamService teams, TeamView view) {
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).executes(context -> {
            String id = TeamArgument.read(context);
            if (teams.delete(id) == TeamService.Outcome.NO_TEAM) {
                view.noTeam(context.getSource(), id);
                return 0;
            }
            view.deleted(context.getSource(), id);
            return Command.SINGLE_SUCCESS;
        }));
    }
}
