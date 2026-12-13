package com.panita.enriquecraft.team.commands.teams;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /teams}: lists the teams, for everyone. {@code /teams view <team>} shows one in full. The literal is {@code teams}, not the
 * game's own {@code team}, which is a command of operators for scoreboard teams: a command of the same name would be hidden from players
 * by that one's permission, or take its place.
 */
@CommandSpec(name = "teams", aliases = {"equipos"}, description = TeamMessages.Command.TEAMS_DESCRIPTION)
public final class TeamsCommand implements ModCommand {

    private final TeamService teams;
    private final TeamView view;

    public TeamsCommand(TeamService teams, TeamView view) {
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
