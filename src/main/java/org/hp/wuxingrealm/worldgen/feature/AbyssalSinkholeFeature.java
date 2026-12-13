package org.hp.wuxingrealm.worldgen.feature;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class AbyssalSinkholeFeature extends Feature<NoneFeatureConfiguration> {
    public AbyssalSinkholeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        WuxingWorld.Landmark hole = world.sinkhole(
                Math.floorDiv(chunk.getMiddleBlockX(), WuxingWorld.SINKHOLE_GRID),
                Math.floorDiv(chunk.getMiddleBlockZ(), WuxingWorld.SINKHOLE_GRID));
        if (hole == null) {
            return false;
        }
        double reach = hole.radius() + 8.5;
        double nx = Mth.clamp(hole.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        double nz = Mth.clamp(hole.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        if (hole.distance(nx, nz) > reach) {
            return false;
        }
        SinkholeLayout layout = new SinkholeLayout(world, hole);
        layout.draw(level, chunk, world);
        return true;
    }

    private record Spillway(double angle, double halfArc) {
    }

    private record JellyShelf(double angle, int y, double radius, int tendrilSeed) {
    }

    private static final class SinkholeLayout {
        private final WuxingWorld.Landmark hole;
        private final double stairPhase;
        private final List<Spillway> spillways = new ArrayList<>();
        private final List<JellyShelf> shelves = new ArrayList<>();

        SinkholeLayout(WuxingWorld world, WuxingWorld.Landmark hole) {
            this.hole = hole;
            RandomSource rand = RandomSource.create(world.landmarkSeed(hole));
            this.stairPhase = rand.nextDouble() * Math.PI * 2.0;

            int spillCount = 4 + rand.nextInt(3);
            double baseRot = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < spillCount; i++) {
                double ang = baseRot + (Math.PI * 2.0 * i) / spillCount + (rand.nextDouble() - 0.5) * 0.25;
                double arc = 0.14 + rand.nextDouble() * 0.08;
                spillways.add(new Spillway(ang, arc));
            }

            int shelfCount = 10 + rand.nextInt(5);
            double helixStart = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < shelfCount; i++) {
                double frac = (i + 0.4) / shelfCount;
                int sy = Mth.floor(Mth.lerp(frac, WuxingWorld.WATER_LEVEL - 8, WuxingWorld.SEAL_TOP + 8));
                double ang = helixStart + i * 1.18 + (i % 2 == 0 ? 0.0 : Math.PI) + (rand.nextDouble() - 0.5) * 0.22;
                double r = 2.2 + rand.nextDouble() * 1.4;
                shelves.add(new JellyShelf(ang, sy, r, rand.nextInt(10000)));
            }
        }

        void draw(WorldGenLevel level, ChunkPos chunk, WuxingWorld world) {
            BlockState slate = ModBlocks.ABYSSAL_SLATE.get().defaultBlockState();
            BlockState lime = ModBlocks.MIST_LIMESTONE.get().defaultBlockState();
            BlockState prism = ModBlocks.TIDAL_PRISM_ROCK.get().defaultBlockState();
            BlockState core = ModBlocks.SPRING_CORE.get().defaultBlockState();
            BlockState turf = ModBlocks.MARSH_TURF.get().defaultBlockState();
            BlockState silt = ModBlocks.ABYSSAL_SILT.get().defaultBlockState();
            BlockState waterfall = ModBlocks.ABYSSAL_WATERFALL.get().defaultBlockState();
            BlockState nest = ModBlocks.JELLY_NEST_BLOCK.get().defaultBlockState();
            BlockState membrane = ModBlocks.JELLY_MEMBRANE.get().defaultBlockState();
            BlockState orchids = ModBlocks.MIST_ORCHIDS.get().defaultBlockState();

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int minX = chunk.getMinBlockX();
            int maxX = chunk.getMaxBlockX();
            int minZ = chunk.getMinBlockZ();
            int maxZ = chunk.getMaxBlockZ();
            double r0 = hole.radius();

            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x + 0.5 - hole.x();
                    double dz = z + 0.5 - hole.z();
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > r0 + 7.5) {
                        continue;
                    }
                    double ang = Math.atan2(dz, dx);
                    int hash = mixHash(x, z);
                    WuxingWorld.Column col = world.column(x, z);
                    int surfY = Mth.floor(col.surface);
                    int ceilY = Mth.floor(col.ceil);

                    boolean inSpillway = false;
                    for (Spillway sp : spillways) {
                        if (angleDiff(ang, sp.angle()) <= sp.halfArc()) {
                            inSpillway = true;
                            break;
                        }
                    }

                    if (d >= r0 - 0.6 && d <= r0 + 6.5) {
                        if (inSpillway && d <= r0 + 4.8) {
                            int channelFloor = WuxingWorld.WATER_LEVEL - 1;
                            pos.set(x, channelFloor - 1, z);
                            GenUtil.set(level, pos, slate);
                            pos.set(x, channelFloor, z);
                            GenUtil.set(level, pos, (hash & 3) == 0 ? prism : slate);
                            pos.set(x, WuxingWorld.WATER_LEVEL, z);
                            GenUtil.set(level, pos, d <= r0 + 0.4 ? waterfall : Blocks.WATER.defaultBlockState());
                            for (int cy = WuxingWorld.WATER_LEVEL + 1; cy <= surfY + 3; cy++) {
                                pos.set(x, cy, z);
                                GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                            }
                        } else if (surfY >= WuxingWorld.WATER_LEVEL) {
                            pos.set(x, surfY, z);
                            BlockState rimTop = d < r0 + 1.8 ? ((hash & 3) == 0 ? prism : slate)
                                    : ((hash & 2) == 0 ? turf : lime);
                            GenUtil.set(level, pos, rimTop);
                            pos.set(x, surfY - 1, z);
                            GenUtil.set(level, pos, d < r0 + 2.5 ? slate : silt);
                            if (rimTop == turf && (hash & 15) == 0) {
                                pos.set(x, surfY + 1, z);
                                GenUtil.setIfSoft(level, pos, orchids);
                            }
                        }
                    }

                    if (d >= r0 - 1.2 && d <= r0 + 2.8) {
                        int wallBottom = Math.max(WuxingWorld.SEAL_TOP + 1, ceilY - 4);
                        int wallTop = Math.min(surfY, WuxingWorld.WATER_LEVEL + 4);
                        for (int y = wallBottom; y <= wallTop; y++) {
                            pos.set(x, y, z);
                            BlockState cur = GenUtil.get(level, pos);
                            if (!cur.isAir() && cur.getFluidState().isEmpty() && !cur.is(ModBlocks.ABYSSAL_WATERFALL)) {
                                int band = Math.floorMod(y + (hash & 3), 9);
                                BlockState rock = band == 0 ? prism : (band <= 4 ? slate : lime);
                                GenUtil.set(level, pos, rock);
                            }
                        }
                    }

                    if (d >= r0 - 2.6 && d <= r0 - 0.5 && !inSpillway) {
                        double normAng = Math.floorMod(Mth.floor(((ang - stairPhase) / (Math.PI * 2.0)) * 1024.0), 1024) / 1024.0;
                        for (int k = 0; k < 6; k++) {
                            int stepY = (WuxingWorld.WATER_LEVEL - 3) - Mth.floor((k + normAng) * 18.0);
                            if (stepY <= WuxingWorld.SEAL_TOP + 1 || stepY >= WuxingWorld.WATER_LEVEL - 1) {
                                continue;
                            }
                            pos.set(x, stepY, z);
                            GenUtil.set(level, pos, d < r0 - 1.7 ? prism : slate);
                            pos.set(x, stepY - 1, z);
                            GenUtil.set(level, pos, slate);
                        }
                    }

                    if (inSpillway && d >= r0 - 2.1 && d <= r0 + 0.35) {
                        for (int y = WuxingWorld.SEAL_TOP + 1; y <= WuxingWorld.WATER_LEVEL; y++) {
                            pos.set(x, y, z);
                            GenUtil.set(level, pos, waterfall);
                        }
                        int underDropBottom = Math.max(Mth.floor(col.floor) + 18, ceilY - 16);
                        for (int y = underDropBottom; y <= WuxingWorld.SEAL_BOTTOM - 1; y++) {
                            pos.set(x, y, z);
                            if (GenUtil.get(level, pos).isAir()) {
                                GenUtil.set(level, pos, waterfall);
                            }
                        }
                    }

                    if (d <= r0 + 1.4 && d >= Math.max(1.5, r0 - 5.2)) {
                        for (JellyShelf shelf : shelves) {
                            double sx = hole.x() + Math.cos(shelf.angle()) * (r0 - 1.1);
                            double sz = hole.z() + Math.sin(shelf.angle()) * (r0 - 1.1);
                            double hd = Math.hypot(x + 0.5 - sx, z + 0.5 - sz);
                            if (hd > shelf.radius() + 0.4) {
                                continue;
                            }
                            int sy = shelf.y();
                            int topCap = hd < shelf.radius() * 0.65 ? 1 : 0;
                            int belly = hd < shelf.radius() * 0.55 ? 2 : 1;
                            for (int dy = -belly; dy <= topCap; dy++) {
                                int py = sy + dy;
                                if (py <= WuxingWorld.SEAL_TOP + 1 || py >= WuxingWorld.WATER_LEVEL - 2) {
                                    continue;
                                }
                                pos.set(x, py, z);
                                if (GenUtil.get(level, pos).is(ModBlocks.ABYSSAL_WATERFALL)) {
                                    continue;
                                }
                                if (dy == topCap) {
                                    GenUtil.set(level, pos, membrane);
                                } else if (dy == 0 && hd < 0.85) {
                                    GenUtil.set(level, pos, core);
                                } else {
                                    GenUtil.set(level, pos, nest);
                                }
                            }
                            int tendrilHash = mixHash(x + shelf.tendrilSeed(), z - shelf.tendrilSeed());
                            if (hd <= shelf.radius() - 0.35 && (tendrilHash & 3) != 0) {
                                int tLen = 2 + Math.floorMod(tendrilHash >>> 4, 5);
                                int startY = sy - belly - 1;
                                int actualLen = 0;
                                for (int k = 0; k < tLen; k++) {
                                    int ty = startY - k;
                                    if (ty <= WuxingWorld.SEAL_TOP + 1) {
                                        break;
                                    }
                                    pos.set(x, ty, z);
                                    if (!GenUtil.get(level, pos).isAir()) {
                                        break;
                                    }
                                    actualLen++;
                                }
                                for (int k = 0; k < actualLen; k++) {
                                    pos.set(x, startY - k, z);
                                    boolean isTip = (k == actualLen - 1);
                                    GenUtil.set(level, pos, ModBlocks.JELLY_TENDRIL.get().defaultBlockState()
                                            .setValue(RootCurtainBlock.TIP, isTip));
                                }
                            }
                        }
                    }
                }
            }
        }

        private static double angleDiff(double a, double b) {
            double diff = Math.abs(a - b) % (Math.PI * 2.0);
            return diff > Math.PI ? Math.PI * 2.0 - diff : diff;
        }

        private static int mixHash(int x, int z) {
            int h = x * 374761393 + z * 668265263;
            h = (h ^ (h >>> 13)) * 1274126177;
            return h ^ (h >>> 16);
        }
    }
}
