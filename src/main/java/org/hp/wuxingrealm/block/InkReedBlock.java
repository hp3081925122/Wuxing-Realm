package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.hp.wuxingrealm.registry.ModTags;

public class InkReedBlock extends DoublePlantBlock {
    public static final MapCodec<InkReedBlock> CODEC = simpleCodec(InkReedBlock::new);

    public InkReedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends DoublePlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModTags.WATER_GROUND) || state.is(Blocks.CLAY) || state.is(Blocks.MUD) || super.mayPlaceOn(state, level, pos);
    }
}
