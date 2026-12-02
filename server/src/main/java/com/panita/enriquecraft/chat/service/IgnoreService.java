package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.data.IgnoreBook;
import com.panita.enriquecraft.chat.data.IgnoreEntry;
import com.panita.enriquecraft.chat.data.IgnoreScope;
import com.panita.enriquecraft.core.framework.data.SnbtStore;
import com.panita.enriquecraft.core.framework.data.WorldData;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Who ignores whom. A player who ignores another no longer sees what that player says in chat, and no longer receives their private
 * messages, as they chose. Nothing tells the ignored player: what they write looks the same to them. Staff the permission manager
 * exempts cannot be ignored, so a warning always arrives. Used from the server thread only.
 */
public final class IgnoreService {

    public enum Outcome { ADDED, UPDATED, LIMIT }

    private final SnbtStore<List<IgnoreBook>> store;
    /** The books as a lookup by who ignores and who is ignored, rebuilt whenever the stored books are replaced: a line asks it once for each reader. */
    private Map<UUID, Map<UUID, IgnoreEntry>> index = Map.of();
    private List<IgnoreBook> indexedFrom;

    public IgnoreService(WorldData worldData) {
        this.store = worldData.register("ignores.snbt", IgnoreBook.CODEC.listOf(), List.of());
    }

    /** Whether the reader must not see this speaker's line in chat. */
    public boolean hidesChat(ServerPlayer reader, ServerPlayer speaker) {
        return ignoring(reader.getUUID(), speaker.getUUID()).filter(IgnoreEntry::chat).isPresent() && !ChatPermissions.isIgnoreExempt(speaker);
    }

    /** Whether the reader must not receive this sender's private message. */
    public boolean hidesPrivate(ServerPlayer reader, ServerPlayer sender) {
        return ignoring(reader.getUUID(), sender.getUUID()).filter(IgnoreEntry::privateMessages).isPresent()
                && !ChatPermissions.isIgnoreExempt(sender);
    }

    /**
     * Ignores a player, or changes what is ignored of someone already ignored.
     *
     * @param max how many players one player may ignore
     */
    public Outcome ignore(UUID owner, UUID target, String targetName, IgnoreScope scope, int max) {
        List<IgnoreEntry> entries = new ArrayList<>(entriesOf(owner));
        boolean already = entries.removeIf(entry -> entry.target().equals(target));
        if (!already && entries.size() >= max) {
            return Outcome.LIMIT;
        }
        entries.add(IgnoreEntry.of(target, targetName, scope));
        save(owner, entries);
        return already ? Outcome.UPDATED : Outcome.ADDED;
    }

    /** @return whether the player was ignored */
    public boolean unignore(UUID owner, UUID target) {
        List<IgnoreEntry> entries = new ArrayList<>(entriesOf(owner));
        if (!entries.removeIf(entry -> entry.target().equals(target))) {
            return false;
        }
        save(owner, entries);
        return true;
    }

    /** The entry whose name is this one, ignoring case. */
    public Optional<IgnoreEntry> find(UUID owner, String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        return entriesOf(owner).stream().filter(entry -> entry.name().toLowerCase(Locale.ROOT).equals(wanted)).findFirst();
    }

    /** Everyone the player ignores, by name. */
    public List<IgnoreEntry> listOf(UUID owner) {
        return entriesOf(owner).stream().sorted(Comparator.comparing(entry -> entry.name().toLowerCase(Locale.ROOT))).toList();
    }

    private Optional<IgnoreEntry> ignoring(UUID owner, UUID speaker) {
        Map<UUID, IgnoreEntry> ignored = index().get(owner);
        return ignored == null ? Optional.empty() : Optional.ofNullable(ignored.get(speaker));
    }

    private Collection<IgnoreEntry> entriesOf(UUID owner) {
        Map<UUID, IgnoreEntry> ignored = index().get(owner);
        return ignored == null ? List.of() : ignored.values();
    }

    private void save(UUID owner, List<IgnoreEntry> entries) {
        List<IgnoreBook> books = new ArrayList<>(store.get());
        books.removeIf(book -> book.owner().equals(owner));
        if (!entries.isEmpty()) {
            books.add(new IgnoreBook(owner, List.copyOf(entries)));
        }
        store.set(List.copyOf(books));
    }

    private Map<UUID, Map<UUID, IgnoreEntry>> index() {
        List<IgnoreBook> books = store.get();
        if (books != indexedFrom) {
            Map<UUID, Map<UUID, IgnoreEntry>> built = new HashMap<>();
            for (IgnoreBook book : books) {
                Map<UUID, IgnoreEntry> ignored = new HashMap<>();
                book.entries().forEach(entry -> ignored.put(entry.target(), entry));
                built.put(book.owner(), ignored);
            }
            index = built;
            indexedFrom = books;
        }
        return index;
    }
}
