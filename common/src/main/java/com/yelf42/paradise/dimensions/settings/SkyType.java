package com.yelf42.paradise.dimensions.settings;

import com.yelf42.paradise.Paradise;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public enum SkyType implements StringRepresentable {
    CLOUDY("cloudy", Paradise.identifier("textures/environment/clouds.png")),
    STARRY("starry", null),
    ERROR("error", Paradise.identifier("textures/environment/error_sky.png")),
    FISH("fish", Paradise.identifier("textures/environment/fish.png")),
    WAVES("waves", Paradise.identifier("textures/environment/waves.png")),
    NONE("none", null);

    public static final EnumCodec<SkyType> CODEC = StringRepresentable.fromEnum(SkyType::values);
    public static final StreamCodec<ByteBuf, SkyType> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final String name;
    private final ResourceLocation texture;

    SkyType(String name, ResourceLocation texture) {
        this.name = name;
        this.texture = texture;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name.toLowerCase(Locale.ROOT);
    }

    // Nullable
    public static SkyType byName(String name) {
        return CODEC.byName(name);
    }

    public String toString() {
        return this.name;
    }

    public @Nullable ResourceLocation getTexture() {
        return texture;
    }
}
