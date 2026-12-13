package com.panita.enriquecraft.compat.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.DynamicOps;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.compat.SuggestionFunction;
import com.panita.enriquecraft.compat.SuggestionSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.LinkedHashSet;
import java.util.Optional;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;

/** {@link ServerCompat} for Minecraft 26.4. */
public final class ServerCompat264 implements ServerCompat {

    @Override
    public Slot inertSlot(Container container, int index) {
        return new Slot(container, index, 0, 0, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        };
    }

    @Override
    public TooltipDisplay hiddenTooltip() {
        return new TooltipDisplay(TooltipDisplay.DEFAULT.splitLines(), true, new LinkedHashSet<>());
    }

    @Override
    public ServerStatus withDescription(ServerStatus status, Component description) {
        return new ServerStatus(description, status.players(), status.version(), status.favicon(), status.enforcesSecureChat(), status.contact());
    }

    @Override
    public CommandDispatcher<CommandSourceStack> dispatcher(MinecraftServer server) {
        return CommandTree.current();
    }

    @Override
    public <T> Optional<T> visit(Component component, Style base, FormattedText.StyledContentConsumer<T> consumer) {
        return component.visitUnbounded(consumer, base);
    }

    @Override
    public SuggestionProvider<CommandSourceStack> suggestions(SuggestionFunction suggestions) {
        ServerOnlyCustomSuggestion suggestion = (server, context, builder) -> {
            SuggestionContext asking = context.getSource();
            ServerPlayer player = asking.entity() instanceof ServerPlayer typing ? typing : null;
            return suggestions.suggest(new SuggestionSource() {
                @Override
                public MinecraftServer server() {
                    return server;
                }

                @Override
                public ServerPlayer player() {
                    return player;
                }

                @Override
                public CommandSourceStack stack() {
                    return player != null ? player.createCommandSourceStack() : server.createCommandSourceStack();
                }
            }, builder);
        };
        return new CustomSuggestion.BrigadierWrapper<>(suggestion);
    }

    @Override
    public <T> RegistryOps<T> registryOps(DynamicOps<T> delegate, RegistryAccess registries) {
        return RegistryOps.create(delegate, registries);
    }

    @Override
    public ArgumentType<String> wordArgument() {
        return StringArgument.word();
    }

    @Override
    public ArgumentType<String> greedyStringArgument() {
        return StringArgument.greedyString();
    }

    @Override
    public ArgumentType<Integer> integerArgument(int min) {
        return IntegerArgument.integer(min);
    }

    @Override
    public ArgumentType<Integer> integerArgument(int min, int max) {
        return IntegerArgument.integer(min, max);
    }

    @Override
    public ArgumentType<String> stringArgument() {
        return StringArgument.string();
    }

    @Override
    public ArgumentType<EntitySelector> playerArgument() {
        return EntityArgument.player();
    }

    @Override
    public ArgumentType<GameProfileArgument.Result> gameProfileArgument() {
        return GameProfileArgument.gameProfile();
    }

    @Override
    public ArgumentType<ObjectiveCriteria> criteriaArgument() {
        return ObjectiveCriteriaArgument.criteria();
    }

    @Override
    public ArgumentType<Coordinates> blockPosArgument() {
        return BlockPosArgument.blockPos();
    }

    @Override
    public ArgumentType<Coordinates> columnPosArgument() {
        return ColumnPosArgument.columnPos();
    }
}
