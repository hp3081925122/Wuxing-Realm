package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.hp.wuxingrealm.registry.ModBlocks;

public class AbyssalWaterfallBlock extends HalfTransparentBlock implements LiquidBlockContainer {
    public static final MapCodec<AbyssalWaterfallBlock> CODEC = simpleCodec(AbyssalWaterfallBlock::new);

    public AbyssalWaterfallBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends AbyssalWaterfallBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || adjacentState.is(ModBlocks.UPDRAFT_WATER.get())
                || super.skipRendering(state, adjacentState, direction);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.resetFallDistance();
        if (entity.isOnFire()) {
            entity.clearFire();
        }
        if (entity.getAirSupply() < entity.getMaxAirSupply()) {
            entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + 4));
        }
        Vec3 motion = entity.getDeltaMovement();
        double vy;
        if (entity.isShiftKeyDown()) {
            vy = Math.max(motion.y - 0.05, -0.56);
        } else if (motion.y > 0.02) {
            vy = motion.y * 0.9;
        } else {
            vy = Math.max(motion.y * 0.8 - 0.03, -0.32);
        }
        entity.setDeltaMovement(motion.x * 0.88, vy, motion.z * 0.88);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        if (!below.is(this)) {
            if (random.nextInt(2) == 0) {
                double px = pos.getX() + 0.15 + random.nextDouble() * 0.7;
                double pz = pos.getZ() + 0.15 + random.nextDouble() * 0.7;
                level.addParticle(ParticleTypes.SPLASH, px, pos.getY() + 0.08, pz, 0.0, 0.06, 0.0);
                if (random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.CLOUD, px, pos.getY() + 0.12, pz,
                            (random.nextDouble() - 0.5) * 0.03, 0.02, (random.nextDouble() - 0.5) * 0.03);
                }
            }
        } else if (random.nextInt(10) == 0) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            if (!level.getBlockState(pos.relative(side)).is(this)) {
                double px = pos.getX() + 0.5 + side.getStepX() * 0.52;
                double py = pos.getY() + random.nextDouble();
                double pz = pos.getZ() + 0.5 + side.getStepZ() * 0.52;
                level.addParticle(ParticleTypes.FALLING_DRIPSTONE_WATER, px, py, pz, 0.0, -0.08, 0.0);
            }
        }
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }
}
