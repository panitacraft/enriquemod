package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.ConfirmMenu;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiPagedMenu;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * The players of a team, each one's head, those online first. Clicking a head opens that player's profile; right click takes them out of
 * the team, after confirming. The last control adds a player by name, from those online or on the whitelist.
 */
final class TeamMembersMenu extends UiPagedMenu<TeamMember> {

    private static final int NAME_MAX = 16;

    private final TeamStaffMenus menus;
    private final String teamId;

    TeamMembersMenu(TeamStaffMenus menus, UiMenu team, String teamId) {
        super(menus.ui(), team);
        this.menus = menus;
        this.teamId = teamId;
    }

    @Override
    protected Component title() {
        return factory().text(TeamMessages.Staff.MEMBERS_TITLE);
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(Items.PLAYER_HEAD);
    }

    @Override
    protected List<TeamMember> entries() {
        return menus.teams().find(teamId).map(team -> menus.menus().membersOf(viewer(), team)).orElse(List.of());
    }

    @Override
    protected Optional<Function<TeamMember, String>> searchText() {
        return Optional.of(TeamMember::name);
    }

    @Override
    protected UiElement render(UiBuilder builder, TeamMember member) {
        boolean online = menus.menus().isOnline(viewer(), member);
        List<Component> lines = List.of(factory().text(online ? TeamMessages.Staff.MEMBER_ONLINE : TeamMessages.Staff.MEMBER_OFFLINE), Component.empty(),
                ClickHints.left(factory(), TeamMessages.Staff.MEMBER_PROFILE), ClickHints.right(factory(), TeamMessages.Staff.MEMBER_REMOVE));
        return builder.button(menus.menus().headOf(viewer(), member), Component.literal(member.name()), lines, click -> {
            if (click.isLeft()) {
                menus.menus().profileMenus().openOf(click.player(), member.name());
            } else if (click.isRight()) {
                confirmRemove(member).open(click.player());
            }
        });
    }

    private ConfirmMenu confirmRemove(TeamMember member) {
        String teamName = menus.teams().find(teamId).map(Team::displayName).orElse(teamId);
        return new ConfirmMenu(ui(), this, factory().text(TeamMessages.Staff.REMOVE_TITLE), menus.menus().headOf(viewer(), member),
                factory().text(Message.plain(TeamMessages.Staff.REMOVE_HEADLINE).with("player", member.name()).with("name", teamName)),
                List.of(factory().text(TeamMessages.Staff.REMOVE_WARNING)), player -> {
                    menus.edits().removePlayer(player.createCommandSourceStack(), teamId, member.name());
                    this.open(player);
                });
    }

    @Override
    protected UiElement extraControl(UiBuilder builder) {
        return builder.button(ButtonRole.SUCCESS, new ItemStack(Items.EMERALD), factory().text(TeamMessages.Staff.ADD),
                List.of(factory().text(TeamMessages.Staff.ADD_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamValueMenu(menus, this, TeamMessages.Staff.ADD_TITLE, new ItemStack(Items.PLAYER_HEAD), TeamMessages.Staff.ADD_HINT, "",
                                NAME_MAX, (player, text) -> menus.edits().addPlayer(player.createCommandSourceStack(), teamId, text.strip()))
                                .open(click.player());
                    }
                });
    }
}
