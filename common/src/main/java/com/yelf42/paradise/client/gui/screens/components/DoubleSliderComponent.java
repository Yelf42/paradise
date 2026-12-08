package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

public final class DoubleSliderComponent extends AbstractWidget {
    private final Component label;
    private final double min;
    private final double max;
    private final double step;
    private double lowerValue;
    private double upperValue;
    private int draggedHandle = -1; // 0 = lower, 1 = upper
    private Consumer<Values> onValueChanged = ignored -> {};

    public DoubleSliderComponent(int x, int y, int width, int height, Component label, double min, double max, double lowerValue, double upperValue, double step) {
        super(x, y, width, height, label);
        validateRange(min, max, step);
        if (!(lowerValue < upperValue)) {
            throw new IllegalArgumentException("Double slider requires lowerValue < upperValue");
        }
        this.label = Objects.requireNonNull(label, "label");
        this.min = min;
        this.max = max;
        this.step = step;
        this.lowerValue = snap(lowerValue);
        this.upperValue = snap(upperValue);
        ensureOrdered();
    }

    public DoubleSliderComponent(int x, int y, int width, int height, Component label, double min, double max, double lowerValue, double upperValue, double step, Consumer<Values> onValueChanged) {
        this(x, y, width, height, label, min, max, lowerValue, upperValue, step);
        setOnValueChanged(onValueChanged);
    }

    private static void drawHandle(GuiGraphics graphics, int centerX, int centerY) {
        graphics.fill(centerX - 3, centerY - 7, centerX + 4, centerY + 8, 0xFF101010);
        graphics.fill(centerX - 2, centerY - 6, centerX + 3, centerY + 7, 0xFFFFFFFF);
    }

    private static void validateRange(double min, double max, double step) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min >= max) {
            throw new IllegalArgumentException("Double slider requires finite min < max");
        }
        if (!Double.isFinite(step) || step < 0.0 || (step > 0.0 && step > max - min)) {
            throw new IllegalArgumentException("Double slider step must be 0 or within the range");
        }
    }

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.3f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    public Values getValues() {
        return new Values(lowerValue, upperValue);
    }

    public void setOnValueChanged(Consumer<Values> callback) {
        onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int y = getY();
        int height = getHeight();

        graphics.drawString(Minecraft.getInstance().font, Component.literal(label.getString() + ": " + format(lowerValue) + " - " + format(upperValue)), trackLeft() - 3, y + height - 24, 0xFF000000, false);

        int left = trackLeft();
        int right = trackRight();
        int trackY = y + height - 7;
        int lowerX = valueToX(lowerValue);
        int upperX = valueToX(upperValue);

        graphics.blitSprite(Paradise.identifier("sunk_border"), left - 1, trackY - 3, right - left + 2, 6);

        graphics.fill(left, trackY - 2, right, trackY + 2, 0xff8b8b8b);
        graphics.fill(lowerX, trackY - 2, upperX, trackY + 2, 0xff01bcfd);

        drawHandle(graphics, lowerX, trackY);
        drawHandle(graphics, upperX, trackY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !active || button != 0 || !isMouseOver(mouseX, mouseY) || mouseY < getY() + getHeight() - 14) {
            return false;
        }

        int lowerX = valueToX(lowerValue);
        int upperX = valueToX(upperValue);
        draggedHandle = Math.abs(mouseX - lowerX) <= Math.abs(mouseX - upperX) ? 0 : 1;
        setFocused(true);
        playDownSound(Minecraft.getInstance().getSoundManager());
        updateFromMouse(mouseX);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!visible || !active || button != 0 || draggedHandle < 0) {
            return false;
        }
        updateFromMouse(mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean wasDragging = draggedHandle >= 0;
        draggedHandle = -1;
        return wasDragging;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private void updateFromMouse(double mouseX) {
        double fraction = (mouseX - trackLeft()) / (double) Math.max(1, trackRight() - trackLeft());
        double candidate = snap(min + clamp(fraction, 0.0, 1.0) * (max - min));

        if (draggedHandle == 0) {
            double ceiling = step > 0.0 ? upperValue - step : Math.nextDown(upperValue);
            lowerValue = Math.min(candidate, ceiling);
            lowerValue = Math.max(min, lowerValue);
        } else if (draggedHandle == 1) {
            double floor = step > 0.0 ? lowerValue + step : Math.nextUp(lowerValue);
            upperValue = Math.max(candidate, floor);
            upperValue = Math.min(max, upperValue);
        }

        ensureOrdered();
        onValueChanged.accept(getValues());
    }

    private void ensureOrdered() {
        lowerValue = clamp(lowerValue, min, max);
        upperValue = clamp(upperValue, min, max);
        if (!(lowerValue < upperValue)) {
            if (lowerValue >= max) {
                lowerValue = step > 0.0 ? Math.max(min, max - step) : Math.nextDown(max);
            }
            upperValue = step > 0.0 ? Math.min(max, lowerValue + step) : Math.min(max, Math.nextUp(lowerValue));
        }
        if (!(lowerValue < upperValue)) {
            throw new IllegalStateException("Double slider range cannot maintain lower < upper");
        }
    }

    private double snap(double candidate) {
        double clamped = clamp(candidate, min, max);
        if (step <= 0.0) {
            return clamped;
        }
        return clamp(min + Math.round((clamped - min) / step) * step, min, max);
    }

    private int trackLeft() {
        return getX() + 7;
    }

    private int trackRight() {
        return getX() + Math.max(8, getWidth() - 7);
    }

    private int valueToX(double value) {
        double normalized = (value - min) / (max - min);
        return trackLeft() + (int) Math.round(normalized * (trackRight() - trackLeft()));
    }

    public record Values(double lower, double upper) {
    }
}
