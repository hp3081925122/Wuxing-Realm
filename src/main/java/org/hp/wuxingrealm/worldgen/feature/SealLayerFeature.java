package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class SealLayerFeature extends Feature<NoneFeatureConfiguration> {
    public SealLayerFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        BlockState seal = ModBlocks.SEAL_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                for (int y = WuxingWorld.SEAL_BOTTOM; y <= WuxingWorld.SEAL_TOP; y++) {
                    pos.set(chunk.getMinBlockX() + dx, y, chunk.getMinBlockZ() + dz);
                    level.setBlock(pos, seal, 2);
                }
            }
        }
        return true;
    }
}
