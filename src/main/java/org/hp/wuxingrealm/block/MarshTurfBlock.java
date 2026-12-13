package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import org.hp.wuxingrealm.registry.ModBlocks;

public class MarshTurfBlock extends Block {
    public static final MapCodec<MarshTurfBlock> CODEC = simpleCodec(MarshTurfBlock::new);

    public MarshTurfBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MarshTurfBlock> codec() {
        return CODEC;
    }

    private static boolean canBeTurf(LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (aboveState.getFluidState().getAmount() == 8) {
            return false;
        }
        int light = LightEngine.getLightBlockInto(level, ModBlocks.MARSH_TURF.get().defaultBlockState(), pos, aboveState, above, Direction.UP,
                aboveState.getLightBlock(level, above));
        return light < level.getMaxLightLevel();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canBeTurf(level, pos)) {
            if (level.isAreaLoaded(pos, 1)) {
                level.setBlockAndUpdate(pos, ModBlocks.ABYSSAL_SILT.get().defaultBlockState());
            }
            return;
        }
        if (!level.isAreaLoaded(pos, 3) || level.getMaxLocalRawBrightness(pos.above()) < 8) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
            if (level.getBlockState(target).is(ModBlocks.ABYSSAL_SILT.get()) && canBeTurf(level, target)
                    && !level.getFluidState(target.above()).is(FluidTags.WATER)) {
                level.setBlockAndUpdate(target, defaultBlockState());
            }
        }
    }
}
