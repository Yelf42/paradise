package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.dimensions.settings.Vec2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

public final class VertexPickerComponent extends AbstractWidget {

    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/vertex_picker_background.png");
    private static final int SIZE = 80;
    private static final int ZERO_SNAP_RADIUS = 3;

    private final Component label;
    private final float minMagnitude;
    private final float maxMagnitude;

    private float valueX;
    private float valueY;
    private boolean dragging;
    private Consumer<Vec2f> onValueChanged = ignored -> {};

    public VertexPickerComponent(int x, int y, Component label, float minMagnitude, float maxMagnitude, Vec2f initialValue) {
        super(x, y, SIZE, SIZE, label);
        validateMagnitudes(minMagnitude, maxMagnitude);
        this.label = Objects.requireNonNull(label, "label");
        this.minMagnitude = minMagnitude;
        this.maxMagnitude = maxMagnitude;
        setValue(initialValue);
    }

    public VertexPickerComponent(int x, int y, Component label, float minMagnitude, float maxMagnitude, Vec2f initialValue, Consumer<Vec2f> onValueChanged) {
        this(x, y, label, minMagnitude, maxMagnitude, initialValue);
        setOnValueChanged(onValueChanged);
    }

    private static void drawLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) {
            graphics.fill(x1 - 1, y1 - 1, x1 + 1, y1 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            int x = (int) Math.round(x1 + dx * t);
            int y = (int) Math.round(y1 + dy * t);
            graphics.fill(x - 1, y - 1, x + 1, y + 1, color);
        }
    }

    private static void validateMagnitudes(float min, float max) {
        if (!Float.isFinite(min) || !Float.isFinite(max) || min < 0.0F || max < min) {
            throw new IllegalArgumentException("Vertex picker requires finite 0 <= minMagnitude <= maxMagnitude");
        }
    }

    public Vec2f getValue() {
        return new Vec2f(valueX, valueY);
    }

    public void setValue(Vec2f value) {
        Objects.requireNonNull(value, "value");

        float x = Float.isFinite(value.x()) ? value.x() : 0.0F;
        float y = Float.isFinite(value.y()) ? value.y() : 0.0F;
        double magnitude = Math.hypot(x, y);

        if (maxMagnitude == 0.0F || magnitude <= zeroSnapMagnitude()) {
            valueX = 0.0F;
            valueY = 0.0F;
            return;
        }

        double clampedMagnitude = Math.max(minMagnitude, Math.min(maxMagnitude, magnitude));
        float scale = (float) (clampedMagnitude / magnitude);

        valueX = x * scale;
        valueY = y * scale;
    }

    private double zeroSnapMagnitude() {
        return maxMagnitude * ZERO_SNAP_RADIUS / (double) radius();
    }

    public void setValue(Vec2f value, boolean notify) {
        Vec2f previous = getValue();
        setValue(value);
        Vec2f current = getValue();
        if (notify && !previous.equals(current)) {
            onValueChanged.accept(current);
        }
    }

    public void setOnValueChanged(Consumer<Vec2f> callback) {
        onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int centerX = centerX();
        int centerY = centerY();
        int radius = radius();

        graphics.blit(BACKGROUND_SPRITE, getX(), getY(), 0, 0, SIZE, SIZE, SIZE, SIZE);

        graphics.drawCenteredString(Minecraft.getInstance().font, label, centerX, getY() + 3, 0xFFFFFFFF);

        if (maxMagnitude > 0.0F) {
            int endX = centerX + Math.round(valueX / maxMagnitude * radius);
            int endY = centerY - Math.round(valueY / maxMagnitude * radius);
            drawLine(graphics, centerX, centerY, endX, endY, 0xff01bcfd);
            graphics.fill(endX - 2, endY - 2, endX + 3, endY + 3, 0xFF101010);
            graphics.fill(endX - 1, endY - 1, endX + 2, endY + 2, 0xFFFFFFFF);
        }

        String valueText = formatShortest(valueX) + "  " + formatShortest(valueY);
        graphics.drawCenteredString(Minecraft.getInstance().font, valueText, centerX, getY() + getHeight() - 12, 0xFFFFFFFF);
    }

    private static String formatShortest(double val) {
        String f = String.format(Locale.ROOT, "%.3f", val);
        String g = String.format(Locale.ROOT, "%.3g", val);
        return f.length() <= g.length() ? f : g;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !active || button != 0 || !insideCircle(mouseX, mouseY)) {
            return false;
        }
        dragging = true;
        setFocused(true);
        playDownSound(Minecraft.getInstance().getSoundManager());
        updateFromMouse(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!visible || !active || button != 0 || !dragging) {
            return false;
        }
        updateFromMouse(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean wasDragging = dragging;
        dragging = false;
        return wasDragging;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private void updateFromMouse(double mouseX, double mouseY) {
        double dx = mouseX - centerX();
        double dy = centerY() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        double radius = Math.max(1.0, radius());

        if (distance <= ZERO_SNAP_RADIUS) {
            setValue(new Vec2f(0.0F, 0.0F));
        } else {
            double normalizedRadius = Math.min(1.0, distance / radius);
            float magnitude = (float) (normalizedRadius * maxMagnitude);

            float x = (float) (dx / distance * magnitude);
            float y = (float) (dy / distance * magnitude);

            setValue(new Vec2f(x, y));
        }

        onValueChanged.accept(getValue());
    }

    private boolean insideCircle(double mouseX, double mouseY) {
        double dx = mouseX - centerX();
        double dy = mouseY - centerY();
        return dx * dx + dy * dy <= (double) radius() * radius();
    }

    private int centerX() {
        return getX() + getWidth() / 2;
    }

    private int centerY() {
        return getY() + getHeight() / 2;
    }

    private int radius() {
        return Math.max(2, Math.min(getWidth() / 2 - 7, getHeight() / 2 - 14));
    }
}
