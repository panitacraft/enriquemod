package com.panita.enriquecraft.team.gui;

import com.mojang.authlib.GameProfile;
import com.panita.enriquecraft.chat.service.SkinMemory;
import com.panita.enriquecraft.core.art.BundledIcons;
import com.panita.enriquecraft.core.dialog.DialogService;
import com.panita.enriquecraft.core.ui.PlayerHeads;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.profile.data.ProfileDetails;
import com.panita.enriquecraft.profile.gui.BaseSwapView;
import com.panita.enriquecraft.profile.gui.ProfileMenus;
import com.panita.enriquecraft.profile.message.EmblemTooltip;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamEmblemSync;
import com.panita.enriquecraft.team.service.TeamEmblems;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Opens the screen of a team, in full, for anyone. It holds what the screen needs, so the commands and the profile can open it without
 * knowing how it is built.
 */
public final class TeamMenus {

    private final UiService ui;
    private final TeamService teams;
    private final TeamEmblems emblems;
    private final ProfileService profiles;
    private final EmblemTooltip tooltip;
    private final ProfileMenus profileMenus;
    private final SkinMemory skins;
    private final DialogService dialogs;
    private final TeamView view;
    private final BaseSwapView baseSwap;
    private final TeamEmblemSync emblemSync;

    public TeamMenus(UiService ui, TeamService teams, TeamEmblems emblems, ProfileService profiles, EmblemTooltip tooltip,
                     ProfileMenus profileMenus, SkinMemory skins, DialogService dialogs, TeamView view, BaseSwapView baseSwap,
                     TeamEmblemSync emblemSync) {
        this.baseSwap = baseSwap;
        this.emblemSync = emblemSync;
        this.ui = ui;
        this.teams = teams;
        this.emblems = emblems;
        this.profiles = profiles;
        this.tooltip = tooltip;
        this.profileMenus = profileMenus;
        this.skins = skins;
        this.dialogs = dialogs;
        this.view = view;
    }

    /**
     * Shows the team to the viewer, or tells them there is none with that id.
     *
     * @param back the screen the viewer returns to, or null for none
     * @return whether the team exists
     */
    public boolean open(ServerPlayer viewer, String teamId, UiMenu back) {
        if (teams.find(teamId).isEmpty()) {
            return false;
        }
        TeamMenu menu = new TeamMenu(this, back, teamId);
        menu.open(viewer);
        refreshEmblems(viewer, menu::refresh);
        return true;
    }

    /**
     * What stands for a team in a menu until its emblem has an image: the bundled picture of a team for a client companion and a banner for
     * every other client, not the name tag of the other emblems. A new item on each call.
     */
    public static ItemStack standIn() {
        return BundledIcons.mark(new ItemStack(Items.BANNER.lightGray()), BundledIcons.TEAM);
    }

    /** The icon of an emblem of a team: its image for a client that draws art, else the banner. */
    ItemStack iconOf(EmblemView emblem) {
        return tooltip.icon(emblem, standIn());
    }

    /** Reads the emblems of the teams again when what is known is old; a screen that shows one draws itself again when they changed. */
    void refreshEmblems(ServerPlayer viewer, Runnable onChanged) {
        emblemSync.refreshIfStale(viewer.level().getServer(), onChanged);
    }

    UiService ui() {
        return ui;
    }

    TeamService teams() {
        return teams;
    }

    EmblemTooltip tooltip() {
        return tooltip;
    }

    ProfileMenus profileMenus() {
        return profileMenus;
    }

    DialogService dialogs() {
        return dialogs;
    }

    /** The emblem of the team as it is drawn: its image when a player of the team holds it on the website, else text. */
    EmblemView emblemOf(Team team) {
        return profiles.emblemHeldBy(team.members().stream().map(TeamMember::name).toList(), emblems.idOf(team), team.displayName(),
                Optional.of(team.description()).filter(description -> !description.isBlank()));
    }

    EmblemView prankOf(Team team) {
        return profiles.prankLevel(team.prank());
    }

    /** Players who are online first, then by name. */
    List<TeamMember> membersOf(ServerPlayer viewer, Team team) {
        return team.members().stream()
                .sorted(Comparator.comparing((TeamMember member) -> !isOnline(viewer, member)).thenComparing(member -> member.name().toLowerCase()))
                .toList();
    }

    boolean isOnline(ServerPlayer viewer, TeamMember member) {
        return viewer.level().getServer().getPlayerList().getPlayer(member.id()) != null;
    }

    /** The skin the server shows of a member, or last saw of them; empty when it knows none, which leaves the client to look it up. */
    Optional<GameProfile> skinOf(TeamMember member) {
        // A player who is online has the profile the server holds; anyone else, the last one it saw
        return skins.profileOf(member.name());
    }

    /** The head of a member with the skin the server shows or last saw of them. */
    ItemStack headOf(ServerPlayer viewer, TeamMember member) {
        ServerPlayer online = viewer.level().getServer().getPlayerList().getPlayer(member.id());
        if (online != null) {
            return PlayerHeads.item(online.getGameProfile());
        }
        return skinOf(member).map(PlayerHeads::item).orElseGet(() -> PlayerHeads.item(member.id()));
    }

    TeamView view() {
        return view;
    }

    BaseSwapView baseSwap() {
        return baseSwap;
    }

    /** The base of the team, which is in the Overworld, in the form the profile shows a player's base. */
    Optional<ProfileDetails.Base> baseOf(Team team) {
        return team.base().map(position -> ProfileDetails.Base.at(Level.OVERWORLD, position));
    }
}
