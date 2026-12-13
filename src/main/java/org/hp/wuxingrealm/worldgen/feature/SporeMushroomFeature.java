package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class SporeMushroomFeature extends Feature<NoneFeatureConfiguration> {
    public SporeMushroomFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!GenUtil.get(level, origin.below()).is(BlockTags.DIRT)
                || GenUtil.world(level).surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_0) {
            return false;
        }
        int height = Mth.nextInt(random, 4, 8);
        for (int y = 0; y <= height + 1; y++) {
            if (!GenUtil.isSoft(GenUtil.get(level, origin.above(y)))) {
                return false;
            }
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState stem = ModBlocks.SPORE_STEM.get().defaultBlockState();
        double leanAngle = random.nextDouble() * Math.PI * 2.0;
        double lean = height >= 6 ? 0.8 + random.nextDouble() * 0.7 : 0.0;
        int cx = origin.getX();
        int cz = origin.getZ();
        for (int y = 0; y < height; y++) {
            double t = y / (double) Math.max(1, height - 1);
            cx = origin.getX() + Mth.floor(Math.cos(leanAngle) * t * t * lean + 0.5);
            cz = origin.getZ() + Mth.floor(Math.sin(leanAngle) * t * t * lean + 0.5);
            GenUtil.set(level, pos.set(cx, origin.getY() + y, cz), stem);
        }
        int radius = Mth.nextInt(random, 2, 3);
        int topY = origin.getY() + height;
        BlockState cap = ModBlocks.SPORE_CAP.get().defaultBlockState();
        BlockState lamp = ModBlocks.SPORE_LAMP.get().defaultBlockState();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > radius * radius + 1) {
                    continue;
                }
                if (radius == 3 && d2 <= 2) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, topY + 1, cz + dz), cap);
                }
                GenUtil.setIfSoft(level, pos.set(cx + dx, topY, cz + dz), cap);
                if (d2 <= 2 && (dx != 0 || dz != 0)) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, topY - 1, cz + dz), lamp);
                } else if (d2 >= radius * radius - 1) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, topY - 1, cz + dz), cap);
                }
            }
        }
        int curtains = Mth.nextInt(random, 1, 3);
        BlockState curtain = ModBlocks.ROOT_CURTAIN.get().defaultBlockState();
        for (int n = 0; n < curtains; n++) {
            int sx = cx + Mth.nextInt(random, -radius + 1, radius - 1);
            int sz = cz + Mth.nextInt(random, -radius + 1, radius - 1);
            if (sx == cx && sz == cz) {
                continue;
            }
            int sy = topY - 1;
            if (!GenUtil.get(level, pos.set(sx, sy, sz)).isAir()) {
                sy--;
            }
            if (GenUtil.get(level, pos.set(sx, sy, sz)).isAir()) {
                GenUtil.set(level, pos, curtain.setValue(RootCurtainBlock.TIP, true));
            }
        }
        return true;
    }
}
