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

public class SkyWaterfallFeature extends Feature<NoneFeatureConfiguration> {
    public SkyWaterfallFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        WuxingWorld.Landmark sky = world.skyfall(
                Math.floorDiv(chunk.getMiddleBlockX(), WuxingWorld.SKYFALL_GRID),
                Math.floorDiv(chunk.getMiddleBlockZ(), WuxingWorld.SKYFALL_GRID));
        if (sky == null) {
            return false;
        }
        double reach = sky.radius() + 24.0;
        double nx = Mth.clamp(sky.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        double nz = Mth.clamp(sky.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        if (sky.distance(nx, nz) > reach) {
            return false;
        }
        SkyArchipelago arch = new SkyArchipelago(world, sky);
        arch.draw(level, chunk, world);
        return true;
    }

    private record Satellite(double x, double z, double radius, int topY, double phase) {
    }

    private static final class SkyArchipelago {
        private final WuxingWorld.Landmark sky;
        private final int skyTopY;
        private final double mainR;
        private final double colR;
        private final double phaseA;
        private final double phaseB;
        private final List<Double> spillAngles = new ArrayList<>();
        private final List<Satellite> satellites = new ArrayList<>();

        SkyArchipelago(WuxingWorld world, WuxingWorld.Landmark sky) {
            this.sky = sky;
            this.skyTopY = Mth.floor(sky.height());
            this.mainR = sky.radius();
            RandomSource rand = RandomSource.create(world.landmarkSeed(sky));
            this.colR = 2.25 + rand.nextDouble() * 0.45;
            this.phaseA = rand.nextDouble() * Math.PI * 2.0;
            this.phaseB = rand.nextDouble() * Math.PI * 2.0;

            int spills = 2 + rand.nextInt(2);
            double spillBase = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < spills; i++) {
                spillAngles.add(spillBase + (Math.PI * 2.0 * i) / spills + (rand.nextDouble() - 0.5) * 0.28);
            }

            int satCount = 2 + rand.nextInt(2);
            double satBase = spillBase + Math.PI / spills;
            for (int i = 0; i < satCount; i++) {
                double ang = satBase + (Math.PI * 2.0 * i) / satCount + (rand.nextDouble() - 0.5) * 0.35;
                double dist = mainR + 6.5 + rand.nextDouble() * 6.0;
                double sr = 4.6 + rand.nextDouble() * 2.6;
                int sy = skyTopY - 8 + rand.nextInt(17);
                satellites.add(new Satellite(sky.x() + Math.cos(ang) * dist, sky.z() + Math.sin(ang) * dist, sr, sy, rand.nextDouble() * Math.PI * 2.0));
            }
        }

        void draw(WorldGenLevel level, ChunkPos chunk, WuxingWorld world) {
            BlockState slate = ModBlocks.ABYSSAL_SLATE.get().defaultBlockState();
            BlockState lime = ModBlocks.MIST_LIMESTONE.get().defaultBlockState();
            BlockState prism = ModBlocks.TIDAL_PRISM_ROCK.get().defaultBlockState();
            BlockState core = ModBlocks.SPRING_CORE.get().defaultBlockState();
            BlockState turf = ModBlocks.MARSH_TURF.get().defaultBlockState();
            BlockState silt = ModBlocks.ABYSSAL_SILT.get().defaultBlockState();
            BlockState updraft = ModBlocks.UPDRAFT_WATER.get().defaultBlockState();
            BlockState waterfall = ModBlocks.ABYSSAL_WATERFALL.get().defaultBlockState();
            BlockState lotus = ModBlocks.ABYSSAL_LOTUS.get().defaultBlockState();
            BlockState pad = ModBlocks.MIST_LILY_PAD.get().defaultBlockState();
            BlockState orchids = ModBlocks.MIST_ORCHIDS.get().defaultBlockState();
            BlockState sedge = ModBlocks.MARSH_SEDGE.get().defaultBlockState();
            BlockState watergrass = ModBlocks.ABYSSAL_WATERGRASS.get().defaultBlockState();

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int minX = chunk.getMinBlockX();
            int maxX = chunk.getMaxBlockX();
            int minZ = chunk.getMinBlockZ();
            int maxZ = chunk.getMaxBlockZ();

            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x + 0.5 - sky.x();
                    double dz = z + 0.5 - sky.z();
                    double d = Math.sqrt(dx * dx + dz * dz);
                    double ang = Math.atan2(dz, dx);
                    int hash = mixHash(x, z);

                    if (d <= colR + 4.2) {
                        drawCentralColumn(level, pos, world, x, z, d, ang, hash, slate, prism, core, updraft, lotus);
                    }

                    double wobble = 1.0 + 0.13 * Math.sin(ang * 3.0 + phaseA) + 0.08 * Math.cos(ang * 5.0 - phaseB);
                    double effR = mainR * wobble;
                    if (d > colR && d <= effR) {
                        drawMainSkyIsland(level, pos, x, z, d, effR, ang, hash,
                                slate, lime, prism, core, turf, silt, waterfall, lotus, pad, orchids, sedge, watergrass);
                    }

                    for (Satellite sat : satellites) {
                        double sdx = x + 0.5 - sat.x();
                        double sdz = z + 0.5 - sat.z();
                        double sd = Math.sqrt(sdx * sdx + sdz * sdz);
                        double sang = Math.atan2(sdz, sdx);
                        double satEffR = sat.radius() * (1.0 + 0.14 * Math.sin(sang * 3.0 + sat.phase()));
                        if (sd <= satEffR) {
                            drawSatelliteIslet(level, pos, x, z, sd, satEffR, sat.topY(), hash,
                                    slate, lime, prism, core, turf, silt, orchids, sedge);
                        }
                    }
                }
            }
        }

        private void drawCentralColumn(WorldGenLevel level, BlockPos.MutableBlockPos pos, WuxingWorld world,
                                       int x, int z, double d, double ang, int hash,
                                       BlockState slate, BlockState prism, BlockState core,
                                       BlockState updraft, BlockState lotus) {
            WuxingWorld.Column col = world.column(x, z);
            int floorY = Mth.floor(col.floor);
            int ceilY = Mth.floor(col.ceil);
            int surfY = Mth.floor(col.surface);

            if (d <= colR + 2.4) {
                pos.set(x, floorY, z);
                GenUtil.set(level, pos, d <= colR ? core : ((hash & 1) == 0 ? prism : Blocks.CALCITE.defaultBlockState()));
                if (d > colR && d <= colR + 1.5) {
                    pos.set(x, floorY + 1, z);
                    GenUtil.set(level, pos, (hash & 3) == 0 ? core : prism);
                }
            }

            if (d <= colR) {
                for (int y = floorY + 1; y <= WuxingWorld.SEAL_BOTTOM - 1; y++) {
                    pos.set(x, y, z);
                    GenUtil.set(level, pos, updraft);
                }
                for (int y = WuxingWorld.SEAL_TOP + 1; y <= skyTopY; y++) {
                    pos.set(x, y, z);
                    GenUtil.set(level, pos, updraft);
                }
            } else if (d <= colR + 1.35) {
                for (int y = Math.max(floorY + 1, ceilY - 3); y <= WuxingWorld.SEAL_BOTTOM - 1; y++) {
                    pos.set(x, y, z);
                    GenUtil.set(level, pos, (y % 8 == 0) ? core : ((y & 1) == 0 ? prism : slate));
                }
                for (int y = WuxingWorld.SEAL_TOP + 1; y <= surfY + 1; y++) {
                    pos.set(x, y, z);
                    GenUtil.set(level, pos, (y % 10 == 0) ? core : ((hash + y & 3) == 0 ? prism : slate));
                }
            }

            if (d > colR && d <= colR + 3.6) {
                int ringTop = d <= colR + 1.8 ? WuxingWorld.WATER_LEVEL : WuxingWorld.WATER_LEVEL - 1;
                for (int y = Math.min(surfY, WuxingWorld.WATER_LEVEL - 3); y <= ringTop; y++) {
                    pos.set(x, y, z);
                    if (y == ringTop && d <= colR + 1.8) {
                        boolean isNode = Math.abs(Math.sin(ang * 3.0 + phaseA)) > 0.88;
                        GenUtil.set(level, pos, isNode ? core : prism);
                    } else {
                        GenUtil.set(level, pos, (hash & 3) == 0 ? prism : slate);
                    }
                }
                if (ringTop == WuxingWorld.WATER_LEVEL - 1) {
                    pos.set(x, WuxingWorld.WATER_LEVEL, z);
                    GenUtil.set(level, pos, Blocks.WATER.defaultBlockState());
                    if ((hash & 7) == 0) {
                        pos.set(x, WuxingWorld.WATER_LEVEL + 1, z);
                        GenUtil.setIfSoft(level, pos, lotus);
                    }
                }
            }
        }

        private void drawMainSkyIsland(WorldGenLevel level, BlockPos.MutableBlockPos pos,
                                       int x, int z, double d, double effR, double ang, int hash,
                                       BlockState slate, BlockState lime, BlockState prism, BlockState core,
                                       BlockState turf, BlockState silt, BlockState waterfall,
                                       BlockState lotus, BlockState pad, BlockState orchids,
                                       BlockState sedge, BlockState watergrass) {
            double norm = Mth.clamp(d / effR, 0.0, 1.0);
            int spike = Math.floorMod(hash, 4) == 0 ? (1 + Math.floorMod(hash >>> 3, 3)) : 0;
            int depth = Math.max(3, Mth.floor((1.0 - Math.pow(norm, 1.55)) * 17.0) + spike);
            int bottomY = skyTopY - depth;

            boolean isSpill = false;
            for (double spAng : spillAngles) {
                if (angleDiff(ang, spAng) <= 0.11) {
                    isSpill = true;
                    break;
                }
            }

            boolean inPool = d <= effR - 2.6;
            int solidTop;
            if (inPool) {
                solidTop = skyTopY - 2;
            } else if (isSpill) {
                solidTop = skyTopY - 2;
            } else {
                solidTop = d <= effR - 1.1 ? skyTopY + 1 : skyTopY;
            }

            for (int y = bottomY; y <= solidTop; y++) {
                pos.set(x, y, z);
                BlockState rock;
                if (y == solidTop && !inPool && !isSpill) {
                    rock = (hash & 3) == 0 ? lime : turf;
                } else if (y == solidTop - 1 && !inPool && !isSpill) {
                    rock = silt;
                } else if (y == solidTop && inPool) {
                    rock = (hash & 15) == 0 ? core : ((hash & 3) == 0 ? prism : lime);
                } else if (y <= bottomY + 3) {
                    rock = (hash & 3) == 0 ? prism : slate;
                } else {
                    int band = Math.floorMod(y + (hash & 1), 6);
                    rock = band == 0 ? prism : (band <= 2 ? slate : lime);
                }
                GenUtil.set(level, pos, rock);
            }

            if (inPool) {
                pos.set(x, skyTopY - 1, z);
                if ((hash & 7) == 0) {
                    GenUtil.set(level, pos, watergrass);
                } else {
                    GenUtil.set(level, pos, Blocks.WATER.defaultBlockState());
                }
                if ((hash & 7) != 0) {
                    pos.set(x, skyTopY, z);
                    if ((hash & 15) == 1) {
                        GenUtil.set(level, pos, lotus);
                    } else if ((hash & 15) == 5) {
                        GenUtil.set(level, pos, pad);
                    }
                }
            } else if (isSpill) {
                pos.set(x, skyTopY - 1, z);
                GenUtil.set(level, pos, d >= effR - 1.5 ? waterfall : Blocks.WATER.defaultBlockState());
                if (d >= effR - 1.5 && d <= effR - 0.15) {
                    for (int y = WuxingWorld.WATER_LEVEL + 1; y <= skyTopY - 1; y++) {
                        pos.set(x, y, z);
                        GenUtil.set(level, pos, waterfall);
                    }
                }
            } else if (GenUtil.get(level, pos.set(x, solidTop, z)).is(ModBlocks.MARSH_TURF)) {
                pos.set(x, solidTop + 1, z);
                if ((hash & 7) == 0) {
                    GenUtil.setIfSoft(level, pos, orchids);
                } else if ((hash & 3) == 1) {
                    GenUtil.setIfSoft(level, pos, sedge);
                }
            }

            if (norm < 0.78 && (hash & 7) == 0) {
                int tLen = 2 + Math.floorMod(hash >>> 5, 4);
                for (int k = 0; k < tLen; k++) {
                    pos.set(x, bottomY - 1 - k, z);
                    if (!GenUtil.get(level, pos).isAir()) {
                        break;
                    }
                    boolean tip = (k == tLen - 1);
                    GenUtil.set(level, pos, ModBlocks.JELLY_TENDRIL.get().defaultBlockState().setValue(RootCurtainBlock.TIP, tip));
                }
            }
        }

        private void drawSatelliteIslet(WorldGenLevel level, BlockPos.MutableBlockPos pos,
                                        int x, int z, double sd, double satEffR, int satTopY, int hash,
                                        BlockState slate, BlockState lime, BlockState prism, BlockState core,
                                        BlockState turf, BlockState silt, BlockState orchids, BlockState sedge) {
            double norm = Mth.clamp(sd / satEffR, 0.0, 1.0);
            int depth = Math.max(2, Mth.floor((1.0 - Math.pow(norm, 1.5)) * 9.0) + (hash & 1));
            int bottomY = satTopY - depth;
            int topY = sd < satEffR * 0.45 ? satTopY + 1 : satTopY;

            for (int y = bottomY; y <= topY; y++) {
                pos.set(x, y, z);
                if (!GenUtil.get(level, pos).isAir()) {
                    continue;
                }
                BlockState block;
                if (y == topY) {
                    block = sd < 0.9 ? core : ((hash & 3) == 0 ? lime : turf);
                } else if (y == topY - 1) {
                    block = silt;
                } else if (y <= bottomY + 2) {
                    block = slate;
                } else {
                    block = (hash & 3) == 0 ? prism : lime;
                }
                GenUtil.set(level, pos, block);
            }

            if (sd >= 0.9 && GenUtil.get(level, pos.set(x, topY, z)).is(ModBlocks.MARSH_TURF)) {
                pos.set(x, topY + 1, z);
                if ((hash & 5) == 0) {
                    GenUtil.setIfSoft(level, pos, orchids);
                } else if ((hash & 3) == 0) {
                    GenUtil.setIfSoft(level, pos, sedge);
                }
            }

            if (norm < 0.7 && (hash & 7) == 2) {
                int tLen = 2 + Math.floorMod(hash >>> 4, 3);
                for (int k = 0; k < tLen; k++) {
                    pos.set(x, bottomY - 1 - k, z);
                    if (!GenUtil.get(level, pos).isAir()) {
                        break;
                    }
                    GenUtil.set(level, pos, ModBlocks.JELLY_TENDRIL.get().defaultBlockState()
                            .setValue(RootCurtainBlock.TIP, k == tLen - 1));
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
