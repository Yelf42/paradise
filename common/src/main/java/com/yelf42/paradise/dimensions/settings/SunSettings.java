package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SunSettings(
        Vec2f sunPosition,
        float sunDistance
) {

    public static final Codec<SunSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Vec2f.CODEC.fieldOf("sun_position")
                            .forGetter(SunSettings::sunPosition),

                    Codec.floatRange(0.0f, 200.0f).fieldOf("sun_distance")
                            .forGetter(SunSettings::sunDistance)
            ).apply(instance, SunSettings::new));

    public static final StreamCodec<ByteBuf, SunSettings> STREAM_CODEC =
            StreamCodec.composite(
                    Vec2f.STREAM_CODEC, SunSettings::sunPosition,
                    ByteBufCodecs.FLOAT, SunSettings::sunDistance,
                    SunSettings::new
            );

}
