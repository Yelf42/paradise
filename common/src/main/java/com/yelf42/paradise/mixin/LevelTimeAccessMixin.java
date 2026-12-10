package com.yelf42.paradise.mixin;

import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelTimeAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelTimeAccess.class)
public interface LevelTimeAccessMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void paradiseFixedTimeOfDay(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (this instanceof Level level) {
            ParadiseDimensionSettings settings = ParadiseDimensionUtil.getSettings(level);
            if (settings == null) {
                return;
            }
            cir.setReturnValue(paradise$fixedTimeOfDay(settings.visualSettings().fixedTime()));
        }
    }

    @Unique
    private float paradise$fixedTimeOfDay(long fixedTime) {
        double d0 = Mth.frac((double) fixedTime / 24000.0 - 0.25);
        double d1 = 0.5 - Math.cos(d0 * Math.PI) / 2.0;
        return (float) ((d0 * 2.0 + d1) / 3.0);
    }
}
