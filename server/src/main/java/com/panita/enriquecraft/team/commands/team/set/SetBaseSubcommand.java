package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamEdits;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Optional;

/**
 * {@code /staff team set base <team> [x y z | clear]}: defines where the base of the team is, in the Overworld. With no coordinates it is
 * where the staff member stands, who must be in the Overworld; {@code clear} takes the base away.
 */
@CommandSpec(name = "base", parent = SetSubcommand.class, description = TeamMessages.Command.SET_BASE_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetBaseSubcommand implements ModCommand {

    private static final String POSITION_ARGUMENT = "position";
    private static final String CLEAR = "clear";

    private final PlayerOnly playerOnly;
    private final TeamService teams;
    private final TeamEdits edits;

    public SetBaseSubcommand(PlayerOnly playerOnly, TeamService teams, TeamEdits edits) {
        this.playerOnly = playerOnly;
        this.teams = teams;
        this.edits = edits;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams)
                .executes(playerOnly.executes(this::here))
                .then(Commands.literal(CLEAR).executes(context -> apply(context, Optional.empty())))
                .then(Commands.argument(POSITION_ARGUMENT, ServerCompat.get().blockPosArgument())
                        .executes(context -> apply(context, Optional.of(BlockPosArgument.getBlockPos(context, POSITION_ARGUMENT))))));
    }

    /** The base is where the staff member stands, which only counts in the Overworld. */
    private int here(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        return edits.markBase(player, TeamArgument.read(context)) ? Command.SINGLE_SUCCESS : 0;
    }

    /** @param base the new base; empty takes it away */
    private int apply(CommandContext<CommandSourceStack> context, Optional<BlockPos> base) {
        return edits.setBase(context.getSource(), TeamArgument.read(context), base) ? Command.SINGLE_SUCCESS : 0;
    }
}
