package com.panita.enriquecraft.team.service;

import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.profile.service.TeamDirectory;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.gui.TeamMenus;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * What the profile screens know of teams: the team a player is in, with its emblem, and how to open it. It is the module's answer to
 * the profile module's {@link TeamDirectory}.
 */
public final class TeamProfiles implements TeamDirectory {

    private final TeamService teams;
    private final TeamEmblems emblems;
    private final ProfileService profiles;
    private final TeamMenus menus;

    public TeamProfiles(TeamService teams, TeamEmblems emblems, ProfileService profiles, TeamMenus menus) {
        this.teams = teams;
        this.emblems = emblems;
        this.profiles = profiles;
        this.menus = menus;
    }

    @Override
    public Optional<Badge> teamOf(String playerName) {
        return teams.teamOfName(playerName).map(team -> new Badge(team.id(), team.displayName(), rgb(team), emblemOf(team)));
    }

    @Override
    public void open(ServerPlayer viewer, String teamId, UiMenu back) {
        menus.open(viewer, teamId, back);
    }

    /**
     * The emblem of the team: the one of the website, with its image, as a player of the team holds it, or, when none has been given
     * yet, text with the look of the config.
     */
    public EmblemView emblemOf(Team team) {
        return profiles.emblemHeldBy(team.members().stream().map(TeamMember::name).toList(), emblems.idOf(team), team.displayName(),
                Optional.of(team.description()).filter(description -> !description.isBlank()));
    }

    /** The color of the team as an RGB value; white when it is not a color, which {@link TeamRules} keeps out. */
    public static int rgb(Team team) {
        return TextColor.parseColor(team.color()).result().map(TextColor::getValue).orElse(0xFFFFFF);
    }
}
