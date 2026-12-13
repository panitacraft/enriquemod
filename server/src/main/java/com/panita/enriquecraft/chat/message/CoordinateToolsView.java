package com.panita.enriquecraft.chat.message;

import com.panita.enriquecraft.chat.service.NetherConversion;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * What the coordinate tools show: a position in the chat that a click copies to the clipboard. The click only copies, so a position
 * can never run anything. Presentation only.
 */
public final class CoordinateToolsView {

    private final Messenger messenger;

    public CoordinateToolsView(Messenger messenger) {
        this.messenger = messenger;
    }

    /** The position the player gave or has, and the one it converts to, which a click copies. */
    public void converted(ServerPlayer player, NetherConversion.Result result) {
        Component origin = horizontal(result.fromX(), result.fromZ());
        Component converted = clickable(horizontal(result.toX(), result.toZ()), copyText(result.toX(), result.toZ()));
        messenger.send(player, Message.plain(ChatMessages.Coordinates.CONVERTED).prefixed()
                .with("from", Dimensions.coloredName(result.from()))
                .with("origin", origin)
                .with("to", Dimensions.coloredName(result.to()))
                .with("result", converted));
    }

    public void wrongDimension(ServerPlayer player) {
        messenger.send(player, Message.error(ChatMessages.Coordinates.WRONG_DIMENSION).prefixed());
    }

    /**
     * Tells the player where they are: that it was copied when their client did it, otherwise the position as a click that copies it.
     *
     * @param copied whether the client companion put the text in the clipboard
     */
    public void here(ServerPlayer player, BlockPos position, ResourceKey<Level> dimension, String copyText, boolean copied) {
        Component full = messenger.format(Message.plain(ChatMessages.Coordinates.POSITION_XYZ)
                .with("x", position.getX()).with("y", position.getY()).with("z", position.getZ()));
        messenger.send(player, Message.plain(copied ? ChatMessages.Coordinates.COPIED : ChatMessages.Coordinates.CLICK_TO_COPY).prefixed()
                .with("position", copied ? full : clickable(full, copyText))
                .with("dimension", Dimensions.displayName(dimension)));
    }

    /** What a click on a converted position copies: the two numbers, ready to paste where a position is asked for. */
    private static String copyText(int x, int z) {
        return x + " " + z;
    }

    private Component horizontal(int x, int z) {
        return messenger.format(Message.plain(ChatMessages.Coordinates.POSITION_XZ).with("x", x).with("z", z));
    }

    private Component clickable(Component text, String copyText) {
        Component hint = messenger.format(Message.plain(ChatMessages.Coordinates.COPY_HINT));
        return text.copy().withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(copyText))
                .withHoverEvent(new HoverEvent.ShowText(hint)));
    }
}
