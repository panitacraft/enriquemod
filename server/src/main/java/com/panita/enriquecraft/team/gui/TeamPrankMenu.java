package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiPagedMenu;
import com.panita.enriquecraft.profile.service.EmblemView;
import com.panita.enriquecraft.team.message.TeamMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Where staff pick the prank level of a team, from every level of {@code profile.pranks} (the first one included, unlike a player's
 * choice). The level the team is at has a check, and choosing one goes back to the team.
 */
final class TeamPrankMenu extends UiPagedMenu<EmblemView> {

    private static final String CURRENT_BADGE = "✔";

    private final TeamStaffMenus menus;
    private final String teamId;

    TeamPrankMenu(TeamStaffMenus menus, UiMenu team, String teamId) {
        super(menus.ui(), team);
        this.menus = menus;
        this.teamId = teamId;
    }

    @Override
    protected Component title() {
        return factory().text(TeamMessages.Staff.PRANK_TITLE);
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(Items.SKELETON_SKULL);
    }

    @Override
    protected List<EmblemView> entries() {
        List<EmblemView> levels = menus.prankLevels();
        menus.tooltip().announce(viewer(), levels);
        return levels;
    }

    @Override
    protected UiElement render(UiBuilder builder, EmblemView level) {
        boolean current = menus.teams().find(teamId).map(team -> team.prank().equals(level.id())).orElse(false);
        List<Component> lines = new ArrayList<>(menus.tooltip().description(level));
        if (!lines.isEmpty()) {
            lines.add(Component.empty());
        }
        lines.add(current ? factory().text(TeamMessages.Staff.PRANK_CURRENT) : ClickHints.left(factory(), TeamMessages.Staff.PRANK_PICK));
        return builder.button(ButtonRole.NONE, menus.tooltip().icon(level), menus.tooltip().title(level), lines, current ? CURRENT_BADGE : "", click -> {
            if (click.isLeft() && menus.edits().setPrank(click.player().createCommandSourceStack(), teamId, level.id())) {
                previous().open(click.player());
            }
        });
    }
}
