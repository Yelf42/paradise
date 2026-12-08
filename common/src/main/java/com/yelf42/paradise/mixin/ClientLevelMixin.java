package com.yelf42.paradise.mixin;

import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.dimensions.settings.TintSettings;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

    @Inject(method = "getBlockTint", at = @At("HEAD"), cancellable = true)
    private void paradiseOverrideBlockTint(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> cir) {
        ClientLevel level = (ClientLevel) (Object) this;
        ParadiseDimensionSettings settings = ParadiseDimensionUtil.getSettings(level);

        if (settings == null) {
            return;
        }

        TintSettings tint = settings.visualSettings().tintSettings();
        if (resolver == BiomeColors.WATER_COLOR_RESOLVER) {
            cir.setReturnValue(tint.waterColor());
        } else if (resolver == BiomeColors.GRASS_COLOR_RESOLVER) {
            cir.setReturnValue(tint.grassColor());
        } else if (resolver == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
            cir.setReturnValue(tint.foliageColor());
        }
    }
}