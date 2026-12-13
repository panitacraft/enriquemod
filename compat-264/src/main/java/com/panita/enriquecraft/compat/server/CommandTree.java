package com.panita.enriquecraft.compat.server;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

/**
 * The tree of commands of the server in 26.4, which the game no longer keeps in {@code Commands}: it builds its boxes from the tree and
 * forgets it. {@code CommandsMixinSince264} hands it over when the game builds a new one (at the start and on every reload).
 */
public final class CommandTree {

    private static volatile CommandDispatcher<CommandSourceStack> current;

    private CommandTree() {
    }

    /** Remembers the tree the game just built. */
    public static void built(CommandDispatcher<CommandSourceStack> dispatcher) {
        current = dispatcher;
    }

    public static CommandDispatcher<CommandSourceStack> current() {
        CommandDispatcher<CommandSourceStack> tree = current;
        if (tree == null) {
            throw new IllegalStateException("The commands of the server have not been built yet");
        }
        return tree;
    }
}
