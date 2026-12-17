package com.panita.enriquecraft.staff.commands.staff;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.staff.message.StaffMessages;
import com.panita.enriquecraft.staff.message.StaffModeView;
import com.panita.enriquecraft.staff.service.StaffMode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * {@code /staff mode}: switches between being a regular player and being staff.
 */
@CommandSpec(name = "mode", description = StaffMessages.Mode.DESCRIPTION, parent = StaffCommand.class, access = PermissionLevel.GAMEMASTERS)
public final class ModeSubcommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final StaffMode mode;
    private final StaffModeView view;

    public ModeSubcommand(PlayerOnly playerOnly, StaffMode mode, StaffModeView view) {
        this.playerOnly = playerOnly;
        this.mode = mode;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> {
            StaffMode.Outcome outcome = mode.toggle(player);
            view.toggled(player, outcome);
            return outcome == StaffMode.Outcome.DEAD ? 0 : Command.SINGLE_SUCCESS;
        }));
    }
}
