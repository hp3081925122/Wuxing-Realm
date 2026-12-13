package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AbyssalLotusBlock extends BushBlock {
    public static final MapCodec<AbyssalLotusBlock> CODEC = simpleCodec(AbyssalLotusBlock::new);
    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 9.0, 13.0);

    public AbyssalLotusBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        FluidState belowFluid = level.getFluidState(pos);
        FluidState hereFluid = level.getFluidState(pos.above());
        return (belowFluid.getType() == Fluids.WATER || state.getBlock() instanceof IceBlock) && hereFluid.getType() == Fluids.EMPTY;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(16) == 0) {
            level.addParticle(ParticleTypes.GLOW,
                    pos.getX() + 0.35 + random.nextDouble() * 0.3,
                    pos.getY() + 0.45,
                    pos.getZ() + 0.35 + random.nextDouble() * 0.3,
                    0.0, 0.02, 0.0);
        }
    }
}
