package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.phys.Vec3;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class GiantTreeFeature extends Feature<GiantTreeConfiguration> {

    public GiantTreeFeature() {
        super(GiantTreeConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<GiantTreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean entrance = context.config().entrance();
        WuxingWorld world = GenUtil.world(level);
        if (!GenUtil.get(level, origin.below()).is(BlockTags.DIRT)
                || world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_0
                || world.inLakeArea(origin.getX(), origin.getZ(), 42.0)) {
            return false;
        }
        int floor = Integer.MIN_VALUE;
        if (entrance) {
            floor = SwordFeature.findCavernFloor(level, origin.getX(), origin.getZ());
            if (floor == Integer.MIN_VALUE) {
                return false;
            }
        }
        double trunkRadius = entrance ? 4.3 : 3.2 + random.nextDouble() * 0.9;
        double inner = trunkRadius - 1.65;
        int height = Mth.nextInt(random, 36, 50);
        double flutePhase = random.nextDouble() * Math.PI * 2.0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x0 = origin.getX();
        int y0 = origin.getY();
        int z0 = origin.getZ();
        int bottom = entrance ? floor + 1 - y0 : -3;
        BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState amber = ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState();

        for (int y = bottom; y <= height; y++) {
            double taper = y > 6 ? (y - 6.0) / Math.max(1.0, height - 6.0) * 0.85 : 0.0;
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    double angle = Math.atan2(dz, dx);
                    double flute = y >= -3 && y < 11 ? 0.55 * Math.max(0.0, Math.cos(5.0 * angle + flutePhase)) * (1.0 - Math.max(0, y) / 11.0) : 0.0;
                    double r = trunkRadius - taper + (y >= -3 && y < 5 ? (5 - Math.max(0, y)) * 0.35 : 0.0) + flute;
                    if (d > r) {
                        continue;
                    }
                    pos.set(x0 + dx, y0 + y, z0 + dz);
                    double localInner = Math.max(1.35, inner - taper * 0.55);
                    boolean hollow = d < localInner && y < height - 4 && (y >= 0 || entrance);
                    if (hollow) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    } else if (y < height - 6 && Math.floorMod(y, 9) == 4 && dx == 0 && dz < 0 && d < localInner + 1.05) {
                        GenUtil.set(level, pos, amber);
                    } else if (y >= -1 && d > r - 1.05 && isVein(angle, y, flutePhase)) {
                        GenUtil.set(level, pos, veined);
                    } else {
                        GenUtil.set(level, pos, d > r - 0.8 && y < 7 ? wood() : log());
                    }
                }
            }
        }

        int ladderDz = 0;
        for (int dz = 0; dz < 7; dz++) {
            if (dz < inner && dz + 1 >= inner) {
                ladderDz = dz;
                break;
            }
        }
        BlockState ladder = ModBlocks.ROOTWOOD_LADDER.get().defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
        int ladderBottom = entrance ? floor + 1 - y0 : 0;
        for (int y = ladderBottom; y < height - 5; y++) {
            GenUtil.set(level, pos.set(x0, y0 + y, z0 + ladderDz), ladder);
        }
        carveDoor(level, pos, x0, y0, z0, trunkRadius + 1.5);
        if (entrance) {
            carveDoor(level, pos, x0, floor + 1, z0, trunkRadius + 1.5);
        }

        double[] tierFracs = {0.52, 0.72, 0.90};
        double[] tierReach = {12.5, 10.5, 7.5};
        int[] tierBranches = {6, 5, 4};
        for (int t = 0; t < tierFracs.length; t++) {
            int by = y0 + (int) (height * tierFracs[t]);
            double offset = random.nextDouble() * Math.PI * 2.0;
            int count = tierBranches[t];
            for (int n = 0; n < count; n++) {
                double angle = offset + n * (Math.PI * 2.0 / count) + (random.nextDouble() - 0.5) * 0.4;
                bough(level, random, pos, x0, by, z0, angle, trunkRadius - 0.6, tierReach[t], t == 0);
            }
        }
        cloud(level, random, pos, x0, y0 + height + 1, z0, 7.2, 3.6);

        int roots = Mth.nextInt(random, 5, 7);
        double start = random.nextDouble() * Math.PI * 2.0;
        for (int n = 0; n < roots; n++) {
            double angle = start + n * (Math.PI * 2.0 / roots) + (random.nextDouble() - 0.5) * 0.35;
            root(level, random, pos, x0, y0, z0, angle, trunkRadius);
        }
        return true;
    }

    private static boolean isVein(double angle, int y, double phase) {
        for (int i = 0; i < 3; i++) {
            double target = phase + i * (Math.PI * 2.0 / 3.0) + y * 0.11;
            double d = Math.abs(angle - target) % (Math.PI * 2.0);
            if (d > Math.PI) {
                d = Math.PI * 2.0 - d;
            }
            if (d < 0.18) {
                return true;
            }
        }
        return false;
    }

    private static BlockState log() {
        return ModBlocks.ROOTWOOD_LOG.get().defaultBlockState();
    }

    private static BlockState wood() {
        return ModBlocks.ROOTWOOD_WOOD.get().defaultBlockState();
    }

    private static BlockState leaves(boolean flowering) {
        return (flowering ? ModBlocks.FLOWERING_ROOTWOOD_LEAVES : ModBlocks.ROOTWOOD_LEAVES).get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    private static void carveDoor(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int y, int z0, double trunkRadius) {
        for (int dz = 1; dz <= (int) trunkRadius + 2; dz++) {
            for (int dy = 0; dy < 3; dy++) {
                pos.set(x0, y + dy, z0 - dz);
                BlockState state = GenUtil.get(level, pos);
                if (state.is(BlockTags.LOGS) || state.is(ModBlocks.AMBER_RESIN_BLOCK)) {
                    GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static void bough(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos pos,
                              int x0, int y0, int z0, double angle, double rStart, double reach, boolean lowerTier) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double actualReach = Math.min(13.5, reach * (0.85 + random.nextDouble() * 0.22));
        Vec3 p0 = new Vec3(cos * (rStart - 0.5), 0.0, sin * (rStart - 0.5));
        Vec3 p1 = new Vec3(cos * actualReach * 0.55, 2.5 + random.nextDouble() * 2.0, sin * actualReach * 0.55);
        Vec3 p2 = new Vec3(cos * actualReach, 1.5 + random.nextDouble() * 2.0, sin * actualReach);
        BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState();
        for (double t = 0.0; t <= 1.0; t += 0.05) {
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            double c = t * t;
            Vec3 p = p0.scale(a).add(p1.scale(b)).add(p2.scale(c));
            double r = Mth.lerp(t, lowerTier ? 1.45 : 1.15, 0.65);
            int ir = (int) Math.ceil(r);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= r * r + 0.25) {
                            pos.set(x0 + Mth.floor(p.x) + dx, y0 + Mth.floor(p.y) + dy, z0 + Mth.floor(p.z) + dz);
                            GenUtil.setIfSoft(level, pos, dx == 0 && dz == 0 && t < 0.6 ? veined : wood());
                        }
                    }
                }
            }
        }
        if (random.nextFloat() < 0.55f) {
            Vec3 fork = p0.scale(0.36).add(p1.scale(0.48)).add(p2.scale(0.16));
            GenUtil.setIfSoft(level, pos.set(x0 + Mth.floor(fork.x), y0 + Mth.floor(fork.y) - 1, z0 + Mth.floor(fork.z)),
                    ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState());
        }
        if (lowerTier && random.nextFloat() < 0.65f) {
            Vec3 prop = p0.scale(0.16).add(p1.scale(0.48)).add(p2.scale(0.36));
            int px = x0 + Mth.floor(prop.x);
            int py = y0 + Mth.floor(prop.y) - 1;
            int pz = z0 + Mth.floor(prop.z);
            aerialRoot(level, random, pos, px, py, pz);
        }
        cloud(level, random, pos, x0 + Mth.floor(p2.x), y0 + Mth.floor(p2.y) + 1, z0 + Mth.floor(p2.z),
                4.2 + random.nextDouble() * 1.4, 2.2 + random.nextDouble() * 0.7);
        cloud(level, random, pos, x0 + Mth.floor(p1.x), y0 + Mth.floor(p1.y) + 1, z0 + Mth.floor(p1.z),
                3.2 + random.nextDouble(), 1.9);
    }

    private static void aerialRoot(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos pos, int x, int topY, int z) {
        if (random.nextFloat() < 0.35f) {
            int y = topY;
            int limit = 28;
            while (limit-- > 0 && GenUtil.isSoft(GenUtil.get(level, pos.set(x, y, z)))) {
                GenUtil.set(level, pos, wood());
                y--;
            }
            GenUtil.set(level, pos.set(x, y, z), wood());
        } else {
            int woody = Mth.nextInt(random, 2, 4);
            int y = topY;
            for (int i = 0; i < woody && GenUtil.isSoft(GenUtil.get(level, pos.set(x, y, z))); i++, y--) {
                GenUtil.set(level, pos, wood());
            }
            int curtainLen = Mth.nextInt(random, 4, 11);
            BlockState curtain = ModBlocks.ROOT_CURTAIN.get().defaultBlockState();
            for (int i = 0; i < curtainLen; i++, y--) {
                if (!GenUtil.get(level, pos.set(x, y, z)).isAir()) {
                    break;
                }
                boolean tip = i == curtainLen - 1 || !GenUtil.get(level, pos.set(x, y - 1, z)).isAir();
                GenUtil.set(level, pos.set(x, y, z), curtain.setValue(RootCurtainBlock.TIP, tip));
                if (tip) {
                    break;
                }
            }
        }
    }

    private static void cloud(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos pos,
                              int cx, int cy, int cz, double rx, double ry) {
        int irx = (int) Math.ceil(rx) + 1;
        int iry = (int) Math.ceil(ry) + 1;
        for (int dx = -irx; dx <= irx; dx++) {
            for (int dz = -irx; dz <= irx; dz++) {
                for (int dy = -iry; dy <= iry; dy++) {
                    double qx = dx / rx;
                    double qy = dy / ry;
                    double qz = dz / rx;
                    if (qx * qx + qy * qy + qz * qz + (random.nextDouble() - 0.35) * 0.38 > 1.0) {
                        continue;
                    }
                    boolean blossom = random.nextFloat() < (dy >= 0 ? 0.16f : 0.06f);
                    GenUtil.setIfSoft(level, pos.set(cx + dx, cy + dy, cz + dz), leaves(blossom));
                }
            }
        }
        int strands = Mth.nextInt(random, 2, 4);
        BlockState curtain = ModBlocks.ROOT_CURTAIN.get().defaultBlockState();
        for (int s = 0; s < strands; s++) {
            int sx = cx + Mth.nextInt(random, -(int) (rx * 0.65), (int) (rx * 0.65));
            int sz = cz + Mth.nextInt(random, -(int) (rx * 0.65), (int) (rx * 0.65));
            int sy = cy - 1;
            while (sy > cy - iry - 2 && !GenUtil.get(level, pos.set(sx, sy, sz)).isAir()) {
                sy--;
            }
            int len = Mth.nextInt(random, 3, 8);
            for (int k = 0; k < len && GenUtil.get(level, pos.set(sx, sy - k, sz)).isAir(); k++) {
                boolean tip = k == len - 1 || !GenUtil.get(level, pos.set(sx, sy - k - 1, sz)).isAir();
                GenUtil.set(level, pos.set(sx, sy - k, sz), curtain.setValue(RootCurtainBlock.TIP, tip));
                if (tip) {
                    break;
                }
            }
        }
    }

    private static void root(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos pos, int x0, int y0, int z0, double angle, double trunkRadius) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double reach = 8.5 + random.nextDouble() * 4.5;
        Vec3 p0 = new Vec3(cos * trunkRadius, 3 + random.nextInt(4), sin * trunkRadius);
        Vec3 p1 = new Vec3(cos * reach * 0.55, p0.y + 4 + random.nextInt(4), sin * reach * 0.55);
        Vec3 p2 = new Vec3(cos * reach, -3.5, sin * reach);
        BlockState moss = ModBlocks.JADE_MOSS.get().defaultBlockState();
        BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState();
        for (double t = 0.0; t <= 1.0; t += 0.03) {
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            double c = t * t;
            Vec3 p = p0.scale(a).add(p1.scale(b)).add(p2.scale(c));
            double r = 1.5 * (1.0 - t * 0.45);
            int ir = (int) Math.ceil(r);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= r * r + 0.3) {
                            pos.set(x0 + Mth.floor(p.x) + dx, y0 + Mth.floor(p.y) + dy, z0 + Mth.floor(p.z) + dz);
                            BlockState state = dy == ir && t > 0.25 && t < 0.75 && random.nextFloat() < 0.28f ? moss
                                    : (dx == 0 && dz == 0 && random.nextFloat() < 0.3f ? veined : wood());
                            GenUtil.set(level, pos, state);
                        }
                    }
                }
            }
        }
    }
}
