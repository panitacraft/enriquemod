package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.dialog.DialogButton;
import com.panita.enriquecraft.core.dialog.DialogSpec;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.ui.PlayerHeads;
import com.panita.enriquecraft.profile.data.ProfileDetails;
import com.panita.enriquecraft.profile.message.BaseDisplay;
import com.panita.enriquecraft.profile.message.ProfileMessages;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.data.TeamMember;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamProfiles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/**
 * The team for players without the client companion, as one of the game's dialogs: the emblem and name, the prank level, the
 * description and the players, those online first, each with their head. Like the facts of the companion's screen it is read when it is
 * shown. A button goes back to the screen the player came from, or closes the dialog.
 */
final class TeamDialog {

    private static final int WIDTH = 260;
    private static final String BACK = "back";
    private static final String CLOSE = "close";
    private static final String BASE_SWAP = "base_swap";
    private static final int BASE_COLOR = 0xFFFFFF;

    private TeamDialog() {
    }

    /** @return whether a dialog was shown */
    static boolean show(TeamMenus menus, ServerPlayer player, TeamMenu menu) {
        Optional<Team> found = menu.team();
        if (found.isEmpty()) {
            return false;
        }
        Team team = found.get();
        EmblemView emblem = menus.emblemOf(team);
        EmblemView prank = menus.prankOf(team);
        menus.tooltip().announce(player, List.of(emblem, prank));
        var factory = menus.ui().factory();

        MutableComponent name = Component.empty().append(menus.tooltip().glyph(emblem)).append(Component.literal(" "))
                .append(Component.literal(team.displayName()).withStyle(ChatFormatting.BOLD).withColor(TeamProfiles.rgb(team)));
        MutableComponent facts = Component.empty().append(name).append(Component.literal("\n"))
                .append(factory.text(TeamMessages.View.FIELD_PRANK)).append(Component.literal(" ")).append(menus.tooltip().title(prank));
        Optional<ProfileDetails.Base> base = menus.baseOf(team);
        base.ifPresent(position -> facts.append(Component.literal("\n")).append(factory.text(ProfileMessages.Menu.FIELD_BASE))
                .append(Component.literal(" ")).append(menus.baseSwap().value(position, menu.baseSwapped(), BASE_COLOR)));
        if (!team.description().isBlank()) {
            facts.append(Component.literal("\n")).append(Component.literal(team.description()).withStyle(ChatFormatting.GRAY));
        }
        DialogSpec.Builder spec = DialogSpec.builder(menu.title()).width(WIDTH).body(facts)
                .body(members(menus, player, team));
        // A click on text cannot be answered here, so showing the base in the other dimension is a button
        base.filter(BaseDisplay::canSwap).ifPresent(position -> spec.button(menus.baseSwap().dialogButton(BASE_SWAP, position, menu.baseSwapped())));
        boolean hasBack = menu.back() != null;
        spec.cancel(new DialogButton(hasBack ? BACK : CLOSE, factory.text(hasBack ? ProfileMessages.Dialogs.BACK : ProfileMessages.Edit.DIALOG_CLOSE)));
        return menus.dialogs().show(player, spec.build(), (viewer, button, values) -> {
            if (BASE_SWAP.equals(button)) {
                menu.swapBase();
                show(menus, viewer, menu);
            } else if (BACK.equals(button) && menu.back() != null) {
                menu.back().open(viewer);
            }
        });
    }

    /** "Miembros (n):" and one line for each player, with their head. */
    private static Component members(TeamMenus menus, ServerPlayer viewer, Team team) {
        var factory = menus.ui().factory();
        MutableComponent text = Component.empty().append(factory.text(Message.plain(TeamMessages.View.MEMBERS).with("count", team.members().size())));
        if (team.members().isEmpty()) {
            return text.append(Component.literal("\n")).append(factory.text(TeamMessages.View.NO_MEMBERS));
        }
        for (TeamMember member : menus.membersOf(viewer, team)) {
            boolean online = menus.isOnline(viewer, member);
            text.append(Component.literal("\n")).append(PlayerHeads.glyph(member.id(), menus.skinOf(member))).append(Component.literal(" "))
                    .append(Component.literal(member.name()).withStyle(online ? ChatFormatting.WHITE : ChatFormatting.GRAY));
        }
        return text;
    }
}
