package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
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
    private final TeamView view;

    public SetColorSubcommand(TeamService teams, TeamView view) {
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(COLOR_ARGUMENT, StringArgumentType.greedyString()).executes(context -> {
            String id = TeamArgument.read(context);
            switch (teams.colorize(id, StringArgumentType.getString(context, COLOR_ARGUMENT))) {
                case DONE -> {
                    view.colored(context.getSource(), teams.find(id).orElseThrow());
                    return Command.SINGLE_SUCCESS;
                }
                case NO_TEAM -> view.noTeam(context.getSource(), id);
                default -> view.invalid(context.getSource(), TeamView.Invalid.COLOR);
            }
            return 0;
        })));
    }
}
