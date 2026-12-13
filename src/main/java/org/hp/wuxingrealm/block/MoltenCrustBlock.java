package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MoltenCrustBlock extends Block {
    public static final MapCodec<MoltenCrustBlock> CODEC = simpleCodec(MoltenCrustBlock::new);

    public MoltenCrustBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MoltenCrustBlock> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully() && entity instanceof LivingEntity) {
            entity.hurt(level.damageSources().hotFloor(), 1.0F);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0 && level.isEmptyBlock(pos.above())) {
            double px = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double py = pos.getY() + 1.02;
            double pz = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            level.addParticle(ParticleTypes.SMOKE, px, py, pz, 0.0, 0.03, 0.0);
            if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.FLAME, px, py, pz, 0.0, 0.02, 0.0);
            }
        }
    }
}
