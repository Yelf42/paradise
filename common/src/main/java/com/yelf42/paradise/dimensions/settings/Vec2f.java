package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Vec2f(float x, float y) {

    public static final Codec<Vec2f> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("x").forGetter(Vec2f::x),
                    Codec.FLOAT.fieldOf("y").forGetter(Vec2f::y)
            ).apply(instance, Vec2f::new)
    );

    public static final StreamCodec<ByteBuf, Vec2f> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, Vec2f::x,
                    ByteBufCodecs.FLOAT, Vec2f::y,
                    Vec2f::new
            );

    public static float getYRotation(Vec2f direction) {
        return (float) Math.atan2(direction.x, direction.y);
    }
}
