package com.yelf42.paradise.dimensions;

import com.yelf42.paradise.dimensions.settings.ParadiseDimensionPreset;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public interface DimensionProvider {
    @NotNull
    DimensionRegistry paradise$registry();
    ResourceLocation paradise$createIfAbsent(ParadiseDimensionPreset type);
}
