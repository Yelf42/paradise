package com.yelf42.paradise.mixin;

import com.yelf42.paradise.registry.ModItems;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "shouldShowName*", at = @At("HEAD"), cancellable = true)
    protected void shouldShowName(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!ParadiseDimensionUtil.isParadiseDimension(entity.level())) return;

        ItemStack offhand = entity.getItemBySlot(EquipmentSlot.OFFHAND);
        ItemStack mainhand = entity.getItemBySlot(EquipmentSlot.MAINHAND);
        if (mainhand.is(ModItems.SCRAMBLER) || offhand.is(ModItems.SCRAMBLER)) {
            cir.cancel();
            cir.setReturnValue(false);
        }
    }

}
