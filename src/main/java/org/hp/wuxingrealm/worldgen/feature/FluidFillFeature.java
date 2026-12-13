package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class FluidFillFeature extends Feature<FluidFillConfiguration> {
    public FluidFillFeature() {
        super(FluidFillConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<FluidFillConfiguration> context) {
        FluidFillConfiguration config = context.config();
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = chunk.getMinBlockX() + dx;
                int z = chunk.getMinBlockZ() + dz;
                pos.set(x, config.level(), z);
                if (!level.getBlockState(pos).isAir() || !config.biomes().contains(level.getBiome(pos))) {
                    continue;
                }
                int floor = Integer.MIN_VALUE;
                for (int y = config.level() - 1; y >= config.level() - config.maxDepth(); y--) {
                    pos.setY(y);
                    if (!level.getBlockState(pos).isAir()) {
                        floor = y;
                        break;
                    }
                }
                if (floor == Integer.MIN_VALUE || !level.getBlockState(pos).getFluidState().isEmpty()) {
                    continue;
                }
                for (int y = floor + 1; y <= config.level(); y++) {
                    pos.setY(y);
                    level.setBlock(pos, config.fluid(), 2);
                }
                placed = true;
            }
        }
        return placed;
    }
}
