package com.yelf42.paradise.client.gui.screens.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Objects;

public final class AsteriskComponent extends AbstractWidget {

    private static final String SYMBOL = "*";
    private static final int COLOR = 0xFFFF4444;

    private final float scale;

    public AsteriskComponent(int x, int y, float scale, Component tooltip) {
        super(x, y, getScaledWidth(scale), getScaledHeight(scale), Objects.requireNonNull(tooltip, "tooltip"));

        this.scale = scale;
        setTooltip(Tooltip.create(tooltip));
    }

    private static int getScaledWidth(float scale) {
        validateScale(scale);
        return Mth.ceil(Minecraft.getInstance().font.width(SYMBOL) * scale);
    }

    private static int getScaledHeight(float scale) {
        return Mth.ceil(Minecraft.getInstance().font.lineHeight * scale);
    }

    private static void validateScale(float scale) {
        if (!Float.isFinite(scale) || scale <= 0.0F) {
            throw new IllegalArgumentException("Scale must be finite and greater than zero");
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.pose().pushPose();

        graphics.pose().translate(getX(), getY(), 0);
        graphics.pose().scale(scale, scale, 1.0F);

        graphics.drawString(Minecraft.getInstance().font, SYMBOL, 0, 0, COLOR, false);

        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
