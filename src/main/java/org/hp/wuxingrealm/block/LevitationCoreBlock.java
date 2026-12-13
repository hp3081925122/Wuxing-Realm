package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class LevitationCoreBlock extends Block {
    public static final MapCodec<LevitationCoreBlock> CODEC = simpleCodec(LevitationCoreBlock::new);

    public LevitationCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends LevitationCoreBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            double px = pos.getX() + 0.15 + random.nextDouble() * 0.7;
            double py = pos.getY() + 0.15 + random.nextDouble() * 0.85;
            double pz = pos.getZ() + 0.15 + random.nextDouble() * 0.7;
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, px, py, pz,
                    (random.nextDouble() - 0.5) * 0.04,
                    0.02 + random.nextDouble() * 0.03,
                    (random.nextDouble() - 0.5) * 0.04);
        }
    }
}
