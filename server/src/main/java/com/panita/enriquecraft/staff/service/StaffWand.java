package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.staff.message.StaffMessages;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The wands of the staff. Each is a vanilla item marked as a custom item, so a plain stick or rod does nothing; the
 * name is both the custom item name and the id shown in the custom items menu.
 */
public enum StaffWand {

    VOICE("wand_voice", Items.BLAZE_ROD, StaffMessages.Wands.VOICE_NAME, StaffMessages.Wands.VOICE_LORE),
    GAME_MODE("wand_gamemode", Items.BONE, StaffMessages.Wands.GAME_MODE_NAME, StaffMessages.Wands.GAME_MODE_LORE),
    PVP("wand_pvp", Items.BREEZE_ROD, StaffMessages.Wands.PVP_NAME, StaffMessages.Wands.PVP_LORE),
    RESET("wand_reset", Items.NETHER_STAR, StaffMessages.Wands.RESET_NAME, StaffMessages.Wands.RESET_LORE),
    TELEPORT("wand_teleport", Items.STICK, StaffMessages.Wands.TELEPORT_NAME, StaffMessages.Wands.TELEPORT_LORE);

    private final String itemName;
    private final Item item;
    private final String displayName;
    private final String description;

    StaffWand(String itemName, Item item, String displayName, String description) {
        this.itemName = itemName;
        this.item = item;
        this.displayName = displayName;
        this.description = description;
    }

    /** The custom item name ({@code enriquecraft:<name>} on the item). */
    public String itemName() {
        return itemName;
    }

    public Item item() {
        return item;
    }

    /** Template of the item's name. */
    public String displayName() {
        return displayName;
    }

    /** Template of the line of lore that says what the wand does. */
    public String description() {
        return description;
    }
}
