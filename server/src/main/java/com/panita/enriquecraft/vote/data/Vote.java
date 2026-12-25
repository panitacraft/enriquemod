package com.panita.enriquecraft.vote.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.panita.enriquecraft.core.framework.data.TimeCodecs;
import net.minecraft.core.UUIDUtil;

import java.time.Instant;
import java.util.UUID;

/**
 * The points one player gave to one team.
 *
 * @param voter the id the server knows the player with
 * @param name  the Minecraft name the player had when they voted
 * @param team  the id of the team
 * @param at    when the player confirmed the vote
 */
public record Vote(UUID voter, String name, String team, int score, Instant at) {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;

    public static final Codec<Vote> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("voter").forGetter(Vote::voter),
            Codec.STRING.fieldOf("name").forGetter(Vote::name),
            Codec.STRING.fieldOf("team").forGetter(Vote::team),
            Codec.intRange(MIN_SCORE, MAX_SCORE).fieldOf("score").forGetter(Vote::score),
            TimeCodecs.INSTANT.fieldOf("at").forGetter(Vote::at)
    ).apply(instance, Vote::new));

    /**
     * Whether this player cast the vote. The name counts too, since the id of a player changes when their account switches between
     * premium and PIN, which must not give them a second vote.
     */
    public boolean isBy(UUID player, String playerName) {
        return voter.equals(player) || isByName(playerName);
    }

    public boolean isByName(String playerName) {
        return name.equalsIgnoreCase(playerName);
    }
}
