package com.panita.enriquecraft.profile.service;

import com.panita.enriquecraft.Enriquecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/**
 * Takes a player out of the locator bar, or puts them back: a player who does not share where they are neither shows on the bar of the
 * others nor sees the others on theirs. It zeroes the player's waypoint transmit range, the way the game does for a mob head, and their
 * waypoint receive range, which the game reads to know whether a player receives waypoints at all ({@code isReceivingWaypoints}); the
 * game itself then stops tracking (it checks dirty attributes on the player's next tick), so nothing has to be untracked here. It is
 * all on the server, so a client without the companion gets it too. The modifiers are transient: a new player entity (join, respawn)
 * starts without them, so the choice is applied again from {@link #refresh}.
 */
public final class LocatorBarService {

    static final Identifier HIDDEN_ID = Identifier.fromNamespaceAndPath(Enriquecraft.MOD_ID, "hidden_from_locator");
    static final AttributeModifier HIDDEN = new AttributeModifier(HIDDEN_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private final LocatorBarPreference preference;

    public LocatorBarService(LocatorBarPreference preference) {
        this.preference = preference;
    }

    /**
     * Shows the player on the locator bar of the others and the others on theirs when {@code shared} is true, and neither otherwise. Safe
     * to repeat.
     */
    public void apply(ServerPlayer player, boolean shared) {
        for (var attribute : List.of(Attributes.WAYPOINT_TRANSMIT_RANGE, Attributes.WAYPOINT_RECEIVE_RANGE)) {
            AttributeInstance range = player.getAttribute(attribute);
            if (range != null) {
                applyTo(range, shared);
            }
        }
    }

    static void applyTo(AttributeInstance range, boolean shared) {
        if (shared) {
            range.removeModifier(HIDDEN_ID);
        } else {
            range.addOrUpdateTransientModifier(HIDDEN);
        }
    }

    /** Applies the choice the player has saved. */
    public void refresh(ServerPlayer player) {
        apply(player, preference.isShared(player));
    }
}
