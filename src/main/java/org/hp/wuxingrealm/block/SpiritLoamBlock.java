package org.hp.wuxingrealm.block;

import javax.annotation.Nullable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class SpiritLoamBlock extends Block {
    public SpiritLoamBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
        if (!context.getItemInHand().canPerformAction(itemAbility)) {
            return null;
        }
        if (itemAbility == ItemAbilities.HOE_TILL) {
            return context.getLevel().getBlockState(context.getClickedPos().above()).isAir() ? Blocks.FARMLAND.defaultBlockState() : null;
        }
        if (itemAbility == ItemAbilities.SHOVEL_FLATTEN) {
            return Blocks.DIRT_PATH.defaultBlockState();
        }
        return super.getToolModifiedState(state, context, itemAbility, simulate);
    }
}
