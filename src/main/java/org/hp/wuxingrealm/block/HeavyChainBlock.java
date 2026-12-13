package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HeavyChainBlock extends ChainBlock {
    public static final MapCodec<HeavyChainBlock> CODEC = simpleCodec(HeavyChainBlock::new);
    private static final VoxelShape Y_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
    private static final VoxelShape Z_SHAPE = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 16.0);
    private static final VoxelShape X_SHAPE = Block.box(0.0, 4.0, 4.0, 16.0, 12.0, 12.0);

    public HeavyChainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ChainBlock> codec() {
        return ChainBlock.CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> X_SHAPE;
            case Z -> Z_SHAPE;
            case Y -> Y_SHAPE;
        };
    }
}
