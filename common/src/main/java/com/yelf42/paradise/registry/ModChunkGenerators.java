package com.yelf42.paradise.registry;

import com.mojang.serialization.MapCodec;
import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.dimensions.ErrorChunkGenerator;
import com.yelf42.paradise.dimensions.ParadiseChunkGenerator;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;

import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class ModChunkGenerators {

    public static final LinkedHashMap<String, MapCodec<? extends ChunkGenerator>> REGISTERED_GENERATORS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, BiFunction<RegistryAccess, ResourceKey<Level>, ? extends ChunkGenerator>> GENERATOR_FACTORIES = new LinkedHashMap<>();

    public static final MapCodec<ParadiseChunkGenerator> PARADISE = register("paradise", ParadiseChunkGenerator.CODEC, ParadiseChunkGenerator::new);
    public static final MapCodec<ErrorChunkGenerator> ERROR = register("error", ErrorChunkGenerator.CODEC, ErrorChunkGenerator::new);

    private static <T extends ChunkGenerator> MapCodec<T> register(String name, MapCodec<T> codec, BiFunction<RegistryAccess, ResourceKey<Level>, T> factory) {
        REGISTERED_GENERATORS.put(name, codec);
        GENERATOR_FACTORIES.put(Paradise.identifier(name), factory);
        return codec;
    }

    @Nullable
    public static ChunkGenerator create(ResourceLocation id, RegistryAccess registryAccess, ResourceKey<Level> dimension) {
        var factory = GENERATOR_FACTORIES.get(id);
        return factory == null ? null : factory.apply(registryAccess, dimension);
    }

    /// BINDER
    public static void register(BiConsumer<MapCodec<? extends ChunkGenerator>, ResourceLocation> consumer) {
        REGISTERED_GENERATORS.forEach((key, value) -> consumer.accept(value, Paradise.identifier(key)));
    }
}