package com.yelf42.paradise.client.gui.screens;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.client.gui.screens.components.*;
import com.yelf42.paradise.dimensions.settings.*;
import net.minecraft.ChatFormatting;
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
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public final class SkySettingsScreen extends Screen {

    private static final int GUI_WIDTH = 280;
    private static final int GUI_HEIGHT = 181;

    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/sky_generator_background.png");
    private static final WidgetSprites RESET_BUTTON_SPRITES = new WidgetSprites(Paradise.identifier("reset"), Paradise.identifier("reset_hovered"));

    private static final ResourceLocation ACTIVE_TAB = Paradise.identifier("textures/gui/active_tab.png");
    private static final ResourceLocation INACTIVE_TAB = Paradise.identifier("textures/gui/inactive_tab.png");

    private static final int TAB_X = 269;
    private static final int TAB_WIDTH = 27;
    private static final int TAB_HEIGHT = 52;
    private static final int TAB_SPACING = 42;
    private static final int TAB_TOP = 20;

    private static final int TAB_COUNT = SkyTab.values().length;

    private static final int TAB_ICON_SIZE = 16;
    private static final int TAB_ICON_OFFSET_X = (TAB_WIDTH - TAB_ICON_SIZE) / 2;
    private static final int TAB_ICON_OFFSET_Y = (TAB_HEIGHT - TAB_ICON_SIZE) / 2;

    private static final int SAVE_X = 214;
    private static final int SAVE_Y = 22;
    private static final int SAVE_WIDTH = 48;
    private static final int SAVE_HEIGHT = 20;

    private static final int TOGGLE_X = 190;
    private static final int TOGGLE_Y = SAVE_Y;

    private static final int COLOR_X = 20;
    private static final int COLOR_Y = 50;

    private static final int SCROLL_X = 182;
    private static final int SCROLL_Y = 50;
    private static final float SCROLL_MIN = 0.0F;
    private static final float SCROLL_MAX = 2.0F;

    private static final List<ResourceLocation> SKY_TYPE_TEXTURES = Arrays.stream(SkyType.values())
            .map(type -> Paradise.identifier("textures/gui/sky_types/" + type.getSerializedName() + "_icon.png"))
            .toList();
    private static final List<MutableComponent> SKY_TYPE_TOOLTIPS = Arrays.stream(SkyType.values())
            .map(type -> Component.translatable("gui.paradise.sky_generator.sky_type." + type))
            .toList();

    private static final int AMBIENT_X = 18;
    private static final int AMBIENT_Y = 126;
    private static final int AMBIENT_WIDTH = 116;
    private static final int AMBIENT_HEIGHT = 34;

    private static final double AMBIENT_MIN = 0.0;
    private static final double AMBIENT_MAX = 1.0;
    private static final double AMBIENT_STEP = 0.01;

    private static final int FIXED_TIME_X = 142;
    private static final int FIXED_TIME_Y = 126;
    private static final int FIXED_TIME_WIDTH = 118;
    private static final int FIXED_TIME_HEIGHT = 34;

    private static final double FIXED_TIME_MIN = 0.0;
    private static final double FIXED_TIME_MAX = 24000.0;
    private static final double FIXED_TIME_STEP = 1.0;

    private static final List<ResourceLocation> MOON_PHASE_TEXTURES = IntStream.range(0, 8)
            .mapToObj(phase -> Paradise.identifier("textures/gui/moon_phases/" + phase + ".png"))
            .toList();
    private static final List<MutableComponent> MOON_PHASE_TOOLTIPS = IntStream.range(0, 8)
            .mapToObj(phase -> Component.translatable("gui.paradise.sky_generator.moon_phase." + phase))
            .toList();

    private static final float POSITION_MIN = 0.0F;
    private static final float POSITION_MAX = 1.0F;

    private static final double DISTANCE_MIN = 1.0;
    private static final double DISTANCE_MAX = 200.0;
    private static final double DISTANCE_STEP = 1.0;

    private static final SunSettings DEFAULT_SUN = new SunSettings(new Vec2f(0.0F, 0.0F), 100.0F);
    private static final MoonSettings DEFAULT_MOON = new MoonSettings(new Vec2f(0.0F, 0.0F), 120.0F, 4);

    private final VisualSettings initialSettings;
    private final VisualSettings defaultSettings;
    private final Consumer<VisualSettings> onSave;

    private int guiLeft;
    private int guiTop;

    private SkyTab selectedTab = SkyTab.SKY;

    private SkyType skyType;
    private Color4f skyColor;
    private Vec2f scrollDirection;

    private float ambientLight;
    private long fixedTime;

    private boolean sunEnabled;
    private Vec2f sunPosition;
    private float sunDistance;

    private boolean moonEnabled;
    private Vec2f moonPosition;
    private float moonDistance;
    private int moonPhase;
    private TextureCycleButtonComponent moonPhaseButton;

    private ColorPickerComponent colorPicker;
    private VertexPickerComponent vectorPicker;

    private SliderComponent primarySlider;
    private SliderComponent secondarySlider;

    public SkySettingsScreen(VisualSettings initialSettings, VisualSettings defaultSettings, Consumer<VisualSettings> onSave) {
        super(Component.literal("Sky Settings"));

        this.initialSettings = Objects.requireNonNull(initialSettings);
        this.defaultSettings = Objects.requireNonNull(defaultSettings);
        this.onSave = Objects.requireNonNull(onSave);

        SkySettings sky = initialSettings.skySettings();

        this.skyType = sky.skyType();
        this.skyColor = sky.skyColor();
        this.scrollDirection = sky.scrollDirection();

        this.ambientLight = initialSettings.ambientLight();
        this.fixedTime = initialSettings.fixedTime();

        Optional<SunSettings> sun = sky.sunSettings();
        this.sunEnabled = sun.isPresent();

        SunSettings sunSettings = sun.orElse(DEFAULT_SUN);

        this.sunPosition = sunSettings.sunPosition();
        this.sunDistance = sunSettings.sunDistance();

        Optional<MoonSettings> moon = sky.moonSettings();
        this.moonEnabled = moon.isPresent();

        MoonSettings moonSettings = moon.orElse(DEFAULT_MOON);

        this.moonPosition = moonSettings.moonPosition();
        this.moonDistance = moonSettings.moonDistance();
        this.moonPhase = moonSettings.moonPhase();
    }

    private static float magnitude(Vec2f vector) {
        return (float) Math.hypot(vector.x(), vector.y());
    }

    @Override
    protected void init() {
        guiLeft = (width - GUI_WIDTH) / 2;
        guiTop = (height - GUI_HEIGHT) / 2;

        rebuildSkyComponents();
    }

    private void resetSkySettings() {
        SkySettings defaults = defaultSettings.skySettings();

        skyType = defaults.skyType();
        skyColor = defaults.skyColor();
        scrollDirection = defaults.scrollDirection();

        ambientLight = defaultSettings.ambientLight();
        fixedTime = defaultSettings.fixedTime();
    }

    private void resetSunSettings() {
        Optional<SunSettings> defaults = defaultSettings.skySettings().sunSettings();

        sunEnabled = defaults.isPresent();

        SunSettings sun = defaults.orElse(DEFAULT_SUN);

        sunPosition = sun.sunPosition();
        sunDistance = sun.sunDistance();
    }

    private void resetMoonSettings() {
        Optional<MoonSettings> defaults = defaultSettings.skySettings().moonSettings();

        moonEnabled = defaults.isPresent();

        MoonSettings moon = defaults.orElse(DEFAULT_MOON);

        moonPosition = moon.moonPosition();
        moonDistance = moon.moonDistance();
        moonPhase = moon.moonPhase();
    }

    private void addResetButton() {
        ImageButton resetButton = new ImageButton(
                guiLeft - 16,
                guiTop + 16,
                20,
                20,
                RESET_BUTTON_SPRITES,
                button -> resetSelectedSection(),
                Component.translatable("gui.paradise.sky_generator.reset_sky")
        );
        resetButton.setTooltip(Tooltip.create(getResetTooltip()));
        addRenderableWidget(resetButton);
    }

    private void resetSelectedSection() {
        switch (selectedTab) {
            case SKY -> resetSkySettings();
            case SUN -> resetSunSettings();
            case MOON -> resetMoonSettings();
        }

        rebuildSkyComponents();
    }

    private Component getResetTooltip() {
        return switch (selectedTab) {
            case SKY -> Component.translatable("gui.paradise.sky_generator.reset_sky");
            case SUN -> Component.translatable("gui.paradise.sky_generator.reset_sun");
            case MOON -> Component.translatable("gui.paradise.sky_generator.reset_moon");
        };
    }

    private void rebuildSkyComponents() {
        clearWidgets();

        colorPicker = null;
        vectorPicker = null;
        primarySlider = null;
        secondarySlider = null;

        switch (selectedTab) {
            case SKY -> buildSkyTab();
            case SUN -> buildSunTab();
            case MOON -> buildMoonTab();
        }

        addSaveButton();
        addResetButton();
    }

    private void buildSkyTab() {
        // Color
        colorPicker = new ColorPickerComponent(guiLeft + COLOR_X, guiTop + COLOR_Y, skyColor, Component.translatable("gui.paradise.sky_generator.sky").withStyle(ChatFormatting.BOLD));

        colorPicker.setOnValueChanged(value -> skyColor = value);
        addRenderableWidget(colorPicker);

        // Scroll direction
        vectorPicker = new VertexPickerComponent(guiLeft + SCROLL_X, guiTop + SCROLL_Y, Component.translatable("gui.paradise.sky_generator.direction"), SCROLL_MIN, Math.max(SCROLL_MAX, magnitude(scrollDirection)), scrollDirection, value -> scrollDirection = value);

        addRenderableWidget(vectorPicker);

        // Sky type
        addRenderableWidget(new TextureCycleButtonComponent(
                guiLeft + TOGGLE_X,
                guiTop + TOGGLE_Y,
                SKY_TYPE_TEXTURES,
                SKY_TYPE_TOOLTIPS,
                skyType.ordinal(),
                value -> skyType = SkyType.values()[value]
        ));

        // Ambient light
        primarySlider = new SliderComponent(guiLeft + AMBIENT_X, guiTop + AMBIENT_Y, AMBIENT_WIDTH, AMBIENT_HEIGHT, Component.translatable("gui.paradise.sky_generator.ambient_light"), AMBIENT_MIN, AMBIENT_MAX, ambientLight, AMBIENT_STEP, value -> ambientLight = (float) value);
        addRenderableWidget(primarySlider);

        // Fixed time
        secondarySlider = new SliderComponent(guiLeft + FIXED_TIME_X, guiTop + FIXED_TIME_Y, FIXED_TIME_WIDTH, FIXED_TIME_HEIGHT, Component.translatable("gui.paradise.sky_generator.fixed_time"), FIXED_TIME_MIN, FIXED_TIME_MAX, fixedTime, FIXED_TIME_STEP, value -> fixedTime = Math.round(value));
        addRenderableWidget(secondarySlider);
    }

    private void buildSunTab() {
        addEnabledToggle(sunEnabled, this::setSunEnabled);

        // Position
        vectorPicker = new VertexPickerComponent(guiLeft + COLOR_X, guiTop + COLOR_Y, Component.translatable("gui.paradise.sky_generator.position"), POSITION_MIN, POSITION_MAX, sunPosition, value -> sunPosition = value);
        addRenderableWidget(vectorPicker);

        // Distance
        primarySlider = new SliderComponent(guiLeft + AMBIENT_X, guiTop + AMBIENT_Y, AMBIENT_WIDTH * 2, AMBIENT_HEIGHT, Component.translatable("gui.paradise.sky_generator.distance"), DISTANCE_MIN, DISTANCE_MAX, sunDistance, DISTANCE_STEP, value -> sunDistance = (float) value);
        addRenderableWidget(primarySlider);

        updateSunWidgetStates();
    }

    private void buildMoonTab() {
        addEnabledToggle(moonEnabled, this::setMoonEnabled);

        // Position
        vectorPicker = new VertexPickerComponent(guiLeft + COLOR_X, guiTop + COLOR_Y, Component.translatable("gui.paradise.sky_generator.position"), POSITION_MIN, POSITION_MAX, moonPosition, value -> moonPosition = value);
        addRenderableWidget(vectorPicker);

        // Phase
        moonPhaseButton = new TextureCycleButtonComponent(guiLeft + TOGGLE_X - 24, guiTop + TOGGLE_Y, MOON_PHASE_TEXTURES, MOON_PHASE_TOOLTIPS, moonPhase, value -> moonPhase = value);
        addRenderableWidget(moonPhaseButton);

        // Distance
        primarySlider = new SliderComponent(guiLeft + AMBIENT_X, guiTop + AMBIENT_Y, AMBIENT_WIDTH * 2, AMBIENT_HEIGHT, Component.translatable("gui.paradise.sky_generator.distance"), DISTANCE_MIN, DISTANCE_MAX, moonDistance, DISTANCE_STEP, value -> moonDistance = (float) value);
        addRenderableWidget(primarySlider);

        updateMoonWidgetStates();
    }

    private void addEnabledToggle(boolean enabled, Consumer<Boolean> callback) {
        addRenderableWidget(new ToggleButtonComponent(guiLeft + TOGGLE_X, guiTop + TOGGLE_Y, enabled, callback));
    }

    private void addSaveButton() {
        addRenderableWidget(Button.builder(Component.translatable("gui.paradise.save"), button -> save()).bounds(guiLeft + SAVE_X, guiTop + SAVE_Y, SAVE_WIDTH, SAVE_HEIGHT).build());
    }

    private void setSunEnabled(boolean enabled) {
        sunEnabled = enabled;
        updateSunWidgetStates();
    }

    private void setMoonEnabled(boolean enabled) {
        moonEnabled = enabled;
        updateMoonWidgetStates();
    }

    private void updateSunWidgetStates() {
        if (selectedTab != SkyTab.SUN) {
            return;
        }

        if (vectorPicker != null) {
            vectorPicker.active = sunEnabled;
        }

        if (primarySlider != null) {
            primarySlider.active = sunEnabled;
        }
    }

    private void updateMoonWidgetStates() {
        if (selectedTab != SkyTab.MOON) {
            return;
        }

        if (vectorPicker != null) {
            vectorPicker.active = moonEnabled;
        }

        if (primarySlider != null) {
            primarySlider.active = moonEnabled;
        }

        if (moonPhaseButton != null) {
            moonPhaseButton.active = moonEnabled;
        }
    }

    private void selectTab(SkyTab tab) {
        if (selectedTab == tab) {
            return;
        }

        selectedTab = tab;
        rebuildSkyComponents();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            SkyTab clickedTab = getTabAt(mouseX, mouseY);

            if (clickedTab != null) {
                selectTab(clickedTab);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private SkyTab getTabAt(double mouseX, double mouseY) {
        if (isInsideTab(mouseX, mouseY, selectedTab)) {
            return selectedTab;
        }

        for (SkyTab tab : SkyTab.values()) {
            if (tab != selectedTab && isInsideTab(mouseX, mouseY, tab)) {
                return tab;
            }
        }

        return null;
    }

    private boolean isInsideTab(double mouseX, double mouseY, SkyTab tab) {
        int x = guiLeft + TAB_X;
        int y = guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING;

        return mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= y && mouseY < y + TAB_HEIGHT;
    }

    private void save() {
        Optional<SunSettings> updatedSun = sunEnabled ? Optional.of(new SunSettings(sunPosition, sunDistance)) : Optional.empty();

        Optional<MoonSettings> updatedMoon = moonEnabled ? Optional.of(new MoonSettings(moonPosition, moonDistance, moonPhase)) : Optional.empty();

        SkySettings updatedSky = new SkySettings(skyType, skyColor, scrollDirection, updatedSun, updatedMoon);

        VisualSettings updatedSettings = new VisualSettings(ambientLight, fixedTime, initialSettings.spawnFish(), updatedSky, initialSettings.weatherSettings(), initialSettings.fogSettings(), initialSettings.tintSettings());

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

        graphics.blit(BACKGROUND_SPRITE, guiLeft, guiTop, 0, 0, GUI_WIDTH, GUI_HEIGHT, 512, 256);

        SkyTab[] tabs = SkyTab.values();

        for (int i = TAB_COUNT - 1; i >= 0; i--) {
            SkyTab tab = tabs[i];
            if (tab == selectedTab) {
                continue;
            }
            renderTab(graphics, INACTIVE_TAB, tab);
        }

        renderTab(graphics, ACTIVE_TAB, selectedTab);

        // Item icons
        for (SkyTab tab : tabs) {
            graphics.renderItem(new ItemStack(tab.icon), guiLeft + TAB_X + TAB_ICON_OFFSET_X, guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING + TAB_ICON_OFFSET_Y);
        }
    }

    private void renderTab(GuiGraphics graphics, ResourceLocation texture, SkyTab tab) {
        graphics.blit(texture, guiLeft + TAB_X, guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING, 0, 0, TAB_WIDTH, TAB_HEIGHT, 32, 64);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // Title
        drawColoredFormattedComponent(graphics, selectedTab.label, guiLeft + COLOR_X + 2, guiTop + SAVE_Y, 3.0f, selectedTab.color);

        // Poems
        switch (selectedTab) {
            case SUN -> drawMultilineText(graphics, Component.literal("and the universe\n said you are\n  the daylight"), guiLeft + 115, guiTop + 70, 1.5f, 0xffb6b6b6);
            case MOON -> drawMultilineText(graphics, Component.literal("and the universe\n said you are\n  the night"), guiLeft + 115, guiTop + 70, 1.5f, 0xffb6b6b6);
        }

        SkyTab hoveredTab = getTabAt(mouseX, mouseY);
        if (hoveredTab != null) {
            graphics.renderTooltip(font, hoveredTab.label, mouseX, mouseY);
        }
    }

    private void drawMultilineText(GuiGraphics graphics, Component text, int x, int y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1.0F);

        List<FormattedCharSequence> lines = font.split(text, Integer.MAX_VALUE);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), 0, i * font.lineHeight, color, false);
        }

        graphics.pose().popPose();
    }

    private void drawColoredFormattedComponent(GuiGraphics graphics, Component component, int x, int y, float scale, int color) {
        final int[] cursorX = {0};

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1.0F);

        component.getVisualOrderText().accept((charIndex, style, codePoint) -> {
            Style titleStyle = style.withBold(true).withItalic(true).withColor((TextColor) null);
            MutableComponent glyphComponent = Component.literal(new String(Character.toChars(codePoint))).withStyle(titleStyle);
            graphics.drawString(font, glyphComponent, cursorX[0], 0, color, true);
            cursorX[0] += font.width(glyphComponent);
            return true;
        });

        graphics.pose().popPose();
    }

    private enum SkyTab {
        SKY(Component.translatable("gui.paradise.sky_generator.sky"), Items.CLOCK, 0xff31a2f2),
        SUN(Component.translatable("gui.paradise.sky_generator.sun"), Items.BLAZE_POWDER, 0xfffeb310),
        MOON(Component.translatable("gui.paradise.sky_generator.moon"), Items.SNOWBALL, 0xff1b2632);

        private final MutableComponent label;
        private final Item icon;
        private final int color;

        SkyTab(MutableComponent label, Item icon, int color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }
    }
}