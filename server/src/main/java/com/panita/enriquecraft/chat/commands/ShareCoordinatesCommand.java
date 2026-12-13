package com.panita.enriquecraft.chat.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.service.CoordinateSharing;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

/**
 * {@code /sharecoordinates [player]}: tells everyone where the player is, or only the player given. {@code /c}, {@code /coords}
 * and {@code /coordinateshare} run the same command.
 */
@CommandSpec(name = "sharecoordinates", aliases = {"c", "coords", "coordinateshare"}, description = ChatMessages.ShareCoordinates.DESCRIPTION)
public final class ShareCoordinatesCommand implements ModCommand {

    private static final String PLAYER_ARGUMENT = "player";

    private final PlayerOnly playerOnly;
    private final CoordinateSharing sharing;

    public ShareCoordinatesCommand(PlayerOnly playerOnly, CoordinateSharing sharing) {
        this.playerOnly = playerOnly;
        this.sharing = sharing;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> sharing.withEveryone(player)))
                .then(Commands.argument(PLAYER_ARGUMENT, ServerCompat.get().playerArgument())
                        .executes(playerOnly.executes((context, player) ->
                                sharing.withPlayer(player, EntityArgument.getPlayer(context, PLAYER_ARGUMENT)))));
    }
}
