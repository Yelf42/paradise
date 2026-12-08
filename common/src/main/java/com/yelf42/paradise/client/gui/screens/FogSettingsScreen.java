package com.yelf42.paradise.client.gui.screens;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.client.gui.screens.components.AsteriskComponent;
import com.yelf42.paradise.client.gui.screens.components.ColorPickerComponent;
import com.yelf42.paradise.client.gui.screens.components.DoubleSliderComponent;
import com.yelf42.paradise.client.gui.screens.components.ToggleButtonComponent;
import com.yelf42.paradise.dimensions.settings.Color4f;
import com.yelf42.paradise.dimensions.settings.FogSettings;
import com.yelf42.paradise.dimensions.settings.VisualSettings;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public final class FogSettingsScreen extends Screen {

    private static final int GUI_WIDTH = 194;
    private static final int GUI_HEIGHT = 181;

    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/fog_machine_background.png");
    private static final WidgetSprites RESET_BUTTON_SPRITES = new WidgetSprites(Paradise.identifier("reset"), Paradise.identifier("reset_hovered"));

    private static final int PICKER_X = 20;
    private static final int PICKER_Y = 50;

    private static final int TOGGLE_X = 104;
    private static final int TOGGLE_Y = 22;

    private static final int SLIDER_X = 16;
    private static final int SLIDER_Y = 124;
    private static final int SLIDER_WIDTH = GUI_WIDTH - SLIDER_X * 2;
    private static final int SLIDER_HEIGHT = 34;

    private static final int SAVE_BUTTON_WIDTH = 48;
    private static final int SAVE_BUTTON_HEIGHT = 20;
    private static final int SAVE_BUTTON_X = 128;
    private static final int SAVE_BUTTON_Y = 22;

    private static final double MIN_DISTANCE = 0.0;
    private static final double MAX_DISTANCE = 256.0;
    private static final double DISTANCE_STEP = 1.0;

    private static final FogSettings DEFAULT_FOG_SETTINGS = new FogSettings(new Color4f(0.7F, 0.8F, 1.0F, 1.0F), 0.0F, 128.0F);
    private final VisualSettings initialSettings;
    private final VisualSettings defaultSettings;
    private final Consumer<VisualSettings> onSave;
    private int guiLeft;
    private int guiTop;
    private boolean enabled;
    private Color4f color;
    private float start;
    private float end;

    private ColorPickerComponent colorPicker;
    private DoubleSliderComponent distanceSlider;

    public FogSettingsScreen(VisualSettings initialSettings, VisualSettings defaultSettings, Consumer<VisualSettings> onSave) {
        super(Component.literal("Fog Settings"));

        this.initialSettings = Objects.requireNonNull(initialSettings);
        this.defaultSettings = Objects.requireNonNull(defaultSettings);
        this.onSave = Objects.requireNonNull(onSave);

        Optional<FogSettings> fogSettings = initialSettings.fogSettings();

        this.enabled = fogSettings.isPresent();

        FogSettings fog = fogSettings.orElse(DEFAULT_FOG_SETTINGS);

        this.color = fog.color();
        this.start = fog.start();
        this.end = fog.end();
    }

    @Override
    protected void init() {
        guiLeft = (width - GUI_WIDTH) / 2;
        guiTop = (height - GUI_HEIGHT) / 2;

        rebuildFogComponents();
    }

    private void reset() {
        Optional<FogSettings> defaults = defaultSettings.fogSettings();

        enabled = defaults.isPresent();

        FogSettings fog = defaults.orElse(DEFAULT_FOG_SETTINGS);

        color = fog.color();
        start = fog.start();
        end = fog.end();

        rebuildFogComponents();
    }

    private void rebuildFogComponents() {
        clearWidgets();

        // Enable toggle
        addRenderableWidget(new ToggleButtonComponent(guiLeft + TOGGLE_X, guiTop + TOGGLE_Y, enabled, this::setEnabled));

        // Color picker
        colorPicker = new ColorPickerComponent(guiLeft + PICKER_X, guiTop + PICKER_Y, color, Component.translatable("gui.paradise.fog_machine.fog").withStyle(ChatFormatting.BOLD));
        colorPicker.setOnValueChanged(value -> color = value);
        addRenderableWidget(colorPicker);

        // Start/end distance slider
        distanceSlider = new DoubleSliderComponent(guiLeft + SLIDER_X, guiTop + SLIDER_Y, SLIDER_WIDTH, SLIDER_HEIGHT, Component.translatable("gui.paradise.fog_machine.distance"), MIN_DISTANCE, MAX_DISTANCE, start, end, DISTANCE_STEP, values -> {
            start = (float) values.lower();
            end = (float) values.upper();
        });
        addRenderableWidget(distanceSlider);

        updateWidgetStates();

        // Save button
        addRenderableWidget(Button.builder(Component.translatable("gui.paradise.save"), button -> save()).bounds(guiLeft + SAVE_BUTTON_X, guiTop + SAVE_BUTTON_Y, SAVE_BUTTON_WIDTH, SAVE_BUTTON_HEIGHT).build());

        // Asterisk
        addRenderableWidget(new AsteriskComponent(
                guiLeft + 88,
                guiTop + SAVE_BUTTON_HEIGHT + 2,
                3.0F,
                Component.translatable("gui.paradise.fog_machine.warning")
        ));

        ImageButton resetButton = new ImageButton(guiLeft - 16, guiTop + 16, 20, 20, RESET_BUTTON_SPRITES, button -> reset(), Component.translatable("gui.paradise.fog_machine.reset"));
        resetButton.setTooltip(Tooltip.create(Component.translatable("gui.paradise.fog_machine.reset")));
        addRenderableWidget(resetButton);

    }

    private void setEnabled(boolean enabled) {
        this.enabled = enabled;
        updateWidgetStates();
    }

    private void updateWidgetStates() {
        if (colorPicker != null) {
            colorPicker.active = enabled;
        }

        if (distanceSlider != null) {
            distanceSlider.active = enabled;
        }
    }

    private void save() {
        Optional<FogSettings> updatedFogSettings = enabled ? Optional.of(new FogSettings(color, start, end)) : Optional.empty();

        VisualSettings updatedSettings = new VisualSettings(initialSettings.ambientLight(), initialSettings.fixedTime(), initialSettings.spawnFish(), initialSettings.skySettings(), initialSettings.weatherSettings(), updatedFogSettings, initialSettings.tintSettings());

        onSave.accept(updatedSettings);
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.blit(BACKGROUND_SPRITE, guiLeft, guiTop, 0, 0, GUI_WIDTH, GUI_HEIGHT, 256, 256);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // Title
        drawFadingFormattedComponent(graphics, Component.translatable("gui.paradise.fog_machine.fog").withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC), guiLeft + PICKER_X + 2, guiTop + SAVE_BUTTON_HEIGHT + 2, 3f, partialTick);
    }

    private void drawFadingFormattedComponent(GuiGraphics graphics, Component component, int x, int y, float scale, float partialTick) {
        float timeSec = (Util.getMillis() + partialTick * 50.0f) / 1000.0f;
        final int[] cursorX = {0};
        final int[] index = {0};

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1.0f);

        component.getVisualOrderText().accept((charIndex, style, codePoint) -> {
            Style greyStyle = style.withColor((TextColor) null);
            MutableComponent glyphComponent = Component.literal(new String(Character.toChars(codePoint))).withStyle(greyStyle);

            int color = fadingColor(timeSec, index[0]++);
            graphics.drawString(this.font, glyphComponent, cursorX[0], 0, color, true);
            cursorX[0] += this.font.width(glyphComponent);
            return true;
        });

        graphics.pose().popPose();
    }

    private static int fadingColor(float timeSec, int index) {
        float phase = (timeSec * 0.5F - index * 0.08F) % 2.0F;
        if (phase < 0.0F) {
            phase += 2.0F;
        }

        float blend = phase <= 1.0F ? phase : 2.0F - phase;
        int channel = Mth.floor(Mth.lerp(blend, 0xC6, 0x37));
        return 0xFF000000 | (channel << 16) | (channel << 8) | channel;
    }
}