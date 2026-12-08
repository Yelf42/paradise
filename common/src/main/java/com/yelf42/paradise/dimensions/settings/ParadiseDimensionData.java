package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record ParadiseDimensionData(
        ParadiseDimensionPreset preset,
        ResourceLocation chunkGenerator,
        ParadiseDimensionSettings settings
) {
    public static final Codec<ParadiseDimensionData> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    ParadiseDimensionPreset.CODEC.fieldOf("preset")
                            .forGetter(ParadiseDimensionData::preset),

                    ResourceLocation.CODEC.fieldOf("chunk_generator")
                            .forGetter(ParadiseDimensionData::chunkGenerator),

                    ParadiseDimensionSettings.CODEC.fieldOf("settings")
                            .forGetter(ParadiseDimensionData::settings)
            ).apply(instance, ParadiseDimensionData::new));

    public static final StreamCodec<ByteBuf, ParadiseDimensionData> STREAM_CODEC =
            StreamCodec.composite(
                    ParadiseDimensionPreset.STREAM_CODEC, ParadiseDimensionData::preset,
                    ResourceLocation.STREAM_CODEC, ParadiseDimensionData::chunkGenerator,
                    ParadiseDimensionSettings.STREAM_CODEC, ParadiseDimensionData::settings,
                    ParadiseDimensionData::new
            );

    public ParadiseDimensionData resetSettings() {
        return new ParadiseDimensionData(
                preset,
                chunkGenerator,
                preset.defaultSettings()
        );
    }
}
