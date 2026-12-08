package com.yelf42.paradise.client.gui.screens;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.client.gui.screens.components.ColorPickerComponent;
import com.yelf42.paradise.dimensions.settings.Color4f;
import com.yelf42.paradise.dimensions.settings.TintSettings;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Objects;
import java.util.function.Consumer;

public final class TintSettingsScreen extends Screen {


    private static final int GUI_WIDTH = 218;
    private static final int GUI_HEIGHT = 153;
    private static final ResourceLocation BACKGROUND_SPRITE = Paradise.identifier("textures/gui/tinter_background.png");
    private static final ResourceLocation ACTIVE_TAB = Paradise.identifier("textures/gui/active_tab.png");
    private static final ResourceLocation INACTIVE_TAB = Paradise.identifier("textures/gui/inactive_tab.png");
    private static final WidgetSprites RESET_BUTTON_SPRITES = new WidgetSprites(Paradise.identifier("reset"), Paradise.identifier("reset_hovered"));
    private static final int PICKER_X = 20;
    private static final int PICKER_Y = 50;

    private static final int TAB_X = 183;
    private static final int TAB_WIDTH = 27;
    private static final int TAB_HEIGHT = 52;
    private static final int TAB_SPACING = 34;

    private static final int TAB_COUNT = TintTab.values().length;
    private static final int TAB_TOP = 17;

    private static final int TAB_ICON_SIZE = 16;
    private static final int TAB_ICON_OFFSET_X = (TAB_WIDTH - TAB_ICON_SIZE) / 2;
    private static final int TAB_ICON_OFFSET_Y = (TAB_HEIGHT - TAB_ICON_SIZE) / 2;

    private static final int SAVE_BUTTON_WIDTH = 48;
    private static final int SAVE_BUTTON_HEIGHT = 16;
    private static final int SAVE_BUTTON_MARGIN = 8;

    private final VisualSettings initialSettings;
    private final VisualSettings defaultSettings;
    private final Consumer<VisualSettings> onSave;
    private int guiLeft;
    private int guiTop;
    private int waterColor;
    private int grassColor;
    private int foliageColor;
    private TintTab selectedTab = TintTab.WATER;

    public TintSettingsScreen(VisualSettings initialSettings, VisualSettings defaultSettings, Consumer<VisualSettings> onSave) {
        super(Component.literal("Tint Settings"));

        this.initialSettings = Objects.requireNonNull(initialSettings);
        this.defaultSettings = Objects.requireNonNull(defaultSettings);
        this.onSave = Objects.requireNonNull(onSave);

        TintSettings tint = initialSettings.tintSettings();

        this.waterColor = tint.waterColor();
        this.grassColor = tint.grassColor();
        this.foliageColor = tint.foliageColor();
    }

    private static Color4f toColor4f(int rgb) {
        return new Color4f(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, 1.0F);
    }

    private static int toRgb(Color4f color) {
        return (toChannel(color.r()) << 16) | (toChannel(color.g()) << 8) | toChannel(color.b());
    }

    private static int toChannel(float value) {
        if (!Float.isFinite(value)) {
            return 0;
        }

        return Math.clamp(Math.round(value * 255.0F), 0, 255);
    }

    private static int rainbowColor(float timeSec, int index) {
        float hue = ((timeSec * (float) 0.5) - (index * (float) 0.08)) % 1.0f;
        if (hue < 0.0f) {
            hue += 1.0f;
        }
        return 0xFF000000 | Mth.hsvToRgb(hue, 1.0f, 1.0f);
    }

    @Override
    protected void init() {
        guiLeft = (width - GUI_WIDTH) / 2;
        guiTop = (height - GUI_HEIGHT) / 2;

        rebuildTintComponents();
    }

    private void reset() {
        TintSettings defaults = defaultSettings.tintSettings();

        waterColor = defaults.waterColor();
        grassColor = defaults.grassColor();
        foliageColor = defaults.foliageColor();

        rebuildTintComponents();
    }

    private void rebuildTintComponents() {
        clearWidgets();

        TintTab tab = selectedTab;

        ColorPickerComponent picker = new ColorPickerComponent(guiLeft + PICKER_X, guiTop + PICKER_Y, toColor4f(getColor(tab)), Component.translatable(tab.label).withStyle(ChatFormatting.BOLD));
        picker.setOnValueChanged(color -> setColor(tab, toRgb(color)));
        addRenderableWidget(picker);

        int buttonX = guiLeft + GUI_WIDTH - TAB_WIDTH - SAVE_BUTTON_WIDTH - SAVE_BUTTON_MARGIN - 8;
        int buttonY = guiTop + SAVE_BUTTON_HEIGHT + SAVE_BUTTON_MARGIN;
        addRenderableWidget(Button.builder(Component.translatable("gui.paradise.save"), button -> save()).bounds(buttonX, buttonY, SAVE_BUTTON_WIDTH, SAVE_BUTTON_HEIGHT).build());

        ImageButton resetButton = new ImageButton(guiLeft - 16, guiTop + 16, 20, 20, RESET_BUTTON_SPRITES, button -> reset(), Component.translatable("gui.paradise.tinter.reset"));
        resetButton.setTooltip(Tooltip.create(Component.translatable("gui.paradise.tinter.reset")));
        addRenderableWidget(resetButton);
    }

    private void selectTab(TintTab tab) {
        if (selectedTab == tab) return;
        selectedTab = tab;
        rebuildTintComponents();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            TintTab clickedTab = getTabAt(mouseX, mouseY);
            if (clickedTab != null) {
                selectTab(clickedTab);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private TintTab getTabAt(double mouseX, double mouseY) {
        if (isInsideTab(mouseX, mouseY, selectedTab)) {
            return selectedTab;
        }

        for (TintTab tab : TintTab.values()) {
            if (tab != selectedTab && isInsideTab(mouseX, mouseY, tab)) {
                return tab;
            }
        }

        return null;
    }

    private boolean isInsideTab(double mouseX, double mouseY, TintTab tab) {
        int x = guiLeft + TAB_X;
        int y = guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING;

        return mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= y && mouseY < y + TAB_HEIGHT;
    }

    private int getColor(TintTab tab) {
        return switch (tab) {
            case WATER -> waterColor;
            case GRASS -> grassColor;
            case FOLIAGE -> foliageColor;
        };
    }

    private void setColor(TintTab tab, int color) {
        switch (tab) {
            case WATER -> waterColor = color;
            case GRASS -> grassColor = color;
            case FOLIAGE -> foliageColor = color;
        }
    }

    private void save() {
        TintSettings updatedTint = new TintSettings(waterColor, grassColor, foliageColor);
        VisualSettings updatedSettings = new VisualSettings(initialSettings.ambientLight(), initialSettings.fixedTime(), initialSettings.spawnFish(), initialSettings.skySettings(), initialSettings.weatherSettings(), initialSettings.fogSettings(), updatedTint);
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

        TintTab[] tabs = TintTab.values();
        for (int i = TAB_COUNT - 1; i >= 0; i--) {
            TintTab tab = tabs[i];
            if (tab == selectedTab) continue;
            renderTab(graphics, INACTIVE_TAB, tab);
        }

        renderTab(graphics, ACTIVE_TAB, selectedTab);

        for (TintTab tab : tabs) {
            graphics.renderItem(new ItemStack(tab.icon), guiLeft + TAB_X + TAB_ICON_OFFSET_X, guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING + TAB_ICON_OFFSET_Y);
        }
    }

    private void renderTab(GuiGraphics graphics, ResourceLocation texture, TintTab tab) {
        graphics.blit(texture, guiLeft + TAB_X, guiTop + TAB_TOP + tab.ordinal() * TAB_SPACING, 0, 0, TAB_WIDTH, TAB_HEIGHT, 32, 64);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // Title
        drawRainbowFormattedComponent(graphics, Component.translatable("gui.paradise.tinter.title").withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC), guiLeft + PICKER_X - 4, guiTop + SAVE_BUTTON_HEIGHT + 8, 2.5f, partialTick);

        TintTab hoveredTab = getTabAt(mouseX, mouseY);
        if (hoveredTab != null) {
            graphics.renderTooltip(font, Component.translatable(hoveredTab.label), mouseX, mouseY);
        }
    }

    private void drawRainbowFormattedComponent(GuiGraphics graphics, Component component, int x, int y, float scale, float partialTick) {
        float timeSec = (Util.getMillis() + partialTick * 50.0f) / 1000.0f;
        final int[] cursorX = {0};
        final int[] index = {0};

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1.0f);

        component.getVisualOrderText().accept((charIndex, style, codePoint) -> {
            Style rainbowStyle = style.withColor((TextColor) null);
            MutableComponent glyphComponent = Component.literal(new String(Character.toChars(codePoint))).withStyle(rainbowStyle);

            int color = rainbowColor(timeSec, index[0]++);
            graphics.drawString(this.font, glyphComponent, cursorX[0], 0, color, true);
            cursorX[0] += this.font.width(glyphComponent);
            return true;
        });

        graphics.pose().popPose();
    }

    private enum TintTab {
        WATER("gui.paradise.tinter.tab.water", Items.WATER_BUCKET), GRASS("gui.paradise.tinter.tab.grass", Items.GRASS_BLOCK), FOLIAGE("gui.paradise.tinter.tab.foliage", Items.OAK_LEAVES);

        private final String label;
        private final Item icon;

        TintTab(String label, Item icon) {
            this.label = label;
            this.icon = icon;
        }
    }
}