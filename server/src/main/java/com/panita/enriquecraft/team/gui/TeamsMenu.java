package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiPagedMenu;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Every team, each as its emblem, searchable by name and id. Hovering one says who it is; clicking opens everything about it. The last
 * control makes a new team.
 */
final class TeamsMenu extends UiPagedMenu<Team> {

    private final TeamStaffMenus menus;
    // The emblems are asked for once per viewing, on the first draw, since the viewer is only known then
    private boolean emblemsAsked;

    TeamsMenu(TeamStaffMenus menus, UiMenu staffMenu) {
        super(menus.ui(), staffMenu);
        this.menus = menus;
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(TeamMenus.standIn());
    }

    @Override
    protected Component title() {
        return factory().text(TeamMessages.Staff.LIST_TITLE);
    }

    @Override
    protected List<Team> entries() {
        if (!emblemsAsked) {
            emblemsAsked = true;
            menus.refreshEmblems(viewer(), this::refresh);
        }
        List<Team> teams = menus.teams().all();
        menus.tooltip().announce(viewer(), teams.stream().map(menus::emblemOf).toList());
        return teams;
    }

    @Override
    protected Optional<Function<Team, String>> searchText() {
        return Optional.of(team -> team.displayName() + " " + team.id());
    }

    @Override
    protected UiElement render(UiBuilder builder, Team team) {
        EmblemView emblem = menus.emblemOf(team);
        List<Component> lines = List.of(
                factory().text(Message.plain(TeamMessages.Staff.ENTRY_ID).with("id", team.id())),
                factory().text(Message.plain(TeamMessages.Staff.ENTRY_MEMBERS).with("count", team.members().size())),
                factory().text(Message.plain(TeamMessages.Staff.ENTRY_PRANK).with("level", menus.tooltip().title(menus.prankOf(team)))),
                Component.empty(),
                ClickHints.left(factory(), TeamMessages.Staff.OPEN_HINT));
        return builder.button(menus.iconOf(emblem), Component.literal(team.displayName()).withColor(TeamStaffMenus.rgb(team)), lines, click -> {
            if (click.isLeft()) {
                new TeamDetailMenu(menus, this, team.id()).open(click.player());
            }
        });
    }

    @Override
    protected UiElement extraControl(UiBuilder builder) {
        return builder.button(ButtonRole.SUCCESS, new ItemStack(Items.EMERALD), factory().text(TeamMessages.Staff.CREATE),
                List.of(factory().text(TeamMessages.Staff.CREATE_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamCreateMenu(menus, this).open(click.player());
                    }
                });
    }
}
