package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EmberPodBlock extends Block {
    public static final MapCodec<EmberPodBlock> CODEC = simpleCodec(EmberPodBlock::new);
    private static final VoxelShape SHAPE = Block.box(4.0, 3.0, 4.0, 12.0, 16.0, 12.0);

    public EmberPodBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends EmberPodBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState support = level.getBlockState(above);
        return support.isFaceSturdy(level, above, Direction.DOWN) || support.is(BlockTags.LEAVES) || support.is(BlockTags.LOGS);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (facing == Direction.UP && !this.canSurvive(state, level, currentPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) == 0 && level.isEmptyBlock(pos.below())) {
            level.addParticle(ParticleTypes.FLAME,
                    pos.getX() + 0.35 + random.nextDouble() * 0.3,
                    pos.getY() + 0.25,
                    pos.getZ() + 0.35 + random.nextDouble() * 0.3,
                    0.0, -0.02, 0.0);
        }
    }
}
