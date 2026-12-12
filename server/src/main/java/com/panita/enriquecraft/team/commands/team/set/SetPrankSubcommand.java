package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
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
    private final ProfileService profiles;
    private final TeamView view;

    public SetPrankSubcommand(TeamService teams, ProfileService profiles, TeamView view) {
        this.teams = teams;
        this.profiles = profiles;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).then(Commands.argument(LEVEL_ARGUMENT, StringArgumentType.word())
                .suggests(CommandSuggestions.forSource(source -> profiles.prankLevels().stream().map(EmblemView::id).toList()))
                .executes(context -> {
                    String id = TeamArgument.read(context);
                    String level = StringArgumentType.getString(context, LEVEL_ARGUMENT);
                    switch (teams.setPrank(id, level)) {
                        case DONE -> {
                            view.prankSet(context.getSource(), teams.find(id).orElseThrow(), profiles.prankLevel(level).title());
                            return Command.SINGLE_SUCCESS;
                        }
                        case NO_TEAM -> view.noTeam(context.getSource(), id);
                        default -> view.badPrank(context.getSource(), level);
                    }
                    return 0;
                })));
    }
}
