package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

// TODO sounds?
public record ParadiseDimensionSettings(
        VisualSettings visualSettings,
        GameplaySettings gameplaySettings
) {

    public static final Codec<ParadiseDimensionSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    VisualSettings.CODEC.fieldOf("visual")
                            .forGetter(ParadiseDimensionSettings::visualSettings),

                    GameplaySettings.CODEC.fieldOf("gameplay")
                            .forGetter(ParadiseDimensionSettings::gameplaySettings)
            ).apply(instance, ParadiseDimensionSettings::new));

    public static final StreamCodec<ByteBuf, ParadiseDimensionSettings> STREAM_CODEC =
            StreamCodec.composite(
                    VisualSettings.STREAM_CODEC, ParadiseDimensionSettings::visualSettings,
                    GameplaySettings.STREAM_CODEC, ParadiseDimensionSettings::gameplaySettings,
                    ParadiseDimensionSettings::new
            );
}
