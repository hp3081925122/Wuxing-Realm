package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class FireFeature extends Feature<FireConfiguration> {
    public FireFeature() {
        super(FireConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<FireConfiguration> context) {
        return switch (context.config().type()) {
            case OBSIDIAN_FLOW -> obsidianFlow(context.level(), context.origin(), context.random());
            case FLAME_ARCH -> flameArch(context.level(), context.origin(), context.random());
            case MAGMA_CHIMNEY -> magmaChimney(context.level(), context.origin(), context.random());
            case BOILING_TERRACE -> boilingTerrace(context.level(), context.origin(), context.random());
            case BASALT_PILLARS -> basaltPillars(context.level(), context.origin(), context.random());
            case VITRIFIED_SANCTUM -> vitrifiedSanctum(context.level(), context.origin(), context.random());
            case GROUND_COVER -> groundCover(context.level(), new ChunkPos(context.origin()), context.random());
        };
    }

    private boolean flameArch(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_0
                || world.inVolcanoCrater(origin.getX(), origin.getZ(), 10.0)
                || origin.getY() <= WuxingWorld.LAVA_LEVEL + 1) {
            return false;
        }
        BlockState startGround = GenUtil.get(level, origin.below());
        if (!startGround.is(ModTags.FIRE_GROUND) || !startGround.getFluidState().isEmpty()) {
            return false;
        }

        double ang = random.nextDouble() * Math.PI * 2.0;
        double span = 11.0 + random.nextDouble() * 6.5;
        int endX = origin.getX() + Mth.floor(Math.cos(ang) * span + 0.5);
        int endZ = origin.getZ() + Mth.floor(Math.sin(ang) * span + 0.5);
        BlockPos endCheck = new BlockPos(endX, 64, endZ);
        if (!GenUtil.canWrite(level, endCheck) || world.inVolcanoCrater(endX, endZ, 10.0)) {
            return false;
        }
        int endSurf = GenUtil.surface(level, endX, endZ);
        if (endSurf <= WuxingWorld.LAVA_LEVEL + 1 || Math.abs(endSurf - origin.getY()) > 9) {
            return false;
        }
        BlockState endGround = GenUtil.get(level, new BlockPos(endX, endSurf - 1, endZ));
        if (!endGround.is(ModTags.FIRE_GROUND) || !endGround.getFluidState().isEmpty()) {
            return false;
        }

        BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
        BlockState charred = ModBlocks.CHARRED_ROCK.get().defaultBlockState();
        BlockState vein = ModBlocks.EMBER_VEIN_ROCK.get().defaultBlockState();
        BlockState crust = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
        BlockState pod = ModBlocks.EMBER_POD.get().defaultBlockState();

        double ya = origin.getY() - 2.0;
        double yb = endSurf - 2.0;
        double rise = 8.5 + random.nextDouble() * 5.5;
        double ctrlY = Math.max(ya, yb) + rise * 2.0;
        double perpX = -Math.sin(ang);
        double perpZ = Math.cos(ang);
        double bow = (random.nextDouble() - 0.5) * 3.6;
        double mx = (origin.getX() + endX) * 0.5 + perpX * bow;
        double mz = (origin.getZ() + endZ) * 0.5 + perpZ * bow;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int steps = Mth.ceil(span * 3.5) + 8;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double omt = 1.0 - t;
            double px = omt * omt * (origin.getX() + 0.5) + 2.0 * omt * t * mx + t * t * (endX + 0.5);
            double py = omt * omt * ya + 2.0 * omt * t * ctrlY + t * t * yb;
            double pz = omt * omt * (origin.getZ() + 0.5) + 2.0 * omt * t * mz + t * t * (endZ + 0.5);

            double edgeFactor = Math.abs(1.0 - 2.0 * t);
            double r = 1.25 + 1.15 * edgeFactor * edgeFactor;
            int ir = Mth.ceil(r);
            int bx = Mth.floor(px);
            int by = Mth.floor(py);
            int bz = Mth.floor(pz);

            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        double distSq = dx * dx + dy * dy * 0.85 + dz * dz;
                        if (distSq > r * r) {
                            continue;
                        }
                        pos.set(bx + dx, by + dy, bz + dz);
                        BlockState existing = GenUtil.get(level, pos);
                        if (existing.is(ModBlocks.FIRE_GEYSER)) {
                            continue;
                        }
                        BlockState mat;
                        if (distSq < r * r * 0.24) {
                            mat = (i + dy) % 5 == 0 ? crust : vein;
                        } else if (dy > 0 || random.nextFloat() < 0.62f) {
                            mat = obsidian;
                        } else {
                            mat = random.nextFloat() < 0.22f ? vein : charred;
                        }
                        GenUtil.set(level, pos, mat);
                    }
                }
            }

            if (i % 4 == 2 && t > 0.16 && t < 0.84) {
                int finH = 1 + (Math.abs(i - steps / 2) < steps / 5 ? 2 : 1);
                for (int fy = 1; fy <= finH; fy++) {
                    pos.set(bx, by + ir + fy - 1, bz);
                    GenUtil.setIfSoft(level, pos, fy == finH ? obsidian : vein);
                }
            }
        }

        for (int i = 4; i <= steps - 4; i += 3) {
            if (random.nextFloat() > 0.65f) {
                continue;
            }
            double t = i / (double) steps;
            double omt = 1.0 - t;
            int bx = Mth.floor(omt * omt * (origin.getX() + 0.5) + 2.0 * omt * t * mx + t * t * (endX + 0.5));
            int by = Mth.floor(omt * omt * ya + 2.0 * omt * t * ctrlY + t * t * yb);
            int bz = Mth.floor(omt * omt * (origin.getZ() + 0.5) + 2.0 * omt * t * mz + t * t * (endZ + 0.5));
            for (int scan = 0; scan <= 4; scan++) {
                pos.set(bx, by - scan, bz);
                if (GenUtil.get(level, pos).isAir() && GenUtil.get(level, pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN)) {
                    GenUtil.set(level, pos, pod);
                    break;
                }
            }
        }
        return true;
    }

    private boolean magmaChimney(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_2 || world.inVolcanoCrater(origin.getX(), origin.getZ(), 10.0) || origin.getY() <= WuxingWorld.LAVA_LEVEL + 1) {
            return false;
        }
        BlockState centerGround = GenUtil.get(level, origin.below());
        if (!centerGround.is(ModTags.FIRE_GROUND) || !centerGround.getFluidState().isEmpty()) {
            return false;
        }

        BlockState charred = ModBlocks.CHARRED_ROCK.get().defaultBlockState();
        BlockState scoria = ModBlocks.OCHRE_SCORIA.get().defaultBlockState();
        BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
        BlockState vein = ModBlocks.EMBER_VEIN_ROCK.get().defaultBlockState();
        BlockState crust = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
        BlockState sinter = ModBlocks.GEYSER_CRUST.get().defaultBlockState();
        BlockState sulfur = ModBlocks.SULFUR_SINTER_BLOCK.get().defaultBlockState();
        BlockState fumarole = ModBlocks.FUMAROLE_VENT_ROCK.get().defaultBlockState();
        BlockState pod = ModBlocks.EMBER_POD.get().defaultBlockState();
        boolean sulfurStyle = zone == WuxingWorld.SUBZONE_1;

        int count = Mth.nextInt(random, 2, 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;

        for (int n = 0; n < count; n++) {
            int cx = origin.getX() + (n == 0 ? 0 : Mth.nextInt(random, -5, 5));
            int cz = origin.getZ() + (n == 0 ? 0 : Mth.nextInt(random, -5, 5));
            pos.set(cx, 64, cz);
            if (!GenUtil.canWrite(level, pos)) {
                continue;
            }
            int baseY = GenUtil.surface(level, cx, cz) - 1;
            if (baseY <= WuxingWorld.LAVA_LEVEL + 1 || Math.abs(baseY - origin.getY()) > 6) {
                continue;
            }
            pos.set(cx, baseY, cz);
            BlockState g = GenUtil.get(level, pos);
            if (!g.is(ModTags.FIRE_GROUND) || g.is(ModBlocks.FIRE_GEYSER) || !g.getFluidState().isEmpty()) {
                continue;
            }

            int height = n == 0 ? Mth.nextInt(random, 8, 13) : Mth.nextInt(random, 5, 9);
            double baseR = n == 0 ? 2.6 + random.nextDouble() * 0.7 : 1.9 + random.nextDouble() * 0.5;
            double leanAng = random.nextDouble() * Math.PI * 2.0;
            double lx = Math.cos(leanAng) * (n == 0 ? 0.12 : 0.2);
            double lz = Math.sin(leanAng) * (n == 0 ? 0.12 : 0.2);

            for (int dy = -2; dy <= height; dy++) {
                double t = Mth.clamp((double) Math.max(0, dy) / height, 0.0, 1.0);
                double sx = cx + 0.5 + lx * dy;
                double sz = cz + 0.5 + lz * dy;
                double outerR = Mth.lerp(Math.pow(t, 0.75), baseR, 1.35);
                if (dy == height) {
                    outerR += 0.25;
                }
                int rCeil = Mth.ceil(outerR) + 1;
                int ix = Mth.floor(sx);
                int iz = Mth.floor(sz);

                for (int dx = -rCeil; dx <= rCeil; dx++) {
                    for (int dz = -rCeil; dz <= rCeil; dz++) {
                        double dist = Math.hypot(ix + dx + 0.5 - sx, iz + dz + 0.5 - sz);
                        if (dist > outerR) {
                            continue;
                        }
                        pos.set(ix + dx, baseY + dy, iz + dz);
                        if (GenUtil.get(level, pos).is(ModBlocks.FIRE_GEYSER)) {
                            continue;
                        }
                        if (dy >= height - 1 && dist < 0.72) {
                            GenUtil.set(level, pos, dy == height - 1 ? (sulfurStyle ? fumarole : Blocks.LAVA.defaultBlockState()) : Blocks.AIR.defaultBlockState());
                        } else if (dy == height) {
                            GenUtil.set(level, pos, dist < 1.15 ? (sulfurStyle ? fumarole : crust) : (sulfurStyle ? sulfur : sinter));
                        } else if (dist < outerR * 0.45) {
                            GenUtil.set(level, pos, sulfurStyle ? fumarole : (dy >= height - 2 ? obsidian : vein));
                        } else {
                            float roll = random.nextFloat();
                            BlockState wall = sulfurStyle
                                    ? (roll < 0.52f ? sulfur : (roll < 0.82f ? sinter : fumarole))
                                    : (t > 0.72 && roll < 0.38f ? sinter : (roll < 0.22f ? vein : (roll < 0.58f ? charred : (roll < 0.82f ? scoria : obsidian))));
                            GenUtil.set(level, pos, wall);
                        }
                    }
                }

                if (!sulfurStyle && dy == height / 2 && n == 0) {
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        if (random.nextFloat() < 0.55f) {
                            int fx = ix + dir.getStepX() * (Mth.ceil(outerR));
                            int fz = iz + dir.getStepZ() * (Mth.ceil(outerR));
                            pos.set(fx, baseY + dy, fz);
                            GenUtil.setIfSoft(level, pos, obsidian);
                            pos.set(fx, baseY + dy - 1, fz);
                            if (GenUtil.get(level, pos).isAir()) {
                                GenUtil.set(level, pos, pod);
                            }
                        }
                    }
                }
            }
            placed = true;
        }
        return placed;
    }

    private boolean obsidianFlow(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_1 || world.inVolcanoCrater(origin.getX(), origin.getZ(), 6.0) || origin.getY() <= WuxingWorld.LAVA_LEVEL + 1) {
            return false;
        }
        BlockState startGround = GenUtil.get(level, origin.below());
        if (!startGround.is(ModTags.FIRE_GROUND) || !startGround.getFluidState().isEmpty()) {
            return false;
        }

        BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
        BlockState vitrified = ModBlocks.VITRIFIED_SLAG_GLASS.get().defaultBlockState();
        BlockState vein = ModBlocks.EMBER_VEIN_ROCK.get().defaultBlockState();
        BlockState crust = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
        BlockState charred = ModBlocks.CHARRED_ROCK.get().defaultBlockState();
        BlockState lotus = ModBlocks.BLAZING_LOTUS.get().defaultBlockState();
        BlockState thorn = ModBlocks.EMBER_CRYSTAL_THORN.get().defaultBlockState();
        boolean glassMode = zone == WuxingWorld.SUBZONE_2;

        double ang = random.nextDouble() * Math.PI * 2.0;
        double cx = origin.getX() + 0.5;
        double cz = origin.getZ() + 0.5;
        int steps = Mth.nextInt(random, 10, 18);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;

        for (int s = 0; s < steps; s++) {
            ang += (random.nextDouble() - 0.5) * 0.45;
            cx += Math.cos(ang) * 1.15;
            cz += Math.sin(ang) * 1.15;
            double taper = Math.sin(Math.PI * (s + 1.0) / (steps + 1.0));
            double radius = 1.1 + 1.6 * taper;
            int rCeil = Mth.ceil(radius);
            int ix = Mth.floor(cx);
            int iz = Mth.floor(cz);

            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d > radius) {
                        continue;
                    }
                    int x = ix + dx;
                    int z = iz + dz;
                    pos.set(x, 64, z);
                    if (!GenUtil.canWrite(level, pos)) {
                        continue;
                    }
                    int sy = GenUtil.surface(level, x, z) - 1;
                    if (sy <= WuxingWorld.LAVA_LEVEL || Math.abs(sy - origin.getY()) > 6) {
                        continue;
                    }
                    pos.set(x, sy, z);
                    BlockState cur = GenUtil.get(level, pos);
                    if (!cur.is(ModTags.FIRE_GROUND) || cur.is(ModBlocks.FIRE_GEYSER) || !cur.getFluidState().isEmpty()) {
                        continue;
                    }
                    BlockState chosen;
                    if (d < radius * 0.38) {
                        chosen = glassMode ? vitrified : (random.nextFloat() < 0.28f ? crust : vein);
                    } else if (d < radius * 0.82) {
                        chosen = obsidian;
                    } else {
                        chosen = glassMode ? obsidian : (random.nextBoolean() ? obsidian : charred);
                    }
                    GenUtil.set(level, pos, chosen);
                    placed = true;
                    if (d >= radius * 0.72 && random.nextFloat() < 0.10f) {
                        pos.set(x, sy + 1, z);
                        GenUtil.setIfSoft(level, pos, glassMode ? thorn : lotus);
                    }
                }
            }
        }
        return placed;
    }

    private boolean boilingTerrace(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        int x0 = origin.getX();
        int z0 = origin.getZ();
        if (world.surfaceSubZone(x0, z0) != WuxingWorld.SUBZONE_1
                || world.inVolcanoCrater(x0, z0, 12.0)
                || origin.getY() <= WuxingWorld.LAVA_LEVEL + 2) {
            return false;
        }
        int baseY = origin.getY() - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int cx = x0 + dir.getStepX() * 6;
            int cz = z0 + dir.getStepZ() * 6;
            if (!GenUtil.canWrite(level, pos.set(cx, 64, cz))) {
                return false;
            }
            int sy = GenUtil.surface(level, cx, cz) - 1;
            if (Math.abs(sy - baseY) > 4 || sy <= WuxingWorld.LAVA_LEVEL + 1) {
                return false;
            }
        }

        BlockState sulfur = ModBlocks.SULFUR_SINTER_BLOCK.get().defaultBlockState();
        BlockState sinter = ModBlocks.GEYSER_CRUST.get().defaultBlockState();
        BlockState fumarole = ModBlocks.FUMAROLE_VENT_ROCK.get().defaultBlockState();
        BlockState crust = ModBlocks.MOLTEN_CRUST.get().defaultBlockState();
        BlockState crystal = ModBlocks.SULFUR_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState lotus = ModBlocks.BLAZING_LOTUS.get().defaultBlockState();

        double maxR = 7.4 + random.nextDouble() * 1.8;
        double phase = random.nextDouble() * Math.PI * 2.0;
        int ir = Mth.ceil(maxR) + 2;

        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double ang = Math.atan2(dz, dx);
                double lobe = 1.0 + 0.12 * Math.sin(ang * 3.0 + phase) + 0.07 * Math.cos(ang * 5.0 - phase);
                double d = Math.hypot(dx, dz) / lobe;
                if (d > maxR) {
                    continue;
                }
                int px = x0 + dx;
                int pz = z0 + dz;
                if (!GenUtil.canWrite(level, pos.set(px, 64, pz))) {
                    continue;
                }
                int gy = GenUtil.surface(level, px, pz) - 1;
                int tier = d < maxR * 0.38 ? 2 : (d < maxR * 0.70 ? 1 : 0);
                int rimY = baseY + tier;
                double tierInner = tier == 2 ? 0.0 : (tier == 1 ? maxR * 0.38 : maxR * 0.70);
                double tierOuter = tier == 2 ? maxR * 0.38 : (tier == 1 ? maxR * 0.70 : maxR);
                boolean isRim = d >= tierOuter - 0.85 || (tier < 2 && d <= tierInner + 0.45);
                boolean inPool = !isRim && (tier == 2 ? d > 1.25 : d > tierInner + 0.55);

                for (int y = Math.min(gy, rimY - 2); y <= rimY; y++) {
                    pos.set(px, y, pz);
                    if (y == rimY && inPool) {
                        GenUtil.set(level, pos, Blocks.LAVA.defaultBlockState());
                    } else if (y == rimY - 1 && inPool) {
                        GenUtil.set(level, pos, crust);
                    } else {
                        GenUtil.set(level, pos, (y == rimY && random.nextFloat() < 0.65f) ? sulfur : sinter);
                    }
                }
                for (int cy = rimY + 1; cy <= Math.max(gy, rimY) + 5; cy++) {
                    if (GenUtil.isSoft(GenUtil.get(level, pos.set(px, cy, pz)))) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                if (isRim && random.nextFloat() < 0.26f) {
                    GenUtil.setIfSoft(level, pos.set(px, rimY + 1, pz), random.nextFloat() < 0.72f ? crystal : lotus);
                }
            }
        }

        int spireH = Mth.nextInt(random, 3, 5);
        for (int dy = 0; dy <= spireH; dy++) {
            GenUtil.set(level, pos.set(x0, baseY + 2 + dy, z0), dy == spireH ? fumarole : sulfur);
            if (dy <= 1) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    GenUtil.set(level, pos.set(x0 + dir.getStepX(), baseY + 2 + dy, z0 + dir.getStepZ()), dy == 1 ? fumarole : sinter);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            double ga = phase + i * (Math.PI * 2.0 / 3.0);
            int gx = x0 + Mth.floor(Math.cos(ga) * (maxR * 0.52) + 0.5);
            int gz = z0 + Mth.floor(Math.sin(ga) * (maxR * 0.52) + 0.5);
            if (GenUtil.canWrite(level, pos.set(gx, baseY + 1, gz))) {
                GenUtil.set(level, pos, ModBlocks.FIRE_GEYSER.get().defaultBlockState());
                GenUtil.set(level, pos.below(), crust);
                GenUtil.set(level, pos.above(), Blocks.AIR.defaultBlockState());
                level.scheduleTick(pos.immutable(), ModBlocks.FIRE_GEYSER.get(), 20 + random.nextInt(80));
            }
        }
        return true;
    }

    private boolean basaltPillars(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_2
                || world.inVolcanoCrater(origin.getX(), origin.getZ(), 10.0)
                || origin.getY() <= WuxingWorld.LAVA_LEVEL + 2) {
            return false;
        }
        BlockState basalt = ModBlocks.COLUMNAR_BASALT_ROCK.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState vitrified = ModBlocks.VITRIFIED_SLAG_GLASS.get().defaultBlockState();
        BlockState thorn = ModBlocks.EMBER_CRYSTAL_THORN.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int columns = Mth.nextInt(random, 7, 13);
        int peakH = Mth.nextInt(random, 6, 11);
        boolean placed = false;

        for (int n = 0; n < columns; n++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = n == 0 ? 0.0 : 1.0 + random.nextDouble() * 3.4;
            int px = origin.getX() + Mth.floor(Math.cos(ang) * dist + 0.5);
            int pz = origin.getZ() + Mth.floor(Math.sin(ang) * dist + 0.5);
            if (!GenUtil.canWrite(level, pos.set(px, 64, pz))) {
                continue;
            }
            int sy = GenUtil.surface(level, px, pz) - 1;
            if (sy <= WuxingWorld.LAVA_LEVEL + 1 || Math.abs(sy - origin.getY()) > 5) {
                continue;
            }
            if (!GenUtil.get(level, pos.set(px, sy, pz)).is(ModTags.FIRE_GROUND)) {
                continue;
            }
            int colH = Math.max(2, Mth.floor(peakH * (1.0 - dist / 5.2)) + Mth.nextInt(random, -1, 1));
            for (int dy = -2; dy <= colH; dy++) {
                pos.set(px, sy + dy, pz);
                GenUtil.set(level, pos, (dy == colH && n == 0 && random.nextFloat() < 0.65f) ? vitrified : basalt);
            }
            if (colH <= 3 && random.nextFloat() < 0.25f) {
                GenUtil.setIfSoft(level, pos.set(px, sy + colH + 1, pz), thorn);
            }
            placed = true;
        }
        return placed;
    }

    private boolean vitrifiedSanctum(WorldGenLevel level, BlockPos origin, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        int x0 = origin.getX();
        int z0 = origin.getZ();
        if (world.surfaceSubZone(x0, z0) != WuxingWorld.SUBZONE_2
                || world.inVolcanoCrater(x0, z0, 14.0)
                || origin.getY() <= WuxingWorld.LAVA_LEVEL + 3) {
            return false;
        }
        int baseY = origin.getY() - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int cx = x0 + dir.getStepX() * 7;
            int cz = z0 + dir.getStepZ() * 7;
            if (!GenUtil.canWrite(level, pos.set(cx, 64, cz))) {
                return false;
            }
            int sy = GenUtil.surface(level, cx, cz) - 1;
            if (Math.abs(sy - baseY) > 4 || sy <= WuxingWorld.LAVA_LEVEL + 1) {
                return false;
            }
        }

        BlockState basalt = ModBlocks.COLUMNAR_BASALT_ROCK.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState vitrified = ModBlocks.VITRIFIED_SLAG_GLASS.get().defaultBlockState();
        BlockState obsidian = ModBlocks.OBSIDIAN_FLOW_STONE.get().defaultBlockState();
        BlockState ash = ModBlocks.ASH_SOIL.get().defaultBlockState();
        BlockState thorn = ModBlocks.EMBER_CRYSTAL_THORN.get().defaultBlockState();
        BlockState pod = ModBlocks.EMBER_POD.get().defaultBlockState();

        double radius = 7.2 + random.nextDouble() * 1.4;
        int ir = Mth.ceil(radius) + 2;
        double rot = random.nextDouble() * Math.PI * 2.0;

        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > radius + 0.8) {
                    continue;
                }
                int px = x0 + dx;
                int pz = z0 + dz;
                if (!GenUtil.canWrite(level, pos.set(px, 64, pz))) {
                    continue;
                }
                int gy = GenUtil.surface(level, px, pz) - 1;
                int floorY = d < radius - 1.2 ? Mth.clamp(gy, baseY - 1, baseY + 1) : gy;
                double ang = Math.atan2(dz, dx);
                boolean ray = Math.abs(Math.sin((ang - rot) * 4.0)) < 0.22 && d < radius - 0.8;
                for (int y = Math.min(gy, floorY - 1); y <= floorY; y++) {
                    BlockState topMat = d < 2.2 ? vitrified : (ray ? (d < 4.5 ? vitrified : obsidian) : (d > radius - 1.3 ? basalt : ash));
                    GenUtil.set(level, pos.set(px, y, pz), y == floorY ? topMat : basalt);
                }
                for (int cy = floorY + 1; cy <= Math.max(gy, floorY) + 4; cy++) {
                    if (GenUtil.isSoft(GenUtil.get(level, pos.set(px, cy, pz)))) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                if (d > 2.8 && d < radius - 1.6 && ray && random.nextFloat() < 0.22f) {
                    GenUtil.setIfSoft(level, pos.set(px, floorY + 1, pz), thorn);
                }
            }
        }

        int pillars = 8;
        for (int i = 0; i < pillars; i++) {
            double ang = rot + i * (Math.PI * 2.0 / pillars);
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            int px = x0 + Mth.floor(cos * radius + 0.5);
            int pz = z0 + Mth.floor(sin * radius + 0.5);
            if (!GenUtil.canWrite(level, pos.set(px, 64, pz))) {
                continue;
            }
            int py = GenUtil.surface(level, px, pz) - 1;
            int h = Mth.nextInt(random, 7, 13);
            for (int dy = -2; dy <= h; dy++) {
                double t = Math.max(0.0, dy) / (double) h;
                int leanX = px - Mth.floor(cos * t * t * 1.4 + 0.5);
                int leanZ = pz - Mth.floor(sin * t * t * 1.4 + 0.5);
                if (!GenUtil.canWrite(level, pos.set(leanX, py + dy, leanZ))) {
                    continue;
                }
                GenUtil.set(level, pos, dy >= h - 1 ? vitrified : basalt);
                if (dy <= 2) {
                    GenUtil.setIfSoft(level, pos.set(px, py + dy, pz), basalt);
                }
            }
        }

        int spireH = Mth.nextInt(random, 9, 13);
        for (int dy = -1; dy <= spireH; dy++) {
            GenUtil.set(level, pos.set(x0, baseY + dy, z0), (dy % 3 == 0 || dy >= spireH - 1) ? vitrified : basalt);
            if (dy <= 3) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    GenUtil.set(level, pos.set(x0 + dir.getStepX(), baseY + dy, z0 + dir.getStepZ()), dy == 3 ? vitrified : basalt);
                }
            } else if (dy == 6) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockPos arm = new BlockPos(x0 + dir.getStepX(), baseY + dy, z0 + dir.getStepZ());
                    GenUtil.set(level, arm, obsidian);
                    if (GenUtil.get(level, arm.below()).isAir()) {
                        GenUtil.set(level, arm.below(), pod);
                    }
                }
            }
        }
        return true;
    }

    private boolean groundCover(WorldGenLevel level, ChunkPos chunk, RandomSource random) {
        WuxingWorld world = GenUtil.world(level);
        BlockState cinderGrass = ModBlocks.CINDER_GRASS.get().defaultBlockState();
        BlockState ashFern = ModBlocks.ASH_FERN.get().defaultBlockState();
        BlockState lotus = ModBlocks.BLAZING_LOTUS.get().defaultBlockState();
        BlockState ashCarpet = ModBlocks.VOLCANIC_ASH_CARPET.get().defaultBlockState();
        BlockState sulfurCrystal = ModBlocks.SULFUR_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState crystalThorn = ModBlocks.EMBER_CRYSTAL_THORN.get().defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;
        int minX = chunk.getMinBlockX();
        int minZ = chunk.getMinBlockZ();

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = minX + dx;
                int z = minZ + dz;
                int y = GenUtil.surface(level, x, z);
                if (y <= WuxingWorld.LAVA_LEVEL) {
                    continue;
                }
                pos.set(x, y, z);
                if (!level.getBiome(pos).is(WuxingKeys.FIRE) || !GenUtil.get(level, pos).isAir()) {
                    continue;
                }
                BlockState below = GenUtil.get(level, pos.below());
                if (!below.is(ModTags.FIRE_GROUND) || below.is(ModBlocks.FIRE_GEYSER)) {
                    continue;
                }

                int zone = world.surfaceSubZone(x, z);
                float roll = random.nextFloat();
                if (zone == WuxingWorld.SUBZONE_2) {
                    if (below.is(ModBlocks.ASH_SOIL) && roll < 0.18f) {
                        GenUtil.set(level, pos, ashCarpet);
                        placed = true;
                    } else if (roll < 0.25f) {
                        GenUtil.set(level, pos, ashFern);
                        placed = true;
                    } else if (roll < 0.30f) {
                        GenUtil.set(level, pos, crystalThorn);
                        placed = true;
                    }
                    continue;
                }

                if (zone == WuxingWorld.SUBZONE_1) {
                    if (roll < 0.085f) {
                        GenUtil.set(level, pos, sulfurCrystal);
                        placed = true;
                    } else if (roll < 0.125f) {
                        GenUtil.set(level, pos, lotus);
                        placed = true;
                    } else if (roll < 0.165f) {
                        GenUtil.set(level, pos, cinderGrass);
                        placed = true;
                    }
                    continue;
                }

                if (below.is(ModBlocks.ASH_SOIL) || y >= 98) {
                    if (roll < 0.15f) {
                        GenUtil.set(level, pos, ashCarpet);
                        placed = true;
                    } else if (roll < 0.23f) {
                        GenUtil.set(level, pos, ashFern);
                        placed = true;
                    } else if (roll < 0.28f) {
                        GenUtil.set(level, pos, cinderGrass);
                        placed = true;
                    }
                    continue;
                }

                if (below.is(ModBlocks.MOLTEN_CRUST) || below.is(ModBlocks.EMBER_VEIN_ROCK) || y <= WuxingWorld.LAVA_LEVEL + 4) {
                    if (roll < 0.08f) {
                        GenUtil.set(level, pos, lotus);
                        placed = true;
                    } else if (roll < 0.18f) {
                        GenUtil.set(level, pos, cinderGrass);
                        placed = true;
                    }
                    continue;
                }

                if (roll < 0.085f) {
                    GenUtil.set(level, pos, cinderGrass);
                    placed = true;
                } else if (roll < 0.130f) {
                    GenUtil.set(level, pos, ashFern);
                    placed = true;
                } else if (roll < 0.150f) {
                    GenUtil.set(level, pos, lotus);
                    placed = true;
                }
            }
        }
        return placed;
    }
}
