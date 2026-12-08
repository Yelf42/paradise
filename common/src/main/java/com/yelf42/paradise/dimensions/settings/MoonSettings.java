package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MoonSettings(
        Vec2f moonPosition,
        float moonDistance,
        int moonPhase
) {

    public static final Codec<MoonSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(

                    Vec2f.CODEC.fieldOf("moon_position")
                            .forGetter(MoonSettings::moonPosition),

                    Codec.floatRange(0.0f, 200.0f).fieldOf("moon_distance")
                            .forGetter(MoonSettings::moonDistance),

                    Codec.intRange(0, 7).fieldOf("moon_phase")
                            .forGetter(MoonSettings::moonPhase)
            ).apply(instance, MoonSettings::new));

    public static final StreamCodec<ByteBuf, MoonSettings> STREAM_CODEC =
            StreamCodec.composite(
                    Vec2f.STREAM_CODEC, MoonSettings::moonPosition,
                    ByteBufCodecs.FLOAT, MoonSettings::moonDistance,
                    ByteBufCodecs.VAR_INT, MoonSettings::moonPhase,
                    MoonSettings::new
            );

}
