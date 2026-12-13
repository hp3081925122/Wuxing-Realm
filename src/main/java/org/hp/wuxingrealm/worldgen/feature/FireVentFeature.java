package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class FireVentFeature extends Feature<NoneFeatureConfiguration> {
    public FireVentFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin().below();
        WuxingWorld world = GenUtil.world(level);
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_2 || (zone == WuxingWorld.SUBZONE_0 && random.nextFloat() > 0.22f)
                || world.inVolcanoCrater(origin.getX(), origin.getZ(), 8.0) || origin.getY() <= WuxingWorld.LAVA_LEVEL + 1) {
            return false;
        }
        BlockState centerGround = GenUtil.get(level, origin);
        if (!centerGround.is(ModTags.FIRE_GROUND) || !centerGround.getFluidState().isEmpty()) {
            return false;
        }

        double maxR = 3.4 + random.nextDouble() * 2.0;
        int bound = Mth.ceil(maxR) + 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
                int sy = GenUtil.surface(level, origin.getX() + dx, origin.getZ() + dz) - 1;
                if (Math.abs(sy - origin.getY()) > 3) {
                    return false;
                }
                pos.set(origin.getX() + dx, sy, origin.getZ() + dz);
                if (!GenUtil.get(level, pos).getFluidState().isEmpty()) {
                    return false;
                }
            }
        }

        BlockState sinter = ModBlocks.GEYSER_CRUST.get().defaultBlockState();
        BlockState sulfur = ModBlocks.SULFUR_SINTER_BLOCK.get().defaultBlockState();
        BlockState fumarole = ModBlocks.FUMAROLE_VENT_ROCK.get().defaultBlockState();
        BlockState crystal = ModBlocks.SULFUR_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState molten = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
        BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
        BlockState scoria = ModBlocks.OCHRE_SCORIA.get().defaultBlockState();
        BlockState lotus = ModBlocks.BLAZING_LOTUS.get().defaultBlockState();
        double phase = random.nextDouble() * Math.PI * 2.0;
        int topY = origin.getY() + 1;

        for (int dx = -bound; dx <= bound; dx++) {
            for (int dz = -bound; dz <= bound; dz++) {
                double ang = Math.atan2(dz, dx);
                double wobble = 1.0 + 0.14 * Math.sin(ang * 3.0 + phase) + 0.08 * Math.cos(ang * 5.0 - phase);
                double d = Math.hypot(dx, dz) / wobble;
                if (d > maxR) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int groundY = GenUtil.surface(level, x, z) - 1;
                int terraceY = d < maxR * 0.42 ? topY : (d < maxR * 0.74 ? origin.getY() : Math.min(origin.getY(), groundY));
                for (int y = Math.min(groundY, terraceY - 1); y <= terraceY; y++) {
                    pos.set(x, y, z);
                    BlockState mat;
                    if (y == terraceY) {
                        if (d < 1.55) {
                            mat = zone == WuxingWorld.SUBZONE_1 && random.nextFloat() < 0.35f ? fumarole : molten;
                        } else if (d < maxR * 0.78) {
                            mat = zone == WuxingWorld.SUBZONE_1 && random.nextFloat() < 0.58f ? sulfur : sinter;
                        } else {
                            mat = zone == WuxingWorld.SUBZONE_1 ? sinter : (random.nextFloat() < 0.45f ? obsidian : scoria);
                        }
                    } else {
                        mat = zone == WuxingWorld.SUBZONE_1 ? sinter : scoria;
                    }
                    GenUtil.set(level, pos, mat);
                }
                for (int cy = terraceY + 1; cy <= terraceY + 6; cy++) {
                    pos.set(x, cy, z);
                    if (GenUtil.isSoft(GenUtil.get(level, pos))) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                if (d >= maxR * 0.55 && d <= maxR * 0.92 && random.nextFloat() < 0.18f) {
                    pos.set(x, terraceY + 1, z);
                    GenUtil.setIfSoft(level, pos, zone == WuxingWorld.SUBZONE_1 && random.nextFloat() < 0.65f ? crystal : lotus);
                }
            }
        }

        placeGeyserVent(level, new BlockPos(origin.getX(), topY, origin.getZ()), random);
        if (maxR >= 4.4) {
            int extra = 1 + random.nextInt(2);
            double baseAng = random.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < extra; i++) {
                double a = baseAng + i * Math.PI * 0.9 + (random.nextDouble() - 0.5) * 0.4;
                int vx = origin.getX() + Mth.floor(Math.cos(a) * 2.4 + 0.5);
                int vz = origin.getZ() + Mth.floor(Math.sin(a) * 2.4 + 0.5);
                int vy = GenUtil.surface(level, vx, vz) - 1;
                placeGeyserVent(level, new BlockPos(vx, vy, vz), random);
            }
        }
        return true;
    }

    private static void placeGeyserVent(WorldGenLevel level, BlockPos ventPos, RandomSource random) {
        if (!GenUtil.canWrite(level, ventPos)) {
            return;
        }
        GenUtil.set(level, ventPos, ModBlocks.FIRE_GEYSER.get().defaultBlockState());
        GenUtil.set(level, ventPos.below(), ModBlocks.MOLTEN_CRUST.get().defaultBlockState());
        for (int dy = 1; dy <= 7; dy++) {
            BlockPos above = ventPos.above(dy);
            if (GenUtil.isSoft(GenUtil.get(level, above))) {
                GenUtil.set(level, above, Blocks.AIR.defaultBlockState());
            }
        }
        level.scheduleTick(ventPos, ModBlocks.FIRE_GEYSER.get(), 20 + random.nextInt(100));
    }
}
