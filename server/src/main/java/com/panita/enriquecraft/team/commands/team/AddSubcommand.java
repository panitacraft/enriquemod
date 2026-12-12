package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;

import java.util.Optional;

/**
 * {@code /staff team add <team> <player>}: puts a player in a team. The player is one who is online or on the whitelist, who need not
 * be online, and they must not be in another team.
 */
@CommandSpec(name = "add", parent = TeamSubcommand.class, description = TeamMessages.Command.ADD_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class AddSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final TeamService teams;
    private final KnownPlayers players;
    private final TeamView view;

    public AddSubcommand(TeamService teams, KnownPlayers players, TeamView view) {
        this.teams = teams;
        this.players = players;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(PLAYER_ARGUMENT, StringArgumentType.word())
                .suggests(CommandSuggestions.forSource(source -> players.namesOn(source.getServer())))
                .executes(context -> {
                    CommandSourceStack source = context.getSource();
                    String id = TeamArgument.read(context);
                    String name = StringArgumentType.getString(context, PLAYER_ARGUMENT);
                    Optional<NameAndId> player = players.find(source.getServer(), name);
                    if (player.isEmpty()) {
                        view.unknownPlayer(source, name);
                        return 0;
                    }
                    TeamService.Outcome outcome = teams.add(id, player.get().id(), player.get().name());
                    switch (outcome) {
                        case DONE -> {
                            view.added(source, teams.find(id).orElseThrow(), player.get().name());
                            return Command.SINGLE_SUCCESS;
                        }
                        case NO_TEAM -> view.noTeam(source, id);
                        case ALREADY_MEMBER -> view.alreadyMember(source, player.get().name(), teams.find(id).orElseThrow());
                        default -> {
                            Team other = teams.teamOf(player.get().id()).orElseThrow();
                            view.inOtherTeam(source, player.get().name(), other);
                        }
                    }
                    return 0;
                })));
    }
}
