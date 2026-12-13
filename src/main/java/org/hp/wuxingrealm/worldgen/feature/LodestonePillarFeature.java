package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class LodestonePillarFeature extends Feature<NoneFeatureConfiguration> {
    public LodestonePillarFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (origin.getY() > 118 || GenUtil.get(level, origin.below()).isAir()) {
            return false;
        }
        WuxingWorld world = GenUtil.world(level);
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_1
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 24.0)) {
            return false;
        }
        int baseCheck1 = GenUtil.surface(level, origin.getX() + 3, origin.getZ());
        int baseCheck2 = GenUtil.surface(level, origin.getX() - 3, origin.getZ());
        if (Math.abs(baseCheck1 - origin.getY()) > 5 || Math.abs(baseCheck2 - origin.getY()) > 5) {
            return false;
        }

        BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
        BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
        BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
        BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
        BlockState magnetY = ModBlocks.MAGNET_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState core = ModBlocks.LODESTONE_CORE.get().defaultBlockState();
        BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState ferric = ModBlocks.FERRIC_STONE.get().defaultBlockState();

        int height = Mth.nextInt(random, 18, 26);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        for (int y = -4; y <= 2; y++) {
            int r = y <= 0 ? 3 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == r && Math.abs(dz) == r) {
                        continue;
                    }
                    pos.set(ox + dx, oy + y, oz + dz);
                    BlockState pick = (y == 2 && (dx == 0 || dz == 0)) ? gilded
                            : (random.nextFloat() < 0.12f ? rust : forged);
                    GenUtil.set(level, pos, pick);
                }
            }
        }

        for (int y = 3; y < height; y++) {
            boolean band = (y % 5 == 0);
            boolean slim = y >= height - 3;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (slim && dx != 0 && dz != 0) {
                        continue;
                    }
                    pos.set(ox + dx, oy + y, oz + dz);
                    if (dx == 0 && dz == 0) {
                        GenUtil.set(level, pos, y == height - 1 ? core : magnetY);
                    } else if (dx == 0 || dz == 0) {
                        GenUtil.set(level, pos, band ? gilded : magnetY);
                    } else {
                        GenUtil.set(level, pos, band ? gilded : forged);
                    }
                }
            }
        }

        int crownY = oy + height + 2;
        GenUtil.set(level, pos.set(ox, crownY, oz), core);
        GenUtil.set(level, pos.set(ox, crownY + 1, oz), steel);
        GenUtil.set(level, pos.set(ox, crownY - 1, oz), chainY);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            GenUtil.set(level, pos.set(ox + dir.getStepX() * 2, crownY, oz + dir.getStepZ() * 2), gilded);
        }

        int subCount = Mth.nextInt(random, 2, 4);
        double subStart = random.nextDouble() * Math.PI * 2.0;
        for (int s = 0; s < subCount; s++) {
            double a = subStart + s * (Math.PI * 2.0 / subCount) + (random.nextDouble() - 0.5) * 0.4;
            double dist = 5.5 + random.nextDouble() * 2.5;
            int sx = ox + Mth.floor(Math.cos(a) * dist);
            int sz = oz + Mth.floor(Math.sin(a) * dist);
            int sy = GenUtil.surface(level, sx, sz);
            if (Math.abs(sy - oy) > 6) {
                continue;
            }
            int sh = Mth.nextInt(random, 5, 9);
            for (int y = -2; y <= sh; y++) {
                GenUtil.set(level, pos.set(sx, sy + y, sz), y == sh ? core : magnetY);
                if (y <= 1) {
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        if (random.nextFloat() < 0.7f) {
                            GenUtil.set(level, pos.set(sx + dir.getStepX(), sy + y, sz + dir.getStepZ()), forged);
                        }
                    }
                }
            }
        }

        int spiralNodes = Mth.nextInt(random, 14, 20);
        double phase = random.nextDouble() * Math.PI * 2.0;
        for (int n = 0; n < spiralNodes; n++) {
            double t = n / (double) spiralNodes;
            double angle = phase + t * Math.PI * 3.6 + (n % 2) * Math.PI;
            double radius = 3.8 + 4.8 * Math.sin(t * Math.PI * 0.85) + (random.nextDouble() - 0.5) * 0.8;
            int fx = ox + Mth.floor(Math.cos(angle) * radius);
            int fz = oz + Mth.floor(Math.sin(angle) * radius);
            int fy = oy + 4 + Mth.floor(t * (height + 1));
            if (!GenUtil.get(level, pos.set(fx, fy, fz)).isAir()) {
                continue;
            }
            int style = n % 3;
            if (style == 0) {
                int len = Mth.nextInt(random, 2, 4);
                for (int k = 0; k < len; k++) {
                    GenUtil.setIfSoft(level, pos.set(fx, fy - k, fz), chainY);
                }
            } else if (style == 1) {
                GenUtil.setIfSoft(level, pos.set(fx, fy, fz), steel);
                GenUtil.setIfSoft(level, pos.set(fx, fy + 1, fz), rust);
            } else {
                GenUtil.setIfSoft(level, pos.set(fx, fy, fz), random.nextBoolean() ? forged : ferric);
                BlockState sideChain = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState()
                        .setValue(ChainBlock.AXIS, random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z);
                GenUtil.setIfSoft(level, pos.set(fx, fy - 1, fz), sideChain);
            }
        }
        return true;
    }
}
