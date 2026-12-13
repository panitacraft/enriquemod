package com.panita.enriquecraft.client.ui;

import com.panita.enriquecraft.compat.ClientCompat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** A short thin line, centered, that groups what is above it apart from what is below. Inert, like the other decorations. */
final class UiRuleWidget extends AbstractWidget {

    private static final int WIDTH = 96;
    private static final int HEIGHT = 1;

    UiRuleWidget() {
        super(0, 0, WIDTH, HEIGHT, Component.empty());
        active = false;
    }

    /** 26.4 draws without the position of the mouse as arguments; it is in the graphics there. */
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        extractWidgetRenderState(graphics, ClientCompat.get().mouseX(graphics), ClientCompat.get().mouseY(graphics), ClientCompat.get().partialTick(graphics));
    }

    // What 26.3 calls, with the mouse position as arguments; not marked as an override, since 26.4 has no such method
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(getX(), getY(), getX() + getWidth(), getY() + HEIGHT, UiTheme.DIVIDER);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
