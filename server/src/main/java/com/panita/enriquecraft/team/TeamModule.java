package com.panita.enriquecraft.team;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.channel.RoutedChannels;
import com.panita.enriquecraft.chat.message.SenderNameView;
import com.panita.enriquecraft.chat.service.ChatHeads;
import com.panita.enriquecraft.chat.service.ChatService;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.chat.service.PingSounds;
import com.panita.enriquecraft.chat.service.SkinMemory;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.dialog.DialogService;
import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.moderation.service.MuteService;
import com.panita.enriquecraft.link.config.LinkConfig;
import com.panita.enriquecraft.profile.config.ProfileConfig;
import com.panita.enriquecraft.profile.gui.BaseSwapView;
import com.panita.enriquecraft.profile.gui.ProfileMenus;
import com.panita.enriquecraft.profile.message.EmblemTooltip;
import com.panita.enriquecraft.profile.service.EmblemPlaceholders;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.team.config.TeamConfig;
import com.panita.enriquecraft.team.data.Teams;
import com.panita.enriquecraft.staff.gui.StaffMenus;
import com.panita.enriquecraft.staff.gui.StaffTool;
import com.panita.enriquecraft.team.gui.TeamMenus;
import com.panita.enriquecraft.team.gui.TeamStaffMenus;
import com.panita.enriquecraft.team.message.TeamChatView;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamChat;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamEmblemSync;
import com.panita.enriquecraft.team.service.TeamEmblems;
import com.panita.enriquecraft.team.service.TeamProfiles;
import com.panita.enriquecraft.team.service.TeamService;

import java.util.List;
import java.util.Optional;

/**
 * Teams of players, made and managed by staff with {@code /staff team}. A team has a name, a description, a color, a prank level and a
 * base in the Overworld and the Nether, and its players write to each other in the team chat. The emblem of a team is an ordinary
 * emblem of the Panita website told apart by its id, which only the players of the team may show. Registered after the profile module,
 * whose emblems it uses, and after chat, whose channels it adds to.
 */
public final class TeamModule implements EnriquecraftModule {

    private static final String TEAMS_FILE = "teams.snbt";

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(TeamMessages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        TeamConfig config = services.get(TeamConfig.class);
        ProfileService profiles = services.get(ProfileService.class);
        Messenger messenger = services.get(Messenger.class);
        var store = services.get(WorldData.class).register(TEAMS_FILE, Teams.CODEC, Teams.EMPTY);

        TeamService teams = new TeamService(store::get, store::set,
                id -> profiles.prankLevels().stream().anyMatch(level -> level.id().equals(id)),
                () -> profiles.prankLevels().stream().map(EmblemView::id).findFirst().orElse(""));
        TeamEmblems emblems = new TeamEmblems(config, teams);
        profiles.decideEmblemsBy(emblems::allows);

        TeamChatView chatView = new TeamChatView(messenger, services.get(ChatHeads.class), services.get(SenderNameView.class),
                services.get(EmblemPlaceholders.class), profiles, emblems, services.get(InlineArts.class));
        TeamChat chat = new TeamChat(teams, services.get(ChatService.class), chatView, services.get(HeldPlayers.class),
                services.get(MuteService.class), services.get(IgnoreService.class), services.get(PingSounds.class), new ConfiguredSounds(), config);
        services.get(RoutedChannels.class).register(chat);

        TeamEmblemSync emblemSync = new TeamEmblemSync(profiles.catalog(), config, services.get(ProfileConfig.class).cacheSeconds::get,
                services.get(LinkConfig.class).autoFetch::get);
        services.register(TeamEmblemSync.class, emblemSync);

        TeamView view = new TeamView(messenger);
        TeamMenus menus = new TeamMenus(services.get(UiService.class), teams, emblems, profiles, services.get(EmblemTooltip.class),
                services.get(ProfileMenus.class), services.get(SkinMemory.class), services.get(DialogService.class), view, services.get(BaseSwapView.class), emblemSync);
        profiles.useTeams(new TeamProfiles(teams, emblems, profiles, menus));

        services.register(TeamService.class, teams);
        services.register(TeamEmblems.class, emblems);
        services.register(TeamChat.class, chat);
        services.register(TeamView.class, view);
        services.register(TeamMenus.class, menus);
        TeamEdits edits = new TeamEdits(teams, emblems, profiles, services.get(KnownPlayers.class), view);
        services.register(TeamEdits.class, edits);

        TeamStaffMenus staffMenus = new TeamStaffMenus(services.get(UiService.class), teams, edits, menus, emblems, profiles, emblemSync);
        services.get(StaffMenus.class).tools().register(new StaffTool(List.of("staff", "team"), TeamMenus.standIn(),
                TeamMessages.Staff.NAME, TeamMessages.Staff.LORE, staffMenus::list));
    }
}
