package com.yelf42.paradise.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.registry.ModBlocks;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DigitalPillarBlock extends Block {

    public static final MapCodec<DigitalPillarBlock> CODEC = simpleCodec(DigitalPillarBlock::new);

    public DigitalPillarBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<DigitalPillarBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean digital = ParadiseDimensionUtil.isParadiseDimension(context.getLevel());
        if (!digital) return null;
        return super.getStateForPlacement(context);
    }


}
