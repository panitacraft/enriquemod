package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.network.NetworkProtocol;
import com.panita.enriquecraft.staff.data.StaffModeBackup;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

/**
 * Turns a staff member from a regular player into staff and back: entering puts away everything they have and where they stand and
 * gives them creative mode with an empty inventory, and leaving gives it all back in survival mode, where they stood.
 * <p>
 * The backup is attached to the player, so the game writes it in the same file as their inventory, in one step. That is what makes it
 * safe: whenever the server stops, the file holds either the regular player with their things or the staff member with the backup of
 * them, never one without the other. A file of its own could disagree with the player's, and either lose items or double them.
 * Having a backup is what being in staff mode means; there is no other record. Server thread only.
 */
public final class StaffMode {

    /** What running the command did. */
    public enum Outcome {
        ENTERED, LEFT,
        /** Everything was given back, but the place the player stood in is in a dimension the server no longer has. */
        LEFT_HERE,
        /** A dead player's things are gone or about to be replaced when they respawn, so nothing can be put away or given back. */
        DEAD
    }

    private static final AttachmentType<StaffModeBackup> BACKUP = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(NetworkProtocol.NAMESPACE, "staff_mode"),
            // Dying in staff mode makes a new player entity, which must still carry it
            builder -> builder.persistent(StaffModeBackup.CODEC).copyOnDeath());

    public boolean isActive(ServerPlayer player) {
        return player.hasAttached(BACKUP);
    }

    public Outcome toggle(ServerPlayer player) {
        if (!player.isAlive()) {
            return Outcome.DEAD;
        }
        // What is in a crafting grid or on the cursor goes back to the inventory, so it is neither left out nor carried over
        player.closeContainer();
        Outcome outcome = isActive(player) ? leave(player) : enter(player);
        // Now and not at the next autosave: a crash must not undo a change the player was already told of
        player.level().getServer().getPlayerList().saveAll();
        return outcome;
    }

    private static Outcome enter(ServerPlayer player) {
        player.setAttached(BACKUP, StaffModeBackup.of(player));
        player.getInventory().clearContent();
        player.setGameMode(GameType.CREATIVE);
        return Outcome.ENTERED;
    }

    private static Outcome leave(ServerPlayer player) {
        player.setGameMode(GameType.SURVIVAL);
        boolean placed = player.getAttachedOrThrow(BACKUP).restore(player);
        // Only once everything is back
        player.removeAttached(BACKUP);
        return placed ? Outcome.LEFT : Outcome.LEFT_HERE;
    }
}
