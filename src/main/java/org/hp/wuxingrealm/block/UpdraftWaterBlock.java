package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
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

public class UpdraftWaterBlock extends HalfTransparentBlock implements LiquidBlockContainer {
    public static final MapCodec<UpdraftWaterBlock> CODEC = simpleCodec(UpdraftWaterBlock::new);

    public UpdraftWaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends UpdraftWaterBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || adjacentState.is(ModBlocks.ABYSSAL_WATERFALL.get())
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
        if (entity.isShiftKeyDown()) {
            double vy = Mth.lerp(0.32, motion.y, -0.26);
            entity.setDeltaMovement(motion.x * 0.88, vy, motion.z * 0.88);
        } else {
            double targetY = 0.44;
            double vy = motion.y < targetY ? Math.min(targetY, motion.y + 0.09) : Mth.lerp(0.25, motion.y, targetY);
            entity.setDeltaMovement(motion.x * 0.92, vy, motion.z * 0.92);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            if (!level.getBlockState(pos.relative(side)).is(this)) {
                double px = pos.getX() + 0.5 + side.getStepX() * 0.52 + (random.nextDouble() - 0.5) * 0.4;
                double py = pos.getY() + random.nextDouble();
                double pz = pos.getZ() + 0.5 + side.getStepZ() * 0.52 + (random.nextDouble() - 0.5) * 0.4;
                level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.GLOW : ParticleTypes.BUBBLE_POP, px, py, pz, 0.0, 0.14, 0.0);
            }
        }
        if (random.nextInt(8) == 0 && !level.getBlockState(pos.above()).is(this)) {
            level.addParticle(ParticleTypes.SPLASH,
                    pos.getX() + 0.2 + random.nextDouble() * 0.6,
                    pos.getY() + 1.02,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6,
                    0.0, 0.18, 0.0);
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
