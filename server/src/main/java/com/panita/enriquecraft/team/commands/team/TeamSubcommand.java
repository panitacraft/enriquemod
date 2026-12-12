package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.staff.commands.staff.StaffCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team}: lists the teams. The subcommands make, change and delete them, and add and remove their players.
 */
@CommandSpec(name = "team", parent = StaffCommand.class, description = TeamMessages.Command.TEAM_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class TeamSubcommand implements ModCommand {

    private final TeamService teams;
    private final TeamView view;

    public TeamSubcommand(TeamService teams, TeamView view) {
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(context -> {
            view.list(context.getSource(), teams.all());
            return Command.SINGLE_SUCCESS;
        });
    }
}
