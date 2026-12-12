package com.panita.enriquecraft.team.commands.teams;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.gui.TeamMenus;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /teams view <team>}: shows a team in full to any player: its emblem and name, description, prank level and players.
 */
@CommandSpec(name = "view", parent = TeamsCommand.class, description = TeamMessages.Command.TEAMS_VIEW_DESCRIPTION)
public final class ViewSubcommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final TeamService teams;
    private final TeamMenus menus;
    private final TeamView view;

    public ViewSubcommand(PlayerOnly playerOnly, TeamService teams, TeamMenus menus, TeamView view) {
        this.playerOnly = playerOnly;
        this.teams = teams;
        this.menus = menus;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).executes(playerOnly.executes((context, player) -> {
            String id = TeamArgument.read(context);
            if (!menus.open(player, id, null)) {
                view.noTeam(context.getSource(), id);
                return 0;
            }
            return Command.SINGLE_SUCCESS;
        })));
    }
}
