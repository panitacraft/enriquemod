package com.panita.enriquecraft.chat.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.List;
import java.util.UUID;

/** Everyone one player ignores. A player who ignores nobody has no book. */
public record IgnoreBook(UUID owner, List<IgnoreEntry> entries) {

    public static final Codec<IgnoreBook> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(IgnoreBook::owner),
            IgnoreEntry.CODEC.listOf().fieldOf("entries").forGetter(IgnoreBook::entries)
    ).apply(instance, IgnoreBook::new));
}
