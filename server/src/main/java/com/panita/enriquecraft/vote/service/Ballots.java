package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.core.ui.ChatPrompts;
import com.panita.enriquecraft.vote.message.VoteView;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Set;

/**
 * Takes a player through voting: checks the vote, asks them to confirm it in chat, since it cannot be changed, and casts it.
 */
public final class Ballots {

    private static final Logger LOGGER = LoggerFactory.getLogger(Ballots.class);
    private static final Set<String> CONFIRM_WORDS = Set.of("confirmo", "si", "sí", "yes");

    private final VoteService votes;
    private final ChatPrompts prompts;
    private final VoteView view;

    public Ballots(VoteService votes, ChatPrompts prompts, VoteView view) {
        this.votes = votes;
        this.prompts = prompts;
        this.view = view;
    }

    /** @return whether the player was asked to confirm */
    public boolean ask(ServerPlayer player, String team, int score) {
        VoteService.Outcome outcome = votes.check(player.getUUID(), player.getGameProfile().name(), team);
        if (outcome != VoteService.Outcome.DONE) {
            view.refused(player, team, outcome);
            return false;
        }
        prompts.ask(player, view.confirmation(team, score), answer -> {
            if (isConfirmation(answer)) {
                cast(player, team, score);
            } else {
                view.cancelled(player, team);
            }
        }, () -> view.cancelled(player, team));
        return true;
    }

    static boolean isConfirmation(String answer) {
        return CONFIRM_WORDS.contains(answer.trim().toLowerCase(Locale.ROOT));
    }

    /** The rules are checked again, since the round may have closed while the player was asked. */
    private void cast(ServerPlayer player, String team, int score) {
        String name = player.getGameProfile().name();
        VoteService.Outcome outcome = votes.vote(player.getUUID(), name, team, score);
        if (outcome != VoteService.Outcome.DONE) {
            view.refused(player, team, outcome);
            return;
        }
        LOGGER.info("{} gave {} points to the team {}", name, score, team);
        view.voted(player, team, score);
    }
}
