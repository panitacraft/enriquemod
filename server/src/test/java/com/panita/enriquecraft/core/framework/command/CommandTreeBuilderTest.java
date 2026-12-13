package com.panita.enriquecraft.core.framework.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.panita.enriquecraft.MinecraftTestSupport;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTreeBuilderTest {

    /** A source with no permission at all, which is how the game tells the commands that need one from the ones that do not. */
    private static CommandSourceStack NOBODY;

    @BeforeAll
    static void bootstrap() {
        // Commands needs the game's registries; without this the test only passed when another test had started them
        MinecraftTestSupport.bootstrap();
        NOBODY = new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, PermissionSet.NO_PERMISSIONS, Component.empty(), null);
    }

    @CommandSpec(name = "clickable", description = "d", clickable = true)
    private static final class Clickable implements ModCommand {
        @Override
        public void configure(com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> builder) {
        }
    }

    @CommandSpec(name = "taken", description = "d", aliases = "tomado", clickable = true, overrides = true, displacedAs = "other:taken")
    private static final class Overriding implements ModCommand {
        @Override
        public void configure(com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> builder) {
            builder.executes(context -> 1);
        }
    }

    @Test
    void anOverridingCommandReplacesWhatAnotherModRegisteredUnderItsName() throws Exception {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        dispatcher.register(com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("taken")
                .executes(context -> 2)
                .then(com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("health").executes(context -> 3)));
        CommandSpec spec = Overriding.class.getAnnotation(CommandSpec.class);

        new CommandTreeBuilder().replaceOn(dispatcher, new CommandEntry(new Overriding(), spec, List.of("taken"), List.of()));

        assertEquals(1, dispatcher.execute("taken", NOBODY));
        assertEquals(1, dispatcher.execute("tomado", NOBODY));
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("taken health", NOBODY));
    }

    @Test
    void theDisplacedCommandStaysReachableWithItsSubcommands() throws Exception {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        dispatcher.register(com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("taken")
                .executes(context -> 2)
                .then(com.mojang.brigadier.builder.LiteralArgumentBuilder.<CommandSourceStack>literal("health").executes(context -> 3)));
        CommandSpec spec = Overriding.class.getAnnotation(CommandSpec.class);

        new CommandTreeBuilder().replaceOn(dispatcher, new CommandEntry(new Overriding(), spec, List.of("taken"), List.of()));

        assertEquals(2, dispatcher.execute("other:taken", NOBODY));
        assertEquals(3, dispatcher.execute("other:taken health", NOBODY));
    }

    @Test
    void aClickableCommandIsAlwaysInTheTreeForEverySource() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        CommandSpec spec = Clickable.class.getAnnotation(CommandSpec.class);

        new CommandTreeBuilder().registerOn(dispatcher, new CommandEntry(new Clickable(), spec, List.of("clickable"), List.of()));

        CommandNode<CommandSourceStack> node = dispatcher.getRoot().getChild("clickable");
        // The game marks a node as needing permissions when its requirement fails for a source with none, which makes a click on it ask first
        assertTrue(node.getRequirement().test(NOBODY));
    }
}
