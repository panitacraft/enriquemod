package com.panita.enriquecraft.chat.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.service.CoordinateTools;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.server.level.ColumnPos;

/**
 * {@code /nethercoords [x z]}: converts the position of the player, or the one given, between the Overworld and the Nether, whichever
 * dimension the player is in. {@code /nc} runs the same command.
 */
@CommandSpec(name = "nethercoords", aliases = {"nc"}, description = ChatMessages.Coordinates.NETHER_DESCRIPTION)
public final class NetherCoordinatesCommand implements ModCommand {

    private static final String POSITION_ARGUMENT = "position";

    private final PlayerOnly playerOnly;
    private final CoordinateTools tools;

    public NetherCoordinatesCommand(PlayerOnly playerOnly, CoordinateTools tools) {
        this.playerOnly = playerOnly;
        this.tools = tools;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> tools.convertHere(player)))
                .then(Commands.argument(POSITION_ARGUMENT, ServerCompat.get().columnPosArgument())
                        .executes(playerOnly.executes((context, player) -> {
                            ColumnPos position = ColumnPosArgument.getColumnPos(context, POSITION_ARGUMENT);
                            return tools.convert(player, position.x(), position.z());
                        })));
    }
}
