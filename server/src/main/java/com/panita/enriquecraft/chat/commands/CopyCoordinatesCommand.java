package com.panita.enriquecraft.chat.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.service.CoordinateTools;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /copycoords}: copies where the player is. {@code /cc} runs the same command.
 */
@CommandSpec(name = "copycoords", aliases = {"cc"}, description = ChatMessages.Coordinates.COPY_DESCRIPTION)
public final class CopyCoordinatesCommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final CoordinateTools tools;

    public CopyCoordinatesCommand(PlayerOnly playerOnly, CoordinateTools tools) {
        this.playerOnly = playerOnly;
        this.tools = tools;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> tools.copyHere(player)));
    }
}
