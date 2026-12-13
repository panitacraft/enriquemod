package com.panita.enriquecraft.client.ui;

import com.panita.enriquecraft.compat.ClientCompat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * An empty cell of a grid. It only keeps the grid readable as a grid, so it is inert: it makes no
 * sound and takes no clicks.
 */
final class UiCellWidget extends AbstractWidget {

    UiCellWidget(int size) {
        super(0, 0, size, size, Component.empty());
        active = false;
    }

    /** 26.4 draws without the position of the mouse as arguments; it is in the graphics there. */
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        extractWidgetRenderState(graphics, ClientCompat.get().mouseX(graphics), ClientCompat.get().mouseY(graphics), ClientCompat.get().partialTick(graphics));
    }

    // What 26.3 calls, with the mouse position as arguments; not marked as an override, since 26.4 has no such method
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        UiTheme.pill(graphics, getX(), getY(), getWidth(), getHeight(), UiTheme.CELL_EMPTY, UiTheme.CELL_EMPTY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
