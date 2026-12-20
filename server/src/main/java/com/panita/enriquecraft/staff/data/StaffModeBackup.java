package com.panita.enriquecraft.staff.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.panita.enriquecraft.staff.service.Teleporter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What a staff member had as a regular player when they entered staff mode, to give it back exactly when they leave it. Every stack
 * and effect in it is a copy, and it is given back as copies.
 *
 * @param items      the occupied slots of the inventory, armor and offhand included
 * @param attributes the base values and permanent modifiers, as the game saves them; the modifiers of worn items are not in it, since
 *                   the game adds those by itself
 * @param effects    the active effects with the time they had left
 * @param vitals     health, food and experience
 * @param place      where the player stood; absent in a backup made before it was kept
 */
public record StaffModeBackup(List<ItemStackWithSlot> items, List<AttributeInstance.Packed> attributes, List<MobEffectInstance> effects,
                              Vitals vitals, Optional<Place> place) {

    private static final Logger LOGGER = LoggerFactory.getLogger(StaffModeBackup.class);

    public static final Codec<StaffModeBackup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            tolerantList(ItemStackWithSlot.CODEC).fieldOf("items").forGetter(StaffModeBackup::items),
            tolerantList(AttributeInstance.Packed.CODEC).fieldOf("attributes").forGetter(StaffModeBackup::attributes),
            tolerantList(MobEffectInstance.CODEC).fieldOf("effects").forGetter(StaffModeBackup::effects),
            Vitals.CODEC.fieldOf("vitals").forGetter(StaffModeBackup::vitals),
            Place.CODEC.optionalFieldOf("place").forGetter(StaffModeBackup::place)
    ).apply(instance, StaffModeBackup::new));

    public StaffModeBackup {
        items = List.copyOf(items);
        attributes = List.copyOf(attributes);
        effects = List.copyOf(effects);
    }

    /**
     * A list that loses only the entries that cannot be read, as the game does with an inventory. Without it one item of a mod that was
     * removed would take the whole backup with it.
     */
    private static <T> Codec<List<T>> tolerantList(Codec<T> codec) {
        return codec.listOf().promotePartial(error -> LOGGER.error("Part of a staff mode backup could not be read and is lost: {}", error));
    }

    /** Copies what the player has now. */
    public static StaffModeBackup of(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        List<ItemStackWithSlot> items = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                items.add(new ItemStackWithSlot(slot, stack.copy()));
            }
        }
        return new StaffModeBackup(items, player.getAttributes().pack(),
                player.getActiveEffects().stream().map(MobEffectInstance::new).toList(), Vitals.of(player), Optional.of(Place.of(player)));
    }

    /**
     * Replaces what the player has now with what is in this backup, and sends them back where they stood.
     *
     * @return false when the place could not be gone back to (its dimension no longer exists); everything else is restored anyway
     */
    public boolean restore(ServerPlayer player) {
        // First, so the health and effects given back are not lost to a fall from where staff mode left the player
        boolean placed = place.map(saved -> saved.sendBack(player)).orElse(true);
        player.resetFallDistance();
        Inventory inventory = player.getInventory();
        inventory.clearContent();
        for (ItemStackWithSlot entry : items) {
            if (entry.isValidInContainer(inventory.getContainerSize())) {
                inventory.setItem(entry.slot(), entry.stack().copy());
            }
        }
        // Effects carry attribute modifiers of their own: the current ones go first, and the saved ones come back over the saved values
        player.removeAllEffects();
        restoreAttributes(player.getAttributes());
        effects.forEach(effect -> player.addEffect(new MobEffectInstance(effect)));
        // Last, since the attributes and effects decide how much health and absorption the player can have
        vitals.restore(player);
        return placed;
    }

    /** Leaves the modifiers that are not saved alone: they come from worn items and from the game mode, and follow those by themselves. */
    private void restoreAttributes(AttributeMap current) {
        for (AttributeInstance.Packed changed : current.pack()) {
            AttributeInstance instance = current.getInstance(changed.attribute());
            changed.modifiers().stream().map(AttributeModifier::id).forEach(instance::removeModifier);
            current.resetBaseValue(changed.attribute());
        }
        for (AttributeInstance.Packed saved : attributes) {
            AttributeInstance instance = current.getInstance(saved.attribute());
            if (instance != null) {
                instance.setBaseValue(saved.baseValue());
                saved.modifiers().forEach(instance::addOrReplacePermanentModifier);
            }
        }
    }

    /** Where a player stood and which way they faced. */
    public record Place(ResourceKey<Level> dimension, double x, double y, double z, float yaw, float pitch) {

        static final Codec<Place> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Place::dimension),
                Codec.DOUBLE.fieldOf("x").forGetter(Place::x),
                Codec.DOUBLE.fieldOf("y").forGetter(Place::y),
                Codec.DOUBLE.fieldOf("z").forGetter(Place::z),
                Codec.FLOAT.fieldOf("yaw").forGetter(Place::yaw),
                Codec.FLOAT.fieldOf("pitch").forGetter(Place::pitch)
        ).apply(instance, Place::new));

        private static Place of(ServerPlayer player) {
            return new Place(player.level().dimension(), player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        }

        private boolean sendBack(ServerPlayer player) {
            return Teleporter.teleport(player, dimension, x, y, z, yaw, pitch) == Teleporter.Result.TELEPORTED;
        }
    }

    /**
     * @param level    the experience level
     * @param progress how far the player is to the next level, from 0 to 1
     * @param total    the experience points the game counts for the score
     */
    public record Vitals(float health, float absorption, int food, float saturation, int level, float progress, int total) {

        static final Codec<Vitals> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("health").forGetter(Vitals::health),
                Codec.FLOAT.fieldOf("absorption").forGetter(Vitals::absorption),
                Codec.INT.fieldOf("food").forGetter(Vitals::food),
                Codec.FLOAT.fieldOf("saturation").forGetter(Vitals::saturation),
                Codec.INT.fieldOf("level").forGetter(Vitals::level),
                Codec.FLOAT.fieldOf("progress").forGetter(Vitals::progress),
                Codec.INT.fieldOf("total").forGetter(Vitals::total)
        ).apply(instance, Vitals::new));

        private static Vitals of(ServerPlayer player) {
            return new Vitals(player.getHealth(), player.getAbsorptionAmount(), player.getFoodData().getFoodLevel(),
                    player.getFoodData().getSaturationLevel(), player.experienceLevel, player.experienceProgress, player.totalExperience);
        }

        private void restore(ServerPlayer player) {
            player.setHealth(health);
            player.setAbsorptionAmount(absorption);
            player.getFoodData().setFoodLevel(food);
            player.getFoodData().setSaturation(saturation);
            player.experienceLevel = level;
            player.experienceProgress = progress;
            player.totalExperience = total;
            // The game only sends the experience when the total changes, which it may not have
            player.connection.send(new ClientboundSetExperiencePacket(progress, total, level));
        }
    }
}
