package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.core.item.CustomItemTag;
import com.panita.enriquecraft.staff.data.SavedItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WandItemsTest {

    @TempDir
    Path directory;

    private WandItems wands;

    @BeforeEach
    void createWands() {
        wands = new WandItems(MinecraftTestSupport.menuFactory(directory));
    }

    @Test
    void everyWandIsItsItemMarkedAsACustomItemAndRecognizedAsItself() {
        for (StaffWand wand : StaffWand.values()) {
            ItemStack stack = wands.create(wand);

            assertEquals(wand.item(), stack.getItem());
            assertTrue(CustomItemTag.is(stack, wand.itemName()));
            assertEquals(Optional.of(wand), WandItems.wandOf(stack));
        }
    }

    @Test
    void theThreeWandsUseTheItemsTheStaffAskedFor() {
        assertEquals(Items.BLAZE_ROD, StaffWand.MUTE.item());
        assertEquals(Items.BREEZE_ROD, StaffWand.UNMUTE.item());
        assertEquals(Items.STICK, StaffWand.TELEPORT.item());
    }

    @Test
    void aWandHasANameAndLoreThatSayWhatItDoes() {
        ItemStack stack = wands.create(StaffWand.MUTE);

        assertEquals("Varita de silencio", stack.get(DataComponents.CUSTOM_NAME).getString());
        List<Component> lore = stack.get(DataComponents.LORE).lines();
        assertEquals(2, lore.size());
        assertTrue(lore.get(0).getString().contains("silenciarlo"));
        assertTrue(lore.get(1).getString().contains("staff"));
    }

    @Test
    void aFullStackOfAWandIsOneWand() {
        assertEquals(1, wands.create(StaffWand.TELEPORT).getMaxStackSize());
    }

    @Test
    void plainItemsAreNotWands() {
        for (StaffWand wand : StaffWand.values()) {
            assertEquals(Optional.empty(), WandItems.wandOf(new ItemStack(wand.item())), wand.item().toString());
        }
        assertEquals(Optional.empty(), WandItems.wandOf(new ItemStack(Items.BONE)));
        assertEquals(Optional.empty(), WandItems.wandOf(ItemStack.EMPTY));
    }

    @Test
    void aNameAndLoreLikeAWandDoNotMakeAWand() {
        ItemStack fake = new ItemStack(Items.STICK);
        fake.set(DataComponents.CUSTOM_NAME, Component.literal("Varita de traslado"));
        fake.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Golpea a un jugador"))));

        assertEquals(Optional.empty(), WandItems.wandOf(fake));
    }

    @Test
    void theMarkOnTheWrongItemIsNotAWand() {
        ItemStack wrong = new ItemStack(Items.BONE);
        CustomItemTag.apply(wrong, StaffWand.MUTE.itemName());

        assertEquals(Optional.empty(), WandItems.wandOf(wrong));
    }

    @Test
    void anotherCustomItemIsNotAWand() {
        ItemStack stack = new ItemStack(Items.BLAZE_ROD);
        CustomItemTag.apply(stack, "espada");

        assertEquals(Optional.empty(), WandItems.wandOf(stack));
    }

    @Test
    void renamingAWandDoesNotTakeAwayWhatItIs() {
        ItemStack stack = wands.create(StaffWand.UNMUTE);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Otro nombre"));

        assertEquals(Optional.of(StaffWand.UNMUTE), WandItems.wandOf(stack));
    }

    @Test
    void theMenuEntriesAreTheWandsWithNoAuthor() {
        List<SavedItem> entries = wands.entries();

        assertEquals(List.of("wand_mute", "wand_unmute", "wand_teleport"), entries.stream().map(SavedItem::name).toList());
        entries.forEach(entry -> assertTrue(WandItems.wandOf(entry.stack()).isPresent(), entry.name()));
    }
}
