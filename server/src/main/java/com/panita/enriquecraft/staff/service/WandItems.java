package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.gui.MenuFactory;
import com.panita.enriquecraft.core.item.CustomItemTag;
import com.panita.enriquecraft.core.message.StyledWrap;
import com.panita.enriquecraft.staff.data.SavedItem;
import com.panita.enriquecraft.staff.message.StaffMessages;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntSupplier;

/**
 * Builds the wands and recognizes them. They are built at each use, not stored, so a change to the messages file shows in
 * the next wand handed out; what makes an item a wand is only its custom item mark and its item, never its name or lore.
 */
public final class WandItems {

    /** Who the wands say they come from in the custom items menu: nobody, they ship with the mod. */
    private static final UUID NO_AUTHOR = new UUID(0L, 0L);

    private final MenuFactory factory;
    private final IntSupplier loreWidth;

    /** @param loreWidth the characters of a line of lore, so a description does not make the tooltip as wide as one line of it */
    public WandItems(MenuFactory factory, IntSupplier loreWidth) {
        this.factory = factory;
        this.loreWidth = loreWidth;
    }

    public ItemStack create(StaffWand wand) {
        ItemStack stack = factory.item(wand.item())
                .name(wand.displayName())
                .loreLines(StyledWrap.lines(factory.text(wand.description()), loreWidth.getAsInt()))
                .loreLines(StyledWrap.lines(factory.text(StaffMessages.Wands.STAFF_ONLY_LORE), loreWidth.getAsInt()))
                .glint()
                .build();
        // A "full stack" of a wand is one wand
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        CustomItemTag.apply(stack, wand.itemName());
        return stack;
    }

    /** The wands as entries of the custom items menu. */
    public List<SavedItem> entries() {
        return Arrays.stream(StaffWand.values())
                .map(wand -> new SavedItem(wand.itemName(), create(wand), NO_AUTHOR, "", Instant.EPOCH))
                .toList();
    }

    /** The wand a stack is, or empty for any other item, including an unmarked stick or rod and a mark on the wrong item. */
    public static Optional<StaffWand> wandOf(ItemStack stack) {
        return CustomItemTag.nameOf(stack).flatMap(name -> Arrays.stream(StaffWand.values())
                .filter(wand -> wand.itemName().equals(name) && stack.is(wand.item()))
                .findFirst());
    }
}
