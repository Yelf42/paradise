package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FogSettings(
        Color4f color,
        float start,
        float end
) {

    public static final Codec<FogSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Color4f.CODEC.fieldOf("color")
                            .forGetter(FogSettings::color),

                    Codec.floatRange(0.0F, Float.MAX_VALUE)
                            .fieldOf("start")
                            .forGetter(FogSettings::start),

                    Codec.floatRange(0.0F, Float.MAX_VALUE)
                            .fieldOf("end")
                            .forGetter(FogSettings::end)
            ).apply(instance, FogSettings::new));

    public static final StreamCodec<ByteBuf, FogSettings> STREAM_CODEC =
            StreamCodec.composite(
                    Color4f.STREAM_CODEC, FogSettings::color,
                    ByteBufCodecs.FLOAT, FogSettings::start,
                    ByteBufCodecs.FLOAT, FogSettings::end,
                    FogSettings::new
            );

}