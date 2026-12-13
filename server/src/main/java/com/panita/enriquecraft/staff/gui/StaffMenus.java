package com.panita.enriquecraft.staff.gui;

import com.mojang.brigadier.tree.CommandNode;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.staff.message.CoordinateView;
import com.panita.enriquecraft.staff.message.CustomItemView;
import com.panita.enriquecraft.staff.message.DeathInventoryView;
import com.panita.enriquecraft.staff.service.CoordinateService;
import com.panita.enriquecraft.staff.service.CustomItemService;
import com.panita.enriquecraft.staff.service.DeathInventoryService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Opens the staff menu and the menus it leads to. It holds what those menus need, so the command and the
 * client's key can open the menu without knowing about any of them.
 */
public final class StaffMenus {

    private final UiService ui;
    private final CoordinateService coordinates;
    private final CoordinateView coordinateView;
    private final CustomItemService customItems;
    private final CustomItemView customItemView;
    private final DeathInventoryService deaths;
    private final DeathInventoryView deathView;
    private final StaffTools tools = new StaffTools();

    public StaffMenus(UiService ui, CoordinateService coordinates, CoordinateView coordinateView,
                      CustomItemService customItems, CustomItemView customItemView, DeathInventoryService deaths,
                      DeathInventoryView deathView) {
        this.ui = ui;
        this.coordinates = coordinates;
        this.coordinateView = coordinateView;
        this.customItems = customItems;
        this.customItemView = customItemView;
        this.deaths = deaths;
        this.deathView = deathView;
    }

    /** Opens the staff menu with the tools the player may use. */
    public void open(ServerPlayer player) {
        new StaffMenu(ui, this, allowedFor(player), toolsFor(player)).open(player);
    }

    /** Where other modules add their tools to the staff menu. */
    public StaffTools tools() {
        return tools;
    }

    private List<StaffTool> toolsFor(ServerPlayer player) {
        return tools.all().stream().filter(tool -> mayUse(player, tool.command())).toList();
    }

    /** The menu of a section, with the staff menu to go back to. */
    UiMenu menuOf(StaffSection section, UiMenu staffMenu) {
        return switch (section) {
            case COORDINATES -> new CoordinatesMenu(ui, coordinates, coordinateView, staffMenu);
            case ITEMS -> new CustomItemsMenu(ui, customItems, customItemView, staffMenu);
            case DEATHS -> new DeathPlayersMenu(ui, deaths, deathView, staffMenu);
        };
    }

    private static Set<StaffSection> allowedFor(ServerPlayer player) {
        Set<StaffSection> allowed = EnumSet.noneOf(StaffSection.class);
        for (StaffSection section : StaffSection.values()) {
            if (mayUse(player, section.command())) {
                allowed.add(section);
            }
        }
        return allowed;
    }

    /** Whether the player may run the command, which is what grants access to a tool. */
    private static boolean mayUse(ServerPlayer player, List<String> command) {
        CommandNode<CommandSourceStack> node = ServerCompat.get().dispatcher(player.level().getServer()).findNode(command);
        return node != null && node.canUse(player.createCommandSourceStack());
    }
}
