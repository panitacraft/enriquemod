package com.panita.enriquecraft.vote.service;

import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.vote.data.VoteRound;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Keeps each finished round in a file of its own, named after the moment it ended.
 */
public final class VoteArchive {

    private static final String DIRECTORY = "vote_rounds";
    private static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final WorldData data;

    public VoteArchive(WorldData data) {
        this.data = data;
    }

    /** @return whether the round is on disk; a store only logs a write that failed, so the file is looked for */
    public boolean keep(VoteRound round) {
        String file = NAME.format(LocalDateTime.now()) + ".snbt";
        data.open(DIRECTORY + "/" + file, VoteRound.CODEC, VoteRound.EMPTY).set(round);
        return data.fileNames(DIRECTORY).contains(file);
    }
}
