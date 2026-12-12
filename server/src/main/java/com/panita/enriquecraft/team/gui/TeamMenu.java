package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ChestStyle;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.profile.message.BaseDisplay;
import com.panita.enriquecraft.profile.message.ProfileMessages;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamProfiles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A team in full, for any player: its emblem and name, its prank level and description, and its players, each one a card that opens
 * their profile. The client companion's screen has two columns on top (the emblem and the description), two below them (the prank level
 * and the base) and the players under those; players without it
 * see the same facts as a dialog ({@link TeamDialog}). The data is read again on every redraw. The base of the team, in the Overworld,
 * swaps to its equivalent in the Nether when it is clicked, and back.
 */
final class TeamMenu extends UiMenu {

    private static final int CARDS_PER_ROW = 4;
    private static final int MEMBERS_HEIGHT = 120;
    private static final int BASE_COLOR = 0x8E8E8E;

    private final TeamMenus menus;
    private final String teamId;
    // Whether the base is shown as its equivalent in the Nether; flipped by a click on it
    private boolean baseSwapped;

    TeamMenu(TeamMenus menus, UiMenu back, String teamId) {
        super(menus.ui(), back);
        this.menus = menus;
        this.teamId = teamId;
    }

    Optional<Team> team() {
        return menus.teams().find(teamId);
    }

    UiMenu back() {
        return previous();
    }

    boolean baseSwapped() {
        return baseSwapped;
    }

    /** Shows the base in the other dimension, or back; for the dialog, whose button cannot redraw by itself. */
    void swapBase() {
        baseSwapped = !baseSwapped;
    }

    @Override
    protected Component title() {
        return team().map(team -> (Component) Component.literal(team.displayName()).withColor(TeamProfiles.rgb(team))).orElse(Component.empty());
    }

    @Override
    protected ItemStack icon() {
        return team().map(team -> menus.tooltip().icon(menus.emblemOf(team))).orElse(new ItemStack(Items.NAME_TAG));
    }

    @Override
    protected ChestStyle chestStyle() {
        return ChestStyle.FILLED;
    }

    @Override
    protected boolean openFallback(ServerPlayer player) {
        return TeamDialog.show(menus, player, this);
    }

    @Override
    protected UiElement describe(UiBuilder builder) {
        Optional<Team> found = team();
        if (found.isEmpty()) {
            return new UiElement.Column(List.of(new UiElement.Label(factory().text(Message.plain(TeamMessages.Result.NO_TEAM).with("id", teamId))),
                    new UiElement.Row(List.of(controls(builder)))));
        }
        Team team = found.get();
        EmblemView emblem = menus.emblemOf(team);
        EmblemView prank = menus.prankOf(team);
        menus.tooltip().announce(viewer(), List.of(emblem, prank));

        List<UiElement> body = new ArrayList<>();
        body.add(new UiElement.Spacer());
        // Two columns: the emblem and the description
        List<UiElement> top = new ArrayList<>();
        top.add(new UiElement.Row(List.of(new UiElement.Detail(menus.tooltip().icon(emblem), Component.empty(), List.of()))));
        if (!team.description().isBlank()) {
            top.add(new UiElement.Spacer());
            top.add(new UiElement.Row(List.of(new UiElement.Column(List.of(new UiElement.Note(menus.tooltip().note(team.description()))), UiElement.Align.START))));
        }
        body.add(new UiElement.Row(top));
        body.add(new UiElement.Spacer());
        // Two columns again below: the prank level and the base
        body.add(new UiElement.Row(List.of(
                new UiElement.Column(prankColumn(prank), UiElement.Align.START),
                new UiElement.Divider(),
                new UiElement.Column(baseColumn(builder, team), UiElement.Align.START))));
        body.add(new UiElement.Divider());
        body.addAll(members(builder, team));
        body.add(controls(builder));
        return new UiElement.Column(body);
    }

    /** The prank level of the team. */
    private List<UiElement> prankColumn(EmblemView prank) {
        return List.of(label(white(TeamMessages.View.FIELD_PRANK)), label(menus.tooltip().title(prank)));
    }

    /** The base, which swaps between the Overworld and the Nether when clicked, as a player's does in their profile; nothing without one. */
    private List<UiElement> baseColumn(UiBuilder builder, Team team) {
        List<UiElement> lines = new ArrayList<>();
        menus.baseOf(team).ifPresent(base -> {
            lines.add(label(white(ProfileMessages.Menu.FIELD_BASE)));
            lines.add(BaseDisplay.canSwap(base) ? menus.baseSwap().button(builder, base, baseSwapped, BASE_COLOR, () -> {
                baseSwapped = !baseSwapped;
                refresh();
            }) : label(menus.baseSwap().value(base, false, BASE_COLOR)));
        });
        return lines;
    }

    /** The players of the team as cards, those online first, a few to a row. */
    private List<UiElement> members(UiBuilder builder, Team team) {
        List<UiElement> parts = new ArrayList<>();
        parts.add(label(white(Message.plain(TeamMessages.View.MEMBERS).with("count", team.members().size()))));
        if (team.members().isEmpty()) {
            parts.add(label(factory().text(TeamMessages.View.NO_MEMBERS)));
            return parts;
        }
        List<TeamMember> members = menus.membersOf(viewer(), team);
        List<UiElement> rows = new ArrayList<>();
        for (int start = 0; start < members.size(); start += CARDS_PER_ROW) {
            List<UiElement> cards = new ArrayList<>();
            for (TeamMember member : members.subList(start, Math.min(members.size(), start + CARDS_PER_ROW))) {
                cards.add(card(builder, member));
            }
            rows.add(new UiElement.Row(cards));
        }
        parts.add(new UiElement.Scroll(new UiElement.Column(rows), MEMBERS_HEIGHT));
        return parts;
    }

    /** One player: their head above their name, which is white while they are online; pressing it opens their profile. */
    private UiElement card(UiBuilder builder, TeamMember member) {
        boolean online = menus.isOnline(viewer(), member);
        Component name = Component.literal(member.name()).withStyle(online ? ChatFormatting.WHITE : ChatFormatting.GRAY);
        List<Component> tooltip = List.of(factory().text(online ? TeamMessages.View.ONLINE : TeamMessages.View.OFFLINE), Component.empty(),
                ClickHints.left(factory(), TeamMessages.View.MEMBER_PROFILE));
        return builder.detail(menus.headOf(viewer(), member), name, List.of(), tooltip, click -> {
            if (click.isLeft()) {
                menus.profileMenus().openOf(click.player(), member.name());
            }
        });
    }

    private UiElement controls(UiBuilder builder) {
        List<UiElement> buttons = new ArrayList<>();
        if (previous() != null) {
            buttons.add(builder.button(ButtonRole.BACK, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.BACK), List.of(),
                    click -> previous().open(click.player())));
        }
        buttons.add(builder.button(ButtonRole.CLOSE, new ItemStack(Items.BARRIER), factory().text(Messages.Gui.CLOSE), List.of(),
                click -> ui().close(click.player())));
        return new UiElement.Row(buttons);
    }

    /** Wrapped, since a screen only keeps the colors of the parts of a text, and draws the text itself in its own gray. */
    private static UiElement.Label label(Component text) {
        return new UiElement.Label(Component.empty().append(text));
    }

    /** A title in white, whatever color the administrator's text for it has. */
    private Component white(String template) {
        return white(Message.plain(template));
    }

    private Component white(Message message) {
        return Component.literal(factory().text(message).getString()).withStyle(ChatFormatting.WHITE);
    }
}
