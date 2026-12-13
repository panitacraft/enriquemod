package com.panita.enriquecraft.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Calls what a class draws in the game's own code, which has the mouse position as arguments in 26.3 and not in 26.4: the mod is built
 * against 26.3, so the call cannot be written out, and it is made through a handle that takes the form the game has.
 */
public final class SuperCalls {

    private SuperCalls() {
    }

    /**
     * The handle to {@code superclass.name(graphics, mouseX, mouseY, partialTick)} or, in 26.4, {@code name(graphics)}, called on an
     * object of the class that asks. It takes all four arguments either way.
     *
     * @param lookup the lookup of the class that asks, which only that class may call a method of its superclass with
     */
    public static MethodHandle render(MethodHandles.Lookup lookup, Class<?> superclass, String name) {
        try {
            try {
                return lookup.findSpecial(superclass, name, MethodType.methodType(void.class, GuiGraphicsExtractor.class, int.class, int.class, float.class),
                        lookup.lookupClass());
            } catch (NoSuchMethodException e) {
                MethodHandle plain = lookup.findSpecial(superclass, name, MethodType.methodType(void.class, GuiGraphicsExtractor.class), lookup.lookupClass());
                return MethodHandles.dropArguments(plain, 2, int.class, int.class, float.class);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The game has no " + name + " to draw with in " + superclass.getName(), e);
        }
    }

    /** Draws with the handle made by {@link #render}. */
    public static void draw(MethodHandle handle, Object self, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        try {
            handle.invoke(self, graphics, mouseX, mouseY, partialTick);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
