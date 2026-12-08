package com.yelf42.paradise.dimensions.settings;

import com.yelf42.paradise.Paradise;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.Supplier;

public enum ParadiseDimensionPreset implements StringRepresentable {
    DAY(Paradise.identifier("paradise"), ParadiseDimensionDefaults::day),
    NIGHT(Paradise.identifier("paradise"), ParadiseDimensionDefaults::night),
    ERROR(Paradise.identifier("error"), ParadiseDimensionDefaults::error);

    public static final EnumCodec<ParadiseDimensionPreset> CODEC = StringRepresentable.fromEnum(ParadiseDimensionPreset::values);
    public static final StreamCodec<ByteBuf, ParadiseDimensionPreset> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final ResourceLocation chunkGenerator;
    private final Supplier<ParadiseDimensionSettings> defaultSettings;

    ParadiseDimensionPreset(ResourceLocation chunkGenerator, Supplier<ParadiseDimensionSettings> defaultSettings) {
        this.chunkGenerator = chunkGenerator;
        this.defaultSettings = defaultSettings;
    }

    public static ParadiseDimensionPreset fromLegacy(String name) {
        return switch (name) {
            case "DAY", "day" -> DAY;
            case "NIGHT", "night" -> NIGHT;
            case "ERROR", "error" -> ERROR;
            default -> throw new IllegalArgumentException("Unknown legacy Paradise dimension type: " + name);
        };
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ResourceLocation chunkGenerator() {
        return chunkGenerator;
    }

    public ParadiseDimensionSettings defaultSettings() {
        return defaultSettings.get();
    }

    public ParadiseDimensionData createData() {
        return new ParadiseDimensionData(this, chunkGenerator, defaultSettings());
    }
}
