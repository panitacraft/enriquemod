package com.panita.enriquecraft.core.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;

/**
 * What happens in the core module, for the modules that follow it.
 */
public final class CoreEvents {

    private CoreEvents() {
    }

    /**
     * A message was sent to everyone: staff's {@code /broadcast}, or a module's announcement such as a prank level change. Called on
     * the server thread, with the text as it was written, which may carry text tags.
     */
    public static final Event<Broadcast> BROADCAST = EventFactory.createArrayBacked(Broadcast.class,
            listeners -> text -> {
                for (Broadcast listener : listeners) {
                    listener.onBroadcast(text);
                }
            });

    /** A totem of undying saved a player from death. Called on the server thread, after the game used the totem. */
    public static final Event<TotemUsed> TOTEM_USED = EventFactory.createArrayBacked(TotemUsed.class,
            listeners -> player -> {
                for (TotemUsed listener : listeners) {
                    listener.onTotemUsed(player);
                }
            });

    @FunctionalInterface
    public interface Broadcast {

        void onBroadcast(String text);
    }

    @FunctionalInterface
    public interface TotemUsed {

        void onTotemUsed(ServerPlayer player);
    }
}
