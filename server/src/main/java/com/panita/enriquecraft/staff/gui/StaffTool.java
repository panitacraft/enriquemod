package com.panita.enriquecraft.staff.gui;

import com.panita.enriquecraft.core.ui.UiMenu;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A tool another module adds to the staff menu: what it is called, the command that grants access to it and the menu it opens. Like the
 * tools of the staff module it is offered only to players who may run that command.
 *
 * @param command the command path that grants access, as the command tree names it
 * @param icon    makes the item that stands for the tool; a supplier, since items cannot be made while modules are registered
 * @param title   the name of the tool, a template of the module's messages
 * @param lore    one line about what it is for
 * @param menu    makes the menu of the tool, given the staff menu it goes back to
 */
public record StaffTool(List<String> command, Supplier<ItemStack> icon, String title, String lore, Function<UiMenu, UiMenu> menu) {

    public StaffTool {
        command = List.copyOf(command);
    }
}
