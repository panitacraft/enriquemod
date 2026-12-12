package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Optional;

/**
 * {@code /staff team remove <team> <player>}: takes a player out of a team, by the name they were added with, so it works while they
 * are away.
 */
@CommandSpec(name = "remove", parent = TeamSubcommand.class, description = TeamMessages.Command.REMOVE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class RemoveSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final TeamService teams;
    private final TeamView view;

    public RemoveSubcommand(TeamService teams, TeamView view) {
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(PLAYER_ARGUMENT, StringArgumentType.word())
                .suggests(CommandSuggestions.forSource(source -> teams.all().stream().flatMap(team -> team.members().stream()).map(TeamMember::name).toList()))
                .executes(context -> {
                    CommandSourceStack source = context.getSource();
                    String id = TeamArgument.read(context);
                    String name = StringArgumentType.getString(context, PLAYER_ARGUMENT);
                    Optional<Team> team = teams.find(id);
                    if (team.isEmpty()) {
                        view.noTeam(source, id);
                        return 0;
                    }
                    Optional<TeamMember> member = team.get().members().stream().filter(candidate -> candidate.name().equalsIgnoreCase(name)).findFirst();
                    if (member.isEmpty()) {
                        view.notMember(source, name, team.get());
                        return 0;
                    }
                    teams.remove(id, member.get().id());
                    view.removed(source, team.get(), member.get().name());
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
