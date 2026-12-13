package com.panita.enriquecraft.core.art;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

/**
 * Pictures that ship inside the client companion and that a menu item can ask to be drawn as. The server marks an ordinary item with the
 * id of a picture in its custom data, so no packet changes: the companion draws the picture in its place, every other client draws the
 * item itself, which is what a vanilla client and a chest see.
 */
public final class BundledIcons {

    /** The key in the custom data of an item that names the bundled picture a client companion draws in its place. */
    public static final String ITEM_KEY = "enriquecraft_icon";
    /** The picture that stands for a team whose emblem has no image. */
    public static final String TEAM = "team";

    private BundledIcons() {
    }

    /** The item with the picture marked on it. */
    public static ItemStack mark(ItemStack item, String icon) {
        CompoundTag mark = new CompoundTag();
        mark.putString(ITEM_KEY, icon);
        item.set(DataComponents.CUSTOM_DATA, CustomData.of(mark));
        return item;
    }

    /** The id of the picture the item asks for, if it asks for one. */
    public static Optional<String> idOf(ItemStack item) {
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return Optional.empty();
        }
        return Optional.of(data.copyTag().getStringOr(ITEM_KEY, "")).filter(id -> !id.isEmpty());
    }
}
