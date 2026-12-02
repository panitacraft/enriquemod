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

/**
 * {@code /ignore}: root of the commands to ignore players. Alone it shows who the player ignores, like {@code /ignore list}.
 * Open to everyone: each player ignores for themselves only.
 */
@CommandSpec(name = "ignore", description = ChatMessages.Ignore.DESCRIPTION)
public final class IgnoreCommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final IgnoreService ignores;
    private final IgnoreView view;

    public IgnoreCommand(PlayerOnly playerOnly, IgnoreService ignores, IgnoreView view) {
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
