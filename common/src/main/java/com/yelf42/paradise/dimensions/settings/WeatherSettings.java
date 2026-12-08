package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record WeatherSettings(
        WeatherType type,
        Vec2f fallDirection,
        float fallSpeed,
        Vec2f uvDrift
) {

    public static final Codec<WeatherSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    WeatherType.CODEC.fieldOf("type")
                            .forGetter(WeatherSettings::type),

                    Vec2f.CODEC.fieldOf("fall_direction")
                            .forGetter(WeatherSettings::fallDirection),

                    Codec.FLOAT.fieldOf("fall_speed")
                            .forGetter(WeatherSettings::fallSpeed),

                    Vec2f.CODEC.optionalFieldOf("uv_drift", new Vec2f(0.0F, 0.0F))
                            .forGetter(WeatherSettings::uvDrift)
            ).apply(instance, WeatherSettings::new));

    public static final StreamCodec<ByteBuf, WeatherSettings> STREAM_CODEC =
            StreamCodec.composite(
                    WeatherType.STREAM_CODEC, WeatherSettings::type,
                    Vec2f.STREAM_CODEC, WeatherSettings::fallDirection,
                    ByteBufCodecs.FLOAT, WeatherSettings::fallSpeed,
                    Vec2f.STREAM_CODEC, WeatherSettings::uvDrift,
                    WeatherSettings::new
            );
}
