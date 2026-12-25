package com.panita.enriquecraft.vote.message;

import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.message.Timestamps;
import com.panita.enriquecraft.team.message.TeamView;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.Vote;
import com.panita.enriquecraft.vote.service.Standing;
import com.panita.enriquecraft.vote.service.VoteService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

/**
 * What players and staff are told about the voting. Presentation only.
 */
public final class VoteView {

    private static final int PAGE_SIZE = 10;

    private final Messenger messenger;
    private final TeamService teams;

    public VoteView(Messenger messenger, TeamService teams) {
        this.messenger = messenger;
        this.teams = teams;
    }

    public Message confirmation(String team, int score) {
        return Message.warning(VoteMessages.Ballot.CONFIRM).with("score", score).with("team", name(team)).prefixed();
    }

    public void voted(ServerPlayer player, String team, int score) {
        messenger.send(player, Message.success(VoteMessages.Ballot.DONE).with("score", score).with("team", name(team)).prefixed());
    }

    public void cancelled(ServerPlayer player, String team) {
        messenger.send(player, Message.info(VoteMessages.Ballot.CANCELLED).with("team", name(team)).prefixed());
    }

    public void refused(ServerPlayer player, String team, VoteService.Outcome why) {
        String template = switch (why) {
            case CLOSED -> VoteMessages.Ballot.CLOSED;
            case NO_TEAM -> VoteMessages.Ballot.NO_TEAM;
            case OWN_TEAM -> VoteMessages.Ballot.OWN_TEAM;
            case ALREADY_VOTED -> VoteMessages.Ballot.ALREADY_VOTED;
            case DONE -> throw new IllegalArgumentException("A vote that counts is not refused");
        };
        messenger.send(player, Message.error(template).with("team", name(team)).prefixed());
    }

    public void leaderboard(CommandSourceStack source, List<Standing> standings, boolean open) {
        if (standings.isEmpty()) {
            messenger.send(source, Message.info(VoteMessages.Leaderboard.EMPTY).prefixed());
            return;
        }
        Component state = messenger.format(Message.plain(open ? VoteMessages.Leaderboard.OPEN : VoteMessages.Leaderboard.CLOSED));
        messenger.send(source, Message.plain(VoteMessages.Leaderboard.HEADER).with("state", state).prefixed());
        for (Standing standing : standings) {
            messenger.send(source, Message.plain(VoteMessages.Leaderboard.ROW).with("place", standing.place())
                    .with("team", name(standing.team())).with("points", standing.points()).with("votes", standing.votes())
                    .with("average", String.format(Locale.ROOT, "%.2f", standing.average())));
        }
    }

    /**
     * Shows one page of votes.
     *
     * @return whether there is such a page
     */
    public boolean list(CommandSourceStack source, List<Vote> votes, int page) {
        if (votes.isEmpty()) {
            messenger.send(source, Message.info(VoteMessages.Listing.EMPTY).prefixed());
            return true;
        }
        int pages = Math.ceilDiv(votes.size(), PAGE_SIZE);
        if (page > pages) {
            messenger.send(source, Message.error(VoteMessages.Listing.BAD_PAGE).with("page", page).with("pages", pages).prefixed());
            return false;
        }
        messenger.send(source, Message.plain(VoteMessages.Listing.HEADER).with("count", votes.size()).with("page", page)
                .with("pages", pages).prefixed());
        votes.stream().skip((long) (page - 1) * PAGE_SIZE).limit(PAGE_SIZE).forEach(vote ->
                messenger.send(source, Message.plain(VoteMessages.Listing.ROW).with("date", Timestamps.dateTime(vote.at()))
                        .with("player", vote.name()).with("team", name(vote.team())).with("score", vote.score())));
        return true;
    }

    public void opened(CommandSourceStack source, boolean changed) {
        messenger.send(source, (changed ? Message.success(VoteMessages.Admin.OPENED) : Message.info(VoteMessages.Admin.ALREADY_OPEN)).prefixed());
    }

    public void closed(CommandSourceStack source, boolean changed) {
        messenger.send(source, (changed ? Message.success(VoteMessages.Admin.CLOSED) : Message.info(VoteMessages.Admin.ALREADY_CLOSED)).prefixed());
    }

    public void revoked(CommandSourceStack source, String player, int count) {
        Message message = count == 0 ? Message.error(VoteMessages.Admin.NOTHING_TO_REVOKE) : Message.success(VoteMessages.Admin.REVOKED);
        messenger.send(source, message.with("player", player).with("count", count).prefixed());
    }

    public void confirmReset(CommandSourceStack source, int count) {
        messenger.send(source, Message.warning(VoteMessages.Admin.RESET_CONFIRM).with("count", count).prefixed());
    }

    public void reset(CommandSourceStack source, boolean done) {
        messenger.send(source, (done ? Message.success(VoteMessages.Admin.RESET) : Message.error(VoteMessages.Admin.RESET_FAILED)).prefixed());
    }

    /** The name of the team in its color, or the id as it is when there is no such team. */
    private Component name(String team) {
        return teams.find(team).map(TeamView::name).orElseGet(() -> Component.literal(team));
    }
}
