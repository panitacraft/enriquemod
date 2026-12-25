package com.panita.enriquecraft.vote.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * One round of voting.
 *
 * @param open  whether players can vote now
 * @param votes in the order they were cast, at most one for each player and team
 */
public record VoteRound(boolean open, List<Vote> votes) {

    public static final VoteRound EMPTY = new VoteRound(false, List.of());

    public static final Codec<VoteRound> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("open").forGetter(VoteRound::open),
            Vote.CODEC.listOf().fieldOf("votes").forGetter(VoteRound::votes)
    ).apply(instance, VoteRound::new));

    public VoteRound {
        votes = List.copyOf(votes);
    }

    public VoteRound withOpen(boolean nowOpen) {
        return new VoteRound(nowOpen, votes);
    }

    public VoteRound with(Vote vote) {
        List<Vote> updated = new ArrayList<>(votes);
        updated.add(vote);
        return new VoteRound(open, updated);
    }

    public VoteRound without(Predicate<Vote> removed) {
        return new VoteRound(open, votes.stream().filter(removed.negate()).toList());
    }
}
