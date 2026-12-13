package org.hp.wuxingrealm.worldgen.feature;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class LakeTreeFeature extends Feature<NoneFeatureConfiguration> {
    public LakeTreeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        WuxingWorld.Landmark lake = world.lake(Math.floorDiv(chunk.getMiddleBlockX(), WuxingWorld.LAKE_GRID),
                Math.floorDiv(chunk.getMiddleBlockZ(), WuxingWorld.LAKE_GRID));
        if (lake == null) {
            return false;
        }
        double reach = lake.radius() + 15.0;
        double nx = Mth.clamp(lake.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        double nz = Mth.clamp(lake.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        if (lake.distance(nx, nz) > reach) {
            return false;
        }
        Tree tree = new Tree(world, lake);
        tree.draw(level, chunk);
        return true;
    }

    private record Tube(double x0, double y0, double z0, double x1, double y1, double z1, double x2, double y2, double z2,
                        double r0, double r1, boolean veined, boolean mossy) {
        double[] at(double t) {
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            double c = t * t;
            return new double[]{x0 * a + x1 * b + x2 * c, y0 * a + y1 * b + y2 * c, z0 * a + z1 * b + z2 * c, Mth.lerp(t, r0, r1)};
        }

        double length() {
            return Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0))
                    + Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1) + (z2 - z1) * (z2 - z1));
        }
    }

    private record Blob(double x, double y, double z, double rx, double ry, int glowType) {
    }

    private record Strand(int x, int z, int top, int length) {
    }

    private record Door(double angle, int bottom, int top) {
    }

    private record Node(int x, int y, int z) {
    }

    private static final class Tree {
        private static final double STEP_ANGLE = Math.PI * 2.0 / 16.0;
        private final long seed;
        private final double cx;
        private final double cz;
        private final int base;
        private final int height;
        private final double flutePhase;
        private final List<Door> doors = new ArrayList<>();
        private final List<Tube> branches = new ArrayList<>();
        private final List<Tube> roots = new ArrayList<>();
        private final List<Blob> blobs = new ArrayList<>();
        private final List<Strand> strands = new ArrayList<>();
        private final List<Node> amberNodes = new ArrayList<>();

        Tree(WuxingWorld world, WuxingWorld.Landmark lake) {
            seed = world.landmarkSeed(lake);
            RandomSource random = RandomSource.create(seed);
            cx = lake.x();
            cz = lake.z();
            base = Mth.floor(world.column(Mth.floor(cx), Mth.floor(cz)).surface) + 1;
            height = (int) lake.height();
            flutePhase = random.nextDouble() * Math.PI * 2.0;
            double groundDoor = random.nextDouble() * Math.PI * 2.0;
            doors.add(new Door(groundDoor, 0, 3));
            doors.add(new Door(groundDoor + Math.PI, 0, 3));

            int rootCount = Mth.nextInt(random, 11, 14);
            double start = random.nextDouble() * Math.PI * 2.0;
            for (int n = 0; n < rootCount; n++) {
                double angle = start + n * (Math.PI * 2.0 / rootCount) + (random.nextDouble() - 0.5) * 0.22;
                boolean bridge = n % 3 == 0 && n / 3 < 4;
                int h0 = Mth.nextInt(random, 6, 16);
                if (bridge) {
                    int step = Math.floorMod((int) Math.round(angle / STEP_ANGLE), 16);
                    int stair = step < 8 ? step + 16 : step;
                    angle = step * STEP_ANGLE;
                    h0 = stair - 2;
                }
                double r0 = radius(h0) + 0.5;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double end = bridge ? lake.radius() + 3.5 + random.nextDouble() * 3.0 : lake.radius() * (0.42 + random.nextDouble() * 0.36);
                double endY;
                if (bridge) {
                    endY = Math.floor(world.column(Mth.floor(cx + cos * end), Mth.floor(cz + sin * end)).surface) - 1.0;
                    doors.add(new Door(angle, h0 + 3, h0 + 5));
                } else {
                    endY = 55.0;
                }
                double mid = r0 + (end - r0) * 0.45;
                double peakY = base + h0 + 5.0 + random.nextDouble() * 3.5;
                Tube rootTube = new Tube(cx + cos * r0, base + h0, cz + sin * r0,
                        cx + cos * mid, peakY, cz + sin * mid,
                        cx + cos * end, endY, cz + sin * end, bridge ? 2.15 : 1.75, bridge ? 1.45 : 0.95, bridge, bridge);
                roots.add(rootTube);
                if (bridge) {
                    double[] crest = rootTube.at(0.42);
                    amberNodes.add(new Node(Mth.floor(crest[0]), Mth.floor(crest[1] - crest[3]) - 1, Mth.floor(crest[2])));
                    strands.add(new Strand(Mth.floor(crest[0]) + 1, Mth.floor(crest[2]), Mth.floor(crest[1]), Mth.nextInt(random, 3, 6)));
                }
            }

            double[] tiers = {0.40, 0.56, 0.72, 0.88};
            double[] reaches = {25.0, 21.5, 16.5, 11.0};
            int[] counts = {6, 6, 5, 4};
            for (int t = 0; t < tiers.length; t++) {
                double offset = random.nextDouble() * Math.PI * 2.0;
                int y = (int) (height * tiers[t]);
                for (int n = 0; n < counts[t]; n++) {
                    double angle = offset + n * (Math.PI * 2.0 / counts[t]) + (random.nextDouble() - 0.5) * 0.45;
                    double len = reaches[t] * (0.82 + random.nextDouble() * 0.24);
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);
                    double r0 = radius(y) - 1.0;
                    double rise = 4.0 + random.nextDouble() * 3.5;
                    double tipY = base + y + 2.5 + random.nextDouble() * 3.0;
                    Tube bough = new Tube(cx + cos * r0, base + y, cz + sin * r0,
                            cx + cos * len * 0.55, base + y + rise, cz + sin * len * 0.55,
                            cx + cos * len, tipY, cz + sin * len, t == 0 ? 2.0 : 1.55, 0.85, n % 2 == 0, false);
                    branches.add(bough);
                    if (n % 2 == 0) {
                        double[] fork = bough.at(0.32);
                        amberNodes.add(new Node(Mth.floor(fork[0]), Mth.floor(fork[1] - fork[3]), Mth.floor(fork[2])));
                    }
                    double rx = 5.2 + random.nextDouble() * 2.2;
                    int glow = random.nextFloat() < 0.5f ? (random.nextBoolean() ? 1 : 2) : 0;
                    blobs.add(new Blob(cx + cos * len, tipY + 1.2, cz + sin * len, rx, 2.6 + random.nextDouble(), glow));
                    blobs.add(new Blob(cx + cos * len * 0.58, base + y + rise + 1.2, cz + sin * len * 0.58, rx - 1.4, 2.3, random.nextFloat() < 0.25f ? 2 : 0));
                }
            }
            blobs.add(new Blob(cx, base + height + 3.0, cz, 10.0, 5.2, 2));

            for (Blob blob : blobs) {
                int count = Mth.nextInt(random, 4, 7);
                for (int n = 0; n < count; n++) {
                    double a = random.nextDouble() * Math.PI * 2.0;
                    double d = random.nextDouble() * blob.rx() * 0.78;
                    strands.add(new Strand(Mth.floor(blob.x() + Math.cos(a) * d), Mth.floor(blob.z() + Math.sin(a) * d),
                            Mth.floor(blob.y()), Mth.nextInt(random, 5, 16)));
                }
            }
        }

        private double radius(int rel) {
            if (rel < 0) {
                return 9.8;
            }
            if (rel < 8) {
                return 9.8 - rel * 0.36;
            }
            return 6.9 - (rel - 8.0) / Math.max(1.0, height - 8.0) * 2.2;
        }

        void draw(WorldGenLevel level, ChunkPos chunk) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            trunk(level, chunk, pos);
            for (Tube tube : branches) {
                tube(level, chunk, pos, tube);
            }
            for (Tube tube : roots) {
                tube(level, chunk, pos, tube);
            }
            for (Blob blob : blobs) {
                blob(level, chunk, pos, blob);
            }
            for (Node node : amberNodes) {
                if (inside(chunk, node.x(), node.z())) {
                    GenUtil.setIfSoft(level, pos.set(node.x(), node.y(), node.z()), ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState());
                }
            }
            for (Strand strand : strands) {
                strand(level, chunk, pos, strand);
            }
        }

        private void trunk(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState log = ModBlocks.ROOTWOOD_LOG.get().defaultBlockState();
            BlockState bark = ModBlocks.ROOTWOOD_WOOD.get().defaultBlockState();
            BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            BlockState plank = ModBlocks.ROOTWOOD_PLANKS.get().defaultBlockState();
            BlockState amber = ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState();
            int platform = height - 6;
            for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
                for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                    double dx = x + 0.5 - cx;
                    double dz = z + 0.5 - cz;
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > 12.0) {
                        continue;
                    }
                    double angle = Math.atan2(dz, dx);
                    for (int rel = -8; rel <= height; rel++) {
                        double r = radius(rel) * (rel < 14 ? 1.0 + 0.14 * Math.cos(5.0 * angle + flutePhase) * (1.0 - Math.max(0, rel) / 14.0) : 1.0);
                        if (d > r) {
                            continue;
                        }
                        pos.set(x, base + rel, z);
                        double inner = r - 2.2;
                        boolean hollow = rel >= 0 && d < inner;
                        if (hollow) {
                            if (rel == platform && !stairOpening(angle, rel)) {
                                GenUtil.set(level, pos, d < 1.6 ? veined : plank);
                            } else if (rel == platform + 1 && d < 0.9) {
                                GenUtil.set(level, pos, veined);
                            } else if (rel == platform + 2 && d < 0.9) {
                                GenUtil.set(level, pos, amber);
                            } else if (rel < platform && isStair(d, inner, angle, rel)) {
                                GenUtil.set(level, pos, plank);
                            } else {
                                GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                            }
                            continue;
                        }
                        if (rel >= 0 && (isDoor(dx, dz, d, rel) || isWindow(angle, rel, platform))) {
                            GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                            continue;
                        }
                        if (rel > 2 && rel < platform - 1 && rel % 8 == 3 && d < inner + 0.95 && angleDiff(angle, (rel - 2) * STEP_ANGLE) < 0.22) {
                            GenUtil.set(level, pos, amber);
                            continue;
                        }
                        boolean spiralVein = rel >= -1 && d > r - 1.15 && isSpiralVein(angle, rel);
                        if (spiralVein) {
                            GenUtil.set(level, pos, veined);
                        } else {
                            GenUtil.set(level, pos, d > r - 1.0 && rel < 12 ? bark : log);
                        }
                    }
                }
            }
        }

        private boolean isSpiralVein(double angle, int rel) {
            for (int i = 0; i < 5; i++) {
                double target = flutePhase + i * (Math.PI * 2.0 / 5.0) + rel * 0.085;
                if (angleDiff(angle, target) < 0.13) {
                    return true;
                }
            }
            return false;
        }

        private boolean isStair(double d, double inner, double angle, int rel) {
            if (d < inner - 2.2) {
                return false;
            }
            double stair = rel * STEP_ANGLE;
            return angleDiff(angle, stair) < 0.36;
        }

        private boolean stairOpening(double angle, int rel) {
            return angleDiff(angle, (rel - 1) * STEP_ANGLE) < 0.7;
        }

        private boolean isDoor(double dx, double dz, double d, int rel) {
            for (Door door : doors) {
                if (rel < door.bottom() || rel > door.top()) {
                    continue;
                }
                double ux = Math.cos(door.angle());
                double uz = Math.sin(door.angle());
                double along = dx * ux + dz * uz;
                double side = Math.abs(-dx * uz + dz * ux);
                if (along > 0 && side < 1.35 && d > 1.0) {
                    return true;
                }
            }
            return false;
        }

        private boolean isWindow(double angle, int rel, int platform) {
            if (rel < platform + 1 || rel > platform + 3) {
                return false;
            }
            for (int i = 0; i < 4; i++) {
                if (angleDiff(angle, flutePhase + i * Math.PI * 0.5) < 0.24) {
                    return true;
                }
            }
            return false;
        }

        private static double angleDiff(double a, double b) {
            double d = Math.abs(a - b) % (Math.PI * 2.0);
            return d > Math.PI ? Math.PI * 2.0 - d : d;
        }

        private void tube(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos, Tube tube) {
            BlockState bark = ModBlocks.ROOTWOOD_WOOD.get().defaultBlockState();
            BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState();
            BlockState moss = ModBlocks.JADE_MOSS.get().defaultBlockState();
            int steps = Math.max(8, (int) (tube.length() / 0.35));
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                double[] p = tube.at(t);
                double r = p[3];
                int ir = (int) Math.ceil(r);
                int bx = Mth.floor(p[0]);
                int bz = Mth.floor(p[2]);
                if (bx + ir < chunk.getMinBlockX() || bx - ir > chunk.getMaxBlockX() || bz + ir < chunk.getMinBlockZ() || bz - ir > chunk.getMaxBlockZ()) {
                    continue;
                }
                int by = Mth.floor(p[1]);
                for (int dx = -ir; dx <= ir; dx++) {
                    for (int dy = -ir; dy <= ir; dy++) {
                        for (int dz = -ir; dz <= ir; dz++) {
                            double d2 = dx * dx + dy * dy + dz * dz;
                            if (d2 > r * r + 0.3) {
                                continue;
                            }
                            int x = bx + dx;
                            int y = by + dy;
                            int z = bz + dz;
                            if (!inside(chunk, x, z)) {
                                continue;
                            }
                            BlockState chosen = bark;
                            if (tube.mossy() && dy >= ir - 1 && t > 0.18 && t < 0.85 && noise(x + 31, y, z - 53) < 0.32) {
                                chosen = moss;
                            } else if (tube.veined() && dx == 0 && dz == 0 && i % 2 == 0) {
                                chosen = veined;
                            }
                            GenUtil.set(level, pos.set(x, y, z), chosen);
                        }
                    }
                }
            }
        }

        private void blob(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos, Blob blob) {
            int minX = Math.max(chunk.getMinBlockX(), Mth.floor(blob.x() - blob.rx() - 1));
            int maxX = Math.min(chunk.getMaxBlockX(), Mth.floor(blob.x() + blob.rx() + 1));
            int minZ = Math.max(chunk.getMinBlockZ(), Mth.floor(blob.z() - blob.rx() - 1));
            int maxZ = Math.min(chunk.getMaxBlockZ(), Mth.floor(blob.z() + blob.rx() + 1));
            int minY = Mth.floor(blob.y() - blob.ry() - 1);
            int maxY = Mth.floor(blob.y() + blob.ry() + 1);
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int y = minY; y <= maxY; y++) {
                        double qx = (x + 0.5 - blob.x()) / blob.rx();
                        double qy = (y + 0.5 - blob.y()) / blob.ry();
                        double qz = (z + 0.5 - blob.z()) / blob.rx();
                        double shell = qx * qx + qy * qy + qz * qz;
                        if (shell + noise(x, y, z) * 0.45 > 1.0) {
                            continue;
                        }
                        double blossomChance = qy > 0.15 || shell > 0.55 ? 0.18 : 0.06;
                        boolean flowering = noise(x + 911, y, z - 377) < blossomChance;
                        GenUtil.setIfSoft(level, pos.set(x, y, z), (flowering ? ModBlocks.FLOWERING_ROOTWOOD_LEAVES : ModBlocks.ROOTWOOD_LEAVES).get()
                                .defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                    }
                }
            }
            int lx = Mth.floor(blob.x());
            int lz = Mth.floor(blob.z());
            if (blob.glowType() > 0 && inside(chunk, lx, lz)) {
                BlockState glowBlock = (blob.glowType() == 2 ? ModBlocks.AMBER_RESIN_BLOCK : ModBlocks.SPORE_LAMP).get().defaultBlockState();
                GenUtil.set(level, pos.set(lx, Mth.floor(blob.y() - blob.ry()) + 1, lz), glowBlock);
            }
        }

        private void strand(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos, Strand strand) {
            if (!inside(chunk, strand.x(), strand.z())) {
                return;
            }
            int y = strand.top();
            boolean solid = false;
            for (int i = 0; i < 12; i++, y--) {
                BlockState here = level.getBlockState(pos.set(strand.x(), y, strand.z()));
                if (!here.isAir()) {
                    solid = true;
                } else if (solid) {
                    break;
                }
            }
            if (!solid) {
                return;
            }
            BlockState curtain = ModBlocks.ROOT_CURTAIN.get().defaultBlockState();
            int placed = 0;
            for (; placed < strand.length(); placed++, y--) {
                BlockState below = level.getBlockState(pos.set(strand.x(), y - 1, strand.z()));
                BlockState here = level.getBlockState(pos.set(strand.x(), y, strand.z()));
                if (!here.isAir()) {
                    break;
                }
                boolean tip = placed == strand.length() - 1 || !below.isAir();
                GenUtil.set(level, pos, curtain.setValue(RootCurtainBlock.TIP, tip));
                if (tip) {
                    break;
                }
            }
        }

        private double noise(int x, int y, int z) {
            long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
            h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
            h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
            h ^= h >>> 31;
            return (h >>> 11) * 0x1.0p-53;
        }

        private static boolean inside(ChunkPos chunk, int x, int z) {
            return x >= chunk.getMinBlockX() && x <= chunk.getMaxBlockX() && z >= chunk.getMinBlockZ() && z <= chunk.getMaxBlockZ();
        }
    }
}
