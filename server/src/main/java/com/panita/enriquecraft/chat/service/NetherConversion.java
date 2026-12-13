package com.panita.enriquecraft.chat.service;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Converts a position between the Overworld and the Nether, which the game scales by 8 on the horizontal axes only. The Overworld
 * to the Nether rounds down, as the game does when it places a portal.
 */
public final class NetherConversion {

    /** How many Overworld blocks one block of the Nether is. */
    private static final int RATIO = 8;

    private NetherConversion() {
    }

    /**
     * @param from  the dimension the position is in
     * @param to    the dimension it was converted to
     * @param fromX the position as given
     * @param toX   the position as converted
     */
    public record Result(ResourceKey<Level> from, ResourceKey<Level> to, int fromX, int fromZ, int toX, int toZ) {
    }

    /** The position in the other dimension; empty when {@code dimension} is neither the Overworld nor the Nether. */
    public static Optional<Result> convert(ResourceKey<Level> dimension, int x, int z) {
        if (dimension.equals(Level.OVERWORLD)) {
            return Optional.of(new Result(Level.OVERWORLD, Level.NETHER, x, z, Math.floorDiv(x, RATIO), Math.floorDiv(z, RATIO)));
        }
        if (dimension.equals(Level.NETHER)) {
            return Optional.of(new Result(Level.NETHER, Level.OVERWORLD, x, z, x * RATIO, z * RATIO));
        }
        return Optional.empty();
    }
}
