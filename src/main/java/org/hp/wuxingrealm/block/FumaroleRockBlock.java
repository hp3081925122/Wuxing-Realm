package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FumaroleRockBlock extends Block {
    public static final MapCodec<FumaroleRockBlock> CODEC = simpleCodec(FumaroleRockBlock::new);

    public FumaroleRockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FumaroleRockBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
            double y = pos.getY() + 1.02;
            double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0.0, 0.035 + random.nextDouble() * 0.02, 0.0);
            if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.05, 0.0);
            }
        }
    }
}
