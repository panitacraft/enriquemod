package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;

/** {@code /ignore list}: who the player ignores, and what of each. */
@CommandSpec(name = "list", parent = IgnoreCommand.class, description = ChatMessages.Ignore.LIST_DESCRIPTION)
public final class IgnoreListSubcommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final IgnoreService ignores;
    private final IgnoreView view;

    public IgnoreListSubcommand(PlayerOnly playerOnly, IgnoreService ignores, IgnoreView view) {
        this.playerOnly = playerOnly;
        this.ignores = ignores;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> {
            view.list(context.getSource(), ignores.listOf(player.getUUID()));
            return Command.SINGLE_SUCCESS;
        }));
    }
}
