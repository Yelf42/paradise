package com.yelf42.paradise.dimensions.settings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record GameplaySettings(
        boolean canPlace,
        boolean canBreak,
        boolean canWhitelist
) {

    public static final Codec<GameplaySettings> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.BOOL.fieldOf("can_place")
                            .forGetter(GameplaySettings::canPlace),

                    Codec.BOOL.fieldOf("can_break")
                            .forGetter(GameplaySettings::canBreak),

                    Codec.BOOL.fieldOf("can_whitelist")
                            .forGetter(GameplaySettings::canWhitelist)
            ).apply(instance, GameplaySettings::new));

    public static final StreamCodec<ByteBuf, GameplaySettings> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, GameplaySettings::canPlace,
                    ByteBufCodecs.BOOL, GameplaySettings::canBreak,
                    ByteBufCodecs.BOOL, GameplaySettings::canWhitelist,
                    GameplaySettings::new
            );

}
