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
 * {@code /staff team list}: the teams and how many players each has.
 */
@CommandSpec(name = "list", parent = TeamSubcommand.class, description = TeamMessages.Command.LIST_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class ListSubcommand implements ModCommand {

    private final TeamService teams;
    private final TeamView view;

    public ListSubcommand(TeamService teams, TeamView view) {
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
