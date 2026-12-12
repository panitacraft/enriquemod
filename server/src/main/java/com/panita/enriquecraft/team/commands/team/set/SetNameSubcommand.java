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
 * {@code /staff team set name <team> <name>}: changes what players read as the name of the team. Its id does not change.
 */
@CommandSpec(name = "name", parent = SetSubcommand.class, description = TeamMessages.Command.SET_NAME_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetNameSubcommand implements ModCommand {

    private static final String NAME_ARGUMENT = "name";

    private final TeamService teams;
    private final TeamView view;

    public SetNameSubcommand(TeamService teams, TeamView view) {
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(NAME_ARGUMENT, StringArgumentType.greedyString()).executes(context -> {
            String id = TeamArgument.read(context);
            switch (teams.rename(id, StringArgumentType.getString(context, NAME_ARGUMENT))) {
                case DONE -> {
                    view.renamed(context.getSource(), teams.find(id).orElseThrow());
                    return Command.SINGLE_SUCCESS;
                }
                case NO_TEAM -> view.noTeam(context.getSource(), id);
                default -> view.invalid(context.getSource(), TeamView.Invalid.NAME);
            }
            return 0;
        })));
    }
}
