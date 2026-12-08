package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Objects;
import java.util.function.DoubleConsumer;

public final class SliderComponent extends AbstractSliderButton {

    private static final int TRACK_INSET = 7;
    private static final int TRACK_BOTTOM_OFFSET = 7;
    private static final int TRACK_BORDER_HEIGHT = 6;
    private static final int TRACK_BORDER_OFFSET = 1;
    private static final int TRACK_FILL_OFFSET = 2;

    private static final int HANDLE_HALF_WIDTH = 3;
    private static final int HANDLE_HALF_HEIGHT = 7;

    private static final int LABEL_BOTTOM_OFFSET = 24;
    private static final int LABEL_HORIZONTAL_OFFSET = 3;

    private static final int BORDER_COLOR = 0xFF101010;
    private static final int HANDLE_COLOR = 0xFFFFFFFF;
    private static final int TRACK_COLOR = 0xFF8B8B8B;
    private static final int FILL_COLOR = 0xFF01BCFD;

    private static final int MOUSE_BUTTON_LEFT = 0;
    private static final int TRACK_CLICK_HEIGHT = 14;

    private static final double MIN_NORMALIZED_VALUE = 0.0;
    private static final double MAX_NORMALIZED_VALUE = 1.0;

    private final Component label;
    private final double min;
    private final double max;
    private final double step;

    private final net.minecraft.resources.ResourceLocation borderSprite =
            Paradise.identifier("sunk_border");

    private DoubleConsumer onValueChanged = ignored -> {};

    public SliderComponent(
            int x,
            int y,
            int width,
            int height,
            Component label,
            double min,
            double max,
            double initialValue,
            double step
    ) {
        super(x, y, width, height, label, normalize(initialValue, min, max));

        validateRange(min, max, step);

        this.label = Objects.requireNonNull(label, "label");
        this.min = min;
        this.max = max;
        this.step = step;

        this.value = normalize(snap(initialValue), min, max);

        updateMessage();
    }

    public SliderComponent(
            int x,
            int y,
            int width,
            int height,
            Component label,
            double min,
            double max,
            double initialValue,
            double step,
            DoubleConsumer onValueChanged
    ) {
        this(x, y, width, height, label, min, max, initialValue, step);
        setOnValueChanged(onValueChanged);
    }

    public double getValue() {
        return min + value * (max - min);
    }

    public void setValue(double newValue) {
        setValue(newValue, false);
    }

    public void setValue(double newValue, boolean notify) {
        double snapped = snap(newValue);
        boolean changed = Double.compare(getValue(), snapped) != 0;

        this.value = normalize(snapped, min, max);

        updateMessage();

        if (notify && changed) {
            onValueChanged.accept(getValue());
        }
    }

    public void setOnValueChanged(DoubleConsumer callback) {
        this.onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    @Override
    public void renderWidget(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        int y = getY();
        int height = getHeight();

        graphics.drawString(
                Minecraft.getInstance().font,
                Component.literal(label.getString() + ": " + format(getValue())),
                trackLeft() - LABEL_HORIZONTAL_OFFSET,
                y + height - LABEL_BOTTOM_OFFSET,
                0xFF000000,
                false
        );

        int left = trackLeft();
        int right = trackRight();
        int trackY = y + height - TRACK_BOTTOM_OFFSET;
        int handleX = valueToX(getValue());

        // Track border
        graphics.blitSprite(
                borderSprite,
                left - TRACK_BORDER_OFFSET,
                trackY - TRACK_BORDER_HEIGHT / 2,
                right - left + TRACK_BORDER_OFFSET * 2,
                TRACK_BORDER_HEIGHT
        );

        // Track background
        graphics.fill(
                left,
                trackY - TRACK_FILL_OFFSET,
                right,
                trackY + TRACK_FILL_OFFSET,
                TRACK_COLOR
        );

        // Filled portion
        graphics.fill(
                left,
                trackY - TRACK_FILL_OFFSET,
                handleX,
                trackY + TRACK_FILL_OFFSET,
                FILL_COLOR
        );

        drawHandle(graphics, handleX, trackY);
    }

    private static void drawHandle(GuiGraphics graphics, int centerX, int centerY) {
        graphics.fill(
                centerX - HANDLE_HALF_WIDTH,
                centerY - HANDLE_HALF_HEIGHT,
                centerX + HANDLE_HALF_WIDTH + 1,
                centerY + HANDLE_HALF_HEIGHT + 1,
                BORDER_COLOR
        );

        graphics.fill(
                centerX - HANDLE_HALF_WIDTH + 1,
                centerY - HANDLE_HALF_HEIGHT + 1,
                centerX + HANDLE_HALF_WIDTH,
                centerY + HANDLE_HALF_HEIGHT,
                HANDLE_COLOR
        );
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != MOUSE_BUTTON_LEFT
                || mouseY < getY() + getHeight() - TRACK_CLICK_HEIGHT) {
            return false;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        setValueFromMouse(mouseX);
    }

    @Override
    protected void onDrag(
            double mouseX,
            double mouseY,
            double dragX,
            double dragY
    ) {
        setValueFromMouse(mouseX);
    }

    private void setValueFromMouse(double mouseX) {
        double fraction = (mouseX - trackLeft())
                / (double) Math.max(1, trackRight() - trackLeft());

        this.value = clamp(
                fraction,
                MIN_NORMALIZED_VALUE,
                MAX_NORMALIZED_VALUE
        );

        applyValue();
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(
                label.getString() + ": " + format(getValue())
        ));
    }

    @Override
    protected void applyValue() {
        double snapped = snap(getValue());

        this.value = normalize(snapped, min, max);

        updateMessage();
        onValueChanged.accept(getValue());
    }

    private double snap(double candidate) {
        double clamped = clamp(candidate, min, max);

        if (step <= 0.0) {
            return clamped;
        }

        double steps = Math.round((clamped - min) / step);

        return clamp(min + steps * step, min, max);
    }

    private static double normalize(double candidate, double min, double max) {
        validateRange(min, max, 0.0);

        return (clamp(candidate, min, max) - min) / (max - min);
    }

    private static void validateRange(double min, double max, double step) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || min >= max) {
            throw new IllegalArgumentException("Slider requires finite min < max");
        }

        if (!Double.isFinite(step) || step < 0.0 || step > max - min) {
            throw new IllegalArgumentException("Slider step must be 0 or within the range");
        }
    }

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }

        return Math.max(min, Math.min(max, value));
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.3f", value)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    private int trackLeft() {
        return getX() + TRACK_INSET;
    }

    private int trackRight() {
        return getX() + Math.max(TRACK_INSET + 1, getWidth() - TRACK_INSET);
    }

    private int valueToX(double value) {
        double normalized = (value - min) / (max - min);

        return trackLeft() + (int) Math.round(
                normalized * (trackRight() - trackLeft())
        );
    }
}