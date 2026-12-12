package com.panita.enriquecraft.team.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Every team, in the order they were made.
 *
 * @param entries at most one for each id
 */
public record Teams(List<Team> entries) {

    public static final Teams EMPTY = new Teams(List.of());

    public static final Codec<Teams> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Team.CODEC.listOf().fieldOf("entries").forGetter(Teams::entries)
    ).apply(instance, Teams::new));

    public Teams {
        entries = List.copyOf(entries);
    }

    public Optional<Team> find(String id) {
        return entries.stream().filter(team -> team.id().equals(id)).findFirst();
    }

    /** The team the player is in; a player is in one team at most. */
    public Optional<Team> teamOf(UUID player) {
        return entries.stream().filter(team -> team.hasMember(player)).findFirst();
    }

    /** The team of the player with this Minecraft name, who may not be online. */
    public Optional<Team> teamOfName(String name) {
        return entries.stream().filter(team -> team.hasMemberNamed(name)).findFirst();
    }

    /** The same teams with this one added, or replacing the one with its id. */
    public Teams with(Team team) {
        List<Team> updated = new ArrayList<>(entries);
        int at = -1;
        for (int index = 0; index < updated.size(); index++) {
            if (updated.get(index).id().equals(team.id())) {
                at = index;
            }
        }
        if (at >= 0) {
            updated.set(at, team);
        } else {
            updated.add(team);
        }
        return new Teams(updated);
    }

    public Teams without(String id) {
        return new Teams(entries.stream().filter(team -> !team.id().equals(id)).toList());
    }
}
