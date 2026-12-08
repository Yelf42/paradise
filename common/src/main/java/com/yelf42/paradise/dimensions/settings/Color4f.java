package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

public record Color4f(float r, float g, float b, float a) {

    private static final Codec<Float> COMPONENT_CODEC =
            Codec.floatRange(0.0F, 1.0F);

    public static final Codec<Color4f> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    COMPONENT_CODEC.fieldOf("r").forGetter(Color4f::r),
                    COMPONENT_CODEC.fieldOf("g").forGetter(Color4f::g),
                    COMPONENT_CODEC.fieldOf("b").forGetter(Color4f::b),
                    COMPONENT_CODEC.fieldOf("a").forGetter(Color4f::a)
            ).apply(instance, Color4f::new)
    );

    public static final StreamCodec<ByteBuf, Color4f> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, Color4f::r,
                    ByteBufCodecs.FLOAT, Color4f::g,
                    ByteBufCodecs.FLOAT, Color4f::b,
                    ByteBufCodecs.FLOAT, Color4f::a,
                    Color4f::new
            );

    public Color4f darken() {
        return new Color4f(clamp(r() - 0.11f), clamp(g() - 0.11f), clamp(b() - 0.11f), a());
    }

    private float clamp(float c) {
        return Mth.clamp(c, 0.0f, 1.0f);
    }

    public static int toRgb(Color4f color) {
        int red = Mth.clamp(Math.round(color.r() * 255.0F), 0, 255);
        int green = Mth.clamp(Math.round(color.g() * 255.0F), 0, 255);
        int blue = Mth.clamp(Math.round(color.b() * 255.0F), 0, 255);

        return (red << 16) | (green << 8) | blue;
    }
}
