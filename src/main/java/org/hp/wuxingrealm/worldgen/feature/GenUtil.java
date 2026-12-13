package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public final class GenUtil {
    private GenUtil() {
    }

    public static boolean canWrite(WorldGenLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) {
            return false;
        }
        if (level instanceof WorldGenRegion region) {
            ChunkPos center = region.getCenter();
            return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - center.x) <= 1
                    && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - center.z) <= 1;
        }
        return true;
    }

    public static BlockState get(WorldGenLevel level, BlockPos pos) {
        return canWrite(level, pos) ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    public static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (canWrite(level, pos) && !level.getBlockState(pos).is(ModBlocks.SEAL_STONE)) {
            level.setBlock(pos, state, 2);
        }
    }

    public static void setIfSoft(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (canWrite(level, pos) && isSoft(level.getBlockState(pos))) {
            level.setBlock(pos, state, 2);
        }
    }

    public static boolean isSoft(BlockState state) {
        return state.isAir() || state.canBeReplaced() || state.is(BlockTags.LEAVES) || state.is(BlockTags.REPLACEABLE_BY_TREES);
    }

    public static int surface(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    public static WuxingWorld world(WorldGenLevel level) {
        return WuxingWorld.of(level.getLevel().getChunkSource().randomState());
    }

    public static boolean inChunk(ChunkPos chunk, double x, double z) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        return SectionPos.blockToSectionCoord(bx) == chunk.x && SectionPos.blockToSectionCoord(bz) == chunk.z;
    }
}
