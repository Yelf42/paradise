package com.yelf42.paradise.dimensions;

import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionData;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionPreset;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.registry.ModChunkGenerators;

import dev.galacticraft.dynamicdimensions.api.DynamicDimensionRegistry;
import dev.galacticraft.dynamicdimensions.api.PlayerRemover;
import dev.galacticraft.dynamicdimensions.api.event.DynamicDimensionLoadCallback;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.ServerLevelData;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;

public class DimensionRegistry {

    public static final ResourceLocation NULLSPACE = Paradise.identifier("nullspace");

    private final MinecraftServer server;
    private final Holder<DimensionType> dimensionTypeHolderTemplate;

    private ParadiseDimensionSavedData savedData;

    public DimensionRegistry(MinecraftServer server) {
        this.server = server;

        var dimensionTypes = server.registryAccess().registryOrThrow(Registries.DIMENSION_TYPE);
        this.dimensionTypeHolderTemplate = dimensionTypes.getHolderOrThrow(
                ResourceKey.create(
                        Registries.DIMENSION_TYPE,
                        Paradise.identifier("paradise_dimension")
                )
        );
    }

    @Contract(value = "_ -> param1", pure = true)
    public static @NotNull DimensionRegistry from(@NotNull MinecraftServer server) {
        return ((DimensionProvider) server).paradise$registry();
    }

    public void loadDynamicDimensions(DynamicDimensionLoadCallback.DynamicDimensionLoader loader) {
        ParadiseDimensionSavedData savedData = getSavedData();

        // Built-in dimension/s first
        savedData.addDimension(NULLSPACE, ParadiseDimensionPreset.ERROR.createData());

        int loaded = 0;

        for (Map.Entry<ResourceLocation, ParadiseDimensionData> entry
                : savedData.getDimensions().entrySet()) {

            if (loadDynamicDimension(loader, entry.getKey(), entry.getValue())) {
                loaded++;
            }
        }

        Paradise.LOGGER.info("Loaded {} Paradise dimensions", loaded);
    }

    private boolean loadDynamicDimension(
            DynamicDimensionLoadCallback.DynamicDimensionLoader loader,
            ResourceLocation id,
            ParadiseDimensionData data
    ) {
        if (!canCreateDimension(id)) {
            Paradise.LOGGER.warn("Cannot load Paradise dimension '{}': ID is already in use", id);
            return false;
        }

        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);

        ChunkGenerator generator = createChunkGenerator(data.chunkGenerator(), key);

        if (generator == null) {
            return false;
        }

        ServerLevel level = loader.loadDynamicDimension(id, generator, createDimensionType());

        applyWorldBorder(level);
        return true;
    }


    public void createIfAbsent(ResourceLocation id, ParadiseDimensionPreset preset) {
        createIfAbsent(id, preset.createData());
    }

    public void createIfAbsent(ResourceLocation id, ParadiseDimensionData data) {
        ParadiseDimensionSavedData savedData = getSavedData();

        if (savedData.containsDimension(id)) {
            return;
        }

        ServerLevel level = createDynamicLevel(id, false, data);

        if (level == null) {
            Paradise.LOGGER.warn("Failed to create Paradise dimension '{}'", id);
            return;
        }

        applyWorldBorder(level);
        savedData.addDimension(id, data);

        Paradise.LOGGER.debug("Created new dimension {}", id);
    }

    public @Nullable ServerLevel createDynamicLevel(ResourceLocation id, boolean deleteData, ParadiseDimensionPreset preset) {
        return createDynamicLevel(id, deleteData, preset.createData());
    }

    public @Nullable ServerLevel createDynamicLevel(
            @NotNull ResourceLocation id,
            boolean deleteData,
            @NotNull ParadiseDimensionData data
    ) {
        DynamicDimensionRegistry registry = DynamicDimensionRegistry.from(server);

        if (!registry.canCreateDimension(id)) {
            return null;
        }

        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);

        ChunkGenerator generator = createChunkGenerator(data.chunkGenerator(), key);

        if (generator == null) {
            return null;
        }

        DimensionType dimensionType = createDimensionType();

        return deleteData
                ? registry.createDynamicDimension(id, generator, dimensionType)
                : registry.loadDynamicDimension(id, generator, dimensionType);
    }

    public boolean deleteDynamicDimension(@NotNull ResourceLocation id, @Nullable PlayerRemover remover) {
        if (id.equals(NULLSPACE)) {
            return false;
        }

        DynamicDimensionRegistry registry = DynamicDimensionRegistry.from(server);

        if (!registry.deleteDynamicDimension(id, remover)) {
            return false;
        }

        getSavedData().deleteDimension(id);
        return true;
    }

    public boolean dynamicDimensionExists(@NotNull ResourceKey<Level> key) {
        return DynamicDimensionRegistry.from(server).dynamicDimensionExists(key);
    }

    public boolean anyDimensionExists(@NotNull ResourceLocation id) {
        return DynamicDimensionRegistry.from(server).anyDimensionExists(id);
    }

    public boolean canDeleteDimension(@NotNull ResourceKey<Level> key) {
        return DynamicDimensionRegistry.from(server).canDeleteDimension(key);
    }

    public boolean canCreateDimension(@NotNull ResourceLocation id) {
        return DynamicDimensionRegistry.from(server).canCreateDimension(id);
    }

    public @Nullable ParadiseDimensionData getDimensionData(ResourceLocation id) {
        ParadiseDimensionSavedData data = getSavedDataIfAvailable();
        return data == null ? null : data.getDimension(id);
    }

    public @Nullable ParadiseDimensionSettings getSettings(ResourceLocation id) {
        ParadiseDimensionData data = getDimensionData(id);
        return data == null ? null : data.settings();
    }

    public boolean setSettings(ResourceLocation id, ParadiseDimensionSettings settings) {
        if (!getSavedData().containsDimension(id)) {
            return false;
        }

        getSavedData().setSettings(id, settings);
        return true;
    }

    @Nullable
    private ParadiseDimensionSavedData getSavedDataIfAvailable() {
        if (this.savedData != null) {
            return this.savedData;
        }
        ServerLevel overworld = server.overworld();

        // Says never null, but keeping it for LevelTimeAccessMixin (was calling before server.overworld() was ready)
        if (overworld == null) {
            return null;
        }
        this.savedData = ParadiseDimensionSavedData.getOrCreate(overworld);
        return this.savedData;
    }

    private ParadiseDimensionSavedData getSavedData() {
        return Objects.requireNonNull(getSavedDataIfAvailable(), "ParadiseDimensionSavedData accessed before the overworld was initialized");
    }

    @Nullable
    private ChunkGenerator createChunkGenerator(ResourceLocation id, ResourceKey<Level> key) {
        ChunkGenerator generator = ModChunkGenerators.create(id, server.registryAccess(), key);

        if (generator == null) {
            Paradise.LOGGER.error("Unknown chunk generator '{}' for Paradise dimension '{}'", id, key.location());
        }

        return generator;
    }

    private DimensionType createDimensionType() {
        DimensionType template = dimensionTypeHolderTemplate.value();
        return new DimensionType(
                template.fixedTime(),
                template.hasSkyLight(),
                template.hasCeiling(),
                template.ultraWarm(),
                template.natural(),
                template.coordinateScale(),
                template.bedWorks(),
                template.respawnAnchorWorks(),
                template.minY(),
                template.height(),
                template.logicalHeight(),
                template.infiniburn(),
                template.effectsLocation(),
                template.ambientLight(),
                template.monsterSettings()
        );
    }


    // Border stuff

    private void applyWorldBorder(@Nullable ServerLevel level) {
        if (level == null) {
            return;
        }

        WorldBorder border = level.getWorldBorder();
        double borderSize = Paradise.CONFIG.borderSize;

        border.setCenter(0, 0);
        border.setSize(borderSize);
        border.setAbsoluteMaxSize((int) borderSize);
        border.setWarningBlocks(0);
        border.setWarningTime(0);
        border.setDamageSafeZone(0);
        border.setDamagePerBlock(0);

        border.addListener(new ParadiseWorldBorderListener(border, borderSize));

        ((ServerLevelData) level.getLevelData()).setWorldBorder(border.createSettings());

        level.setSpawnSettings(false, false);
    }

    private static final class ParadiseWorldBorderListener
            implements BorderChangeListener {

        private final WorldBorder border;
        private final double borderSize;

        private boolean correcting;

        private ParadiseWorldBorderListener(WorldBorder border, double borderSize) {
            this.border = border;
            this.borderSize = borderSize;
        }

        private void correct(Runnable action) {
            if (correcting) {
                return;
            }

            correcting = true;

            try {
                action.run();
            } finally {
                correcting = false;
            }
        }

        @Override
        public void onBorderSizeSet(WorldBorder border, double size) {
            correct(() -> this.border.setSize(this.borderSize));
        }

        @Override
        public void onBorderSizeLerping(
                WorldBorder border,
                double fromSize,
                double toSize,
                long time
        ) {
            correct(() -> this.border.setSize(this.borderSize));
        }

        @Override
        public void onBorderCenterSet(
                WorldBorder border,
                double x,
                double z
        ) {
            correct(() -> this.border.setCenter(0, 0));
        }

        @Override
        public void onBorderSetWarningTime(
                WorldBorder border,
                int time
        ) {
            correct(() -> this.border.setWarningTime(0));
        }

        @Override
        public void onBorderSetWarningBlocks(
                WorldBorder border,
                int blocks
        ) {
            correct(() -> this.border.setWarningBlocks(0));
        }

        @Override
        public void onBorderSetDamagePerBlock(
                WorldBorder border,
                double damage
        ) {
            correct(() -> this.border.setDamagePerBlock(0));
        }

        @Override
        public void onBorderSetDamageSafeZOne(
                WorldBorder border,
                double distance
        ) {
            correct(() -> this.border.setDamageSafeZone(0));
        }
    }
}