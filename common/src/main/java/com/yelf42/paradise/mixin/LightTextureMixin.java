package com.yelf42.paradise.mixin;

import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    @Inject(method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F", at = @At("HEAD"), cancellable = true)
    private static void paradise$overrideAmbientLight(DimensionType dimensionType, int lightLevel, CallbackInfoReturnable<Float> cir) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        ParadiseDimensionSettings settings = ParadiseDimensionUtil.getSettings(level);
        if (settings == null) {
            return;
        }

        float ambientLight = settings.visualSettings().ambientLight();
        float normalizedLight = (float) lightLevel / 15.0F;
        float curvedLight = normalizedLight / (4.0F - 3.0F * normalizedLight);
        cir.setReturnValue(Mth.lerp(ambientLight, curvedLight, 1.0F));
    }
}