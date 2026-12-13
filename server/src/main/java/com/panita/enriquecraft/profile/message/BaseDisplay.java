package com.panita.enriquecraft.profile.message;

import com.panita.enriquecraft.chat.service.NetherConversion;
import com.panita.enriquecraft.profile.data.ProfileDetails;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * How a base is read in the Overworld and in the Nether, which the game scales by 8. A base in one of them can be shown as the
 * equivalent place in the other, which has no height of its own, so it is only the two horizontal coordinates; a base in the End has no
 * equivalent and is shown as it is. Pure logic; the screens draw it.
 */
public final class BaseDisplay {

    /**
     * What is shown of a base.
     *
     * @param dimension the dimension the text is in
     * @param text      the coordinates as read, {@code x, y, z} or, for the equivalent place, {@code x, z}
     * @param copy      the same as a click copies it, ready to paste where a position is asked for
     */
    public record Shown(ResourceKey<Level> dimension, String text, String copy) {
    }

    private BaseDisplay() {
    }

    /** Whether the base has an equivalent place in the other dimension, which it does in the Overworld and the Nether. */
    public static boolean canSwap(ProfileDetails.Base base) {
        return NetherConversion.convert(base.dimension(), base.x(), base.z()).isPresent();
    }

    /**
     * @param swapped whether to show the equivalent place in the other dimension; ignored for a base that has none
     */
    public static Shown shown(ProfileDetails.Base base, boolean swapped) {
        var other = NetherConversion.convert(base.dimension(), base.x(), base.z());
        if (swapped && other.isPresent()) {
            NetherConversion.Result result = other.get();
            return new Shown(result.to(), result.toX() + ", " + result.toZ(), result.toX() + " " + result.toZ());
        }
        return new Shown(base.dimension(), base.x() + ", " + base.y() + ", " + base.z(), base.x() + " " + base.y() + " " + base.z());
    }

    /** The dimension a click on the base shows next: the one it is not in now. */
    public static ResourceKey<Level> next(ProfileDetails.Base base, boolean swapped) {
        ResourceKey<Level> shown = shown(base, swapped).dimension();
        return shown.equals(Level.NETHER) ? Level.OVERWORLD : Level.NETHER;
    }
}
