package com.panita.enriquecraft.team.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * A team of players, made by staff.
 *
 * @param id            the name that picks the team in commands, which is also the end of the id of its emblem on the website
 * @param displayName   what players read
 * @param description   what the team is, in plain text; empty for none
 * @param color         the color of the team in chat, as {@code #rrggbb}
 * @param prank         the id of the prank level the team shows in its chat
 * @param overworldBase where the base of the team is in the Overworld
 * @param netherBase    where it is in the Nether
 * @param members       the players of the team
 */
public record Team(String id, String displayName, String description, String color, String prank, Optional<BlockPos> overworldBase,
                   Optional<BlockPos> netherBase, List<TeamMember> members) {

    public static final Codec<Team> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(Team::id),
            Codec.STRING.fieldOf("displayName").forGetter(Team::displayName),
            Codec.STRING.optionalFieldOf("description", "").forGetter(Team::description),
            Codec.STRING.fieldOf("color").forGetter(Team::color),
            Codec.STRING.fieldOf("prank").forGetter(Team::prank),
            BlockPos.CODEC.optionalFieldOf("overworldBase").forGetter(Team::overworldBase),
            BlockPos.CODEC.optionalFieldOf("netherBase").forGetter(Team::netherBase),
            TeamMember.CODEC.listOf().optionalFieldOf("members", List.of()).forGetter(Team::members)
    ).apply(instance, Team::new));

    public Team {
        members = List.copyOf(members);
    }

    public boolean hasMember(UUID player) {
        return members.stream().anyMatch(member -> member.id().equals(player));
    }

    /** Whether a player with this Minecraft name is in the team, whatever its capitalization. */
    public boolean hasMemberNamed(String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        return members.stream().anyMatch(member -> member.name().toLowerCase(Locale.ROOT).equals(wanted));
    }

    public Team withDisplayName(String displayName) {
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase, members);
    }

    public Team withDescription(String description) {
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase, members);
    }

    public Team withColor(String color) {
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase, members);
    }

    public Team withPrank(String prank) {
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase, members);
    }

    public Team withOverworldBase(Optional<BlockPos> base) {
        return new Team(id, displayName, description, color, prank, base, netherBase, members);
    }

    public Team withNetherBase(Optional<BlockPos> base) {
        return new Team(id, displayName, description, color, prank, overworldBase, base, members);
    }

    public Team withMember(TeamMember member) {
        List<TeamMember> updated = new ArrayList<>(members);
        updated.add(member);
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase, updated);
    }

    public Team withoutMember(UUID player) {
        return new Team(id, displayName, description, color, prank, overworldBase, netherBase,
                members.stream().filter(member -> !member.id().equals(player)).toList());
    }
}
