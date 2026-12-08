package com.yelf42.paradise.client.gui.screens.components;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.dimensions.settings.Color4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class ColorPickerComponent extends AbstractContainerWidget {

    public static final int WIDTH = 156;
    public static final int HEIGHT = 80;

    private static final int COMPONENT_PADDING = 4;

    private static final int COLOR_SQUARE_SIZE = 72;

    private static final int HUE_BAR_WIDTH = 10;
    private static final int HUE_BAR_GAP = 4;

    private static final int CHANNEL_GROUP_GAP = 6;
    private static final int CHANNEL_LABEL_WIDTH = 8;
    private static final int LABEL_FIELD_GAP = 0;

    private static final int FIELD_WIDTH = 48;
    private static final int FIELD_HEIGHT = 14;
    private static final int FIELD_ROW_SPACING = 16;
    private static final int FIELD_GROUP_TOP = COMPONENT_PADDING - 1;

    private static final int FIELD_LABEL_Y_OFFSET = 3;

    private static final float MIN_CHANNEL = 0.0F;
    private static final float MAX_CHANNEL = 1.0F;
    private static final float OPAQUE_ALPHA = 1.0F;

    private static final int MIN_CHANNEL_BYTE = 0;
    private static final int MAX_CHANNEL_BYTE = 255;
    private static final int MAX_CHANNEL_DIGITS = 3;

    private static final float MAX_HUE = 360.0F;
    private static final float HUE_SECTOR_SIZE = 60.0F;
    private static final float HUE_SECTOR_COUNT = 6.0F;

    private static final float HSV_ZERO = 0.0F;
    private static final float HSV_ONE = 1.0F;
    private static final float HSV_TWO = 2.0F;

    private static final float HSV_SECTOR_1 = 1.0F;
    private static final float HSV_SECTOR_2 = 2.0F;
    private static final float HSV_SECTOR_3 = 3.0F;
    private static final float HSV_SECTOR_4 = 4.0F;
    private static final float HSV_SECTOR_5 = 5.0F;

    private static final int COLOR_AREA_RANGE = COLOR_SQUARE_SIZE - 1;

    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/color_picker_background.png");

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MARKER_BORDER_COLOR = 0xFF101010;

    private static final int HUE_MARKER_HEIGHT = 1;

    private static final int MOUSE_BUTTON_LEFT = 0;

    private static final int LABEL_RED = 0;
    private static final int LABEL_GREEN = 1;
    private static final int LABEL_BLUE = 2;

    private static final String[] CHANNEL_LABELS = {"R", "G", "B"};
    private static final float HSV_FOUR = 4.0F;
    private final EditBox redField;
    private final EditBox greenField;
    private final EditBox blueField;

    private final List<GuiEventListener> children;

    private float red;
    private float green;
    private float blue;

    private float hue;
    private float saturation;
    private float brightness;

    private boolean updatingFields;

    private DragRegion dragRegion = DragRegion.NONE;

    private Consumer<Color4f> onValueChanged = ignored -> {};

    private final Component caption;

    public ColorPickerComponent(int x, int y, Color4f initialValue, Component caption) {
        super(x, y, WIDTH, HEIGHT, Component.literal("Color picker"));

        this.caption = caption;

        int inputX = fieldX();
        int rowY = getY() + FIELD_GROUP_TOP;

        redField = createField(inputX, rowY, FIELD_WIDTH, FIELD_HEIGHT, "Red");

        greenField = createField(inputX, rowY + FIELD_ROW_SPACING, FIELD_WIDTH, FIELD_HEIGHT, "Green");

        blueField = createField(inputX, rowY + FIELD_ROW_SPACING * 2, FIELD_WIDTH, FIELD_HEIGHT, "Blue");

        redField.setResponder(ignored -> updateFromFields());
        greenField.setResponder(ignored -> updateFromFields());
        blueField.setResponder(ignored -> updateFromFields());

        children = List.of(redField, greenField, blueField);

        setValue(initialValue);
    }

    private static float readField(EditBox field, float fallback) {
        String value = field.getValue();

        if (value.isEmpty()) {
            return fallback;
        }

        try {
            int channel = Integer.parseInt(value);

            return Math.max(MIN_CHANNEL_BYTE, Math.min(MAX_CHANNEL_BYTE, channel)) / (float) MAX_CHANNEL_BYTE;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int hsvToArgb(float hue, float saturation, float value) {
        float[] rgb = hsvToRgb(hue, saturation, value);

        return 0xFF000000 | (toByte(rgb[0]) << 16) | (toByte(rgb[1]) << 8) | toByte(rgb[2]);
    }

    private static float[] hsvToRgb(float hue, float saturation, float value) {
        float h = ((hue % MAX_HUE) + MAX_HUE) % MAX_HUE / HUE_SECTOR_SIZE;

        float c = value * saturation;
        float x = c * (HSV_ONE - Math.abs(h % HSV_TWO - HSV_ONE));
        float m = value - c;

        float r;
        float g;
        float b;

        if (h < HSV_SECTOR_1) {
            r = c;
            g = x;
            b = HSV_ZERO;
        } else if (h < HSV_SECTOR_2) {
            r = x;
            g = c;
            b = HSV_ZERO;
        } else if (h < HSV_SECTOR_3) {
            r = HSV_ZERO;
            g = c;
            b = x;
        } else if (h < HSV_SECTOR_4) {
            r = HSV_ZERO;
            g = x;
            b = c;
        } else if (h < HSV_SECTOR_5) {
            r = x;
            g = HSV_ZERO;
            b = c;
        } else {
            r = c;
            g = HSV_ZERO;
            b = x;
        }

        return new float[]{r + m, g + m, b + m};
    }

    private static int toByte(float channel) {
        return Math.round(normalize(channel) * MAX_CHANNEL_BYTE);
    }

    private static float normalize(float channel) {
        if (!Float.isFinite(channel)) {
            return MIN_CHANNEL;
        }

        return clamp(channel, MIN_CHANNEL, MAX_CHANNEL);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public Color4f getValue() {
        return new Color4f(red, green, blue, OPAQUE_ALPHA);
    }

    public void setValue(Color4f value) {
        Objects.requireNonNull(value, "value");

        red = normalize(value.r());
        green = normalize(value.g());
        blue = normalize(value.b());

        updateHsvFromColor();
        syncFields();
    }

    public void setValue(Color4f value, boolean notify) {
        Color4f previous = getValue();

        setValue(value);

        Color4f current = getValue();

        if (notify && !previous.equals(current)) {
            onValueChanged.accept(current);
        }
    }

    public void setOnValueChanged(Consumer<Color4f> callback) {
        onValueChanged = Objects.requireNonNull(callback, "callback");
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return children;
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        repositionFields();
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        repositionFields();
    }

    @Override
    public void setSize(int width, int height) {
        super.setSize(WIDTH, HEIGHT);
        repositionFields();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();

        int squareX = squareX();
        int squareY = squareY();
        int hueX = hueX();

        // Component background
        graphics.blit(BACKGROUND_SPRITE, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);

        // Caption
        graphics.drawString(Minecraft.getInstance().font, this.caption, hueX + 24, blueField.getY() + FIELD_LABEL_Y_OFFSET + 24,4210752, false);

        // Color Square
        for (int column = 0; column < COLOR_SQUARE_SIZE; column++) {
            float columnSaturation = column / (float) COLOR_AREA_RANGE;
            int topColor = hsvToArgb(hue, columnSaturation, MAX_CHANNEL);
            graphics.fillGradient(squareX + column, squareY, squareX + column + 1, squareY + COLOR_SQUARE_SIZE, topColor, BLACK);
        }

        // Hue bar
        for (int row = 0; row < COLOR_SQUARE_SIZE; row++) {
            float segmentHue = row / (float) COLOR_SQUARE_SIZE * MAX_HUE;
            graphics.fill(hueX, squareY + row, hueX + HUE_BAR_WIDTH, squareY + row + 1, hsvToArgb(segmentHue, MAX_CHANNEL, MAX_CHANNEL));
        }

        // Saturation / brightness marker
        int selectedX = squareX + Math.round(saturation * COLOR_AREA_RANGE);
        int selectedY = squareY + Math.round((MAX_CHANNEL - brightness) * COLOR_AREA_RANGE) + 1;
        graphics.fill(selectedX - 6, selectedY - 2, selectedX - 2, selectedY + 2, MARKER_BORDER_COLOR);
        graphics.fill(selectedX - 5, selectedY - 1, selectedX - 3, selectedY + 1, WHITE);
        graphics.fill(selectedX + 6, selectedY - 2, selectedX + 2, selectedY + 2, MARKER_BORDER_COLOR);
        graphics.fill(selectedX + 5, selectedY - 1, selectedX + 3, selectedY + 1, WHITE);

        graphics.fill(selectedX - 2, selectedY - 6, selectedX + 2, selectedY - 2, MARKER_BORDER_COLOR);
        graphics.fill(selectedX - 1, selectedY - 5, selectedX + 1, selectedY - 3, WHITE);
        graphics.fill(selectedX - 2, selectedY + 6, selectedX + 2, selectedY + 2, MARKER_BORDER_COLOR);
        graphics.fill(selectedX - 1, selectedY + 5, selectedX + 1, selectedY + 3, WHITE);

        // Hue marker
        int selectedHueY = squareY + Math.round(hue / MAX_HUE * COLOR_AREA_RANGE);
        graphics.fill(hueX - 1, selectedHueY - 1, hueX + HUE_BAR_WIDTH + 1, selectedHueY + HUE_MARKER_HEIGHT + 1, MARKER_BORDER_COLOR);
        graphics.fill(hueX, selectedHueY, hueX + HUE_BAR_WIDTH, selectedHueY + HUE_MARKER_HEIGHT, WHITE);

        // RGB labels
        Minecraft minecraft = Minecraft.getInstance();

        graphics.drawString(minecraft.font, CHANNEL_LABELS[LABEL_RED], labelX(), redField.getY() + FIELD_LABEL_Y_OFFSET, BLACK, false);
        graphics.drawString(minecraft.font, CHANNEL_LABELS[LABEL_GREEN], labelX(), greenField.getY() + FIELD_LABEL_Y_OFFSET, BLACK, false);
        graphics.drawString(minecraft.font, CHANNEL_LABELS[LABEL_BLUE], labelX(), blueField.getY() + FIELD_LABEL_Y_OFFSET, BLACK, false);

        // Numeric fields
        redField.render(graphics, mouseX, mouseY, partialTick);
        greenField.render(graphics, mouseX, mouseY, partialTick);
        blueField.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (!visible || !active || button != MOUSE_BUTTON_LEFT) {
            return false;
        }

        if (insideSquare(mouseX, mouseY)) {
            dragRegion = DragRegion.COLOR;
        } else if (insideHue(mouseX, mouseY)) {
            dragRegion = DragRegion.HUE;
        } else {
            return false;
        }

        setFocused(true);
        playDownSound(Minecraft.getInstance().getSoundManager());

        updateFromMouse(mouseX, mouseY);

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragRegion != DragRegion.NONE && button == MOUSE_BUTTON_LEFT && active && visible) {
            updateFromMouse(mouseX, mouseY);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean wasDragging = dragRegion != DragRegion.NONE;
        dragRegion = DragRegion.NONE;

        return super.mouseReleased(mouseX, mouseY, button) || wasDragging;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    private EditBox createField(int x, int y, int width, int height, String name) {
        EditBox field = new EditBox(Minecraft.getInstance().font, x, y, width, height, Component.literal(name));

        field.setMaxLength(MAX_CHANNEL_DIGITS);

        field.setFilter(text -> {
            if (text.isEmpty()) {
                return true;
            }

            if (text.length() > MAX_CHANNEL_DIGITS || !text.chars().allMatch(Character::isDigit)) {
                return false;
            }

            return Integer.parseInt(text) <= MAX_CHANNEL_BYTE;
        });

        return field;
    }

    private void updateFromFields() {
        if (updatingFields) {
            return;
        }

        float updatedRed = readField(redField, red);
        float updatedGreen = readField(greenField, green);
        float updatedBlue = readField(blueField, blue);

        if (Float.compare(red, updatedRed) != 0 || Float.compare(green, updatedGreen) != 0 || Float.compare(blue, updatedBlue) != 0) {

            red = updatedRed;
            green = updatedGreen;
            blue = updatedBlue;

            updateHsvFromColor();
            onValueChanged.accept(getValue());
        }
    }

    private void syncFields() {
        updatingFields = true;

        try {
            redField.setValue(Integer.toString(toByte(red)));
            greenField.setValue(Integer.toString(toByte(green)));
            blueField.setValue(Integer.toString(toByte(blue)));
        } finally {
            updatingFields = false;
        }
    }

    private void repositionFields() {
        if (redField == null) {
            return;
        }

        int inputX = fieldX();
        int rowY = getY() + FIELD_GROUP_TOP;

        redField.setX(inputX);
        redField.setY(rowY);

        greenField.setX(inputX);
        greenField.setY(rowY + FIELD_ROW_SPACING);

        blueField.setX(inputX);
        blueField.setY(rowY + FIELD_ROW_SPACING * 2);
    }

    private void updateFromMouse(double mouseX, double mouseY) {
        if (dragRegion == DragRegion.HUE) {
            float fraction = clamp((float) ((mouseY - squareY()) / COLOR_AREA_RANGE), MIN_CHANNEL, MAX_CHANNEL);

            hue = fraction * MAX_HUE;
        } else if (dragRegion == DragRegion.COLOR) {
            saturation = clamp((float) ((mouseX - squareX()) / COLOR_AREA_RANGE), MIN_CHANNEL, MAX_CHANNEL);

            brightness = MAX_CHANNEL - clamp((float) ((mouseY - squareY()) / COLOR_AREA_RANGE), MIN_CHANNEL, MAX_CHANNEL);
        }

        float[] rgb = hsvToRgb(hue, saturation, brightness);

        red = rgb[0];
        green = rgb[1];
        blue = rgb[2];

        syncFields();
        onValueChanged.accept(getValue());
    }

    private void updateHsvFromColor() {
        float max = Math.max(red, Math.max(green, blue));
        float min = Math.min(red, Math.min(green, blue));
        float delta = max - min;

        brightness = max;

        saturation = max == MIN_CHANNEL ? MIN_CHANNEL : delta / max;

        if (delta > MIN_CHANNEL) {
            if (max == red) {
                hue = HUE_SECTOR_SIZE * (((green - blue) / delta) % HUE_SECTOR_COUNT);
            } else if (max == green) {
                hue = HUE_SECTOR_SIZE * (((blue - red) / delta) + HSV_TWO);
            } else {
                hue = HUE_SECTOR_SIZE * (((red - green) / delta) + HSV_FOUR);
            }

            if (hue < MIN_CHANNEL) {
                hue += MAX_HUE;
            }
        }
    }

    private boolean insideSquare(double mouseX, double mouseY) {
        return mouseX >= squareX() && mouseX < squareX() + COLOR_SQUARE_SIZE && mouseY >= squareY() && mouseY < squareY() + COLOR_SQUARE_SIZE;
    }

    private boolean insideHue(double mouseX, double mouseY) {
        return mouseX >= hueX() && mouseX < hueX() + HUE_BAR_WIDTH && mouseY >= squareY() && mouseY < squareY() + COLOR_SQUARE_SIZE;
    }

    private int squareX() {
        return getX() + COMPONENT_PADDING;
    }

    private int squareY() {
        return getY() + COMPONENT_PADDING;
    }

    private int hueX() {
        return squareX() + COLOR_SQUARE_SIZE + HUE_BAR_GAP;
    }

    private int labelX() {
        return hueX() + HUE_BAR_WIDTH + CHANNEL_GROUP_GAP;
    }

    private int fieldX() {
        return labelX() + CHANNEL_LABEL_WIDTH + LABEL_FIELD_GAP;
    }

    private enum DragRegion {
        NONE, COLOR, HUE
    }
}