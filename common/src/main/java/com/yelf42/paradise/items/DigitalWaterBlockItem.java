package com.yelf42.paradise.items;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class DigitalWaterBlockItem extends BlockItem {

    public DigitalWaterBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        int originalCount = stack.getCount();
        InteractionResult result = super.place(context);
        if (result.consumesAction()) {
            stack.setCount(originalCount);
        }

        return result;
    }
}
