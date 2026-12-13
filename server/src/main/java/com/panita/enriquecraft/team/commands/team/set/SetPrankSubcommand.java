package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team set prank <team> <level>}: changes the prank level the team shows in its chat. Any level of
 * {@code profile.pranks} can be picked, the first one included.
 */
@CommandSpec(name = "prank", parent = SetSubcommand.class, description = TeamMessages.Command.SET_PRANK_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetPrankSubcommand implements ModCommand {

    private static final String LEVEL_ARGUMENT = "level";

    private final TeamService teams;
    private final TeamEdits edits;
    private final ProfileService profiles;

    public SetPrankSubcommand(TeamService teams, TeamEdits edits, ProfileService profiles) {
        this.teams = teams;
        this.edits = edits;
        this.profiles = profiles;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(LEVEL_ARGUMENT, ServerCompat.get().wordArgument())
                .suggests(CommandSuggestions.forSource(source -> profiles.prankLevels().stream().map(EmblemView::id).toList()))
                .executes(context -> edits.setPrank(context.getSource(), TeamArgument.read(context),
                        StringArgumentType.getString(context, LEVEL_ARGUMENT)) ? Command.SINGLE_SUCCESS : 0)));
    }
}
