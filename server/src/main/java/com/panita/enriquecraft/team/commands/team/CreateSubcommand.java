package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamEmblems;
import com.panita.enriquecraft.team.service.TeamRules;
import com.panita.enriquecraft.team.service.TeamService;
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

    private final TeamService teams;
    private final TeamEmblems emblems;
    private final TeamView view;

    public CreateSubcommand(TeamService teams, TeamEmblems emblems, TeamView view) {
        this.teams = teams;
        this.emblems = emblems;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(ID_ARGUMENT, StringArgumentType.word())
                .then(Commands.argument(NAME_ARGUMENT, StringArgumentType.greedyString()).executes(context -> {
                    String id = StringArgumentType.getString(context, ID_ARGUMENT);
                    TeamService.Outcome outcome = teams.create(id, StringArgumentType.getString(context, NAME_ARGUMENT));
                    switch (outcome) {
                        case DONE -> {
                            teams.find(id).ifPresent(team -> view.created(context.getSource(), team, emblems.idOf(team)));
                            return Command.SINGLE_SUCCESS;
                        }
                        case EXISTS -> view.exists(context.getSource(), id);
                        default -> view.invalid(context.getSource(),
                                TeamRules.isValidId(id) ? TeamView.Invalid.NAME : TeamView.Invalid.ID);
                    }
                    return 0;
                })));
    }
}
