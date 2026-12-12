package com.panita.enriquecraft.team.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * A player of a team, by the id the server knows them with. The name is the one they had when they were added, for lists and for
 * players who are not online.
 */
public record TeamMember(UUID id, String name) {

    public static final Codec<TeamMember> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(TeamMember::id),
            Codec.STRING.fieldOf("name").forGetter(TeamMember::name)
    ).apply(instance, TeamMember::new));
}
