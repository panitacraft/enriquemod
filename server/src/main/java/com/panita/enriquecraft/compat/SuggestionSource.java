package com.panita.enriquecraft.compat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/** Who is asking for the suggestions of a command and where, in the same form on every version of the game. */
public interface SuggestionSource {

    MinecraftServer server();

    /** The player typing, or null for the console. */
    @Nullable ServerPlayer player();

    /** The player as a source of commands, or the server's own for the console. */
    CommandSourceStack stack();
}
