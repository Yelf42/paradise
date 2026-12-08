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

public enum WeatherType implements StringRepresentable {
    RAIN("rain", ResourceLocation.withDefaultNamespace("textures/environment/rain.png")),
    SNOW("snow", ResourceLocation.withDefaultNamespace("textures/environment/snow.png")),
    CHERRY("cherry", Paradise.identifier("textures/environment/cherry.png")),
    ASH("ash", Paradise.identifier("textures/environment/ash.png")),
    FALL("fall", Paradise.identifier("textures/environment/fall.png"));

    public static final EnumCodec<WeatherType> CODEC = StringRepresentable.fromEnum(WeatherType::values);
    public static final StreamCodec<ByteBuf, WeatherType> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final String name;
    private final ResourceLocation texture;

    WeatherType(String name, ResourceLocation texture) {
        this.name = name;
        this.texture = texture;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name.toLowerCase(Locale.ROOT);
    }

    // Nullable
    public static WeatherType byName(String name) {
        return CODEC.byName(name);
    }

    public String toString() {
        return this.name;
    }

    public @Nullable ResourceLocation getTexture() {
        return texture;
    }
}
