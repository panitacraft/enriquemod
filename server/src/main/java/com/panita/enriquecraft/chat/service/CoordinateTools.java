package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.message.CoordinateToolsView;
import com.panita.enriquecraft.core.service.ClipboardCopier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * The private coordinate commands: converting a position between the Overworld and the Nether, and copying where the player is.
 * Neither tells anyone else, so unlike sharing they need no checks on mutes, ignores or the PIN screen.
 */
public final class CoordinateTools {

    private final ClipboardCopier clipboard;
    private final CoordinateToolsView view;

    public CoordinateTools(ClipboardCopier clipboard, CoordinateToolsView view) {
        this.clipboard = clipboard;
        this.view = view;
    }

    /** Converts the position of the player into the other dimension. */
    public int convertHere(ServerPlayer player) {
        BlockPos position = player.blockPosition();
        return convert(player, position.getX(), position.getZ());
    }

    /**
     * Converts a position given by the player, taken to be in the dimension they are in.
     *
     * @return 1 when it was converted, 0 when the player is in a dimension that has no conversion, as a command reports
     */
    public int convert(ServerPlayer player, int x, int z) {
        Optional<NetherConversion.Result> result = NetherConversion.convert(player.level().dimension(), x, z);
        if (result.isEmpty()) {
            view.wrongDimension(player);
            return 0;
        }
        view.converted(player, result.get());
        return 1;
    }

    /** Copies where the player is, to the clipboard when their client can, and otherwise as a line they click. */
    public int copyHere(ServerPlayer player) {
        BlockPos position = player.blockPosition();
        String text = position.getX() + " " + position.getY() + " " + position.getZ();
        view.here(player, position, player.level().dimension(), text, clipboard.copy(player, text));
        return 1;
    }
}
