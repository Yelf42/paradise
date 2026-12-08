package com.yelf42.paradise.client.gui.screens;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.client.gui.screens.components.SliderComponent;
import com.yelf42.paradise.client.gui.screens.components.TextureCycleButtonComponent;
import com.yelf42.paradise.client.gui.screens.components.ToggleButtonComponent;
import com.yelf42.paradise.client.gui.screens.components.VertexPickerComponent;
import com.yelf42.paradise.dimensions.settings.Vec2f;
import com.yelf42.paradise.dimensions.settings.VisualSettings;
import com.yelf42.paradise.dimensions.settings.WeatherSettings;
import com.yelf42.paradise.dimensions.settings.WeatherType;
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

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public final class WeatherSettingsScreen extends Screen {

    private static final int GUI_WIDTH = 206;
    private static final int GUI_HEIGHT = 181;

    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/rain_maker_background.png");
    private static final WidgetSprites RESET_BUTTON_SPRITES = new WidgetSprites(Paradise.identifier("reset"), Paradise.identifier("reset_hovered"));

    private static final int TITLE_X = 21;
    private static final int TITLE_Y = 22;
    private static final float TITLE_SCALE = 2.5F;
    public static final int COLOR_A = 0xff004e6b;
    public static final int COLOR_B = 0xff6fccf0;

    private static final int SAVE_X = 141;
    private static final int SAVE_Y = 22;
    private static final int SAVE_WIDTH = 48;
    private static final int SAVE_HEIGHT = 20;

    private static final int TOGGLE_X = SAVE_X - 24;
    private static final int TYPE_X = TOGGLE_X - TextureCycleButtonComponent.WIDTH - 4;
    private static final int TOGGLE_Y = SAVE_Y;
    private static final int TYPE_Y = TOGGLE_Y;

    private static final List<ResourceLocation> WEATHER_TYPE_TEXTURES = Arrays.stream(WeatherType.values()).map(type -> Paradise.identifier("textures/gui/weather_types/" + type.getSerializedName() + "_icon.png")).toList();
    private static final List<MutableComponent> WEATHER_TYPE_TOOLTIPS = Arrays.stream(WeatherType.values()).map(type -> Component.translatable("gui.paradise.rain_maker.type." + type.getSerializedName())).toList();

    private static final int FALL_DIRECTION_X = 20;
    private static final int FALL_DIRECTION_Y = 50;

    private static final float FALL_DIRECTION_MIN = 0.0F;
    private static final float FALL_DIRECTION_DEFAULT_MAX = 1.0F;

    private static final int UV_DRIFT_X = 108;
    private static final int UV_DRIFT_Y = 50;

    private static final float UV_DRIFT_MIN = 0.0F;
    private static final float UV_DRIFT_DEFAULT_MAX = 0.05F;

    private static final int FALL_SPEED_X = 18;
    private static final int FALL_SPEED_Y = 126;

    private static final int FALL_SPEED_WIDTH = 168;
    private static final int FALL_SPEED_HEIGHT = 34;

    private static final double FALL_SPEED_MIN = 0.0;
    private static final double FALL_SPEED_DEFAULT_MAX = 0.1;
    private static final double FALL_SPEED_STEP = 0.001;

    private static final WeatherSettings DEFAULT_WEATHER_SETTINGS = new WeatherSettings(WeatherType.RAIN, new Vec2f(0.0F, 0.0F), 0.03F, new Vec2f(0.0F, 0.0F));

    private final VisualSettings initialSettings;
    private final VisualSettings defaultSettings;
    private final Consumer<VisualSettings> onSave;

    private int guiLeft;
    private int guiTop;

    private boolean enabled;

    private WeatherType type;
    private Vec2f fallDirection;
    private float fallSpeed;
    private Vec2f uvDrift;

    private TextureCycleButtonComponent typeButton;
    private VertexPickerComponent fallDirectionPicker;
    private VertexPickerComponent uvDriftPicker;
    private SliderComponent fallSpeedSlider;

    public WeatherSettingsScreen(VisualSettings initialSettings, VisualSettings defaultSettings, Consumer<VisualSettings> onSave) {
        super(Component.literal("Weather Settings"));

        this.initialSettings = Objects.requireNonNull(initialSettings);
        this.defaultSettings = Objects.requireNonNull(defaultSettings);
        this.onSave = Objects.requireNonNull(onSave);

        Optional<WeatherSettings> weather = initialSettings.weatherSettings();

        this.enabled = weather.isPresent();

        WeatherSettings settings = weather.orElse(DEFAULT_WEATHER_SETTINGS);

        this.type = settings.type();
        this.fallDirection = settings.fallDirection();
        this.fallSpeed = settings.fallSpeed();
        this.uvDrift = settings.uvDrift();
    }

    private static float getVectorMaximum(Vec2f vector, float defaultMaximum) {
        float magnitude = magnitude(vector);

        if (!Float.isFinite(magnitude)) {
            return defaultMaximum;
        }

        return Math.max(defaultMaximum, magnitude * 1.25F);
    }

    private static float magnitude(Vec2f vector) {
        return (float) Math.hypot(vector.x(), vector.y());
    }


    private static int fadingColor(float timeSec, int index) {
        float phase = (timeSec * 0.5F - index * 0.8F) % 2.0F;

        if (phase < 0.0F) {
            phase += 2.0F;
        }

        float blend = phase <= 1.0F ? phase : 2.0F - phase;

        int red = Mth.floor(Mth.lerp(blend, (COLOR_A >> 16) & 0xFF, (COLOR_B >> 16) & 0xFF));
        int green = Mth.floor(Mth.lerp(blend, (COLOR_A >> 8) & 0xFF, (COLOR_B >> 8) & 0xFF));
        int blue = Mth.floor(Mth.lerp(blend, COLOR_A & 0xFF, COLOR_B & 0xFF));

        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    @Override
    protected void init() {
        guiLeft = (width - GUI_WIDTH) / 2;
        guiTop = (height - GUI_HEIGHT) / 2;

        rebuildWeatherComponents();
    }

    private void reset() {
        Optional<WeatherSettings> defaults = defaultSettings.weatherSettings();

        enabled = defaults.isPresent();

        WeatherSettings weather = defaults.orElse(DEFAULT_WEATHER_SETTINGS);

        type = weather.type();
        fallDirection = weather.fallDirection();
        fallSpeed = weather.fallSpeed();
        uvDrift = weather.uvDrift();

        rebuildWeatherComponents();
    }

    private void rebuildWeatherComponents() {
        clearWidgets();

        typeButton = null;
        fallDirectionPicker = null;
        uvDriftPicker = null;
        fallSpeedSlider = null;

        buildHeader();
        buildWeatherControls();

        addSaveButton();

        ImageButton resetButton = new ImageButton(guiLeft - 16, guiTop + 16, 20, 20, RESET_BUTTON_SPRITES, button -> reset(), Component.translatable("gui.paradise.rain_maker.reset"));
        resetButton.setTooltip(Tooltip.create(Component.translatable("gui.paradise.rain_maker.reset")));
        addRenderableWidget(resetButton);

        updateWidgetStates();
    }

    private void buildHeader() {
        // Weather type
        typeButton = new TextureCycleButtonComponent(guiLeft + TYPE_X, guiTop + TYPE_Y, WEATHER_TYPE_TEXTURES, WEATHER_TYPE_TOOLTIPS, type.ordinal(), value -> type = WeatherType.values()[value]);

        addRenderableWidget(typeButton);

        // Enable weather
        addRenderableWidget(new ToggleButtonComponent(guiLeft + TOGGLE_X, guiTop + TOGGLE_Y, enabled, this::setEnabled));
    }

    private void addSaveButton() {
        addRenderableWidget(Button.builder(Component.translatable("gui.paradise.save"), button -> save()).bounds(guiLeft + SAVE_X, guiTop + SAVE_Y, SAVE_WIDTH, SAVE_HEIGHT).build());
    }

    private void buildWeatherControls() {
        // Fall direction
        fallDirectionPicker = new VertexPickerComponent(guiLeft + FALL_DIRECTION_X, guiTop + FALL_DIRECTION_Y, Component.translatable("gui.paradise.rain_maker.fall_direction"), FALL_DIRECTION_MIN, getVectorMaximum(fallDirection, FALL_DIRECTION_DEFAULT_MAX), fallDirection, value -> fallDirection = value);

        addRenderableWidget(fallDirectionPicker);

        // UV drift
        uvDriftPicker = new VertexPickerComponent(guiLeft + UV_DRIFT_X, guiTop + UV_DRIFT_Y, Component.translatable("gui.paradise.rain_maker.uv_drift"), UV_DRIFT_MIN, getVectorMaximum(uvDrift, UV_DRIFT_DEFAULT_MAX), uvDrift, value -> uvDrift = value);

        addRenderableWidget(uvDriftPicker);

        // Fall speed
        fallSpeedSlider = new SliderComponent(guiLeft + FALL_SPEED_X, guiTop + FALL_SPEED_Y, FALL_SPEED_WIDTH, FALL_SPEED_HEIGHT, Component.translatable("gui.paradise.rain_maker.fall_speed"), FALL_SPEED_MIN, getFallSpeedMaximum(), fallSpeed, FALL_SPEED_STEP, value -> fallSpeed = (float) value);

        addRenderableWidget(fallSpeedSlider);
    }

    private void setEnabled(boolean enabled) {
        this.enabled = enabled;
        updateWidgetStates();
    }

    private void updateWidgetStates() {
        if (typeButton != null) {
            typeButton.active = enabled;
        }

        if (fallDirectionPicker != null) {
            fallDirectionPicker.active = enabled;
        }

        if (uvDriftPicker != null) {
            uvDriftPicker.active = enabled;
        }

        if (fallSpeedSlider != null) {
            fallSpeedSlider.active = enabled;
        }
    }

    private double getFallSpeedMaximum() {
        if (!Float.isFinite(fallSpeed)) {
            return FALL_SPEED_DEFAULT_MAX;
        }

        return Math.max(FALL_SPEED_DEFAULT_MAX, Math.ceil(fallSpeed / FALL_SPEED_DEFAULT_MAX * 1.25) * FALL_SPEED_DEFAULT_MAX);
    }

    private void save() {
        Optional<WeatherSettings> updatedWeatherSettings = enabled ? Optional.of(new WeatherSettings(type, fallDirection, fallSpeed, uvDrift)) : Optional.empty();

        VisualSettings updatedSettings = new VisualSettings(initialSettings.ambientLight(), initialSettings.fixedTime(), initialSettings.spawnFish(), initialSettings.skySettings(), updatedWeatherSettings, initialSettings.fogSettings(), initialSettings.tintSettings());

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

        drawFadingFormattedComponent(graphics, Component.translatable("gui.paradise.rain_maker.title").withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC), guiLeft + TITLE_X, guiTop + TITLE_Y, TITLE_SCALE, partialTick);
    }

    private void drawFadingFormattedComponent(GuiGraphics graphics, Component component, int x, int y, float scale, float partialTick) {
        float timeSec = (Util.getMillis() + partialTick * 50.0F) / 1000.0F;

        final int[] cursorX = {0};
        final int[] index = {0};

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1.0F);

        component.getVisualOrderText().accept((charIndex, style, codePoint) -> {
            Style glyphStyle = style.withColor((TextColor) null);

            MutableComponent glyphComponent = Component.literal(new String(Character.toChars(codePoint))).withStyle(glyphStyle);

            int color = fadingColor(timeSec, index[0]++);

            graphics.drawString(font, glyphComponent, cursorX[0], 0, color, true);

            cursorX[0] += font.width(glyphComponent);
            return true;
        });

        graphics.pose().popPose();
    }
}