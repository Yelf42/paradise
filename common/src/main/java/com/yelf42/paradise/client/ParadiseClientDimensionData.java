package com.yelf42.paradise.client;

import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class ParadiseClientDimensionData {

    private static final Map<ResourceLocation, ParadiseDimensionSettings> DIMENSIONS = new HashMap<>();

    private ParadiseClientDimensionData() {}

    public static void replace(Map<ResourceLocation, ParadiseDimensionSettings> dimensions) {
        DIMENSIONS.clear();
        DIMENSIONS.putAll(dimensions);
    }

    public static void update(ResourceLocation id, ParadiseDimensionSettings settings) {
        DIMENSIONS.put(id, settings);
    }

    public static void remove(ResourceLocation id) {
        DIMENSIONS.remove(id);
    }

    public static void clear() {
        DIMENSIONS.clear();
    }

    @Nullable
    public static ParadiseDimensionSettings getSettings(ResourceLocation id) {
        return DIMENSIONS.get(id);
    }

    @Nullable
    public static ParadiseDimensionSettings getSettings(Level level) {
        return getSettings(level.dimension().location());
    }

    public static boolean isParadiseDimension(ResourceLocation id) {
        return DIMENSIONS.containsKey(id);
    }

    public static boolean isParadiseDimension(Level level) {
        return isParadiseDimension(level.dimension().location());
    }

    public static Map<ResourceLocation, ParadiseDimensionSettings> getDimensions() {
        return Map.copyOf(DIMENSIONS);
    }
}
