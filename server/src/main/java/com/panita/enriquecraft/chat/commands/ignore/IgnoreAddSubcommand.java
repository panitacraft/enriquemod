package com.panita.enriquecraft.chat.commands.ignore;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.service.IgnoreActions;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import net.minecraft.commands.CommandSourceStack;

/**
 * {@code /ignore add [global|discord|minecraft] <player> [all|chat|private]}: the same as {@code /ignore} with those arguments, kept
 * so the command players already know keeps working.
 */
@CommandSpec(name = "add", parent = IgnoreCommand.class, description = ChatMessages.Ignore.ADD_DESCRIPTION)
public final class IgnoreAddSubcommand implements ModCommand {

    private final IgnoreTree tree;

    public IgnoreAddSubcommand(PlayerOnly playerOnly, IgnoreActions actions, IgnoreView view, KnownPlayers known) {
        this.tree = new IgnoreTree(playerOnly, actions, view, known);
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        tree.attach(builder);
    }
}
