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
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class ColossalVolcanoFeature extends Feature<NoneFeatureConfiguration> {
    public ColossalVolcanoFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        WuxingWorld world = GenUtil.world(level);
        WuxingWorld.Landmark cone = world.volcano(
                Math.floorDiv(chunk.getMiddleBlockX(), WuxingWorld.VOLCANO_GRID),
                Math.floorDiv(chunk.getMiddleBlockZ(), WuxingWorld.VOLCANO_GRID));
        if (cone == null) {
            return false;
        }
        double reach = cone.radius() + 6.0;
        double nx = Mth.clamp(cone.x(), chunk.getMinBlockX(), chunk.getMaxBlockX());
        double nz = Mth.clamp(cone.z(), chunk.getMinBlockZ(), chunk.getMaxBlockZ());
        if (cone.distance(nx, nz) > reach) {
            return false;
        }
        Caldera caldera = new Caldera(world, cone);
        caldera.draw(level, chunk, world);
        return true;
    }

    private record Rib(double angle, double cos, double sin, double height, double leanIn, double baseWidth) {
    }

    private record LavaStream(double angle, double length, double freq, double phase, double amp) {
    }

    private record LavaPocket(double x, double z, double radius) {
    }

    private static final class Caldera {
        private final WuxingWorld.Landmark cone;
        private final double craterR;
        private final double passA;
        private final double passB;
        private final int stairStartY;
        private final double stairPhase;
        private final List<Rib> ribs = new ArrayList<>();
        private final List<LavaStream> streams = new ArrayList<>();
        private final List<LavaPocket> pockets = new ArrayList<>();

        Caldera(WuxingWorld world, WuxingWorld.Landmark cone) {
            this.cone = cone;
            this.craterR = cone.radius() * 0.24;
            RandomSource rand = RandomSource.create(world.landmarkSeed(cone));
            this.passA = rand.nextDouble() * Math.PI * 2.0;
            this.passB = passA + Math.PI * (0.85 + rand.nextDouble() * 0.3);
            this.stairPhase = rand.nextDouble() * Math.PI * 2.0;
            int centerFloor = Mth.floor(world.column(Mth.floor(cone.x()) + 6, Mth.floor(cone.z())).surface);
            this.stairStartY = centerFloor - 1;

            int ribCount = 9 + rand.nextInt(4);
            double baseRot = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < ribCount; i++) {
                double ang = baseRot + (Math.PI * 2.0 * i) / ribCount + (rand.nextDouble() - 0.5) * 0.18;
                if (angleDiff(ang, passA) < 0.22 || angleDiff(ang, passB) < 0.22) {
                    continue;
                }
                double h = 11.0 + rand.nextDouble() * 9.0;
                double lean = 2.6 + rand.nextDouble() * 2.2;
                double w = 2.6 + rand.nextDouble() * 1.2;
                ribs.add(new Rib(ang, Math.cos(ang), Math.sin(ang), h, lean, w));
            }

            int streamCount = 6 + rand.nextInt(4);
            double streamRot = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < streamCount; i++) {
                double ang = streamRot + (Math.PI * 2.0 * i) / streamCount + (rand.nextDouble() - 0.5) * 0.25;
                double len = cone.radius() * (0.62 + rand.nextDouble() * 0.30);
                streams.add(new LavaStream(ang, len, 0.09 + rand.nextDouble() * 0.05, rand.nextDouble() * Math.PI * 2.0, 0.08 + rand.nextDouble() * 0.06));
            }

            int pocketCount = 3 + rand.nextInt(2);
            double pocketRot = rand.nextDouble() * Math.PI * 2.0;
            for (int i = 0; i < pocketCount; i++) {
                double ang = pocketRot + (Math.PI * 2.0 * i) / pocketCount + (rand.nextDouble() - 0.5) * 0.3;
                double pr = Math.max(7.2, craterR * (0.52 + rand.nextDouble() * 0.2));
                double rad = 1.8 + rand.nextDouble() * 1.1;
                if (pr + rad < craterR - 1.5) {
                    pockets.add(new LavaPocket(cone.x() + Math.cos(ang) * pr, cone.z() + Math.sin(ang) * pr, rad));
                }
            }
        }

        void draw(WorldGenLevel level, ChunkPos chunk, WuxingWorld world) {
            BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
            BlockState charred = ModBlocks.CHARRED_ROCK.get().defaultBlockState();
            BlockState vein = ModBlocks.EMBER_VEIN_ROCK.get().defaultBlockState();
            BlockState crust = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
            BlockState scoria = ModBlocks.OCHRE_SCORIA.get().defaultBlockState();
            BlockState ash = ModBlocks.ASH_SOIL.get().defaultBlockState();
            BlockState ashCarpet = ModBlocks.VOLCANIC_ASH_CARPET.get().defaultBlockState();
            BlockState geyserCrust = ModBlocks.GEYSER_CRUST.get().defaultBlockState();
            BlockState lotus = ModBlocks.BLAZING_LOTUS.get().defaultBlockState();

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int minX = chunk.getMinBlockX();
            int maxX = chunk.getMaxBlockX();
            int minZ = chunk.getMinBlockZ();
            int maxZ = chunk.getMaxBlockZ();

            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = x + 0.5 - cone.x();
                    double dz = z + 0.5 - cone.z();
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > cone.radius() + 3.0) {
                        continue;
                    }
                    double ang = Math.atan2(dz, dx);
                    int surfY = Mth.floor(world.column(x, z).surface);
                    int hash = mixHash(x, z);

                    if (d < 7.0) {
                        drawThroatColumn(level, pos, world, x, z, d, ang, surfY, hash, obsidian, charred, vein, crust, geyserCrust);
                        continue;
                    }

                    if (d <= craterR + 1.8) {
                        drawCalderaBowl(level, pos, x, z, d, ang, surfY, hash, obsidian, charred, vein, crust, scoria, lotus);
                    } else {
                        drawOuterSlope(level, pos, x, z, d, ang, surfY, hash, obsidian, charred, vein, crust, ash, ashCarpet);
                    }

                    if (Math.abs(d - craterR) <= 2.6 && angleDiff(ang, passA) > 0.16 && angleDiff(ang, passB) > 0.16) {
                        int crownH = 2 + (Math.abs(hash) % 3) - (int) Math.abs(d - craterR);
                        for (int dy = 0; dy <= crownH; dy++) {
                            pos.set(x, surfY + dy, z);
                            GenUtil.set(level, pos, dy == crownH ? obsidian : ((hash + dy) & 3) == 0 ? vein : charred);
                        }
                    }

                    for (Rib rib : ribs) {
                        if (angleDiff(ang, rib.angle()) > 0.42) {
                            continue;
                        }
                        placeRibColumn(level, pos, x, z, dx, dz, surfY, hash, rib, obsidian, charred, vein, crust);
                    }
                }
            }
        }

        private void drawThroatColumn(WorldGenLevel level, BlockPos.MutableBlockPos pos, WuxingWorld world,
                                      int x, int z, double d, double ang, int surfY, int hash,
                                      BlockState obsidian, BlockState charred, BlockState vein, BlockState crust, BlockState stepTrim) {
            WuxingWorld.Column col = world.column(x, z);
            int bottomY = Math.max(WuxingWorld.CAVERN_CEILING - 16, Mth.floor(col.ceil) - 6);
            int topY = surfY + 1;

            for (int y = bottomY; y <= topY; y++) {
                if (y >= WuxingWorld.SEAL_BOTTOM && y <= WuxingWorld.SEAL_TOP) {
                    continue;
                }
                pos.set(x, y, z);
                if (d >= 4.55) {
                    double taper = y < Mth.floor(col.ceil) ? (Mth.floor(col.ceil) - y) * 0.32 : 0.0;
                    if (d <= 6.8 - taper) {
                        int band = Math.floorMod(y + (hash & 3), 7);
                        BlockState wall = band == 0 ? crust : (band <= 2 ? vein : (band <= 4 ? obsidian : charred));
                        GenUtil.set(level, pos, wall);
                    }
                } else {
                    GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                }
            }

            if (d >= 2.55 && d < 4.58) {
                double normAng = Math.floorMod(Mth.floor(((ang - stairPhase) / (Math.PI * 2.0)) * 1024.0), 1024) / 1024.0;
                for (int k = 0; k < 12; k++) {
                    int stepY = stairStartY - Mth.floor((k + normAng) * 16.0);
                    if (stepY <= WuxingWorld.SEAL_TOP + 1 || stepY > surfY) {
                        continue;
                    }
                    pos.set(x, stepY, z);
                    GenUtil.set(level, pos, d < 3.25 ? stepTrim : obsidian);
                    if (stepY - 1 > WuxingWorld.SEAL_TOP) {
                        pos.set(x, stepY - 1, z);
                        GenUtil.set(level, pos, charred);
                    }
                }
            }
        }

        private void drawCalderaBowl(WorldGenLevel level, BlockPos.MutableBlockPos pos,
                                     int x, int z, double d, double ang, int surfY, int hash,
                                     BlockState obsidian, BlockState charred, BlockState vein, BlockState crust,
                                     BlockState scoria, BlockState lotus) {
            for (LavaPocket pocket : pockets) {
                double px = x + 0.5 - pocket.x();
                double pz = z + 0.5 - pocket.z();
                double pd = Math.sqrt(px * px + pz * pz);
                if (pd <= pocket.radius() + 1.2) {
                    if (pd <= pocket.radius() - 0.35) {
                        pos.set(x, surfY + 1, z);
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                        pos.set(x, surfY, z);
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                        pos.set(x, surfY - 1, z);
                        GenUtil.set(level, pos, Blocks.LAVA.defaultBlockState());
                        pos.set(x, surfY - 2, z);
                        GenUtil.set(level, pos, obsidian);
                    } else {
                        pos.set(x, surfY, z);
                        GenUtil.set(level, pos, crust);
                        pos.set(x, surfY - 1, z);
                        GenUtil.set(level, pos, obsidian);
                        if ((hash & 7) == 0) {
                            pos.set(x, surfY + 1, z);
                            GenUtil.setIfSoft(level, pos, lotus);
                        }
                    }
                    return;
                }
            }

            BlockState topState;
            if (d < 8.8) {
                topState = (hash & 3) == 0 ? crust : ((hash & 1) == 0 ? vein : obsidian);
            } else {
                int ring = Mth.floor(d * 0.8 + Math.sin(ang * 4.0) * 0.8);
                topState = switch (Math.floorMod(ring + (hash & 1), 4)) {
                    case 0 -> charred;
                    case 1 -> obsidian;
                    case 2 -> vein;
                    default -> scoria;
                };
            }
            pos.set(x, surfY, z);
            GenUtil.set(level, pos, topState);
            pos.set(x, surfY - 1, z);
            GenUtil.set(level, pos, charred);
        }

        private void drawOuterSlope(WorldGenLevel level, BlockPos.MutableBlockPos pos,
                                    int x, int z, double d, double ang, int surfY, int hash,
                                    BlockState obsidian, BlockState charred, BlockState vein, BlockState crust,
                                    BlockState ash, BlockState ashCarpet) {
            for (LavaStream stream : streams) {
                if (d > stream.length()) {
                    continue;
                }
                double centerAng = stream.angle() + Math.sin((d - craterR) * stream.freq() + stream.phase()) * stream.amp();
                double perp = angleDiff(ang, centerAng) * d;
                double taper = 1.0 - (d - craterR) / Math.max(8.0, stream.length() - craterR);
                double halfW = 1.1 + 1.5 * Mth.clamp(taper, 0.2, 1.0);
                if (perp <= halfW + 1.3) {
                    if (perp <= halfW * 0.65) {
                        pos.set(x, surfY, z);
                        GenUtil.set(level, pos, ((hash & 3) == 0 && d < craterR + 22.0) ? crust : vein);
                        pos.set(x, surfY - 1, z);
                        GenUtil.set(level, pos, obsidian);
                    } else {
                        pos.set(x, surfY, z);
                        GenUtil.set(level, pos, obsidian);
                        if (perp > halfW * 0.9 && (hash & 1) == 0) {
                            pos.set(x, surfY + 1, z);
                            GenUtil.setIfSoft(level, pos, (hash & 2) == 0 ? obsidian : charred);
                        }
                    }
                    return;
                }
            }

            if (d < cone.radius() * 0.58 && ((hash & 7) <= 2)) {
                pos.set(x, surfY, z);
                GenUtil.set(level, pos, ash);
                if ((hash & 3) == 0) {
                    pos.set(x, surfY + 1, z);
                    GenUtil.setIfSoft(level, pos, ashCarpet);
                }
            }
        }

        private void placeRibColumn(WorldGenLevel level, BlockPos.MutableBlockPos pos,
                                    int x, int z, double dx, double dz, int surfY, int hash, Rib rib,
                                    BlockState obsidian, BlockState charred, BlockState vein, BlockState crust) {
            double along = dx * rib.cos() + dz * rib.sin();
            double side = -dx * rib.sin() + dz * rib.cos();
            if (Math.abs(side) > rib.baseWidth() + 0.6) {
                return;
            }
            double rStart = craterR + 5.2;
            double rTip = craterR - rib.leanIn();
            if (along > rStart || along < rTip - 1.2) {
                return;
            }
            int maxH = Mth.ceil(rib.height()) + 2;
            for (int dy = -2; dy <= maxH; dy++) {
                double t = Mth.clamp(dy / rib.height(), 0.0, 1.0);
                double centerR = Mth.lerp(t * t, craterR + 1.8, rTip);
                double halfR = Mth.lerp(t, 3.2, 0.75);
                double halfW = Mth.lerp(t, rib.baseWidth(), 0.65);
                double nr = (along - centerR) / halfR;
                double nw = side / halfW;
                if (nr * nr + nw * nw <= 1.0) {
                    pos.set(x, surfY + dy, z);
                    BlockState mat;
                    if (nr < -0.35 && dy > 1) {
                        mat = (dy % 4 == 0) ? crust : vein;
                    } else if (t > 0.6 || Math.abs(nw) < 0.45) {
                        mat = obsidian;
                    } else {
                        mat = ((hash + dy) & 3) == 0 ? obsidian : charred;
                    }
                    GenUtil.set(level, pos, mat);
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
