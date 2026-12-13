package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;
import org.hp.wuxingrealm.block.AmphibiousWaterPlantBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;
import org.hp.wuxingrealm.worldgen.feature.WaterConfiguration.Type;

public class WaterFeature extends Feature<WaterConfiguration> {
    private static final int WATER = WuxingWorld.WATER_LEVEL;

    public WaterFeature() {
        super(WaterConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<WaterConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        Type type = context.config().type();
        if (type == Type.GROUND_COVER) {
            return groundCover(level, world, chunk, context.random());
        }

        // 只用种子与未装饰地形判断位置。相邻区块各自重建同一轮廓，互不写入对方区块。
        boolean placed = false;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                var site = world.marshSite(chunk.x + i, chunk.z + j);
                if (site == null || !overlaps(chunk, site) || !belongsTo(world, site, type)) continue;
                int x = site.x(), z = site.z();
                if (!level.getBiome(new BlockPos(x, WATER, z)).is(WuxingKeys.WATER)
                        || world.inSinkholeArea(x, z, 22.0) || world.inSkyfallArea(x, z, 30.0)) continue;
                placed |= new MarshFormation(level, chunk, site).draw(type);
            }
        }
        return placed;
    }

    private static boolean overlaps(ChunkPos chunk, WuxingWorld.MarshSite site) {
        int dx = site.x() - Mth.clamp(site.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        int dz = site.z() - Mth.clamp(site.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        int radius = site.large() ? 12 : 5;
        return dx * dx + dz * dz <= radius * radius;
    }

    private static boolean belongsTo(WuxingWorld world, WuxingWorld.MarshSite site, Type type) {
        if (!site.large() && type != Type.CORAL_SHOAL_REEF) return false;
        int x = site.x(), z = site.z();
        int zone = world.surfaceSubZone(x, z);
        if (zone == WuxingWorld.SUBZONE_0 && type != Type.KARST_ARCH
                || zone == WuxingWorld.SUBZONE_1 && type != Type.CORAL_SHOAL_REEF && type != Type.PEARL_CORAL_SANCTUARY
                || zone == WuxingWorld.SUBZONE_2 && type != Type.MIST_SEA_STACKS && type != Type.FLOATING_MEDUSA_COURT) {
            return false;
        }
        double bed = world.column(x, z).surface;
        if (bed < WATER - 8 || bed > WATER + 5) return false;
        int roll = (int) (site.seed() >>> 56);
        return switch (zone) {
            case WuxingWorld.SUBZONE_0 -> bed <= WATER && roll < 218;
            case WuxingWorld.SUBZONE_1 -> {
                boolean sanctuary = site.large() && roll < 72 && bed < WATER + 0.5;
                yield bed <= WATER + 1.0 && (type == Type.PEARL_CORAL_SANCTUARY) == sanctuary;
            }
            default -> {
                boolean court = roll < 68 && bed < WATER - 1.0;
                yield (type == Type.FLOATING_MEDUSA_COURT) == court;
            }
        };
    }

    private boolean groundCover(WorldGenLevel level, WuxingWorld world, ChunkPos chunk, RandomSource random) {
        BlockState lily = ModBlocks.MIST_LILY_PAD.get().defaultBlockState();
        BlockState lotus = ModBlocks.ABYSSAL_LOTUS.get().defaultBlockState();
        BlockState reed = ModBlocks.INK_REED.get().defaultBlockState();
        BlockState sedge = ModBlocks.MARSH_SEDGE.get().defaultBlockState();
        BlockState orchids = ModBlocks.MIST_ORCHIDS.get().defaultBlockState();
        BlockState watergrass = ModBlocks.ABYSSAL_WATERGRASS.get().defaultBlockState();
        BlockState fan = ModBlocks.LUMINOUS_SEA_FAN.get().defaultBlockState();
        BlockState wetFan = fan.setValue(AmphibiousWaterPlantBlock.WATERLOGGED, true);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int y = GenUtil.surface(level, x, z);
                // 不在天池、浮伞、涌泉或地下洞口上二次撒花。
                if (y < WATER + 1 || y > WATER + 23 || !level.getBiome(pos.set(x, y, z)).is(WuxingKeys.WATER)) continue;
                BlockState below = GenUtil.get(level, pos.below());
                int zone = world.surfaceSubZone(x, z);
                boolean shoal = zone == WuxingWorld.SUBZONE_1;
                double patch = world.marshVegetation(x, z);
                float roll = random.nextFloat();
                if (y == WATER + 1 && below.is(Blocks.WATER)) {
                    int bottom = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                    int depth = WATER + 1 - bottom;
                    if (depth < 1 || depth > 8) continue;
                    // 留出成片无浮叶的深水航道，睡莲只在浅岸成簇出现。
                    if (!shoal && depth <= 4 && patch > 0.25 && roll < 0.24f) {
                        GenUtil.set(level, pos, roll < 0.033f ? lotus : lily);
                        placed = true;
                    }
                    if (patch < -0.08 && random.nextFloat() < (shoal ? 0.38f : 0.25f)) {
                        pos.set(x, bottom, z);
                        if (GenUtil.get(level, pos).is(Blocks.WATER) && GenUtil.get(level, pos.below()).is(ModTags.WATER_GROUND)) {
                            GenUtil.set(level, pos, shoal && patch < -0.28 ? wetFan : watergrass);
                            placed = true;
                        }
                    }
                    continue;
                }
                if (!below.is(ModTags.WATER_GROUND) || !GenUtil.get(level, pos).isAir()) continue;
                if (shoal) {
                    if (patch > 0.24 && roll < 0.19f && y <= WATER + 2) {
                        GenUtil.set(level, pos, fan);
                        placed = true;
                    }
                } else if (below.is(ModBlocks.MARSH_TURF) || below.is(ModBlocks.ABYSSAL_SILT)) {
                    if (y == WATER + 1 && patch > -0.1 && roll < 0.32f && nearWater(level, x, y - 1, z)
                            && GenUtil.get(level, pos.above()).isAir()) {
                        DoublePlantBlock.placeAt(level, reed, pos, 2);
                        placed = true;
                    } else if (roll < (patch > 0.05 ? 0.39f : 0.055f)) {
                        GenUtil.set(level, pos, patch > 0.39 && roll < 0.18f ? orchids : sedge);
                        placed = true;
                    }
                }
            }
        }
        return placed;
    }

    private static boolean nearWater(WorldGenLevel level, int x, int y, int z) {
        BlockPos.MutableBlockPos check = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            check.set(x + dir.getStepX(), y, z + dir.getStepZ());
            if (GenUtil.get(level, check).getFluidState().is(Fluids.WATER)) return true;
        }
        return false;
    }
}
