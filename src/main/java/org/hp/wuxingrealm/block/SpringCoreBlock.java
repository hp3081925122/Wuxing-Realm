package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SpringCoreBlock extends Block {
    public static final MapCodec<SpringCoreBlock> CODEC = simpleCodec(SpringCoreBlock::new);

    public SpringCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends SpringCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            BlockPos above = pos.above();
            double px = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double py = pos.getY() + 1.05;
            double pz = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            if (level.getFluidState(above).is(FluidTags.WATER)) {
                level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, px, py, pz, 0.0, 0.08, 0.0);
            } else if (level.isEmptyBlock(above)) {
                level.addParticle(ParticleTypes.GLOW, px, py, pz, 0.0, 0.04, 0.0);
            }
        }
    }
}
