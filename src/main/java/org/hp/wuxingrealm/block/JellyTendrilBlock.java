package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.hp.wuxingrealm.registry.ModBlocks;

public class JellyTendrilBlock extends RootCurtainBlock {
    public static final MapCodec<JellyTendrilBlock> CODEC = simpleCodec(JellyTendrilBlock::new);

    public JellyTendrilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends RootCurtainBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState holder = level.getBlockState(above);
        return holder.is(this)
                || holder.is(ModBlocks.JELLY_NEST_BLOCK)
                || holder.is(ModBlocks.JELLY_MEMBRANE)
                || holder.isFaceSturdy(level, above, Direction.DOWN);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(TIP) && random.nextInt(14) == 0) {
            level.addParticle(ParticleTypes.GLOW,
                    pos.getX() + 0.3 + random.nextDouble() * 0.4,
                    pos.getY() + 0.2 + random.nextDouble() * 0.4,
                    pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                    0.0, -0.01, 0.0);
        }
    }
}
