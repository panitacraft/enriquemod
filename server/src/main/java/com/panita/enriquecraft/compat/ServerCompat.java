package com.panita.enriquecraft.compat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.DynamicOps;
import com.panita.enriquecraft.core.compat.GameVersions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;

/**
 * What the server of the mod needs from the game and the game changed between 26.3 and 26.4. The mod is compiled against 26.3 and has one
 * implementation of this for each version in the compat projects, compiled against the version it serves; {@link #get} returns the one for
 * the game that is running. Code of the mod calls this and never the changed parts of the game itself.
 */
public interface ServerCompat {

    /** The implementation for the running game. */
    static ServerCompat get() {
        return Holder.INSTANCE;
    }

    /** A slot of a menu that never takes an item and never gives one. */
    Slot inertSlot(Container container, int index);

    /** The display of an item that shows no tooltip. */
    TooltipDisplay hiddenTooltip();

    /** The status of the server with another text, which is what the server list shows. */
    ServerStatus withDescription(ServerStatus status, Component description);

    /** The tree of commands of the server. */
    CommandDispatcher<CommandSourceStack> dispatcher(MinecraftServer server);

    /** Goes through the text and its siblings, calling the consumer with each piece and the style it has once the ones above it apply. */
    <T> Optional<T> visit(Component component, Style base, FormattedText.StyledContentConsumer<T> consumer);

    /** Makes what an argument suggests into the form the game accepts, which in 26.4 is its own type and not a lambda. */
    SuggestionProvider<CommandSourceStack> suggestions(SuggestionFunction suggestions);

    /** Ops that read and write the data of the game's registries, whose factory takes another type of lookup in 26.4. */
    <T> RegistryOps<T> registryOps(DynamicOps<T> delegate, RegistryAccess registries);

    /** A single word, which the game's own argument types replaced in 26.4. */
    ArgumentType<String> wordArgument();

    /** The rest of the line. */
    ArgumentType<String> greedyStringArgument();

    /** A whole number of at least {@code min}. */
    ArgumentType<Integer> integerArgument(int min);

    /** A whole number from {@code min} to {@code max}. */
    ArgumentType<Integer> integerArgument(int min, int max);

    /** A word, or a text in quotes when it has characters a word cannot have. */
    ArgumentType<String> stringArgument();

    ArgumentType<EntitySelector> playerArgument();

    ArgumentType<GameProfileArgument.Result> gameProfileArgument();

    ArgumentType<ObjectiveCriteria> criteriaArgument();

    ArgumentType<Coordinates> blockPosArgument();

    ArgumentType<Coordinates> columnPosArgument();

    /** Picks the implementation by the game that is running; it is only looked up when it is first needed. */
    final class Holder {

        private static final String PACKAGE = "com.panita.enriquecraft.compat.server.";
        static final ServerCompat INSTANCE = load();

        private Holder() {
        }

        private static ServerCompat load() {
            String name = PACKAGE + (GameVersions.isAtLeast("26.4") ? "ServerCompat264" : "ServerCompat263");
            try {
                return (ServerCompat) Class.forName(name).getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("The compat classes of the server are missing from the jar: " + name, e);
            }
        }
    }
}
