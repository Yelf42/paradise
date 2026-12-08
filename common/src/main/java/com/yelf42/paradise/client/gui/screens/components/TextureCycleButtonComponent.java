package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

public final class TextureCycleButtonComponent extends AbstractButton {

    public static final int WIDTH = 20;
    public static final int HEIGHT = 20;

    private static final int ICON_SIZE = 16;
    private static final int ICON_INSET = (WIDTH - ICON_SIZE) / 2;

    private static final ResourceLocation BACKGROUND = Paradise.identifier("textures/gui/toggle_on.png");
    private static final ResourceLocation BACKGROUND_HOVERED = Paradise.identifier("textures/gui/toggle_on_hovered.png");

    private final List<ResourceLocation> textures;
    private final List<Component> tooltips;

    private int selectedIndex;

    private IntConsumer onValueChanged = ignored -> {};

    public TextureCycleButtonComponent(int x, int y, List<ResourceLocation> textures, List<MutableComponent> tooltips, int initialIndex) {
        super(x, y, WIDTH, HEIGHT, Component.empty());

        this.textures = List.copyOf(textures);
        this.tooltips = List.copyOf(tooltips);

        if (this.textures.isEmpty() || this.textures.size() != this.tooltips.size()) {
            throw new IllegalArgumentException("Textures and tooltips must have the same non-zero size");
        }

        setSelectedIndex(initialIndex);
    }

    public TextureCycleButtonComponent(int x, int y, List<ResourceLocation> textures, List<MutableComponent> tooltips, int initialIndex, IntConsumer onValueChanged) {
        this(x, y, textures, tooltips, initialIndex);
        setOnValueChanged(onValueChanged);
    }

    public void setSelectedIndex(int index) {
        setSelectedIndex(index, false);
    }

    public void setSelectedIndex(int index, boolean notify) {
        if (index < 0 || index >= textures.size()) {
            throw new IndexOutOfBoundsException("Invalid texture index: " + index);
        }

        boolean changed = selectedIndex != index;
        selectedIndex = index;

        updateSelectedOption();

        if (notify && changed) {
            onValueChanged.accept(selectedIndex);
        }
    }

    public void setOnValueChanged(IntConsumer callback) {
        onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    private void updateSelectedOption() {
        Component tooltip = tooltips.get(selectedIndex);

        setMessage(tooltip);
        setTooltip(Tooltip.create(tooltip));
    }

    private void cycle(int direction) {
        int nextIndex = Math.floorMod(selectedIndex + direction, textures.size());
        setSelectedIndex(nextIndex, true);
    }

    @Override
    public void onPress() {
        if (!active || !visible) {
            return;
        }

        cycle(1);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !active || !isMouseOver(mouseX, mouseY)) {
            return false;
        }

        if (button == 1) {
            setFocused(true);
            playDownSound(Minecraft.getInstance().getSoundManager());
            cycle(-1);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ResourceLocation background = !isHovered() || !active ? BACKGROUND : BACKGROUND_HOVERED;
        graphics.blit(background, getX(), getY(), 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        graphics.blit(textures.get(selectedIndex), getX() + ICON_INSET, getY() + ICON_INSET, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}