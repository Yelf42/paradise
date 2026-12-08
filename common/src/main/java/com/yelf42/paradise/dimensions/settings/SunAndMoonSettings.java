package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SunAndMoonSettings(
        Vec2f sunPosition,
        Vec2f moonPosition,
        float sunDistance,
        float moonDistance,
        int moonPhase
) {

    public static final Codec<SunAndMoonSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Vec2f.CODEC.fieldOf("sun_position")
                            .forGetter(SunAndMoonSettings::sunPosition),

                    Vec2f.CODEC.fieldOf("moon_position")
                            .forGetter(SunAndMoonSettings::moonPosition),

                    Codec.floatRange(0.0f, 200.0f).fieldOf("sun_distance")
                            .forGetter(SunAndMoonSettings::sunDistance),

                    Codec.floatRange(0.0f, 200.0f).fieldOf("moon_distance")
                            .forGetter(SunAndMoonSettings::moonDistance),

                    Codec.intRange(0, 7).fieldOf("moon_phase")
                            .forGetter(SunAndMoonSettings::moonPhase)
            ).apply(instance, SunAndMoonSettings::new));

    public static final StreamCodec<ByteBuf, SunAndMoonSettings> STREAM_CODEC =
            StreamCodec.composite(
                    Vec2f.STREAM_CODEC, SunAndMoonSettings::sunPosition,
                    Vec2f.STREAM_CODEC, SunAndMoonSettings::moonPosition,
                    ByteBufCodecs.FLOAT, SunAndMoonSettings::sunDistance,
                    ByteBufCodecs.FLOAT, SunAndMoonSettings::moonDistance,
                    ByteBufCodecs.VAR_INT, SunAndMoonSettings::moonPhase,
                    SunAndMoonSettings::new
            );

}
