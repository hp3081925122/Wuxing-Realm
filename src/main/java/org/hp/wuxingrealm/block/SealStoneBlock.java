package org.hp.wuxingrealm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.hp.wuxingrealm.registry.ModTags;

public class SealStoneBlock extends Block {
    public SealStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.getMainHandItem().is(ModTags.SEAL_BREAKERS)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }
}
