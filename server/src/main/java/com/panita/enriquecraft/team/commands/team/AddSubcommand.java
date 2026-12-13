package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team add <team> <player>}: puts a player in a team. The player is one who is online or on the whitelist, who need not
 * be online, and they must not be in another team.
 */
@CommandSpec(name = "add", parent = TeamSubcommand.class, description = TeamMessages.Command.ADD_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class AddSubcommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final TeamService teams;
    private final TeamEdits edits;
    private final KnownPlayers players;

    public AddSubcommand(TeamService teams, TeamEdits edits, KnownPlayers players) {
        this.teams = teams;
        this.edits = edits;
        this.players = players;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forSource(source -> players.namesOn(source.getServer())))
                .executes(context -> edits.addPlayer(context.getSource(), TeamArgument.read(context),
                        StringArgumentType.getString(context, PLAYER_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0)));
    }
}
