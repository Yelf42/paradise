package com.yelf42.paradise.mixin;

import com.yelf42.paradise.blocks.DigitalWaterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Level.class)
public abstract class LevelMixin {

    @Unique
    private static FluidState paradise$getRemovalFluidState(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof DigitalWaterBlock) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return level.getFluidState(pos);
    }

    @Redirect(method = "removeBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState removeDigitalWater(Level level, BlockPos pos) {
        return paradise$getRemovalFluidState(level, pos);
    }

    @Redirect(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState destroyDigitalWater(Level level, BlockPos pos) {
        return paradise$getRemovalFluidState(level, pos);
    }
}