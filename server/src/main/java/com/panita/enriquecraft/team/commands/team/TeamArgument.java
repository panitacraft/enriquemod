package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * The argument that names a team in the commands that manage teams, with the ids of the teams as suggestions.
 */
public final class TeamArgument {

    private static final String NAME = "team";

    private TeamArgument() {
    }

    public static RequiredArgumentBuilder<CommandSourceStack, String> id(TeamService teams) {
        return Commands.argument(NAME, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forSource(source -> teams.all().stream().map(Team::id).toList()));
    }

    /** The id the player wrote; it is not checked, since the command asks the service, which says when there is no such team. */
    public static String read(CommandContext<CommandSourceStack> context) {
        return StringArgumentType.getString(context, NAME);
    }
}
