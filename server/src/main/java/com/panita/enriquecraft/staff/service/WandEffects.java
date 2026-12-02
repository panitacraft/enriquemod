package com.panita.enriquecraft.staff.service;

import com.panita.enriquecraft.core.framework.data.SnbtStore;
import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.staff.data.WandEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * What the wands have done to players, kept in the world so it outlives restarts. The game cannot be asked whether LuckPerms has a
 * player silenced, so the voice wand toggles from this record: a player silenced some other way counts as having a voice. Server thread
 * only.
 */
public final class WandEffects {

    private final SnbtStore<List<WandEffect>> store;

    public WandEffects(WorldData worldData) {
        this.store = worldData.register("wand_effects.snbt", WandEffect.CODEC.listOf(), List.of());
    }

    public List<WandEffect> all() {
        return store.get();
    }

    public Optional<WandEffect> of(UUID id) {
        return store.get().stream().filter(effect -> effect.id().equals(id)).findFirst();
    }

    public boolean isMuted(UUID id) {
        return of(id).map(WandEffect::muted).orElse(false);
    }

    public boolean isNoPvp(UUID id) {
        return of(id).map(WandEffect::noPvp).orElse(false);
    }

    public void setMuted(UUID id, String name, boolean value) {
        change(id, name, effect -> effect.withMuted(value));
    }

    public void setAdventure(UUID id, String name, boolean value) {
        change(id, name, effect -> effect.withAdventure(value));
    }

    public void setNoPvp(UUID id, String name, boolean value) {
        change(id, name, effect -> effect.withNoPvp(value));
    }

    /** Remembers that the player must be back in survival when they are next let in. */
    public void restoreSurvivalOnReturn(UUID id, String name) {
        change(id, name, effect -> effect.withAdventure(false).withRestoreSurvival(true));
    }

    /** Whether the player was waiting to be put back in survival; the wait ends. */
    public boolean takeRestoreSurvival(UUID id) {
        boolean waiting = of(id).map(WandEffect::restoreSurvival).orElse(false);
        if (waiting) {
            change(id, "", effect -> effect.withRestoreSurvival(false));
        }
        return waiting;
    }

    private void change(UUID id, String name, UnaryOperator<WandEffect> update) {
        List<WandEffect> updated = new ArrayList<>(store.get());
        WandEffect current = updated.stream().filter(effect -> effect.id().equals(id)).findFirst()
                .orElseGet(() -> WandEffect.none(id, name));
        updated.removeIf(effect -> effect.id().equals(id));
        WandEffect changed = update.apply(name.isEmpty() ? current : current.withName(name));
        if (!changed.isEmpty()) {
            updated.add(changed);
        }
        store.set(List.copyOf(updated));
    }
}
