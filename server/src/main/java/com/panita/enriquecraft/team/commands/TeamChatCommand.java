package com.panita.enriquecraft.team.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamChat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * {@code /tc <message>}: one message to the chat of the player's team, whatever channel they write in. A player in no team is told so.
 */
@CommandSpec(name = "tc", description = TeamMessages.Command.CHAT_DESCRIPTION)
public final class TeamChatCommand implements ModCommand {

    private static final String MESSAGE_ARGUMENT = "message";

    private final PlayerOnly playerOnly;
    private final TeamChat chat;

    public TeamChatCommand(PlayerOnly playerOnly, TeamChat chat) {
        this.playerOnly = playerOnly;
        this.chat = chat;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(MESSAGE_ARGUMENT, ServerCompat.get().greedyStringArgument())
                .executes(playerOnly.executes((context, player) -> {
                    chat.speak(player, StringArgumentType.getString(context, MESSAGE_ARGUMENT));
                    return Command.SINGLE_SUCCESS;
                })));
    }
}
