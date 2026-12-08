package com.yelf42.paradise.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.registry.ModBlocks;
import com.yelf42.paradise.registry.ModParticles;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DigitalSkyBlock extends Block {

    public static final MapCodec<DigitalSkyBlock> CODEC = simpleCodec(DigitalSkyBlock::new);

    public DigitalSkyBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<DigitalSkyBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean digital = ParadiseDimensionUtil.isParadiseDimension(context.getLevel());
        if (!digital) return null;
        return super.getStateForPlacement(context);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance);
        if (!ParadiseDimensionUtil.isParadiseDimension(level)) return;

        Vec3 position = entity.getPosition(0);
        level.addParticle(
                ModParticles.RIPPLE,
                position.x + (level.random.nextDouble() - 0.5) * 0.5,
                pos.getY() + 1.01,
                position.z + (level.random.nextDouble() - 0.5) * 0.5,
                0, 0, 0
        );
    }


}
