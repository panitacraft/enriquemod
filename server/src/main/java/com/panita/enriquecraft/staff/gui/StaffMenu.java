package com.panita.enriquecraft.staff.gui;

import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ChestStyle;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.staff.message.StaffMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * The way in to every staff tool: one large icon per tool the player may use. Pressing one opens its menu,
 * which can go back here.
 */
final class StaffMenu extends UiMenu {

    private static final int ROW_WIDTH = 9;

    private final StaffMenus menus;
    /** Fixed when the menu is created: a chest cannot change while it is open. */
    private final List<StaffSection> sections;
    /** The tools other modules added, which the player may use; they follow the staff's own. */
    private final List<StaffTool> tools;

    StaffMenu(UiService ui, StaffMenus menus, Set<StaffSection> allowed) {
        this(ui, menus, allowed, List.of());
    }

    StaffMenu(UiService ui, StaffMenus menus, Set<StaffSection> allowed, List<StaffTool> tools) {
        super(ui, null);
        this.menus = menus;
        this.sections = List.of(StaffSection.values()).stream().filter(allowed::contains).toList();
        this.tools = List.copyOf(tools);
    }

    @Override
    protected Component title() {
        return factory().text(StaffMessages.Staff.MENU_TITLE);
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(Items.NETHER_STAR);
    }

    @Override
    protected ChestStyle chestStyle() {
        return ChestStyle.FILLED;
    }

    @Override
    protected UiElement describe(UiBuilder builder) {
        UiElement close = builder.button(ButtonRole.CLOSE, new ItemStack(Items.BARRIER), factory().text(Messages.Gui.CLOSE),
                List.of(), click -> ui().close(click.player()));
        UiElement none = new UiElement.Spacer();
        return new UiElement.Column(List.of(
                tools(builder),
                new UiElement.Row(List.of(none, none, none, none, close, none, none, none, none))));
    }

    /** The tools spread across one row, centered, with the same gap between each. */
    private UiElement tools(UiBuilder builder) {
        int count = sections.size() + tools.size();
        if (count == 0) {
            return new UiElement.Row(List.of(new UiElement.Label(factory().text(StaffMessages.Staff.NO_ACCESS))));
        }
        List<UiElement> cells = new ArrayList<>(Collections.nCopies(ROW_WIDTH, new UiElement.Spacer()));
        int[] slots = slotsFor(count);
        int next = 0;
        for (StaffSection section : sections) {
            cells.set(slots[next++], card(builder, new ItemStack(section.icon()), section.title(), section.lore(), back -> menus.menuOf(section, back)));
        }
        for (StaffTool tool : tools) {
            cells.set(slots[next++], card(builder, new ItemStack(tool.icon()), tool.title(), tool.lore(), tool.menu()));
        }
        return new UiElement.Row(cells);
    }

    private static int[] slotsFor(int count) {
        return switch (count) {
            case 1 -> new int[]{4};
            case 2 -> new int[]{2, 6};
            case 3 -> new int[]{1, 4, 7};
            case 4 -> new int[]{1, 3, 5, 7};
            default -> new int[]{0, 2, 4, 6, 8};
        };
    }

    /** One tool: its icon large, its name under it, and the menu it opens, which can go back here. */
    private UiElement card(UiBuilder builder, ItemStack icon, String title, String lore, Function<UiMenu, UiMenu> menu) {
        List<Component> tooltip = List.of(factory().text(lore), Component.empty(), ClickHints.left(factory(), StaffMessages.Staff.OPEN));
        return builder.detail(icon, factory().text(title), List.of(), tooltip, click -> {
            if (click.isLeft()) {
                menu.apply(this).open(click.player());
            }
        });
    }
}
