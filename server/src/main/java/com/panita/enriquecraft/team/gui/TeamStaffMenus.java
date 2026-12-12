package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.profile.message.EmblemTooltip;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamEmblemSync;
import com.panita.enriquecraft.team.service.TeamEmblems;
import com.panita.enriquecraft.team.service.TeamProfiles;
import com.panita.enriquecraft.team.service.TeamService;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The staff menu section for teams: a list of the teams with a way to make one, and a screen for each team with everything staff can
 * change. It holds what those screens need, so the staff menu can open the list without knowing about any of them. What it changes it
 * changes through {@link TeamEdits}, which tells staff what happened as the commands do.
 */
public final class TeamStaffMenus {

    private final UiService ui;
    private final TeamService teams;
    private final TeamEdits edits;
    private final TeamMenus menus;
    private final TeamEmblems emblems;
    private final ProfileService profiles;
    private final TeamEmblemSync emblemSync;

    public TeamStaffMenus(UiService ui, TeamService teams, TeamEdits edits, TeamMenus menus, TeamEmblems emblems, ProfileService profiles,
                           TeamEmblemSync emblemSync) {
        this.ui = ui;
        this.teams = teams;
        this.edits = edits;
        this.menus = menus;
        this.emblems = emblems;
        this.profiles = profiles;
        this.emblemSync = emblemSync;
    }

    /** The list of teams, which goes back to the staff menu. */
    public UiMenu list(UiMenu staffMenu) {
        return new TeamsMenu(this, staffMenu);
    }

    /** Reads the emblems of the teams again when what is known is old, and draws the screen again if they changed. */
    void refreshEmblems(ServerPlayer viewer, Runnable onChanged) {
        emblemSync.refreshIfStale(viewer.level().getServer(), onChanged);
    }

    UiService ui() {
        return ui;
    }

    TeamService teams() {
        return teams;
    }

    TeamEdits edits() {
        return edits;
    }

    EmblemTooltip tooltip() {
        return menus.tooltip();
    }

    TeamMenus menus() {
        return menus;
    }

    /** The id the emblem of the team has on the website. */
    String emblemId(Team team) {
        return emblems.idOf(team);
    }

    ItemStack iconOf(EmblemView emblem) {
        return menus.iconOf(emblem);
    }

    EmblemView emblemOf(Team team) {
        return menus.emblemOf(team);
    }

    EmblemView prankOf(Team team) {
        return menus.prankOf(team);
    }

    List<EmblemView> prankLevels() {
        return profiles.prankLevels();
    }

    /** The color of the team as an RGB value. */
    static int rgb(Team team) {
        return TeamProfiles.rgb(team);
    }
}
