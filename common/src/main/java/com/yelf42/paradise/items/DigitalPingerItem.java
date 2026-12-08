package com.yelf42.paradise.items;

import com.yelf42.paradise.registry.ModSounds;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;

public class DigitalPingerItem extends Item {

    private static final int GLOW_DURATION_TICKS = 10 * 20;
    private static final int COOLDOWN_TICKS = 20 * 20;

    public DigitalPingerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!ParadiseDimensionUtil.isParadiseDimension(level)) return InteractionResultHolder.pass(stack);

        player.playSound(ModSounds.DIGITAL_PINGER);
        if (level instanceof ServerLevel serverLevel) {
            for (LivingEntity target : serverLevel.getEntities(EntityTypeTest.forClass(LivingEntity.class),
                    (livingEntity -> livingEntity instanceof Player || livingEntity instanceof Monster))) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_DURATION_TICKS));
            }
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}