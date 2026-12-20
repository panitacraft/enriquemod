package com.panita.enriquecraft.staff.data;

import com.panita.enriquecraft.MinecraftTestSupport;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffModeBackupTest {

    @BeforeAll
    static void startMinecraft() {
        MinecraftTestSupport.bootstrap();
    }

    private static StaffModeBackup sample() {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.set(DataComponents.CUSTOM_NAME, Component.literal("Espada"));
        return new StaffModeBackup(
                List.of(new ItemStackWithSlot(0, sword), new ItemStackWithSlot(Inventory.SLOT_OFFHAND, new ItemStack(Items.TORCH, 12))),
                List.of(new AttributeInstance.Packed(Attributes.MAX_HEALTH, 30.0, List.of(new AttributeModifier(
                        Identifier.withDefaultNamespace("extra"), 4.0, AttributeModifier.Operation.ADD_VALUE)))),
                List.of(new MobEffectInstance(MobEffects.SPEED, 1200, 2)),
                new StaffModeBackup.Vitals(17.5F, 2.0F, 13, 1.5F, 42, 0.25F, 4321),
                Optional.of(new StaffModeBackup.Place(Level.NETHER, 12.5, 70.0, -340.25, 90.0F, -15.0F)));
    }

    private static Tag encoded() {
        return StaffModeBackup.CODEC.encodeStart(MinecraftTestSupport.ops(), sample()).getOrThrow();
    }

    private static StaffModeBackup decoded(Tag tag) {
        return StaffModeBackup.CODEC.parse(MinecraftTestSupport.ops(), tag).getOrThrow();
    }

    @Test
    void comesBackExactlyFromTheFile() {
        StaffModeBackup backup = decoded(encoded());

        assertEquals(2, backup.items().size());
        for (int i = 0; i < 2; i++) {
            assertEquals(sample().items().get(i).slot(), backup.items().get(i).slot());
            assertTrue(ItemStack.matches(sample().items().get(i).stack(), backup.items().get(i).stack()));
        }
        assertEquals(sample().attributes(), backup.attributes());
        assertEquals(sample().effects(), backup.effects());
        assertEquals(sample().vitals(), backup.vitals());
        assertEquals(sample().place(), backup.place());
    }

    @Test
    void aBackupFromBeforeThePlaceWasKeptStillReads() {
        CompoundTag tag = (CompoundTag) encoded();
        tag.remove("place");

        StaffModeBackup backup = decoded(tag);

        assertEquals(Optional.empty(), backup.place());
        assertEquals(sample().vitals(), backup.vitals());
    }

    @Test
    void anItemThatNoLongerExistsDoesNotTakeTheRestWithIt() {
        CompoundTag tag = (CompoundTag) encoded();
        ((CompoundTag) tag.getListOrEmpty("items").get(0)).putString("id", "removedmod:gone");

        StaffModeBackup backup = decoded(tag);

        assertEquals(List.of(Inventory.SLOT_OFFHAND), backup.items().stream().map(ItemStackWithSlot::slot).toList());
        assertEquals(sample().effects(), backup.effects());
    }
}
