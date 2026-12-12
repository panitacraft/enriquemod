package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreActions;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /ignore [global|discord|minecraft] <player> [all|chat|private]}: ignores a player, in the game, in Discord or both (the
 * default). Alone it shows who the player ignores, like {@code /ignore list}. Open to everyone: each player ignores for themselves
 * only.
 */
@CommandSpec(name = "ignore", description = ChatMessages.Ignore.DESCRIPTION)
public final class IgnoreCommand implements ModCommand {

    private final PlayerOnly playerOnly;
    private final IgnoreService ignores;
    private final IgnoreView view;
    private final IgnoreTree tree;

    public IgnoreCommand(PlayerOnly playerOnly, IgnoreService ignores, IgnoreActions actions, IgnoreView view, KnownPlayers known) {
        this.playerOnly = playerOnly;
        this.ignores = ignores;
        this.view = view;
        this.tree = new IgnoreTree(playerOnly, actions, view, known);
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(playerOnly.executes((context, player) -> {
            view.list(context.getSource(), ignores.listOf(player.getUUID()));
            return Command.SINGLE_SUCCESS;
        }));
        tree.attach(builder);
    }
}
