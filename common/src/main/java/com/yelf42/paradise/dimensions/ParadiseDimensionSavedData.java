package com.yelf42.paradise.dimensions;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionData;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionPreset;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ParadiseDimensionSavedData extends SavedData {

    private static final String ID = "paradise_dimensions";
    private static final String DIMENSIONS = "dimensions";

    private final Map<ResourceLocation, ParadiseDimensionData> dimensions = new HashMap<>();

    public static ParadiseDimensionSavedData getOrCreate(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        ParadiseDimensionSavedData::new,
                        ParadiseDimensionSavedData::load,
                        DataFixTypes.LEVEL
                ),
                ID
        );
    }

    public static ParadiseDimensionSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        ParadiseDimensionSavedData data = new ParadiseDimensionSavedData();

        if (tag.contains(DIMENSIONS, Tag.TAG_LIST)) {
            data.loadDimensions(tag.getList(DIMENSIONS, Tag.TAG_COMPOUND));
        } else if (tag.contains("dimensionsIds", Tag.TAG_LIST)) {
            data.loadLegacyDimensions(tag);
        }

        return data;
    }

    private void loadDimensions(ListTag list) {
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);

            ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));

            if (id == null || !entry.contains("data", Tag.TAG_COMPOUND)) {
                Paradise.LOGGER.warn("Skipping invalid Paradise dimension entry at index {}", i);
                continue;
            }

            ParadiseDimensionData.CODEC.parse(NbtOps.INSTANCE, entry.get("data")).resultOrPartial(error ->
                    Paradise.LOGGER.error("Failed to load Paradise dimension '{}': {}", id, error)
            ).ifPresent(dimension -> this.dimensions.put(id, dimension));
        }
    }

    private void loadLegacyDimensions(CompoundTag tag) {
        ListTag ids = tag.getList("dimensionsIds", Tag.TAG_STRING);
        ListTag types = tag.getList("dimensionsTypes", Tag.TAG_STRING);

        int count = Math.min(ids.size(), types.size());

        for (int i = 0; i < count; i++) {
            ResourceLocation id = ResourceLocation.tryParse(ids.getString(i));

            if (id == null) {
                Paradise.LOGGER.warn("Skipping invalid legacy Paradise dimension ID '{}'", ids.getString(i));
                continue;
            }

            try {
                ParadiseDimensionPreset preset = ParadiseDimensionPreset.fromLegacy(types.getString(i));
                this.dimensions.put(id, preset.createData());
            } catch (IllegalArgumentException exception) {
                Paradise.LOGGER.warn("Skipping legacy Paradise dimension '{}': unknown preset '{}'", id, types.getString(i));
            }
        }

        if (ids.size() != types.size()) {
            Paradise.LOGGER.warn("Legacy Paradise dimension data has mismatched ID/type counts ({} IDs, {} types)", ids.size(), types.size());
        }

        setDirty();
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();

        for (Map.Entry<ResourceLocation, ParadiseDimensionData> entry : dimensions.entrySet()) {
            CompoundTag dimensionTag = new CompoundTag();
            dimensionTag.putString("id", entry.getKey().toString());

            dimensionTag.put("data", ParadiseDimensionData.CODEC.encodeStart(NbtOps.INSTANCE, entry.getValue()).getOrThrow());

            list.add(dimensionTag);
        }

        tag.put(DIMENSIONS, list);

        return tag;
    }

    public boolean containsDimension(ResourceLocation id) {
        return dimensions.containsKey(id);
    }

    @Nullable
    public ParadiseDimensionData getDimension(ResourceLocation id) {
        return dimensions.get(id);
    }

    public void addDimension(ResourceLocation id, ParadiseDimensionData data) {
        if (dimensions.putIfAbsent(id, data) == null) {
            setDirty();
        }
    }

    public void addDimension(ResourceLocation id, ParadiseDimensionPreset preset) {
        addDimension(id, preset.createData());
    }


    public void setDimension(ResourceLocation id, ParadiseDimensionData data) {
        if (dimensions.replace(id, data) != null) {
            setDirty();
        }
    }

    public void setSettings(ResourceLocation id, ParadiseDimensionSettings settings) {
        ParadiseDimensionData current = dimensions.get(id);

        if (current == null) {
            return;
        }

        setDimension(id, new ParadiseDimensionData(current.preset(), current.chunkGenerator(), settings));
    }

    public void resetSettings(ResourceLocation id) {
        ParadiseDimensionData current = dimensions.get(id);

        if (current == null) {
            return;
        }

        setSettings(id, current.preset().defaultSettings());
    }

    public void deleteDimension(ResourceLocation id) {
        if (dimensions.remove(id) != null) {
            setDirty();
        }
    }

    public Map<ResourceLocation, ParadiseDimensionData> getDimensions() {
        return Collections.unmodifiableMap(dimensions);
    }

    public int getBunkerDimensionCount() {
        return dimensions.size();
    }
}