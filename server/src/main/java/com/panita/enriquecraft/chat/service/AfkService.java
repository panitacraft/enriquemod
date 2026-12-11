package com.panita.enriquecraft.chat.service;

import com.panita.enriquecraft.chat.ChatPermissions;
import com.panita.enriquecraft.chat.event.ChatEvents;
import com.panita.enriquecraft.chat.text.AfkColor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Knows who is AFK: a player whose last sign of activity is older than the timeout, or who said they are away. The state is worked
 * out when a line is built, so the rank and name simply come out in the AFK color while it lasts; changes are reported by
 * {@link #reportChange}. Only the server thread uses it.
 */
public final class AfkService {

    /** Smaller turns of the view are noise, not a player moving the mouse. */
    private static final float ROTATION_EPSILON = 0.01f;

    private static final class Activity {
        long lastActiveMillis;
        float yaw;
        float pitch;
        boolean rotationKnown;

        Activity(long now) {
            this.lastActiveMillis = now;
        }
    }

    private final Map<UUID, Activity> seen = new HashMap<>();
    /** Players last reported as AFK, so a change is reported once. */
    private final Set<UUID> shown = new HashSet<>();
    /** Players who said they are away with the command; any sign of activity takes them back. */
    private final Set<UUID> away = new HashSet<>();
    private final LongSupplier clockMillis;
    private final BooleanSupplier enabled;
    private final IntSupplier timeoutSeconds;
    private final Supplier<String> color;

    public AfkService(LongSupplier clockMillis, BooleanSupplier enabled, IntSupplier timeoutSeconds, Supplier<String> color) {
        this.clockMillis = clockMillis;
        this.enabled = enabled;
        this.timeoutSeconds = timeoutSeconds;
        this.color = color;
    }

    /** The player did something: joined, spoke, used or attacked something. */
    public void touch(UUID id) {
        seen.computeIfAbsent(id, key -> new Activity(clockMillis.getAsLong())).lastActiveMillis = clockMillis.getAsLong();
        away.remove(id);
    }

    /**
     * What the command does: a player who is AFK comes back, any other goes away at once. The view they have now is recorded as
     * the one they left, so the turn they made just before typing the command is not taken for a sign they came back.
     */
    public void toggle(UUID id, float yaw, float pitch) {
        if (isIdle(id)) {
            touch(id);
            return;
        }
        Activity activity = seen.computeIfAbsent(id, key -> new Activity(clockMillis.getAsLong()));
        activity.yaw = yaw;
        activity.pitch = pitch;
        activity.rotationKnown = true;
        away.add(id);
    }

    /** Whether the AFK state can be changed for the player: the feature is on and they are not one who never shows as AFK. */
    public boolean available(ServerPlayer player) {
        return enabled.getAsBoolean() && !ChatPermissions.canBypassAfk(player);
    }

    /** Reports to the modules that follow chat the change of state of the player, if there was one since the last report. */
    public void reportChange(ServerPlayer player) {
        transition(player.getUUID(), isAfk(player)).ifPresent(now -> ChatEvents.AFK.invoker().onAfkChanged(player, now));
    }

    /** Looks at where the player faces; turning the view counts as activity. Being pushed around does not, since it keeps the view. */
    public void observe(UUID id, float yaw, float pitch) {
        Activity activity = seen.computeIfAbsent(id, key -> new Activity(clockMillis.getAsLong()));
        if (activity.rotationKnown && (Math.abs(yaw - activity.yaw) > ROTATION_EPSILON || Math.abs(pitch - activity.pitch) > ROTATION_EPSILON)) {
            activity.lastActiveMillis = clockMillis.getAsLong();
            away.remove(id);
        }
        activity.yaw = yaw;
        activity.pitch = pitch;
        activity.rotationKnown = true;
    }

    public void forget(UUID id) {
        seen.remove(id);
        shown.remove(id);
        away.remove(id);
    }

    /**
     * Compares the state of a player with the one last reported.
     *
     * @return the new state when it changed (true: now AFK), empty when it did not
     */
    public Optional<Boolean> transition(UUID id, boolean afkNow) {
        boolean before = shown.contains(id);
        if (before == afkNow) {
            return Optional.empty();
        }
        if (afkNow) {
            shown.add(id);
        } else {
            shown.remove(id);
        }
        return Optional.of(afkNow);
    }

    /** Whether the player said they are away, or has been inactive for the timeout. A player never seen is not idle. */
    public boolean isIdle(UUID id) {
        Activity activity = seen.get(id);
        return enabled.getAsBoolean() && activity != null
                && (away.contains(id) || clockMillis.getAsLong() - activity.lastActiveMillis >= timeoutSeconds.getAsInt() * 1000L);
    }

    /** Whether the player shows as AFK: idle, and not one of those who never do. */
    public boolean isAfk(ServerPlayer player) {
        return isIdle(player.getUUID()) && !ChatPermissions.canBypassAfk(player);
    }

    /**
     * The name of a player in the AFK color when they are AFK and have no rank, which would carry the color otherwise.
     *
     * @param hasRank only asked when the player is AFK
     */
    public Component shadeName(ServerPlayer player, Component name, Predicate<ServerPlayer> hasRank) {
        return isAfk(player) && !hasRank.test(player) ? shade(name) : name;
    }

    /** The text in the AFK color. */
    public Component shade(Component text) {
        TextColor shade = AfkColor.parse(color.get()).orElseGet(() -> AfkColor.parse(AfkColor.DEFAULT).orElseThrow());
        return AfkColor.paint(text, shade);
    }
}
