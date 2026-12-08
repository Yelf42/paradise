package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record SkySettings(
        SkyType skyType,
        Color4f skyColor,
        Vec2f scrollDirection,
        Optional<SunSettings> sunSettings,
        Optional<MoonSettings> moonSettings
) {

    public static final Codec<SkySettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    SkyType.CODEC.fieldOf("sky_type")
                            .forGetter(SkySettings::skyType),

                    Color4f.CODEC.fieldOf("sky_color")
                            .forGetter(SkySettings::skyColor),

                    Vec2f.CODEC.fieldOf("scroll_direction")
                            .forGetter(SkySettings::scrollDirection),

                    SunSettings.CODEC.optionalFieldOf("sun_settings")
                            .forGetter(SkySettings::sunSettings),

                    MoonSettings.CODEC.optionalFieldOf("moon_settings")
                            .forGetter(SkySettings::moonSettings)
            ).apply(instance, SkySettings::new));

    public static final StreamCodec<ByteBuf, SkySettings> STREAM_CODEC =
            StreamCodec.of(
                    (buf, settings) -> {
                        SkyType.STREAM_CODEC.encode(buf, settings.skyType());
                        Color4f.STREAM_CODEC.encode(buf, settings.skyColor());
                        Vec2f.STREAM_CODEC.encode(buf, settings.scrollDirection());
                        ByteBufCodecs.optional(SunSettings.STREAM_CODEC).encode(buf, settings.sunSettings());
                        ByteBufCodecs.optional(MoonSettings.STREAM_CODEC).encode(buf, settings.moonSettings());
                    },
                    buf -> new SkySettings(
                            SkyType.STREAM_CODEC.decode(buf),
                            Color4f.STREAM_CODEC.decode(buf),
                            Vec2f.STREAM_CODEC.decode(buf),
                            ByteBufCodecs.optional(SunSettings.STREAM_CODEC).decode(buf),
                            ByteBufCodecs.optional(MoonSettings.STREAM_CODEC).decode(buf)

                    )
            );
}
