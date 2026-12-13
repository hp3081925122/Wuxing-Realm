package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AmberResinBlock extends HalfTransparentBlock {
    public static final MapCodec<AmberResinBlock> CODEC = simpleCodec(AmberResinBlock::new);

    public AmberResinBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends AmberResinBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0 && level.isEmptyBlock(pos.below())) {
            double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double y = pos.getY() - 0.05;
            double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 0.0, -0.02, 0.0);
        }
    }
}
