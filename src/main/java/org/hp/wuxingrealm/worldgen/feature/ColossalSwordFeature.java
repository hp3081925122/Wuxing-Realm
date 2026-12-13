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
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.block.BrokenBladeBlock;
import org.hp.wuxingrealm.block.RustStalactiteBlock;
import org.hp.wuxingrealm.block.VerdigrisLichenBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class ColossalSwordFeature extends Feature<NoneFeatureConfiguration> {
    public ColossalSwordFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        WuxingWorld.Landmark shrine = world.swordShrine(
                Math.floorDiv(chunk.getMiddleBlockX(), WuxingWorld.SWORD_SHRINE_GRID),
                Math.floorDiv(chunk.getMiddleBlockZ(), WuxingWorld.SWORD_SHRINE_GRID));
        if (shrine == null) {
            return false;
        }
        double reach = shrine.radius() + 8.0;
        double nx = Mth.clamp(shrine.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        double nz = Mth.clamp(shrine.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        if (shrine.distance(nx, nz) > reach) {
            return false;
        }
        Shrine model = new Shrine(world, shrine);
        model.draw(level, chunk);
        return true;
    }

    private record Notch(int side, int relY, int radius) {
    }

    private record Anchor(int x, int y, int z, int height) {
    }

    private record Curve(double x0, double y0, double z0, double x1, double y1, double z1, double x2, double y2, double z2) {
        double[] at(double t) {
            double a = (1.0 - t) * (1.0 - t);
            double b = 2.0 * (1.0 - t) * t;
            double c = t * t;
            return new double[]{x0 * a + x1 * b + x2 * c, y0 * a + y1 * b + y2 * c, z0 * a + z1 * b + z2 * c};
        }

        double length() {
            return Math.hypot(Math.hypot(x1 - x0, y1 - y0), z1 - z0) + Math.hypot(Math.hypot(x2 - x1, y2 - y1), z2 - z1);
        }
    }

    private record ShockFin(double angle, double startR, double len, double height) {
    }

    private record TributeSword(double x, double y, double z, double dirX, double dirY, double dirZ, double sideX, double sideZ, int len, boolean broken) {
    }

    private record HangingCage(int x, int ceilY, int z, int chainLen) {
    }

    private static final class Shrine {
        private final WuxingWorld world;
        private final long seed;
        private final int cx;
        private final int cz;
        private final int base;
        private final int floorY;
        private final int tipY;
        private final int cavernExitY;
        private final int bladeH;
        private final boolean alongX;
        private final List<Notch> notches = new ArrayList<>();
        private final List<Anchor> anchors = new ArrayList<>();
        private final List<Curve> chains = new ArrayList<>();
        private final List<ShockFin> fins = new ArrayList<>();
        private final List<TributeSword> tributes = new ArrayList<>();
        private final List<Curve> underChains = new ArrayList<>();
        private final List<ShockFin> underShards = new ArrayList<>();
        private final List<HangingCage> underCages = new ArrayList<>();

        Shrine(WuxingWorld world, WuxingWorld.Landmark shrine) {
            this.world = world;
            seed = world.landmarkSeed(shrine);
            RandomSource random = RandomSource.create(seed);
            cx = Mth.floor(shrine.x());
            cz = Mth.floor(shrine.z());
            WuxingWorld.Column centerCol = world.column(cx, cz);
            base = Mth.floor(centerCol.surface);
            floorY = Mth.floor(centerCol.floor);
            cavernExitY = Mth.floor(centerCol.ceil) - 2;
            tipY = floorY - 6;
            bladeH = Mth.clamp((int) shrine.height() - 22, 66, 86);
            alongX = random.nextBoolean();

            int notchCount = Mth.nextInt(random, 2, 3);
            for (int n = 0; n < notchCount; n++) {
                int side = random.nextBoolean() ? 1 : -1;
                int ry = Mth.nextInt(random, 14, bladeH - 12);
                notches.add(new Notch(side, ry, Mth.nextInt(random, 3, 5)));
            }

            double baseAngle = alongX ? Math.PI * 0.22 : Math.PI * 0.28;
            double[] offsets = {baseAngle, Math.PI - baseAngle, Math.PI + baseAngle, Math.PI * 2.0 - baseAngle};
            for (int k = 0; k < 4; k++) {
                double a = offsets[k] + (random.nextDouble() - 0.5) * 0.14;
                double dist = shrine.radius() - 6.0 + random.nextDouble() * 3.0;
                int ax = cx + Mth.floor(Math.cos(a) * dist);
                int az = cz + Mth.floor(Math.sin(a) * dist);
                int ay = Mth.floor(world.column(ax, az).surface);
                int ah = Mth.nextInt(random, 9, 13);
                anchors.add(new Anchor(ax, ay, az, ah));

                int wingSign = (k == 0 || k == 3) ? 1 : -1;
                int wingSpan = 13;
                double sx = alongX ? cx + wingSign * wingSpan : cx + (k < 2 ? 2 : -2);
                double sz = alongX ? cz + (k < 2 ? 2 : -2) : cz + wingSign * wingSpan;
                double sy = base + bladeH + 3.0;
                double ex = ax;
                double ez = az;
                double ey = ay + ah - 1.0;
                double mx = (sx + ex) * 0.5;
                double mz = (sz + ez) * 0.5;
                double my = (sy + ey) * 0.5 - 9.0 - random.nextDouble() * 4.0;
                chains.add(new Curve(sx, sy, sz, mx, my, mz, ex, ey, ez));
            }

            int finCount = 12;
            double finStart = random.nextDouble() * Math.PI * 2.0;
            for (int n = 0; n < finCount; n++) {
                double a = finStart + n * (Math.PI * 2.0 / finCount) + (random.nextDouble() - 0.5) * 0.2;
                fins.add(new ShockFin(a, 10.5 + random.nextDouble() * 2.5, 8.0 + random.nextDouble() * 5.0, 4.5 + random.nextDouble() * 4.5));
            }

            int tribCount = Mth.nextInt(random, 8, 11);
            double tribStart = random.nextDouble() * Math.PI * 2.0;
            for (int n = 0; n < tribCount; n++) {
                double a = tribStart + n * (Math.PI * 2.0 / tribCount) + (random.nextDouble() - 0.5) * 0.3;
                double dist = 17.0 + random.nextDouble() * (shrine.radius() - 21.0);
                double tx = cx + Math.cos(a) * dist;
                double tz = cz + Math.sin(a) * dist;
                double ty = Math.floor(world.column(Mth.floor(tx), Mth.floor(tz)).surface);
                double tilt = 0.28 + random.nextDouble() * 0.22;
                double dx = Math.cos(a) * Math.sin(tilt);
                double dz = Math.sin(a) * Math.sin(tilt);
                double dy = Math.cos(tilt);
                double sx = -Math.sin(a);
                double sz = Math.cos(a);
                tributes.add(new TributeSword(tx, ty - 2.0, tz, dx, dy, dz, sx, sz, Mth.nextInt(random, 9, 15), random.nextFloat() < 0.45f));
            }

            RandomSource underRand = RandomSource.create(seed ^ 0x5A17C9E3L);
            for (int k = 0; k < 6; k++) {
                double a = k * (Math.PI / 3.0) + (underRand.nextDouble() - 0.5) * 0.25;
                double dist = 18.0 + underRand.nextDouble() * 7.0;
                int ax = cx + Mth.floor(Math.cos(a) * dist);
                int az = cz + Mth.floor(Math.sin(a) * dist);
                int ceilY = Math.min(WuxingWorld.SEAL_BOTTOM - 2, Mth.floor(world.column(ax, az).ceil) + 1);
                double sx = cx + Math.cos(a) * 5.5;
                double sz = cz + Math.sin(a) * 5.5;
                double sy = Mth.clamp(floorY + 20 + underRand.nextInt(12), floorY + 14, ceilY - 4);
                double mx = (sx + ax) * 0.5;
                double mz = (sz + az) * 0.5;
                double my = Math.min(sy, ceilY) - 5.0 - underRand.nextDouble() * 4.0;
                underChains.add(new Curve(sx, sy, sz, mx, my, mz, ax, ceilY, az));
            }

            double shardStart = underRand.nextDouble() * Math.PI * 2.0;
            for (int n = 0; n < 8; n++) {
                double a = shardStart + n * (Math.PI * 2.0 / 8.0) + (underRand.nextDouble() - 0.5) * 0.22;
                underShards.add(new ShockFin(a, 11.5 + underRand.nextDouble() * 2.0, 5.5 + underRand.nextDouble() * 3.5, 4.0 + underRand.nextDouble() * 4.0));
            }

            double cageStart = underRand.nextDouble() * Math.PI * 2.0;
            for (int c = 0; c < 4; c++) {
                double a = cageStart + c * (Math.PI * 0.5) + (underRand.nextDouble() - 0.5) * 0.28;
                double dist = 12.0 + underRand.nextDouble() * 5.5;
                int kx = cx + Mth.floor(Math.cos(a) * dist);
                int kz = cz + Mth.floor(Math.sin(a) * dist);
                int kCeil = Math.min(WuxingWorld.SEAL_BOTTOM - 2, Mth.floor(world.column(kx, kz).ceil));
                int maxLen = Math.max(5, (kCeil - floorY) - 10);
                int len = Mth.clamp(Mth.nextInt(underRand, 6, 13), 5, maxLen);
                if (kCeil - len - 5 > floorY + 4) {
                    underCages.add(new HangingCage(kx, kCeil, kz, len));
                }
            }
        }

        void draw(WorldGenLevel level, ChunkPos chunk) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            drawShockFins(level, chunk, pos);
            drawTributes(level, chunk, pos);
            drawAnchors(level, chunk, pos);
            drawChains(level, chunk, pos);
            drawUndergroundTomb(level, chunk, pos);
            drawUndergroundChainsAndCages(level, chunk, pos);
            drawMainSword(level, chunk, pos);
        }

        private void drawUndergroundTomb(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            int maxR = 20;
            if (cx + maxR < chunk.getMinBlockX() || cx - maxR > chunk.getMaxBlockX()
                    || cz + maxR < chunk.getMinBlockZ() || cz - maxR > chunk.getMaxBlockZ()) {
                return;
            }
            BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
            BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
            BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
            BlockState ochre = ModBlocks.OXIDIZED_OCHRE_ROCK.get().defaultBlockState();
            BlockState mire = ModBlocks.RUST_MIRE.get().defaultBlockState();
            BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
            BlockState rustIron = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
            BlockState water = Blocks.WATER.defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();
            BlockState lichen = ModBlocks.VERDIGRIS_LICHEN.get().defaultBlockState().setValue(VerdigrisLichenBlock.HANGING, false);
            Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

            for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
                for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                    double r = Math.hypot(x - cx, z - cz);
                    if (r > 17.8) {
                        continue;
                    }
                    double warpR = r + (hash01(x, 71, z) - 0.5) * 1.6;
                    if (warpR > 16.8) {
                        continue;
                    }
                    int colFloor = Mth.floor(world.column(x, z).floor);
                    int baseBot = Math.min(colFloor - 3, floorY - 4);
                    double h = hash01(x, floorY, z);

                    if (warpR <= 5.4) {
                        for (int y = baseBot; y <= floorY; y++) {
                            pos.set(x, y, z);
                            BlockState top = h < 0.22 ? patina : (h < 0.62 ? verdigris : slag);
                            GenUtil.set(level, pos, y == floorY ? top : (y >= floorY - 2 ? slag : rammed));
                        }
                        for (int y = floorY + 1; y <= floorY + 7; y++) {
                            GenUtil.set(level, pos.set(x, y, z), air);
                        }
                        if (warpR >= 3.4 && h > 0.84) {
                            BlockState relic = ModBlocks.CORRODED_RELIC.get().defaultBlockState()
                                    .setValue(BrokenBladeBlock.FACING, dirs[(int) (h * 23) & 3]);
                            GenUtil.set(level, pos.set(x, floorY + 1, z), relic);
                        }
                    } else if (warpR <= 12.5) {
                        int bedTop = warpR < 10.8 && h < 0.68 ? floorY - 2 : floorY - 1;
                        for (int y = baseBot; y <= bedTop; y++) {
                            pos.set(x, y, z);
                            BlockState bed = h < 0.26 ? patina : (h < 0.70 ? verdigris : slag);
                            GenUtil.set(level, pos, y == bedTop ? bed : (y >= floorY - 3 ? ochre : rammed));
                        }
                        for (int y = bedTop + 1; y <= floorY; y++) {
                            GenUtil.set(level, pos.set(x, y, z), water);
                        }
                        for (int y = floorY + 1; y <= floorY + 6; y++) {
                            GenUtil.set(level, pos.set(x, y, z), air);
                        }
                    } else {
                        int rimTop = warpR <= 14.5 ? (h < 0.45 ? floorY + 1 : floorY) : Math.max(floorY, colFloor);
                        for (int y = baseBot; y <= rimTop; y++) {
                            pos.set(x, y, z);
                            BlockState surf = warpR <= 14.2
                                    ? (h < 0.35 ? verdigris : (h < 0.72 ? slag : ochre))
                                    : (h < 0.45 ? mire : (h < 0.78 ? ochre : verdigris));
                            GenUtil.set(level, pos, y == rimTop ? surf : (y >= rimTop - 2 ? ochre : rammed));
                        }
                        for (int y = rimTop + 1; y <= rimTop + 4; y++) {
                            if (y < WuxingWorld.SEAL_BOTTOM - 4) {
                                GenUtil.set(level, pos.set(x, y, z), air);
                            }
                        }
                        if (h > 0.88) {
                            BlockState relic = ModBlocks.CORRODED_RELIC.get().defaultBlockState()
                                    .setValue(BrokenBladeBlock.FACING, dirs[(int) (h * 31) & 3]);
                            GenUtil.set(level, pos.set(x, rimTop + 1, z), relic);
                        } else if (h < 0.14) {
                            GenUtil.set(level, pos.set(x, rimTop + 1, z), lichen);
                        }
                    }
                }
            }

            for (ShockFin shard : underShards) {
                double cos = Math.cos(shard.angle());
                double sin = Math.sin(shard.angle());
                int steps = (int) (shard.len() * 2.4);
                for (int s = 0; s <= steps; s++) {
                    double t = s / (double) steps;
                    double dist = shard.startR() + t * shard.len();
                    double fx = cx + cos * dist;
                    double fz = cz + sin * dist;
                    int bx = Mth.floor(fx);
                    int bz = Mth.floor(fz);
                    if (bx + 2 < chunk.getMinBlockX() || bx - 2 > chunk.getMaxBlockX()
                            || bz + 2 < chunk.getMinBlockZ() || bz - 2 > chunk.getMaxBlockZ()) {
                        continue;
                    }
                    int topH = (int) Math.round(shard.height() * Math.sin(Math.pow(t, 0.72) * Math.PI));
                    for (int y = -2; y <= topH; y++) {
                        int halfW = y >= topH - 1 ? 0 : 1;
                        for (int w = -halfW; w <= halfW; w++) {
                            int wx = Mth.floor(fx - sin * w);
                            int wz = Mth.floor(fz + cos * w);
                            if (inside(chunk, wx, wz)) {
                                pos.set(wx, floorY + y, wz);
                                double sh = hash01(wx, floorY + y, wz);
                                BlockState state = y == topH && sh < 0.28 ? patina
                                        : (y >= topH - 1 ? verdigris : (sh < 0.5 ? rustIron : slag));
                                GenUtil.set(level, pos, state);
                            }
                        }
                    }
                }
            }
        }

        private void drawUndergroundChainsAndCages(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
            BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
            BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
            BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
            BlockState chainY = ModBlocks.CORRODED_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
            BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);

            for (Curve curve : underChains) {
                int steps = Math.max(20, (int) (curve.length() * 2.2));
                for (int s = 0; s <= steps; s++) {
                    double t = s / (double) steps;
                    double[] p = curve.at(t);
                    int bx = Mth.floor(p[0]);
                    int by = Mth.floor(p[1]);
                    int bz = Mth.floor(p[2]);
                    if (!inside(chunk, bx, bz) || by >= WuxingWorld.SEAL_BOTTOM || by <= floorY + 2) {
                        continue;
                    }
                    pos.set(bx, by, bz);
                    BlockState link = (s % 6 == 0) ? verdigris : ((s % 3 == 0) ? rust : slag);
                    GenUtil.set(level, pos, link);
                    if (s % 7 == 3 && t > 0.15 && t < 0.85) {
                        int drop = 2 + (s % 4);
                        for (int k = 1; k <= drop; k++) {
                            if (by - k > floorY + 3) {
                                GenUtil.setIfSoft(level, pos.set(bx, by - k, bz), chainY);
                            }
                        }
                    }
                }
            }

            for (HangingCage cage : underCages) {
                if (cage.x() + 2 < chunk.getMinBlockX() || cage.x() - 2 > chunk.getMaxBlockX()
                        || cage.z() + 2 < chunk.getMinBlockZ() || cage.z() - 2 > chunk.getMaxBlockZ()) {
                    continue;
                }
                if (inside(chunk, cage.x(), cage.z())) {
                    GenUtil.set(level, pos.set(cage.x(), cage.ceilY() + 1, cage.z()), slag);
                    for (int k = 0; k < cage.chainLen(); k++) {
                        int cy = cage.ceilY() - k;
                        if (cy < WuxingWorld.SEAL_BOTTOM) {
                            GenUtil.set(level, pos.set(cage.x(), cy, cage.z()), chainY);
                        }
                    }
                }
                int topY = cage.ceilY() - cage.chainLen();
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        int bx = cage.x() + dx;
                        int bz = cage.z() + dz;
                        if (!inside(chunk, bx, bz)) {
                            continue;
                        }
                        int manhattan = Math.abs(dx) + Math.abs(dz);
                        if (manhattan <= 1) {
                            GenUtil.set(level, pos.set(bx, topY, bz), manhattan == 0 ? rust : slag);
                            GenUtil.set(level, pos.set(bx, topY - 3, bz), manhattan == 0 ? slag : verdigris);
                        }
                        if (dx == 0 && dz == 0) {
                            GenUtil.set(level, pos.set(bx, topY - 1, bz), patina);
                            GenUtil.set(level, pos.set(bx, topY - 2, bz), patina);
                            GenUtil.setIfSoft(level, pos.set(bx, topY - 4, bz), spikeDown);
                        } else if (manhattan == 2 || (manhattan == 1 && hash01(bx, topY - 1, bz) < 0.65)) {
                            GenUtil.set(level, pos.set(bx, topY - 1, bz), chainY);
                            if (hash01(bx, topY - 2, bz) < 0.78) {
                                GenUtil.set(level, pos.set(bx, topY - 2, bz), chainY);
                            }
                        }
                    }
                }
            }
        }

        private void drawMainSword(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            int maxSpan = 18;
            if (cx + maxSpan < chunk.getMinBlockX() || cx - maxSpan > chunk.getMaxBlockX()
                    || cz + maxSpan < chunk.getMinBlockZ() || cz - maxSpan > chunk.getMaxBlockZ()) {
                return;
            }
            BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
            BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
            BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
            BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
            BlockState core = ModBlocks.LODESTONE_CORE.get().defaultBlockState();
            BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
            BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
            BlockState ochre = ModBlocks.OXIDIZED_OCHRE_ROCK.get().defaultBlockState();
            BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
            BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
            BlockState magnetY = ModBlocks.MAGNET_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            Direction ladderFacing = alongX ? Direction.NORTH : Direction.WEST;
            BlockState ladder = ModBlocks.IRON_RUNG_LADDER.get().defaultBlockState().setValue(LadderBlock.FACING, ladderFacing);

            int guardBase = base + bladeH;
            int hiltTop = guardBase + 18;
            int pommelCy = hiltTop + 6;

            for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
                for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                    int i = alongX ? (x - cx) : (z - cz);
                    int j = alongX ? (z - cz) : (x - cx);
                    int ai = Math.abs(i);
                    int aj = Math.abs(j);

                    if (ai <= 9 && aj <= 4) {
                        for (int y = tipY; y < guardBase; y++) {
                            boolean isUnder = y < WuxingWorld.SEAL_BOTTOM;
                            double taper;
                            if (y < floorY) {
                                taper = ((y - tipY + 1.0) / 6.0) * 0.66;
                            } else if (y < floorY + 14) {
                                taper = 0.66 + 0.34 * ((y - floorY) / 14.0);
                            } else {
                                taper = 1.0;
                            }
                            int maxI = y >= floorY ? Math.max(5, (int) Math.round(8.0 * taper)) : Math.max(0, (int) Math.round(8.0 * taper));
                            if (ai > maxI) {
                                continue;
                            }
                            int maxJ = bladeHalfThick(ai, maxI);
                            if (aj > maxJ) {
                                continue;
                            }
                            int rel = y - base;
                            int notchDist = notchDist(i, rel);
                            if (notchDist < 0) {
                                continue;
                            }
                            pos.set(x, y, z);
                            boolean hollowZone = y >= floorY + 1 && y <= guardBase + 2 && ai <= 2 && aj <= 1;
                            if (hollowZone) {
                                if (i == 0 && j == 1) {
                                    GenUtil.set(level, pos, ladder);
                                } else if (Math.floorMod(y - floorY, 12) == 0 && i == (Math.floorMod(y - floorY, 24) == 0 ? -2 : 2) && j == 0) {
                                    GenUtil.set(level, pos, isUnder ? patina : gilded);
                                } else if (Math.floorMod(y - floorY, 12) == 0 && ai >= 1 && j == -1 && y > floorY + 5) {
                                    GenUtil.set(level, pos, isUnder ? slag : forged);
                                } else {
                                    GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                                }
                                continue;
                            }
                            if (y == floorY && ai <= 2 && aj <= 1) {
                                GenUtil.set(level, pos, (i == 0 && j == 0) ? patina : verdigris);
                                continue;
                            }
                            boolean groundDoor = rel >= 0 && rel <= 4 && ai <= 1 && j <= -2;
                            boolean cavernBalcony = y >= cavernExitY - 1 && y <= cavernExitY + 2 && ai <= 1 && j <= -2;
                            boolean bottomArch = y >= floorY + 1 && y <= floorY + 5 && ai <= 1 && j <= -2;
                            if (groundDoor || cavernBalcony || bottomArch) {
                                GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                                continue;
                            }

                            if (isUnder) {
                                boolean protectLadderWall = (i == 0 && j == 2 && y >= floorY) || (ai <= 2 && aj <= 2 && y <= floorY + 6);
                                double h = hash01(x, y, z);
                                if (!protectLadderWall && y > floorY + 3 && y < cavernExitY - 2) {
                                    if ((ai >= maxI - 1 && h < 0.30) || (aj == maxJ && ai >= 2 && h < 0.14)) {
                                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                                        continue;
                                    }
                                }
                                BlockState pick;
                                if (ai == 0 && aj == maxJ && !(j == 2 && Math.floorMod(y, 4) != 0)) {
                                    pick = Math.floorMod(y, 3) == 0 ? patina : verdigris;
                                } else if (y == floorY + 6 && ai <= 2 && j <= -2) {
                                    pick = patina;
                                } else if (ai >= Math.max(1, maxI - 1)) {
                                    pick = h < 0.48 ? verdigris : slag;
                                } else if (h < 0.36) {
                                    pick = rust;
                                } else if (h < 0.62) {
                                    pick = slag;
                                } else if (h < 0.82) {
                                    pick = ochre;
                                } else {
                                    pick = verdigris;
                                }
                                GenUtil.set(level, pos, pick);
                                if (ai == maxI - 1 && aj == 0 && y > floorY + 8 && y < cavernExitY - 4 && h > 0.86) {
                                    BlockPos below = pos.below();
                                    if (GenUtil.get(level, below).isAir()) {
                                        GenUtil.set(level, below, spikeDown);
                                    }
                                }
                                continue;
                            }

                            BlockState pick;
                            if (notchDist == 0 || hash01(x, y, z) < 0.055) {
                                pick = rust;
                            } else if (ai >= Math.max(1, maxI - 1)) {
                                pick = steel;
                            } else if (rel == 5 && i == 0 && j == -maxJ) {
                                pick = core;
                            } else if (ai == 0 && aj == maxJ && Math.floorMod(y, 2) == 0) {
                                pick = gilded;
                            } else if (rel == 5 && ai <= 2 && j <= -2) {
                                pick = gilded;
                            } else {
                                pick = forged;
                            }
                            GenUtil.set(level, pos, pick);
                        }
                    }

                    if (ai <= 16 && aj <= 5) {
                        int wingRise = (ai * ai) / 42;
                        int gBot = guardBase + wingRise;
                        int gTop = guardBase + 4 + wingRise;
                        int gThick = ai <= 4 ? 4 : ai <= 10 ? 3 : ai <= 14 ? 2 : 1;
                        for (int y = gBot; y <= gTop + 1; y++) {
                            pos.set(x, y, z);
                            if (y <= guardBase + 3 && ai <= 1 && aj <= 1) {
                                if (i == 0 && j == 1) {
                                    GenUtil.set(level, pos, ladder);
                                } else {
                                    GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                                }
                                continue;
                            }
                            if (y == gTop + 1) {
                                if (ai >= 3 && ai <= 8 && aj == gThick) {
                                    GenUtil.set(level, pos, gilded);
                                }
                                continue;
                            }
                            if (aj > gThick) {
                                continue;
                            }
                            BlockState pick;
                            if (ai <= 1 && y >= guardBase + 1 && y <= guardBase + 2 && aj == gThick) {
                                pick = core;
                            } else if (ai >= 14) {
                                pick = steel;
                            } else if (y == gBot || y == gTop || aj == gThick && Math.floorMod(ai, 3) == 0) {
                                pick = gilded;
                            } else {
                                pick = forged;
                            }
                            GenUtil.set(level, pos, pick);
                        }
                    }

                    if (ai <= 2 && aj <= 2 && (ai + aj <= 3)) {
                        for (int y = guardBase + 5; y <= hiltTop; y++) {
                            pos.set(x, y, z);
                            if (ai == 0 && aj == 0) {
                                GenUtil.set(level, pos, magnetY);
                            } else if (Math.floorMod(y - guardBase, 4) == 0) {
                                GenUtil.set(level, pos, gilded);
                            } else {
                                GenUtil.set(level, pos, forged);
                            }
                        }
                    }

                    if (ai <= 6 && aj <= 2) {
                        for (int y = pommelCy - 6; y <= pommelCy + 6; y++) {
                            double dy = y - pommelCy;
                            double r = Math.hypot(i, dy);
                            pos.set(x, y, z);
                            if (ai + Math.abs((int) dy) + aj <= 2) {
                                GenUtil.set(level, pos, ai == 0 && dy == 0 && aj == 0 ? core : (aj == 0 ? core : gilded));
                            } else if (r >= 3.8 && r <= 5.8 && aj <= 1) {
                                GenUtil.set(level, pos, r > 5.0 ? steel : (aj == 0 ? gilded : forged));
                            }
                        }
                    }
                }
            }
        }

        private static int bladeHalfThick(int ai, int maxI) {
            if (maxI <= 2) {
                return Math.max(0, maxI - ai);
            }
            double ratio = (double) ai / maxI;
            if (ratio >= 0.88) {
                return 0;
            }
            if (ratio >= 0.68) {
                return 1;
            }
            if (ratio >= 0.35) {
                return 2;
            }
            return 3;
        }

        private int notchDist(int i, int rel) {
            int best = 99;
            for (Notch n : notches) {
                if (Integer.signum(i) != n.side()) {
                    continue;
                }
                int edgeI = n.side() * 8;
                double d = Math.hypot(i - edgeI, (rel - n.relY()) * 0.75);
                if (d < n.radius() - 0.8) {
                    return -1;
                }
                if (d < n.radius() + 0.9) {
                    best = 0;
                }
            }
            return best;
        }

        private void drawAnchors(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
            BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
            BlockState magnet = ModBlocks.MAGNET_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            BlockState core = ModBlocks.LODESTONE_CORE.get().defaultBlockState();
            for (Anchor a : anchors) {
                if (a.x() + 3 < chunk.getMinBlockX() || a.x() - 3 > chunk.getMaxBlockX()
                        || a.z() + 3 < chunk.getMinBlockZ() || a.z() - 3 > chunk.getMaxBlockZ()) {
                    continue;
                }
                for (int y = -3; y <= a.height(); y++) {
                    int rad = y < 2 ? 2 : 1;
                    for (int dx = -rad; dx <= rad; dx++) {
                        for (int dz = -rad; dz <= rad; dz++) {
                            if (rad == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                                continue;
                            }
                            int bx = a.x() + dx;
                            int bz = a.z() + dz;
                            if (!inside(chunk, bx, bz)) {
                                continue;
                            }
                            pos.set(bx, a.y() + y, bz);
                            if (y == a.height()) {
                                if (dx == 0 && dz == 0) {
                                    GenUtil.set(level, pos, core);
                                } else if (Math.abs(dx) + Math.abs(dz) == 1) {
                                    GenUtil.set(level, pos, gilded);
                                }
                            } else if (dx == 0 && dz == 0 || (rad == 1 && (dx == 0 || dz == 0))) {
                                GenUtil.set(level, pos, magnet);
                            } else {
                                GenUtil.set(level, pos, y == 1 ? gilded : forged);
                            }
                        }
                    }
                }
            }
        }

        private void drawChains(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
            BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
            BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
            for (Curve curve : chains) {
                int steps = Math.max(24, (int) (curve.length() * 2.2));
                for (int s = 0; s <= steps; s++) {
                    double t = s / (double) steps;
                    double[] p = curve.at(t);
                    int bx = Mth.floor(p[0]);
                    int by = Mth.floor(p[1]);
                    int bz = Mth.floor(p[2]);
                    if (!inside(chunk, bx, bz)) {
                        continue;
                    }
                    pos.set(bx, by, bz);
                    GenUtil.set(level, pos, (s % 5 == 0) ? rust : forged);
                    if (s % 9 == 4 && t > 0.12 && t < 0.85) {
                        int drop = 2 + (s % 3);
                        for (int k = 1; k <= drop; k++) {
                            pos.set(bx, by - k, bz);
                            GenUtil.setIfSoft(level, pos, chainY);
                        }
                    }
                }
            }
        }

        private void drawShockFins(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState frost = ModBlocks.FROST_BLADE_ROCK.get().defaultBlockState();
            BlockState ferric = ModBlocks.FERRIC_STONE.get().defaultBlockState();
            BlockState rusted = ModBlocks.RUSTED_STONE.get().defaultBlockState();
            for (ShockFin fin : fins) {
                double cos = Math.cos(fin.angle());
                double sin = Math.sin(fin.angle());
                int steps = (int) (fin.len() * 2.5);
                for (int s = 0; s <= steps; s++) {
                    double t = s / (double) steps;
                    double dist = fin.startR() + t * fin.len();
                    double fx = cx + cos * dist;
                    double fz = cz + sin * dist;
                    int bx = Mth.floor(fx);
                    int bz = Mth.floor(fz);
                    if (bx + 2 < chunk.getMinBlockX() || bx - 2 > chunk.getMaxBlockX()
                            || bz + 2 < chunk.getMinBlockZ() || bz - 2 > chunk.getMaxBlockZ()) {
                        continue;
                    }
                    int topH = (int) Math.round(fin.height() * Math.sin(Math.pow(t, 0.7) * Math.PI));
                    for (int y = -2; y <= topH; y++) {
                        int halfW = y >= topH - 1 ? 0 : 1;
                        for (int w = -halfW; w <= halfW; w++) {
                            int wx = Mth.floor(fx - sin * w);
                            int wz = Mth.floor(fz + cos * w);
                            if (inside(chunk, wx, wz)) {
                                pos.set(wx, base + y, wz);
                                BlockState state = y >= topH - 1 ? frost : (y == 0 ? rusted : ferric);
                                GenUtil.set(level, pos, state);
                            }
                        }
                    }
                }
            }
        }

        private void drawTributes(WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos pos) {
            BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
            BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
            BlockState rust = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
            BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
            for (TributeSword ts : tributes) {
                if (ts.x() + 10 < chunk.getMinBlockX() || ts.x() - 10 > chunk.getMaxBlockX()
                        || ts.z() + 10 < chunk.getMinBlockZ() || ts.z() - 10 > chunk.getMaxBlockZ()) {
                    continue;
                }
                double bladeLen = ts.broken() ? ts.len() * 0.65 : ts.len();
                for (double s = 0.0; s <= bladeLen; s += 0.45) {
                    for (int w = -1; w <= 1; w++) {
                        int bx = Mth.floor(ts.x() + ts.dirX() * s + ts.sideX() * w);
                        int by = Mth.floor(ts.y() + ts.dirY() * s);
                        int bz = Mth.floor(ts.z() + ts.dirZ() * s + ts.sideZ() * w);
                        if (inside(chunk, bx, bz)) {
                            pos.set(bx, by, bz);
                            GenUtil.set(level, pos, w == 0 ? (s > bladeLen - 1.5 && ts.broken() ? rust : forged) : steel);
                        }
                    }
                }
                if (!ts.broken()) {
                    for (int w = -3; w <= 3; w++) {
                        int bx = Mth.floor(ts.x() + ts.dirX() * (bladeLen + 0.5) + ts.sideX() * w);
                        int by = Mth.floor(ts.y() + ts.dirY() * (bladeLen + 0.5));
                        int bz = Mth.floor(ts.z() + ts.dirZ() * (bladeLen + 0.5) + ts.sideZ() * w);
                        if (inside(chunk, bx, bz)) {
                            GenUtil.set(level, pos.set(bx, by, bz), Math.abs(w) <= 1 ? gilded : forged);
                        }
                    }
                    for (double s = bladeLen + 1.0; s <= bladeLen + 4.0; s += 0.5) {
                        int bx = Mth.floor(ts.x() + ts.dirX() * s);
                        int by = Mth.floor(ts.y() + ts.dirY() * s);
                        int bz = Mth.floor(ts.z() + ts.dirZ() * s);
                        if (inside(chunk, bx, bz)) {
                            GenUtil.set(level, pos.set(bx, by, bz), s > bladeLen + 3.2 ? gilded : forged);
                        }
                    }
                }
            }
        }

        private double hash01(int x, int y, int z) {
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
