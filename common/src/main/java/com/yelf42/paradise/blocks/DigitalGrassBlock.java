package com.yelf42.paradise.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DigitalGrassBlock extends Block {

    public static final MapCodec<DigitalGrassBlock> CODEC = simpleCodec(DigitalGrassBlock::new);

    public DigitalGrassBlock(Properties properties) {
        super(properties);
    }

    public MapCodec<DigitalGrassBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean digital = ParadiseDimensionUtil.isParadiseDimension(context.getLevel());
        if (!digital) return null;
        return super.getStateForPlacement(context);
    }
}
