package com.panita.enriquecraft.team.commands.team.set;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.team.commands.team.TeamSubcommand;
import com.panita.enriquecraft.team.message.TeamMessages;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff team set}: the subcommands change the data of a team. It does nothing on its own.
 */
@CommandSpec(name = "set", parent = TeamSubcommand.class, description = TeamMessages.Command.SET_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class SetSubcommand implements ModCommand {

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        // Only the subcommands do something
    }
}
