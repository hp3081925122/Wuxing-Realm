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
import net.minecraft.world.phys.Vec3;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class SwordFeature extends Feature<SwordConfiguration> {
    public SwordFeature() {
        super(SwordConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<SwordConfiguration> context) {
        SwordConfiguration config = context.config();
        RandomSource random = context.random();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (!GenUtil.get(level, origin).isAir() || GenUtil.get(level, origin.below()).isAir()) {
            return false;
        }
        WuxingWorld world = GenUtil.world(level);
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_1 || (zone == WuxingWorld.SUBZONE_2 && (config.width() >= 5 || random.nextFloat() > 0.35f))) {
            return false;
        }
        if (world.inSwordShrineArea(origin.getX(), origin.getZ(), 16.0)) {
            return false;
        }
        int length = Mth.nextInt(random, config.minLength(), config.maxLength());
        placeTilted(level, random, origin, length, config);
        return true;
    }

    private void placeTilted(WorldGenLevel level, RandomSource random, BlockPos origin, int length, SwordConfiguration config) {
        BlockState core = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
        BlockState edge = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
        BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
        BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
        BlockState grip = ModBlocks.MAGNET_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState lodestone = ModBlocks.LODESTONE_CORE.get().defaultBlockState();
        BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState scree = ModBlocks.FERRIC_SCREE.get().defaultBlockState();
        BlockState rustedRock = ModBlocks.RUSTED_STONE.get().defaultBlockState();

        double maxAllowedTilt = Math.min(config.maxTilt(), Math.asin(Math.min(0.45, 9.5 / (length + 8.0))));
        double tilt = (0.12 + random.nextDouble() * 0.88) * maxAllowedTilt;
        double yaw = random.nextDouble() * Math.PI * 2.0;
        Vec3 axis = new Vec3(Math.sin(tilt) * Math.cos(yaw), Math.cos(tilt), Math.sin(tilt) * Math.sin(yaw));
        Vec3 side = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vec3 face = axis.cross(side).normalize();
        int bury = Mth.nextInt(random, 4, 7);
        Vec3 tip = Vec3.atBottomCenterOf(origin).subtract(axis.scale(bury));
        boolean broken = random.nextFloat() < 0.42f;
        double blade = broken ? (length + bury) * (0.52 + random.nextDouble() * 0.28) : length + bury;
        double halfWidth = config.width() / 2.0;
        double halfThick = config.thickness() / 2.0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        if (config.width() >= 5) {
            int moundR = 3 + config.width() / 3;
            for (int dx = -moundR; dx <= moundR; dx++) {
                for (int dz = -moundR; dz <= moundR; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > moundR) {
                        continue;
                    }
                    double push = (dx * Math.cos(yaw) + dz * Math.sin(yaw)) / moundR;
                    int lift = (int) Math.round((1.0 - d / moundR) * (1.8 + Math.max(0.0, push) * 2.0));
                    int sy = GenUtil.surface(level, origin.getX() + dx, origin.getZ() + dz);
                    if (Math.abs(sy - origin.getY()) > 5) {
                        continue;
                    }
                    for (int y = -1; y < lift; y++) {
                        pos.set(origin.getX() + dx, sy + y, origin.getZ() + dz);
                        GenUtil.set(level, pos, random.nextFloat() < 0.35f ? rustedRock : scree);
                    }
                }
            }
        }

        for (double s = 0.0; s <= blade; s += 0.45) {
            double taper = Math.min(1.0, s / (config.width() * 1.3 + 1.0));
            double half = Math.max(0.5, halfWidth * taper);
            double jaggedCut = blade - 1.8 + 1.4 * (s > blade - 4.0 ? (Math.sin(s * 3.1) * 0.5) : 0.0);
            for (double i = -half; i <= half; i += 0.45) {
                double skew = broken ? i * 0.45 : 0.0;
                if (broken && s > jaggedCut + skew) {
                    continue;
                }
                double localThick = Math.max(0.35, halfThick * (1.0 - Math.abs(i) / (half + 0.6) * 0.65));
                for (double j = -localThick; j <= localThick; j += 0.45) {
                    Vec3 p = tip.add(axis.scale(s)).add(side.scale(i)).add(face.scale(j));
                    pos.set(Mth.floor(p.x), Mth.floor(p.y), Mth.floor(p.z));
                    BlockState state;
                    if (broken && s > jaggedCut + skew - 1.2 || random.nextFloat() < 0.08f) {
                        state = rust;
                    } else if (Math.abs(i) > half - 0.85) {
                        state = edge;
                    } else if (Math.abs(i) < 0.55 && Math.abs(j) >= localThick - 0.5 && ((int) s) % 2 == 0) {
                        state = gilded;
                    } else {
                        state = core;
                    }
                    GenUtil.set(level, pos, state);
                }
            }
        }
        if (broken) {
            return;
        }

        double guardHalf = Math.min(8.5, halfWidth * 2.1 + 1.5);
        for (double s = blade; s <= blade + 1.8; s += 0.45) {
            for (double i = -guardHalf; i <= guardHalf; i += 0.45) {
                double wing = (i * i) / (guardHalf * guardHalf) * 1.6;
                for (double j = -halfThick - 0.6; j <= halfThick + 0.6; j += 0.45) {
                    Vec3 p = tip.add(axis.scale(s + wing)).add(side.scale(i)).add(face.scale(j));
                    pos.set(Mth.floor(p.x), Mth.floor(p.y), Mth.floor(p.z));
                    BlockState state = Math.abs(i) > guardHalf - 0.9 ? edge
                            : (Math.abs(i) < 1.0 || s > blade + 1.2 ? gilded : core);
                    GenUtil.set(level, pos, state);
                }
            }
        }

        if (config.width() >= 5) {
            for (int sign : new int[]{-1, 1}) {
                if (random.nextFloat() < 0.75f) {
                    Vec3 tipWing = tip.add(axis.scale(blade + 1.5)).add(side.scale(sign * (guardHalf - 0.5)));
                    int drop = Mth.nextInt(random, 3, 7);
                    int wx = Mth.floor(tipWing.x);
                    int wy = Mth.floor(tipWing.y);
                    int wz = Mth.floor(tipWing.z);
                    for (int k = 1; k <= drop; k++) {
                        GenUtil.setIfSoft(level, pos.set(wx, wy - k, wz), chainY);
                    }
                }
            }
        }

        double gripLen = Math.max(3.5, length * 0.24);
        double gripRadius = Math.max(0.55, config.width() / 5.5);
        for (double s = blade + 1.8; s <= blade + 1.8 + gripLen; s += 0.45) {
            for (double i = -gripRadius; i <= gripRadius; i += 0.45) {
                for (double j = -gripRadius; j <= gripRadius; j += 0.45) {
                    Vec3 p = tip.add(axis.scale(s)).add(side.scale(i)).add(face.scale(j));
                    pos.set(Mth.floor(p.x), Mth.floor(p.y), Mth.floor(p.z));
                    GenUtil.set(level, pos, ((int) s) % 3 == 0 ? gilded : grip);
                }
            }
        }
        Vec3 end = tip.add(axis.scale(blade + 2.4 + gripLen));
        double pommel = gripRadius + 1.0;
        for (double dx = -pommel; dx <= pommel; dx += 0.5) {
            for (double dy = -pommel; dy <= pommel; dy += 0.5) {
                for (double dz = -pommel; dz <= pommel; dz += 0.5) {
                    double d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 <= pommel * pommel) {
                        pos.set(Mth.floor(end.x + dx), Mth.floor(end.y + dy), Mth.floor(end.z + dz));
                        GenUtil.set(level, pos, d2 < 0.7 ? lodestone : gilded);
                    }
                }
            }
        }
    }

    static int findCavernFloor(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, WuxingWorld.CAVERN_CEILING, z);
        boolean inAir = false;
        for (int y = WuxingWorld.CAVERN_CEILING; y > level.getMinBuildHeight() + 4; y--) {
            pos.setY(y);
            boolean air = GenUtil.get(level, pos).isAir();
            if (air) {
                inAir = true;
            } else if (inAir) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }
}
