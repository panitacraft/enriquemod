package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.team.commands.team.TeamArgument;
import com.panita.enriquecraft.team.data.Team;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.Level;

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
    private final TeamView view;

    public SetBaseSubcommand(PlayerOnly playerOnly, TeamService teams, TeamView view) {
        this.playerOnly = playerOnly;
        this.teams = teams;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(TeamArgument.id(teams)
                .executes(playerOnly.executes(this::here))
                .then(Commands.literal(CLEAR).executes(context -> apply(context, Optional.empty())))
                .then(Commands.argument(POSITION_ARGUMENT, BlockPosArgument.blockPos())
                        .executes(context -> apply(context, Optional.of(BlockPosArgument.getBlockPos(context, POSITION_ARGUMENT))))));
    }

    /** The base is where the staff member stands, which only counts in the Overworld. */
    private int here(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        if (!player.level().dimension().equals(Level.OVERWORLD)) {
            view.wrongDimension(context.getSource());
            return 0;
        }
        return apply(context, Optional.of(player.blockPosition()));
    }

    /** @param base the new base; empty takes it away */
    private int apply(CommandContext<CommandSourceStack> context, Optional<BlockPos> base) {
        String id = TeamArgument.read(context);
        if (teams.setBase(id, base) == TeamService.Outcome.NO_TEAM) {
            view.noTeam(context.getSource(), id);
            return 0;
        }
        Team team = teams.find(id).orElseThrow();
        base.ifPresentOrElse(position -> view.baseSet(context.getSource(), team, position), () -> view.baseCleared(context.getSource(), team));
        return Command.SINGLE_SUCCESS;
    }
}
