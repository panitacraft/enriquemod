package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ChestStyle;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.ConfirmMenu;
import com.panita.enriquecraft.core.ui.CopyText;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.staff.message.CoordinateView;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamRules;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A team in full for staff: its emblem large, its facts, and what can change about it (name in place of the title, description, color,
 * prank level, base, players, and deleting it after confirming). The team is read again on every redraw, so a change shows as soon as
 * it is made; if the team no longer exists the screen goes back to the list.
 */
final class TeamDetailMenu extends UiMenu {

    private static final int DESCRIPTION_MAX = 256;
    private static final int COLOR_MAX = 7;

    private final TeamStaffMenus menus;
    private final String teamId;

    TeamDetailMenu(TeamStaffMenus menus, UiMenu list, String teamId) {
        super(menus.ui(), list);
        this.menus = menus;
        this.teamId = teamId;
    }

    @Override
    protected Component title() {
        return factory().text(TeamMessages.Staff.DETAIL_TITLE);
    }

    @Override
    protected ItemStack icon() {
        return menus.teams().find(teamId).map(team -> menus.tooltip().icon(menus.emblemOf(team))).orElseGet(() -> new ItemStack(Items.BANNER.white()));
    }

    @Override
    protected ChestStyle chestStyle() {
        return ChestStyle.FILLED;
    }

    /** The client companion edits the name where it is shown: its title. */
    @Override
    protected UiElement describe(UiBuilder builder) {
        return describe(builder, true);
    }

    /** A chest cannot edit a title, so the name gets a field of its own below the item. */
    @Override
    protected UiElement describeChest(UiBuilder builder) {
        return describe(builder, false);
    }

    private UiElement describe(UiBuilder builder, boolean titleIsEditable) {
        Optional<Team> found = menus.teams().find(teamId);
        UiElement back = builder.button(ButtonRole.BACK, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.BACK), List.of(),
                click -> previous().open(click.player()));
        if (found.isEmpty()) {
            // The team was deleted while this was open: leave for the list, which cannot show it
            UiElement gone = new UiElement.Detail(new ItemStack(Items.BARRIER), Component.literal(teamId), List.of());
            return new UiElement.Column(List.of(gone, new UiElement.Row(List.of()), new UiElement.Row(List.of(back))));
        }
        Team team = found.get();
        EmblemView emblem = menus.emblemOf(team);
        menus.tooltip().announce(viewer(), List.of(emblem));

        UiElement.TextInput name = builder.input(factory().text(TeamMessages.Staff.DETAIL_NAME_HINT), team.displayName(), TeamRules.NAME_MAX,
                submit -> {
                    menus.edits().rename(submit.player().createCommandSourceStack(), teamId, submit.text());
                    refresh();
                });
        UiElement.Detail detail = new UiElement.Detail(menus.tooltip().icon(emblem),
                Component.literal(team.displayName()).withColor(TeamStaffMenus.rgb(team)), lines(team));

        UiElement none = new UiElement.Spacer();
        UiElement controls = new UiElement.Row(List.of(back, description(builder, team), color(builder, team), prank(builder, team),
                base(builder, team), members(builder), none, none, delete(builder, team)));
        if (titleIsEditable) {
            return new UiElement.Column(List.of(detail.withEditableTitle(name), controls));
        }
        return new UiElement.Column(List.of(detail, name, controls));
    }

    private List<Component> lines(Team team) {
        List<Component> lines = new ArrayList<>();
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_ID).with("id", CopyText.of(team.id()))));
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_EMBLEM).with("emblem", CopyText.of(menus.emblemId(team)))));
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_COLOR)
                .with("color", CopyText.of(Component.literal(team.color()).withColor(TeamStaffMenus.rgb(team)), team.color()))));
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_PRANK).with("level", menus.tooltip().title(menus.prankOf(team)))));
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_BASE).with("position", team.base()
                .<Component>map(base -> CoordinateView.position(base.getX(), base.getY(), base.getZ()))
                .orElseGet(() -> factory().text(TeamMessages.Staff.NONE)))));
        lines.add(factory().text(Message.plain(TeamMessages.Staff.DETAIL_MEMBERS).with("count", team.members().size())));
        if (!team.description().isBlank()) {
            lines.add(factory().text(TeamMessages.Staff.DETAIL_DESCRIPTION));
            lines.add(Component.literal(team.description()));
        }
        return lines;
    }

    private UiElement description(UiBuilder builder, Team team) {
        return builder.button(ButtonRole.NONE, new ItemStack(Items.WRITABLE_BOOK), factory().text(TeamMessages.Staff.DESCRIPTION_BUTTON),
                List.of(factory().text(TeamMessages.Staff.DESCRIPTION_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamValueMenu(menus, this, TeamMessages.Staff.DESCRIPTION_TITLE, new ItemStack(Items.WRITABLE_BOOK),
                                TeamMessages.Staff.DESCRIPTION_HINT, team.description(), DESCRIPTION_MAX,
                                (player, text) -> menus.edits().describe(player.createCommandSourceStack(), teamId, text)).open(click.player());
                    }
                });
    }

    private UiElement color(UiBuilder builder, Team team) {
        return builder.button(ButtonRole.NONE, new ItemStack(Items.DYE.purple()), factory().text(TeamMessages.Staff.COLOR_BUTTON),
                List.of(factory().text(TeamMessages.Staff.COLOR_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamValueMenu(menus, this, TeamMessages.Staff.COLOR_TITLE, new ItemStack(Items.DYE.purple()),
                                TeamMessages.Staff.COLOR_HINT, team.color(), COLOR_MAX,
                                (player, text) -> menus.edits().colorize(player.createCommandSourceStack(), teamId, text)).open(click.player());
                    }
                });
    }

    private UiElement prank(UiBuilder builder, Team team) {
        return builder.button(ButtonRole.NONE, new ItemStack(Items.SKELETON_SKULL), factory().text(TeamMessages.Staff.PRANK_BUTTON),
                List.of(factory().text(TeamMessages.Staff.PRANK_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamPrankMenu(menus, this, teamId).open(click.player());
                    }
                });
    }

    /** Left click marks where the staff member stands, right click takes the base away. */
    private UiElement base(UiBuilder builder, Team team) {
        return builder.button(ButtonRole.NONE, new ItemStack(Items.BED.red()), factory().text(TeamMessages.Staff.BASE_BUTTON),
                List.of(factory().text(TeamMessages.Staff.BASE_LORE), Component.empty(),
                        ClickHints.left(factory(), TeamMessages.Staff.BASE_MARK), ClickHints.right(factory(), TeamMessages.Staff.BASE_CLEAR)),
                click -> {
                    if (click.isLeft()) {
                        menus.edits().markBase(click.player(), teamId);
                    } else if (click.isRight()) {
                        menus.edits().setBase(click.player().createCommandSourceStack(), teamId, Optional.<BlockPos>empty());
                    } else {
                        return;
                    }
                    refresh();
                });
    }

    private UiElement members(UiBuilder builder) {
        return builder.button(ButtonRole.NONE, new ItemStack(Items.PLAYER_HEAD), factory().text(TeamMessages.Staff.MEMBERS_BUTTON),
                List.of(factory().text(TeamMessages.Staff.MEMBERS_LORE)), click -> {
                    if (click.isLeft()) {
                        new TeamMembersMenu(menus, this, teamId).open(click.player());
                    }
                });
    }

    private UiElement delete(UiBuilder builder, Team team) {
        return builder.button(ButtonRole.DANGER, new ItemStack(Items.LAVA_BUCKET), factory().text(TeamMessages.Staff.DELETE_BUTTON),
                List.of(factory().text(TeamMessages.Staff.DELETE_LORE)), click -> {
                    if (click.isLeft()) {
                        new ConfirmMenu(ui(), this, factory().text(TeamMessages.Staff.DELETE_TITLE), menus.tooltip().icon(menus.emblemOf(team)),
                                factory().text(Message.plain(TeamMessages.Staff.DELETE_HEADLINE).with("name", team.displayName())),
                                List.of(factory().text(TeamMessages.Staff.DELETE_WARNING)), player -> {
                                    menus.edits().delete(player.createCommandSourceStack(), teamId);
                                    previous().open(player);
                                }).open(click.player());
                    }
                });
    }
}
