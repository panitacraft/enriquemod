package com.panita.enriquecraft.team.commands.team;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamEmblems;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Optional;

/**
 * {@code /staff team info <team>}: everything the team has.
 */
@CommandSpec(name = "info", parent = TeamSubcommand.class, description = TeamMessages.Command.INFO_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class InfoSubcommand implements ModCommand {

    private final TeamService teams;
    private final TeamEmblems emblems;
    private final ProfileService profiles;
    private final TeamView view;

    public InfoSubcommand(TeamService teams, TeamEmblems emblems, ProfileService profiles, TeamView view) {
        this.teams = teams;
        this.emblems = emblems;
        this.profiles = profiles;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams).executes(context -> {
            String id = TeamArgument.read(context);
            Optional<Team> team = teams.find(id);
            if (team.isEmpty()) {
                view.noTeam(context.getSource(), id);
                return 0;
            }
            view.info(context.getSource(), team.get(), emblems.idOf(team.get()), profiles.prankLevel(team.get().prank()).title());
            return Command.SINGLE_SUCCESS;
        }));
    }
}
