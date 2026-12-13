package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class HangingColumnFeature extends Feature<HangingColumnConfiguration> {
    public HangingColumnFeature() {
        super(HangingColumnConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<HangingColumnConfiguration> context) {
        HangingColumnConfiguration config = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos start = context.origin().below();
        if (!GenUtil.get(level, start).isAir()) {
            return false;
        }
        int length = config.length().sample(random);
        boolean thick = random.nextFloat() < config.thickChance();
        int size = thick ? 2 : 1;
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                int len = thick ? length - random.nextInt(4) : length;
                BlockPos.MutableBlockPos pos = start.offset(dx, 0, dz).mutable();
                if (!GenUtil.get(level, pos.above()).isAir() || dx + dz == 0) {
                    for (int i = 0; i < len; i++) {
                        if (!GenUtil.get(level, pos).isAir()) {
                            break;
                        }
                        GenUtil.set(level, pos, i == len - 1 ? config.tip() : config.body());
                        pos.move(0, -1, 0);
                    }
                }
            }
        }
        return true;
    }
}
