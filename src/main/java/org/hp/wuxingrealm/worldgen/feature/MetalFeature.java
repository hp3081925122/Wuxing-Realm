package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.hp.wuxingrealm.block.BrokenBladeBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class MetalFeature extends Feature<MetalConfiguration> {
    public MetalFeature() {
        super(MetalConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<MetalConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        WuxingWorld world = GenUtil.world(level);
        return switch (context.config().type()) {
            case GROUND_COVER -> groundCover(level, random, new ChunkPos(origin), world);
            case BLADE_OUTCROP -> bladeOutcrop(level, random, origin, world);
            case STAR_CRATER -> starCrater(level, random, origin, world);
            case MAGNETIC_FLOATING_RING -> magneticFloatingRing(level, random, origin, world);
            case GILDED_FORGE_PILLARS -> gildedForgePillars(level, random, origin, world);
            case ANCIENT_SWORD_FORGE -> ancientSwordForge(level, random, origin, world);
        };
    }

    private boolean groundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk, WuxingWorld world) {
        boolean placed = false;
        for (int i = 0; i < 52; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            if (y > 118 || y > 96 && random.nextFloat() < 0.60f) {
                continue;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isEmptyBlock(pos) || !level.getBiome(pos).is(WuxingKeys.METAL)) {
                continue;
            }
            BlockState below = level.getBlockState(pos.below());
            if (!below.is(ModTags.METAL_GROUND)) {
                continue;
            }
            int zone = world.surfaceSubZone(x, z);
            int roll = random.nextInt(100);
            if (zone == WuxingWorld.SUBZONE_1) {
                if (roll < 60) {
                    level.setBlock(pos, ModBlocks.ARC_SPARK_FERN.get().defaultBlockState(), 2);
                } else if (roll < 85) {
                    level.setBlock(pos, ModBlocks.BLADE_GRASS.get().defaultBlockState(), 2);
                } else {
                    level.setBlock(pos, ModBlocks.IRON_THORN.get().defaultBlockState(), 2);
                }
            } else if (zone == WuxingWorld.SUBZONE_2) {
                if (roll < 52) {
                    level.setBlock(pos, ModBlocks.GILDED_SPEAR_GRASS.get().defaultBlockState(), 2);
                } else if (roll < 74) {
                    Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                    level.setBlock(pos, ModBlocks.BROKEN_BLADE_REMNANT.get().defaultBlockState().setValue(BrokenBladeBlock.FACING, dir), 2);
                } else if (roll < 90) {
                    if (level.isEmptyBlock(pos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.TALL_BLADE_GRASS.get().defaultBlockState(), pos, 2);
                    }
                } else {
                    level.setBlock(pos, ModBlocks.BLADE_GRASS.get().defaultBlockState(), 2);
                }
            } else {
                if (roll < 44) {
                    level.setBlock(pos, ModBlocks.BLADE_GRASS.get().defaultBlockState(), 2);
                } else if (roll < 66) {
                    if (level.isEmptyBlock(pos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.TALL_BLADE_GRASS.get().defaultBlockState(), pos, 2);
                    }
                } else if (roll < 80) {
                    level.setBlock(pos, ModBlocks.IRON_THORN.get().defaultBlockState(), 2);
                } else {
                    Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                    level.setBlock(pos, ModBlocks.BROKEN_BLADE_REMNANT.get().defaultBlockState().setValue(BrokenBladeBlock.FACING, dir), 2);
                }
            }
            placed = true;
        }
        return placed;
    }

    private boolean bladeOutcrop(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_0
                || origin.getY() > 112 || GenUtil.get(level, origin.below()).isAir()
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 18.0)) {
            return false;
        }
        BlockState frost = ModBlocks.FROST_BLADE_ROCK.get().defaultBlockState();
        BlockState ferric = ModBlocks.FERRIC_STONE.get().defaultBlockState();
        BlockState rusted = ModBlocks.RUSTED_STONE.get().defaultBlockState();
        BlockState gilded = ModBlocks.GILDED_FERRIC_ROCK.get().defaultBlockState();

        double mainYaw = random.nextDouble() * Math.PI * 2.0;
        int blades = Mth.nextInt(random, 2, 3);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;

        for (int b = 0; b < blades; b++) {
            int ox = origin.getX() + (b == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int oz = origin.getZ() + (b == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int oy = GenUtil.surface(level, ox, oz);
            if (Math.abs(oy - origin.getY()) > 6 || oy <= WuxingWorld.UNDERGROUND_TOP) {
                continue;
            }
            double yaw = mainYaw + (random.nextDouble() - 0.5) * 0.25;
            double tilt = 0.45 + random.nextDouble() * 0.25;
            double dx = Math.cos(yaw) * Math.sin(tilt);
            double dz = Math.sin(yaw) * Math.sin(tilt);
            double dy = Math.cos(tilt);
            double sx = -Math.sin(yaw);
            double sz = Math.cos(yaw);
            int len = Mth.nextInt(random, 8, 14) - b * 2;
            double halfW = 1.6 + random.nextDouble() * 0.8;

            for (double s = -2.5; s <= len; s += 0.45) {
                double t = Math.max(0.0, s / len);
                double w = Math.max(0.4, halfW * (1.0 - t * 0.7));
                for (double u = -w; u <= w; u += 0.45) {
                    for (double v = -0.6; v <= 0.6; v += 0.5) {
                        int px = Mth.floor(ox + dx * s + sx * u - dz * v);
                        int py = Mth.floor(oy + dy * s);
                        int pz = Mth.floor(oz + dz * s + sz * u + dx * v);
                        pos.set(px, py, pz);
                        BlockState pick;
                        if (Math.abs(u) > w - 0.55 || s > len - 1.8) {
                            pick = frost;
                        } else if (random.nextFloat() < 0.08f) {
                            pick = gilded;
                        } else if (random.nextFloat() < 0.25f) {
                            pick = rusted;
                        } else {
                            pick = ferric;
                        }
                        GenUtil.set(level, pos, pick);
                    }
                }
            }
            placed = true;
        }
        return placed;
    }

    private boolean starCrater(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_1
                || origin.getY() > 102 || GenUtil.get(level, origin.below()).isAir()
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 20.0)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        int cy = GenUtil.surface(level, cx, cz);
        if (cy < 72 || Math.abs(GenUtil.surface(level, cx + 4, cz) - cy) > 4) {
            return false;
        }

        BlockState regolith = ModBlocks.STAR_IRON_REGOLITH.get().defaultBlockState();
        BlockState magnet = ModBlocks.POLARIZED_MAGNET_STONE.get().defaultBlockState();
        BlockState levCore = ModBlocks.MAGNETIC_LEVITATION_CORE.get().defaultBlockState();
        BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
        BlockState spark = ModBlocks.ARC_SPARK_FERN.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        double rOuter = 4.5 + random.nextDouble() * 1.8;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > rOuter + 1.4 || !GenUtil.canWrite(level, pos.set(cx + dx, cy, cz + dz))) {
                    continue;
                }
                int sy = GenUtil.surface(level, cx + dx, cz + dz);
                if (Math.abs(sy - cy) > 5) {
                    continue;
                }
                if (d < rOuter - 1.5) {
                    GenUtil.set(level, pos.set(cx + dx, cy - 1, cz + dz), d < 1.3 ? magnet : regolith);
                    GenUtil.set(level, pos.set(cx + dx, cy, cz + dz), air);
                    GenUtil.set(level, pos.set(cx + dx, cy + 1, cz + dz), air);
                } else if (d <= rOuter + 0.6) {
                    int rimH = d < rOuter ? 1 : 0;
                    for (int y = -1; y <= rimH; y++) {
                        GenUtil.set(level, pos.set(cx + dx, sy + y, cz + dz), random.nextFloat() < 0.35f ? magnet : regolith);
                    }
                    if (random.nextFloat() < 0.28f) {
                        GenUtil.setIfSoft(level, pos.set(cx + dx, sy + rimH + 1, cz + dz), spark);
                    }
                }
            }
        }

        int hoverY = cy + Mth.nextInt(random, 4, 6);
        GenUtil.set(level, pos.set(cx, hoverY, cz), levCore);
        GenUtil.set(level, pos.set(cx, hoverY + 1, cz), steel);
        GenUtil.set(level, pos.set(cx, hoverY - 1, cz), magnet);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.7f) {
                GenUtil.set(level, pos.set(cx + dir.getStepX(), hoverY, cz + dir.getStepZ()), regolith);
            }
        }
        return true;
    }

    private boolean magneticFloatingRing(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_1
                || origin.getY() > 102 || GenUtil.get(level, origin.below()).isAir()
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 28.0)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        int base = GenUtil.surface(level, cx, cz);
        if (base < 72
                || Math.abs(GenUtil.surface(level, cx + 9, cz) - base) > 5
                || Math.abs(GenUtil.surface(level, cx - 9, cz) - base) > 5
                || Math.abs(GenUtil.surface(level, cx, cz + 9) - base) > 5
                || Math.abs(GenUtil.surface(level, cx, cz - 9) - base) > 5) {
            return false;
        }

        BlockState regolith = ModBlocks.STAR_IRON_REGOLITH.get().defaultBlockState();
        BlockState magnetStone = ModBlocks.POLARIZED_MAGNET_STONE.get().defaultBlockState();
        BlockState levCore = ModBlocks.MAGNETIC_LEVITATION_CORE.get().defaultBlockState();
        BlockState lodeCore = ModBlocks.LODESTONE_CORE.get().defaultBlockState();
        BlockState magnetPillarY = ModBlocks.MAGNET_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
        BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
        BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState spark = ModBlocks.ARC_SPARK_FERN.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 11.2 || !GenUtil.canWrite(level, pos.set(cx + dx, base, cz + dz))) {
                    continue;
                }
                for (int y = -3; y <= 0; y++) {
                    BlockState top;
                    if (d < 2.2) {
                        top = d < 0.9 ? levCore : forged;
                    } else if (Math.abs(d - 5.5) < 0.85 || Math.abs(d - 9.4) < 0.85) {
                        top = magnetStone;
                    } else if (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) {
                        top = forged;
                    } else {
                        top = regolith;
                    }
                    GenUtil.set(level, pos.set(cx + dx, base + y, cz + dz), y == 0 ? top : regolith);
                }
                for (int y = 1; y <= 5; y++) {
                    GenUtil.set(level, pos.set(cx + dx, base + y, cz + dz), air);
                }
                if (d > 9.8 && random.nextFloat() < 0.30f) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, base + 1, cz + dz), spark);
                }
            }
        }

        double rot = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = rot + i * (Math.PI / 3.0);
            double px = cx + 0.5 + Math.cos(ang) * 9.5;
            double pz = cz + 0.5 + Math.sin(ang) * 9.5;
            double inX = -Math.cos(ang) * 0.22;
            double inZ = -Math.sin(ang) * 0.22;
            int h = Mth.nextInt(random, 8, 11);
            for (int y = 0; y <= h; y++) {
                int bx = Mth.floor(px + inX * y);
                int bz = Mth.floor(pz + inZ * y);
                if (!GenUtil.canWrite(level, pos.set(bx, base + y, bz))) {
                    continue;
                }
                GenUtil.set(level, pos, y == h ? levCore : (y % 3 == 0 ? forged : magnetPillarY));
                if (y <= 2) {
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        if (GenUtil.canWrite(level, pos.set(bx + dir.getStepX(), base + y, bz + dir.getStepZ()))) {
                            GenUtil.set(level, pos, y == 2 ? magnetStone : forged);
                        }
                    }
                }
            }
        }

        int centerHover = base + 10;
        for (int dy = -2; dy <= 2; dy++) {
            int rad = Math.abs(dy) == 2 ? 0 : (Math.abs(dy) == 1 ? 1 : 2);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > rad + 1) {
                        continue;
                    }
                    pos.set(cx + dx, centerHover + dy, cz + dz);
                    if (!GenUtil.canWrite(level, pos)) {
                        continue;
                    }
                    BlockState pick = (dx == 0 && dy == 0 && dz == 0) ? lodeCore
                            : (Math.abs(dy) == 2 ? steel : (Math.abs(dx) + Math.abs(dz) == 0 ? levCore : magnetStone));
                    GenUtil.set(level, pos, pick);
                }
            }
        }
        for (int cy = base + 4; cy <= centerHover - 3; cy++) {
            GenUtil.set(level, pos.set(cx, cy, cz), chainY);
        }

        for (int b = 0; b < 6; b++) {
            double ang = rot + Math.PI / 6.0 + b * (Math.PI / 3.0);
            int bx = cx + Mth.floor(Math.cos(ang) * 6.2);
            int bz = cz + Mth.floor(Math.sin(ang) * 6.2);
            int by = base + 6 + (b % 3) * 2;
            if (!GenUtil.canWrite(level, pos.set(bx, by, bz))) {
                continue;
            }
            GenUtil.set(level, pos.set(bx, by, bz), levCore);
            GenUtil.set(level, pos.set(bx, by + 1, bz), steel);
            GenUtil.set(level, pos.set(bx, by - 1, bz), magnetStone);
            GenUtil.setIfSoft(level, pos.set(bx, by - 2, bz), chainY);
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            if (GenUtil.canWrite(level, pos.set(bx + side.getStepX(), by, bz + side.getStepZ()))) {
                GenUtil.set(level, pos, regolith);
            }
        }
        return true;
    }

    private boolean gildedForgePillars(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_2
                || origin.getY() > 114 || GenUtil.get(level, origin.below()).isAir()
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 20.0)) {
            return false;
        }
        BlockState bronze = ModBlocks.TEMPERED_BRONZE_PLATE.get().defaultBlockState();
        BlockState slag = ModBlocks.AURIC_SLAG_ROCK.get().defaultBlockState();
        BlockState anvil = ModBlocks.QUENCHED_ANVIL_BLOCK.get().defaultBlockState();
        BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
        BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);

        int count = Mth.nextInt(random, 2, 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int n = 0; n < count; n++) {
            int px = origin.getX() + (n == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int pz = origin.getZ() + (n == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int py = GenUtil.surface(level, px, pz);
            if (py < 74 || Math.abs(py - origin.getY()) > 5 || !GenUtil.canWrite(level, pos.set(px, py, pz))) {
                continue;
            }
            int h = n == 0 ? Mth.nextInt(random, 6, 9) : Mth.nextInt(random, 3, 6);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        continue;
                    }
                    if (GenUtil.canWrite(level, pos.set(px + dx, py, pz + dz))) {
                        GenUtil.set(level, pos, dx == 0 && dz == 0 ? bronze : slag);
                        GenUtil.set(level, pos.below(), slag);
                    }
                }
            }
            for (int y = 1; y <= h; y++) {
                BlockState state = y == h ? anvil : (y % 3 == 0 ? gilded : bronze);
                GenUtil.set(level, pos.set(px, py + y, pz), state);
            }
            if (n == 0) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (random.nextBoolean() && GenUtil.canWrite(level, pos.set(px + dir.getStepX(), py + h, pz + dir.getStepZ()))) {
                        GenUtil.set(level, pos, bronze);
                        GenUtil.setIfSoft(level, pos.below(), chainY);
                    }
                }
            }
            placed = true;
        }
        return placed;
    }

    private boolean ancientSwordForge(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_2
                || origin.getY() > 114 || GenUtil.get(level, origin.below()).isAir()
                || world.inSwordShrineArea(origin.getX(), origin.getZ(), 28.0)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        int base = GenUtil.surface(level, cx, cz);
        if (base < 74
                || Math.abs(GenUtil.surface(level, cx + 9, cz) - base) > 5
                || Math.abs(GenUtil.surface(level, cx - 9, cz) - base) > 5
                || Math.abs(GenUtil.surface(level, cx, cz + 9) - base) > 5
                || Math.abs(GenUtil.surface(level, cx, cz - 9) - base) > 5) {
            return false;
        }

        BlockState bronze = ModBlocks.TEMPERED_BRONZE_PLATE.get().defaultBlockState();
        BlockState slag = ModBlocks.AURIC_SLAG_ROCK.get().defaultBlockState();
        BlockState anvil = ModBlocks.QUENCHED_ANVIL_BLOCK.get().defaultBlockState();
        BlockState forged = ModBlocks.FORGED_IRON_BLOCK.get().defaultBlockState();
        BlockState steel = ModBlocks.KEEN_STEEL_BLOCK.get().defaultBlockState();
        BlockState gilded = ModBlocks.GILDED_SWORD_BLOCK.get().defaultBlockState();
        BlockState chainY = ModBlocks.HEAVY_IRON_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState spear = ModBlocks.GILDED_SPEAR_GRASS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        boolean alongX = random.nextBoolean();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int oct = Math.max(ax, az) + Math.min(ax, az) / 2;
                if (oct > 11 || !GenUtil.canWrite(level, pos.set(cx + dx, base, cz + dz))) {
                    continue;
                }
                int topY = oct <= 5 ? base + 1 : base;
                for (int y = base - 3; y <= topY; y++) {
                    BlockState pick;
                    if (y < topY) {
                        pick = slag;
                    } else if (ax <= 1 && az <= 1) {
                        pick = (ax == 0 && az == 0) ? anvil : gilded;
                    } else if ((ax == 0 || az == 0) && oct <= 8) {
                        pick = anvil;
                    } else if (oct == 5 || oct == 10) {
                        pick = forged;
                    } else {
                        pick = bronze;
                    }
                    GenUtil.set(level, pos.set(cx + dx, y, cz + dz), pick);
                }
                for (int y = topY + 1; y <= topY + 6; y++) {
                    GenUtil.set(level, pos.set(cx + dx, y, cz + dz), air);
                }
                if (oct == 11 && random.nextFloat() < 0.35f) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, topY + 1, cz + dz), spear);
                }
            }
        }

        int[][] corners = {{-6, -4}, {6, -4}, {-6, 4}, {6, 4}};
        int gantryTop = base + 10;
        for (int[] c : corners) {
            int px = cx + (alongX ? c[0] : c[1]);
            int pz = cz + (alongX ? c[1] : c[0]);
            if (!GenUtil.canWrite(level, pos.set(px, base, pz))) {
                continue;
            }
            for (int y = base + 1; y <= gantryTop; y++) {
                GenUtil.set(level, pos.set(px, y, pz), y == gantryTop ? gilded : (y % 3 == 0 ? anvil : forged));
            }
        }
        for (int span = -4; span <= 4; span++) {
            for (int end : new int[]{-6, 6}) {
                int bx = cx + (alongX ? end : span);
                int bz = cz + (alongX ? span : end);
                if (GenUtil.canWrite(level, pos.set(bx, gantryTop, bz))) {
                    GenUtil.set(level, pos, Math.abs(span) <= 1 ? gilded : bronze);
                }
            }
        }

        int swordY = base + 6;
        for (int s = -7; s <= 7; s++) {
            int halfW = s >= 5 ? 0 : (s == 4 ? 2 : 1);
            for (int w = -halfW; w <= halfW; w++) {
                int bx = cx + (alongX ? s : w);
                int bz = cz + (alongX ? w : s);
                if (!GenUtil.canWrite(level, pos.set(bx, swordY, bz))) {
                    continue;
                }
                BlockState bladeMat;
                if (s == 4) {
                    bladeMat = Math.abs(w) == 2 ? steel : gilded;
                } else if (s > 4) {
                    bladeMat = s == 7 ? gilded : forged;
                } else if (w == 0) {
                    bladeMat = (Math.floorMod(s, 2) == 0) ? anvil : forged;
                } else {
                    bladeMat = steel;
                }
                GenUtil.set(level, pos, bladeMat);
            }
            if (s == -4 || s == 3) {
                int bx = cx + (alongX ? s : 0);
                int bz = cz + (alongX ? 0 : s);
                for (int cy = swordY + 1; cy <= gantryTop; cy++) {
                    if (GenUtil.canWrite(level, pos.set(bx, cy, bz))) {
                        GenUtil.set(level, pos, chainY);
                    }
                }
            }
        }

        Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (Direction d : dirs) {
            int rx = cx + d.getStepX() * 8;
            int rz = cz + d.getStepZ() * 8;
            if (GenUtil.canWrite(level, pos.set(rx, base + 1, rz))) {
                GenUtil.set(level, pos, ModBlocks.BROKEN_BLADE_REMNANT.get().defaultBlockState()
                        .setValue(BrokenBladeBlock.FACING, d.getOpposite()));
            }
        }
        return true;
    }
}
