package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Consumer;

// TODO tooltip
public final class ToggleButtonComponent extends AbstractButton {

    public static final int WIDTH = 20;
    public static final int HEIGHT = 20;

    private static final ResourceLocation TOGGLE_ON_SPRITE = Paradise.identifier("textures/gui/toggle_on.png");
    private static final ResourceLocation TOGGLE_ON_HOVERED_SPRITE = Paradise.identifier("textures/gui/toggle_on_hovered.png");
    private static final ResourceLocation TOGGLE_OFF_SPRITE = Paradise.identifier("textures/gui/toggle_off.png");
    private static final ResourceLocation TOGGLE_OFF_HOVERED_SPRITE = Paradise.identifier("textures/gui/toggle_off_hovered.png");

    private boolean selected;

    private Consumer<Boolean> onValueChanged = ignored -> {};

    public ToggleButtonComponent(int x, int y, boolean initialValue, Consumer<Boolean> onValueChanged) {
        super(x, y, WIDTH, HEIGHT, Component.literal("Toggle"));

        this.selected = initialValue;
        setOnValueChanged(onValueChanged);
    }

    public void setSelected(boolean selected, boolean notify) {
        if (this.selected == selected) return;
        this.selected = selected;
        if (notify) {
            onValueChanged.accept(selected);
        }
    }

    public void setOnValueChanged(Consumer<Boolean> callback) {
        onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    @Override
    public void onPress() {
        setSelected(!selected, true);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ResourceLocation sprite = selected ?
                (isHovered() ? TOGGLE_ON_HOVERED_SPRITE : TOGGLE_ON_SPRITE) :
                (isHovered() ? TOGGLE_OFF_HOVERED_SPRITE : TOGGLE_OFF_SPRITE);
        graphics.blit(sprite, getX(), getY(), 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}