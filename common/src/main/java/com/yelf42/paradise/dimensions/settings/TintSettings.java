package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TintSettings(
        int waterColor,
        int grassColor,
        int foliageColor
) {
    public static final Codec<TintSettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.intRange(0, 0xFFFFFF)
                            .fieldOf("water_color")
                            .forGetter(TintSettings::waterColor),

                    Codec.intRange(0, 0xFFFFFF)
                            .fieldOf("grass_color")
                            .forGetter(TintSettings::grassColor),

                    Codec.intRange(0, 0xFFFFFF)
                            .fieldOf("foliage_color")
                            .forGetter(TintSettings::foliageColor)

            ).apply(instance, TintSettings::new));

    public static final StreamCodec<ByteBuf, TintSettings> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, TintSettings::waterColor,
                    ByteBufCodecs.INT, TintSettings::grassColor,
                    ByteBufCodecs.INT, TintSettings::foliageColor,
                    TintSettings::new
            );

    public static final TintSettings DIGITAL_DEFAULT = new TintSettings(
            1991919,
            12183101,
            12183101
    );

    public static final TintSettings ERROR_DEFAULT = new TintSettings(
            8024433,
            8024433,
            8024433
    );
}
