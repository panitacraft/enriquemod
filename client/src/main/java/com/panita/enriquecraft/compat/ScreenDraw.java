package com.panita.enriquecraft.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Something drawn over a screen once it has drawn itself, with the position of the mouse. */
@FunctionalInterface
public interface ScreenDraw {

    void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
}
