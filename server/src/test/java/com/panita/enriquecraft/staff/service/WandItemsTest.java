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

    private static final int LORE_WIDTH = 30;

    @TempDir
    Path directory;

    private WandItems wands;

    @BeforeEach
    void createWands() {
        wands = new WandItems(MinecraftTestSupport.menuFactory(directory), () -> LORE_WIDTH);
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
    void theWandsUseTheItemsTheStaffAskedFor() {
        assertEquals(Items.BLAZE_ROD, StaffWand.VOICE.item());
        assertEquals(Items.BONE, StaffWand.GAME_MODE.item());
        assertEquals(Items.BREEZE_ROD, StaffWand.PVP.item());
        assertEquals(Items.NETHER_STAR, StaffWand.RESET.item());
        assertEquals(Items.STICK, StaffWand.TELEPORT.item());
    }

    @Test
    void aWandHasANameAndLoreThatSayWhatItDoes() {
        ItemStack stack = wands.create(StaffWand.VOICE);

        assertEquals("Varita de voz", stack.get(DataComponents.CUSTOM_NAME).getString());
        List<Component> lore = stack.get(DataComponents.LORE).lines();
        String description = lore.subList(0, lore.size() - 1).stream().map(Component::getString).collect(java.util.stream.Collectors.joining(" "));
        assertTrue(description.contains("silenciarlo"));
        assertTrue(description.contains("devolverle la voz"), "it says it toggles");
        assertTrue(lore.get(lore.size() - 1).getString().contains("staff"));
    }

    @Test
    void theDescriptionIsBrokenIntoShortLinesThatKeepTheirColor() {
        List<Component> lore = wands.create(StaffWand.PVP).get(DataComponents.LORE).lines();

        assertTrue(lore.size() > 2, "a long description takes several lines");
        for (Component line : lore) {
            assertTrue(line.getString().length() <= LORE_WIDTH, line.getString());
        }
        assertTrue(lore.subList(0, lore.size() - 1).stream().allMatch(line -> line.toFlatList().stream()
                .filter(part -> !part.getString().isEmpty()).allMatch(part -> part.getStyle().getColor() != null)));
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
        assertEquals(Optional.empty(), WandItems.wandOf(new ItemStack(Items.NETHER_STAR)));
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
        ItemStack wrong = new ItemStack(Items.COAL);
        CustomItemTag.apply(wrong, StaffWand.VOICE.itemName());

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
        ItemStack stack = wands.create(StaffWand.PVP);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Otro nombre"));

        assertEquals(Optional.of(StaffWand.PVP), WandItems.wandOf(stack));
    }

    @Test
    void theMenuEntriesAreTheWandsWithNoAuthor() {
        List<SavedItem> entries = wands.entries();

        assertEquals(List.of("wand_voice", "wand_gamemode", "wand_pvp", "wand_reset", "wand_teleport"), entries.stream().map(SavedItem::name).toList());
        entries.forEach(entry -> assertTrue(WandItems.wandOf(entry.stack()).isPresent(), entry.name()));
    }
}
