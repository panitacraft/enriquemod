package com.panita.enriquecraft.vote;

import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.ui.ChatPrompts;
import com.panita.enriquecraft.team.service.TeamService;
import com.panita.enriquecraft.vote.data.VoteRound;
import com.panita.enriquecraft.vote.message.VoteMessages;
import com.panita.enriquecraft.vote.message.VoteView;
import com.panita.enriquecraft.vote.service.Ballots;
import com.panita.enriquecraft.vote.service.VoteArchive;
import com.panita.enriquecraft.vote.service.VoteService;

import java.time.Instant;
import java.util.Optional;

/**
 * Voting for teams, for contests such as a build battle: players give each team from 1 to 5 points with {@code /vote} and staff run the
 * round with {@code /votes}. Registered after the team module, whose teams are voted for.
 */
public final class VoteModule implements EnriquecraftModule {

    private static final String VOTES_FILE = "votes.snbt";

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(VoteMessages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        WorldData data = services.get(WorldData.class);
        TeamService teams = services.get(TeamService.class);
        var store = data.register(VOTES_FILE, VoteRound.CODEC, VoteRound.EMPTY);

        VoteService votes = new VoteService(store::get, store::set, new VoteArchive(data)::keep, teams, Instant::now);
        VoteView view = new VoteView(services.get(Messenger.class), teams);
        services.register(VoteService.class, votes);
        services.register(VoteView.class, view);
        services.register(Ballots.class, new Ballots(votes, services.get(ChatPrompts.class), view));
    }
}
