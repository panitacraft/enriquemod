package com.panita.enriquecraft.vote.commands.votes;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.vote.message.VoteMessages;
import com.panita.enriquecraft.vote.message.VoteView;
import com.panita.enriquecraft.vote.service.VoteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@code /votes reset}: says what would be erased; {@code /votes reset confirmar} erases it and leaves a new round, closed. It is
 * confirmed with a word of the command and not in chat, so the console can do it too.
 */
@CommandSpec(name = "reset", parent = VotesCommand.class, description = VoteMessages.Command.RESET_DESCRIPTION, access = PermissionLevel.GAMEMASTERS)
public final class ResetSubcommand implements ModCommand {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResetSubcommand.class);
    private static final String CONFIRM_LITERAL = "confirmar";

    private final VoteService votes;
    private final VoteView view;

    public ResetSubcommand(VoteService votes, VoteView view) {
        this.votes = votes;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.executes(context -> {
            view.confirmReset(context.getSource(), votes.votes().size());
            return Command.SINGLE_SUCCESS;
        }).then(Commands.literal(CONFIRM_LITERAL).executes(context -> {
            boolean done = votes.reset();
            if (done) {
                LOGGER.info("{} started a new round of votes", context.getSource().getTextName());
            }
            view.reset(context.getSource(), done);
            return done ? Command.SINGLE_SUCCESS : 0;
        }));
    }
}
