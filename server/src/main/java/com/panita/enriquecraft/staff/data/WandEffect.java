package com.panita.enriquecraft.staff.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * What the staff wands did to one player, which the next hit and the reset wand need to know. Only what is on is written, and a
 * record with nothing on is dropped.
 *
 * @param id              the player
 * @param name            their name when the wand was used, which is how the voice chat is freed while they are away
 * @param muted           silenced in the voice chat by the voice wand
 * @param adventure       put in adventure mode by the game mode wand
 * @param noPvp           cannot attack or be hurt by other players
 * @param restoreSurvival back to survival the next time they are let in: the reset wand reached them while they were away
 */
public record WandEffect(UUID id, String name, boolean muted, boolean adventure, boolean noPvp, boolean restoreSurvival) {

    public static final Codec<WandEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(WandEffect::id),
            Codec.STRING.fieldOf("name").forGetter(WandEffect::name),
            Codec.BOOL.optionalFieldOf("muted", false).forGetter(WandEffect::muted),
            Codec.BOOL.optionalFieldOf("adventure", false).forGetter(WandEffect::adventure),
            Codec.BOOL.optionalFieldOf("noPvp", false).forGetter(WandEffect::noPvp),
            Codec.BOOL.optionalFieldOf("restoreSurvival", false).forGetter(WandEffect::restoreSurvival)
    ).apply(instance, WandEffect::new));

    public static WandEffect none(UUID id, String name) {
        return new WandEffect(id, name, false, false, false, false);
    }

    /** Whether nothing is on, so the record has no reason to be kept. */
    public boolean isEmpty() {
        return !muted && !adventure && !noPvp && !restoreSurvival;
    }

    public WandEffect withName(String newName) {
        return new WandEffect(id, newName, muted, adventure, noPvp, restoreSurvival);
    }

    public WandEffect withMuted(boolean value) {
        return new WandEffect(id, name, value, adventure, noPvp, restoreSurvival);
    }

    public WandEffect withAdventure(boolean value) {
        return new WandEffect(id, name, muted, value, noPvp, restoreSurvival);
    }

    public WandEffect withNoPvp(boolean value) {
        return new WandEffect(id, name, muted, adventure, value, restoreSurvival);
    }

    public WandEffect withRestoreSurvival(boolean value) {
        return new WandEffect(id, name, muted, adventure, noPvp, value);
    }
}
