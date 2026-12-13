package org.hp.wuxingrealm.worldgen.feature;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;
import org.hp.wuxingrealm.block.HorsetailBlock;
import org.hp.wuxingrealm.block.JadeBambooStalkBlock;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class VerdantFeature extends Feature<VerdantConfiguration> {
    private static final int[][] COVER_WEIGHTS = {
            {32, 24, 16, 14, 4, 0, 0, 0},
            {22, 0, 0, 12, 24, 24, 22, 0},
            {10, 18, 14, 6, 0, 0, 0, 22}
    };

    public VerdantFeature() {
        super(VerdantConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<VerdantConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        WuxingWorld world = GenUtil.world(level);
        return switch (context.config().type()) {
            case GROUND_COVER -> groundCover(level, random, new ChunkPos(origin), world);
            case UMBRELLA -> umbrella(level, random, origin, world);
            case GIANT_FERN -> giantFern(level, random, origin, world);
            case HORSETAIL -> horsetail(level, random, origin, world);
            case JADE_PAD -> jadePad(level, origin);
            case ROOT_ARCH -> rootArch(level, random, origin, world);
            case FAIRY_FLOWER_RING -> fairyFlowerRing(level, random, origin, world);
            case JADE_BAMBOO_GROVE -> jadeBambooGrove(level, random, origin, world);
            case GIANT_BAMBOO_SANCTUARY -> giantBambooSanctuary(level, random, origin, world);
        };
    }

    private static boolean onGround(WorldGenLevel level, BlockPos pos) {
        BlockState below = GenUtil.get(level, pos.below());
        return (below.is(BlockTags.DIRT) || below.is(ModBlocks.JADE_MOSS)) && GenUtil.get(level, pos).isAir();
    }

    private static BlockPos top(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
    }

    private static BlockPos oceanFloorTop(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), z);
    }

    private boolean groundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk, WuxingWorld world) {
        int[] zones = new int[16];
        Arrays.fill(zones, -1);
        boolean placed = false;
        for (int i = 0; i < 80; i++) {
            int lx = random.nextInt(16);
            int lz = random.nextInt(16);
            BlockPos pos = top(level, chunk.getMinBlockX() + lx, chunk.getMinBlockZ() + lz);
            if (!onGround(level, pos) || !level.getBiome(pos).is(WuxingKeys.WOOD)) {
                continue;
            }
            int cell = (lx >> 2) * 4 + (lz >> 2);
            if (zones[cell] < 0) {
                zones[cell] = world.surfaceSubZone(pos.getX(), pos.getZ());
            }
            int zone = zones[cell];
            if (zone == WuxingWorld.SUBZONE_2 && random.nextFloat() < 0.48f) {
                continue;
            }
            int[] weights = COVER_WEIGHTS[zone];
            int total = 0;
            for (int w : weights) {
                total += w;
            }
            int roll = random.nextInt(total);
            int pick = 0;
            while (roll >= weights[pick]) {
                roll -= weights[pick];
                pick++;
            }
            switch (pick) {
                case 0 -> level.setBlock(pos, ModBlocks.ROOT_GRASS.get().defaultBlockState(), 2);
                case 1 -> level.setBlock(pos, ModBlocks.JADE_FERN.get().defaultBlockState(), 2);
                case 2 -> level.setBlock(pos, ModBlocks.FIDDLEHEAD.get().defaultBlockState(), 2);
                case 3 -> level.setBlock(pos, ModBlocks.JADE_BELL.get().defaultBlockState(), 2);
                case 4 -> {
                    if (level.isEmptyBlock(pos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.AMBER_TASSEL.get().defaultBlockState(), pos, 2);
                    }
                }
                case 5 -> level.setBlock(pos, ModBlocks.SUNBURST_BLOSSOM.get().defaultBlockState(), 2);
                case 6 -> {
                    if (level.isEmptyBlock(pos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.DEWDROP_HYACINTH.get().defaultBlockState(), pos, 2);
                    }
                }
                default -> level.setBlock(pos, ModBlocks.JADE_BAMBOO_SHOOT.get().defaultBlockState(), 2);
            }
            placed = true;
        }
        return placed;
    }

    private boolean umbrella(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_2 || zone == WuxingWorld.SUBZONE_0 && random.nextFloat() > 0.22f
                || world.inLakeArea(origin.getX(), origin.getZ(), 8.0)) {
            return false;
        }
        int count = zone == WuxingWorld.SUBZONE_1 ? Mth.nextInt(random, 2, 4) : 1;
        int[] heights = {6, 8, 10, 12, 14};
        for (int i = heights.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = heights[i];
            heights[i] = heights[j];
            heights[j] = t;
        }
        boolean placed = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < count; n++) {
            int x = origin.getX() + (n == 0 ? 0 : Mth.nextInt(random, -6, 6));
            int z = origin.getZ() + (n == 0 ? 0 : Mth.nextInt(random, -6, 6));
            BlockPos base = top(level, x, z);
            int height = heights[n] + random.nextInt(2);
            if (!onGround(level, base) || !clear(level, base, height + 1)) {
                continue;
            }
            double leanAngle = random.nextDouble() * Math.PI * 2.0;
            double leanMag = height >= 8 ? 0.8 + random.nextDouble() * 1.1 : 0.35 * random.nextDouble();
            double cos = Math.cos(leanAngle);
            double sin = Math.sin(leanAngle);
            double radius = 2.6 + height * 0.28 + random.nextDouble() * 0.8;
            BlockState stalk = ModBlocks.UMBRELLA_STALK.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            int tipX = base.getX();
            int tipZ = base.getZ();
            for (int y = 0; y < height; y++) {
                double frac = y / (double) Math.max(1, height - 1);
                double bend = frac * frac * leanMag;
                tipX = base.getX() + Mth.floor(cos * bend + 0.5);
                tipZ = base.getZ() + Mth.floor(sin * bend + 0.5);
                GenUtil.set(level, pos.set(tipX, base.getY() + y, tipZ), stalk);
            }
            disc(level, random, tipX, base.getY() + height, tipZ, radius, height >= 9, zone == WuxingWorld.SUBZONE_1);
            placed = true;
        }
        return placed;
    }

    private static boolean clear(WorldGenLevel level, BlockPos base, int height) {
        for (int y = 0; y <= height; y++) {
            if (!GenUtil.isSoft(GenUtil.get(level, base.above(y)))) {
                return false;
            }
        }
        return true;
    }

    private static void disc(WorldGenLevel level, RandomSource random, int cx, int cy, int cz, double radius, boolean tall, boolean meadowNectar) {
        BlockState leaf = ModBlocks.UMBRELLA_LEAF.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int ir = (int) Math.ceil(radius) + 1;
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double angle = Math.atan2(dz, dx);
                double scallop = 0.25 * Math.cos(6.0 * angle);
                double d = Math.sqrt(dx * dx + dz * dz) + scallop + random.nextDouble() * 0.35;
                if (d > radius) {
                    continue;
                }
                int y = d < radius * 0.35 && radius >= 4.2 ? cy + 1 : (d > radius - 1.15 ? cy - 1 : cy);
                GenUtil.setIfSoft(level, pos.set(cx + dx, y, cz + dz), leaf);
            }
        }
        if (tall && random.nextFloat() < 0.5f) {
            int gx = cx + (random.nextBoolean() ? 1 : -1);
            BlockState glow = (meadowNectar ? ModBlocks.AMBER_RESIN_BLOCK : ModBlocks.SPORE_LAMP).get().defaultBlockState();
            GenUtil.setIfSoft(level, pos.set(gx, cy - 1, cz), glow);
        }
    }

    private boolean giantFern(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        int zone = world.surfaceSubZone(origin.getX(), origin.getZ());
        if (zone == WuxingWorld.SUBZONE_1 || zone == WuxingWorld.SUBZONE_2 && random.nextFloat() > 0.30f
                || world.inLakeArea(origin.getX(), origin.getZ(), 8.0) || !onGround(level, origin)) {
            return false;
        }
        int stem = Mth.nextInt(random, 2, 3);
        if (!clear(level, origin, stem + 2)) {
            return false;
        }
        BlockState stalk = ModBlocks.UMBRELLA_STALK.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int y = 0; y < stem; y++) {
            GenUtil.set(level, origin.above(y), stalk);
        }
        BlockState frond = ModBlocks.FERN_FROND.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int top = origin.getY() + stem;
        GenUtil.setIfSoft(level, pos.set(origin.getX(), top, origin.getZ()), frond);
        int fronds = Mth.nextInt(random, 5, 8);
        double start = random.nextDouble() * Math.PI * 2.0;
        for (int n = 0; n < fronds; n++) {
            double angle = start + n * (Math.PI * 2.0 / fronds) + (random.nextDouble() - 0.5) * 0.35;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double length = 4.2 + random.nextDouble() * 2.6;
            for (double s = 1.0; s <= length; s += 0.5) {
                double t = s / length;
                int x = origin.getX() + Mth.floor(cos * s + 0.5);
                int z = origin.getZ() + Mth.floor(sin * s + 0.5);
                int y = top + Mth.floor(3.2 * t - 4.7 * t * t + 0.5);
                GenUtil.setIfSoft(level, pos.set(x, y, z), frond);
                if (t > 0.22 && t < 0.78 && random.nextBoolean()) {
                    GenUtil.setIfSoft(level, pos.set(x + Mth.floor(-sin + 0.5), y, z + Mth.floor(cos + 0.5)), frond);
                }
            }
        }
        return true;
    }

    private boolean horsetail(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) == WuxingWorld.SUBZONE_2) {
            return false;
        }
        BlockState cane = ModBlocks.HORSETAIL.get().defaultBlockState();
        int count = Mth.nextInt(random, 6, 14);
        boolean placed = false;
        for (int n = 0; n < count; n++) {
            BlockPos base = top(level, origin.getX() + Mth.nextInt(random, -3, 3), origin.getZ() + Mth.nextInt(random, -3, 3));
            if (base.getY() > WuxingWorld.WATER_LEVEL + 2 || !onGround(level, base)) {
                continue;
            }
            int height = Mth.nextInt(random, 2, HorsetailBlock.MAX_HEIGHT - 1);
            for (int y = 0; y < height && GenUtil.get(level, base.above(y)).isAir(); y++) {
                GenUtil.set(level, base.above(y), cane);
            }
            placed = true;
        }
        return placed;
    }

    private boolean jadePad(WorldGenLevel level, BlockPos origin) {
        if (!GenUtil.get(level, origin).isAir() || !level.getFluidState(origin.below()).is(Fluids.WATER)) {
            return false;
        }
        GenUtil.set(level, origin, ModBlocks.JADE_PAD.get().defaultBlockState());
        return true;
    }

    private boolean rootArch(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        if (world.surfaceSubZone(origin.getX(), origin.getZ()) != WuxingWorld.SUBZONE_0
                || world.inLakeArea(origin.getX(), origin.getZ(), 10.0)
                || !GenUtil.get(level, origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        double angle = random.nextDouble() * Math.PI * 2.0;
        double span = 9.0 + random.nextDouble() * 5.0;
        placeArchRib(level, random, origin, angle, span, 7.5 + random.nextDouble() * 4.0, true);
        if (random.nextFloat() < 0.45f) {
            double secondAngle = angle + (random.nextBoolean() ? 1 : -1) * (0.45 + random.nextDouble() * 0.35);
            placeArchRib(level, random, origin, secondAngle, span * 0.82, 5.5 + random.nextDouble() * 2.5, false);
        }
        return true;
    }

    private boolean fairyFlowerRing(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        int x0 = origin.getX();
        int z0 = origin.getZ();
        if (world.surfaceSubZone(x0, z0) != WuxingWorld.SUBZONE_1
                || world.inLakeArea(x0, z0, 16.0)
                || origin.getY() <= WuxingWorld.WATER_LEVEL + 1
                || !onGround(level, origin)) {
            return false;
        }
        int baseY = origin.getY() - 1;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sy = oceanFloorTop(level, x0 + dir.getStepX() * 6, z0 + dir.getStepZ() * 6).getY() - 1;
            if (Math.abs(sy - baseY) > 3 || sy <= WuxingWorld.WATER_LEVEL) {
                return false;
            }
        }
        double radius = 6.2 + random.nextDouble() * 1.6;
        int ir = (int) Math.ceil(radius + 1.5);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState meadow = ModBlocks.MEADOW_TURF.get().defaultBlockState();
        BlockState moss = ModBlocks.JADE_MOSS.get().defaultBlockState();
        BlockState loam = ModBlocks.SPIRIT_LOAM.get().defaultBlockState();
        BlockState sunburst = ModBlocks.SUNBURST_BLOSSOM.get().defaultBlockState();
        BlockState bell = ModBlocks.JADE_BELL.get().defaultBlockState();
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + 1.0) {
                    continue;
                }
                int px = x0 + dx;
                int pz = z0 + dz;
                int gy = oceanFloorTop(level, px, pz).getY() - 1;
                if (gy <= WuxingWorld.WATER_LEVEL) {
                    continue;
                }
                boolean ringBand = d >= radius - 1.3 && d <= radius + 0.65;
                int targetY = d < radius - 1.5 ? Mth.clamp(gy, baseY - 1, baseY + 1) : gy;
                for (int y = Math.min(gy, targetY); y <= targetY; y++) {
                    GenUtil.set(level, pos.set(px, y, pz), y == targetY ? (ringBand && random.nextFloat() < 0.55f ? moss : meadow) : loam);
                }
                for (int y = targetY + 1; y <= gy + 2; y++) {
                    if (GenUtil.isSoft(GenUtil.get(level, pos.set(px, y, pz)))) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
                BlockPos plantPos = new BlockPos(px, targetY + 1, pz);
                if (!GenUtil.get(level, plantPos).isAir()) {
                    continue;
                }
                if (ringBand && random.nextFloat() < 0.78f) {
                    int roll = random.nextInt(10);
                    if (roll < 4 && level.isEmptyBlock(plantPos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.DEWDROP_HYACINTH.get().defaultBlockState(), plantPos, 2);
                    } else if (roll < 7) {
                        level.setBlock(plantPos, sunburst, 2);
                    } else if (roll < 9 && level.isEmptyBlock(plantPos.above())) {
                        DoublePlantBlock.placeAt(level, ModBlocks.AMBER_TASSEL.get().defaultBlockState(), plantPos, 2);
                    } else {
                        level.setBlock(plantPos, bell, 2);
                    }
                } else if (d > 2.2 && d < radius - 1.8 && random.nextFloat() < 0.14f) {
                    level.setBlock(plantPos, random.nextBoolean() ? sunburst : bell, 2);
                }
            }
        }
        BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState amber = ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState();
        int shrineH = Mth.nextInt(random, 2, 3);
        GenUtil.set(level, pos.set(x0, baseY, z0), moss);
        for (int y = 1; y <= shrineH; y++) {
            GenUtil.set(level, pos.set(x0, baseY + y, z0), veined);
        }
        GenUtil.set(level, pos.set(x0, baseY + shrineH + 1, z0), amber);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = x0 + dir.getStepX();
            int sz = z0 + dir.getStepZ();
            int sy = oceanFloorTop(level, sx, sz).getY() - 1;
            GenUtil.set(level, pos.set(sx, sy, sz), moss);
            if (GenUtil.get(level, pos.set(sx, sy + 1, sz)).isAir()) {
                GenUtil.set(level, pos, sunburst);
            }
        }
        return true;
    }

    private boolean jadeBambooGrove(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        int x0 = origin.getX();
        int z0 = origin.getZ();
        if (world.surfaceSubZone(x0, z0) != WuxingWorld.SUBZONE_2
                || world.inLakeArea(x0, z0, 10.0)) {
            return false;
        }
        boolean[][] occupied = new boolean[15][15];
        int target = Mth.nextInt(random, 10, 16);
        int placedCulms = 0;
        for (int attempt = 0; attempt < target * 3 && placedCulms < target; attempt++) {
            int dx = Mth.nextInt(random, -6, 6);
            int dz = Mth.nextInt(random, -6, 6);
            if (dx * dx + dz * dz > 40 || occupied[dx + 7][dz + 7]) {
                continue;
            }
            int px = x0 + dx;
            int pz = z0 + dz;
            if (world.surfaceSubZone(px, pz) != WuxingWorld.SUBZONE_2) {
                continue;
            }
            BlockPos base = oceanFloorTop(level, px, pz);
            if (base.getY() <= WuxingWorld.WATER_LEVEL || !onGround(level, base)) {
                continue;
            }
            int height = Mth.nextInt(random, 10, 18);
            if (!placeBambooCulm(level, base, height)) {
                continue;
            }
            for (int ox = -1; ox <= 1; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    int gx = dx + 7 + ox;
                    int gz = dz + 7 + oz;
                    if (gx >= 0 && gx < 15 && gz >= 0 && gz < 15 && (ox == 0 || oz == 0 || random.nextBoolean())) {
                        occupied[gx][gz] = true;
                    }
                }
            }
            placedCulms++;
        }
        if (placedCulms > 0) {
            BlockState shoot = ModBlocks.JADE_BAMBOO_SHOOT.get().defaultBlockState();
            int shoots = Mth.nextInt(random, 2, 5);
            for (int s = 0; s < shoots; s++) {
                BlockPos sp = oceanFloorTop(level, x0 + Mth.nextInt(random, -5, 5), z0 + Mth.nextInt(random, -5, 5));
                if (sp.getY() > WuxingWorld.WATER_LEVEL && onGround(level, sp)) {
                    GenUtil.set(level, sp, shoot);
                }
            }
        }
        return placedCulms > 0;
    }

    private static boolean placeBambooCulm(WorldGenLevel level, BlockPos base, int height) {
        for (int y = 0; y < Math.min(height, 6); y++) {
            if (!GenUtil.isSoft(GenUtil.get(level, base.above(y)))) {
                return false;
            }
        }
        BlockState none = ModBlocks.JADE_BAMBOO_STALK.get().defaultBlockState().setValue(JadeBambooStalkBlock.LEAVES, BambooLeaves.NONE);
        BlockState small = none.setValue(JadeBambooStalkBlock.LEAVES, BambooLeaves.SMALL);
        BlockState large = none.setValue(JadeBambooStalkBlock.LEAVES, BambooLeaves.LARGE);
        int actual = 0;
        for (int y = 0; y < height; y++) {
            BlockPos p = base.above(y);
            if (!GenUtil.isSoft(GenUtil.get(level, p))) {
                break;
            }
            actual = y + 1;
        }
        if (actual < 6) {
            return false;
        }
        for (int y = 0; y < actual; y++) {
            BlockState state = y >= actual - 3 ? large : (y >= actual - 5 ? small : none);
            GenUtil.set(level, base.above(y), state);
        }
        return true;
    }

    private boolean giantBambooSanctuary(WorldGenLevel level, RandomSource random, BlockPos origin, WuxingWorld world) {
        int x0 = origin.getX();
        int z0 = origin.getZ();
        if (world.surfaceSubZone(x0, z0) != WuxingWorld.SUBZONE_2
                || world.inLakeArea(x0, z0, 16.0)
                || origin.getY() <= WuxingWorld.WATER_LEVEL + 2
                || !onGround(level, origin)) {
            return false;
        }
        int baseY = origin.getY() - 1;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sy = oceanFloorTop(level, x0 + dir.getStepX() * 6, z0 + dir.getStepZ() * 6).getY() - 1;
            if (Math.abs(sy - baseY) > 4 || sy <= WuxingWorld.WATER_LEVEL + 1) {
                return false;
            }
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState litter = ModBlocks.BAMBOO_LITTER.get().defaultBlockState();
        BlockState moss = ModBlocks.JADE_MOSS.get().defaultBlockState();
        BlockState loam = ModBlocks.SPIRIT_LOAM.get().defaultBlockState();
        BlockState silt = ModBlocks.POND_SILT.get().defaultBlockState();
        BlockState amber = ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState();
        double radius = 6.8 + random.nextDouble() * 1.4;
        double springAngle = random.nextDouble() * Math.PI * 2.0;
        double springX = x0 + Math.cos(springAngle) * 3.1;
        double springZ = z0 + Math.sin(springAngle) * 3.1;
        int ir = (int) Math.ceil(radius + 1.5);
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius) {
                    continue;
                }
                int px = x0 + dx;
                int pz = z0 + dz;
                int gy = oceanFloorTop(level, px, pz).getY() - 1;
                double sd = Math.hypot(px - springX, pz - springZ);
                if (sd < 2.25) {
                    for (int y = baseY - 2; y <= Math.max(gy, baseY) + 2; y++) {
                        pos.set(px, y, pz);
                        if (y == baseY - 2) {
                            GenUtil.set(level, pos, sd < 0.75 ? amber : silt);
                        } else if (y == baseY - 1 || y == baseY) {
                            GenUtil.set(level, pos, sd < 1.75 && y == baseY ? Blocks.WATER.defaultBlockState() : silt);
                        } else if (GenUtil.isSoft(GenUtil.get(level, pos))) {
                            GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                    if (sd < 1.5 && random.nextFloat() < 0.35f) {
                        GenUtil.set(level, pos.set(px, baseY + 1, pz), ModBlocks.JADE_PAD.get().defaultBlockState());
                    }
                    continue;
                }
                int mound = d < radius * 0.65 ? baseY : Mth.clamp(gy, baseY - 1, baseY);
                for (int y = Math.min(gy, mound) - 1; y <= mound; y++) {
                    GenUtil.set(level, pos.set(px, y, pz), y == mound ? (sd < 3.4 || random.nextFloat() < 0.38f ? moss : litter) : loam);
                }
                for (int y = mound + 1; y <= gy + 2; y++) {
                    if (GenUtil.isSoft(GenUtil.get(level, pos.set(px, y, pz)))) {
                        GenUtil.set(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        int motherCount = Mth.nextInt(random, 3, 5);
        double phase = springAngle + Math.PI * 0.65;
        BlockState giantCulm = ModBlocks.GIANT_JADE_BAMBOO.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState bambooLeaf = ModBlocks.JADE_BAMBOO_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int m = 0; m < motherCount; m++) {
            double ang = phase + m * (Math.PI * 2.0 / motherCount) + (random.nextDouble() - 0.5) * 0.28;
            double dist = m == 0 ? 1.2 : 2.8 + random.nextDouble() * 1.7;
            int bx = x0 + Mth.floor(Math.cos(ang) * dist + 0.5);
            int bz = z0 + Mth.floor(Math.sin(ang) * dist + 0.5);
            if (Math.hypot(bx - springX, bz - springZ) < 2.6) {
                bx = x0 - Mth.floor(Math.cos(springAngle) * 2.5);
                bz = z0 - Mth.floor(Math.sin(springAngle) * 2.5);
            }
            int by = oceanFloorTop(level, bx, bz).getY();
            int height = Mth.nextInt(random, 22, 29);
            double lean = 0.8 + random.nextDouble() * 1.2;
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() < 0.7f) {
                    GenUtil.setIfSoft(level, pos.set(bx + dir.getStepX(), by, bz + dir.getStepZ()), giantCulm);
                    if (random.nextBoolean()) {
                        GenUtil.setIfSoft(level, pos.set(bx + dir.getStepX(), by + 1, bz + dir.getStepZ()), moss);
                    }
                }
            }
            for (int y = -1; y <= height; y++) {
                double t = Math.max(0.0, y) / (double) height;
                int cx = bx + Mth.floor(cos * t * t * lean + 0.5);
                int cz = bz + Mth.floor(sin * t * t * lean + 0.5);
                GenUtil.set(level, pos.set(cx, by + y, cz), giantCulm);
                if (y > 6 && y < height - 3 && y % 6 == 0 && random.nextFloat() < 0.55f) {
                    Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                    GenUtil.setIfSoft(level, pos.set(cx + side.getStepX(), by + y, cz + side.getStepZ()), amber);
                }
                if (y == (int) (height * 0.58) || y == (int) (height * 0.76) || y == height) {
                    double lr = y == height ? 3.2 : (y > height * 0.7 ? 3.8 : 4.4);
                    bambooCanopyLayer(level, random, pos, cx, by + y, cz, lr, bambooLeaf);
                }
            }
        }

        BlockState shoot = ModBlocks.JADE_BAMBOO_SHOOT.get().defaultBlockState();
        for (int n = 0; n < 8; n++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = 4.2 + random.nextDouble() * 2.6;
            BlockPos bp = oceanFloorTop(level, x0 + Mth.floor(Math.cos(ang) * dist), z0 + Mth.floor(Math.sin(ang) * dist));
            if (bp.getY() > WuxingWorld.WATER_LEVEL && onGround(level, bp)) {
                placeBambooCulm(level, bp, Mth.nextInt(random, 11, 16));
            }
        }
        for (int s = 0; s < 6; s++) {
            BlockPos sp = oceanFloorTop(level, x0 + Mth.nextInt(random, -5, 5), z0 + Mth.nextInt(random, -5, 5));
            if (sp.getY() > WuxingWorld.WATER_LEVEL && onGround(level, sp)) {
                GenUtil.set(level, sp, shoot);
            }
        }
        return true;
    }

    private static void bambooCanopyLayer(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos pos,
                                          int cx, int cy, int cz, double radius, BlockState leaf) {
        int ir = (int) Math.ceil(radius) + 1;
        for (int dx = -ir; dx <= ir; dx++) {
            for (int dz = -ir; dz <= ir; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + (random.nextDouble() - 0.35) * 0.65;
                if (d > radius) {
                    continue;
                }
                GenUtil.setIfSoft(level, pos.set(cx + dx, cy, cz + dz), leaf);
                if (d < radius * 0.52 && random.nextFloat() < 0.55f) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, cy + 1, cz + dz), leaf);
                } else if (d > radius - 0.9 && random.nextFloat() < 0.35f) {
                    GenUtil.setIfSoft(level, pos.set(cx + dx, cy - 1, cz + dz), leaf);
                }
            }
        }
    }

    private static void placeArchRib(WorldGenLevel level, RandomSource random, BlockPos origin, double angle, double span, double rise, boolean primary) {
        int bx = origin.getX() + Mth.floor(Math.cos(angle) * span);
        int bz = origin.getZ() + Mth.floor(Math.sin(angle) * span);
        int ya = origin.getY() - 2;
        int yb = top(level, bx, bz).getY() - 2;
        double peak = Math.max(ya, yb) + 2.0 * rise;
        double mx = (origin.getX() + bx) * 0.5;
        double mz = (origin.getZ() + bz) * 0.5;
        BlockState wood = ModBlocks.ROOTWOOD_WOOD.get().defaultBlockState();
        BlockState veined = ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState();
        BlockState moss = ModBlocks.JADE_MOSS.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int steps = (int) (span * 4.0) + 10;
        int apexY = Integer.MIN_VALUE;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double a = (1 - t) * (1 - t);
            double b = 2 * (1 - t) * t;
            double c = t * t;
            double px = origin.getX() * a + mx * b + bx * c;
            double py = ya * a + peak * b + yb * c;
            double pz = origin.getZ() * a + mz * b + bz * c;
            double r = (primary ? 1.3 : 1.05) + 0.55 * Math.abs(1.0 - 2.0 * t);
            int ir = (int) Math.ceil(r);
            for (int dx = -ir; dx <= ir; dx++) {
                for (int dy = -ir; dy <= ir; dy++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= r * r + 0.3) {
                            BlockState chosen = wood;
                            if (dy == ir && t > 0.2 && t < 0.8 && random.nextFloat() < 0.34f) {
                                chosen = moss;
                            } else if (primary && dx == 0 && dz == 0 && i % 3 == 0) {
                                chosen = veined;
                            }
                            GenUtil.set(level, pos.set(Mth.floor(px) + dx, Mth.floor(py) + dy, Mth.floor(pz) + dz), chosen);
                        }
                    }
                }
            }
            if (Math.abs(t - 0.5) < 0.015) {
                apexY = Mth.floor(py);
            }
        }
        if (apexY != Integer.MIN_VALUE) {
            if (primary && random.nextFloat() < 0.65f) {
                int ax = Mth.floor(mx);
                int az = Mth.floor(mz);
                int ay = apexY - 1;
                while (ay > apexY - 4 && !GenUtil.get(level, pos.set(ax, ay, az)).isAir()) {
                    ay--;
                }
                GenUtil.setIfSoft(level, pos.set(ax, ay, az), ModBlocks.AMBER_RESIN_BLOCK.get().defaultBlockState());
            }
            int strands = primary ? 5 : 3;
            for (int n = 0; n < strands; n++) {
                int x = Mth.floor(mx) + Mth.nextInt(random, -2, 2);
                int z = Mth.floor(mz) + Mth.nextInt(random, -2, 2);
                int y = apexY - 1;
                while (y > apexY - 5 && !GenUtil.get(level, pos.set(x, y, z)).isAir()) {
                    y--;
                }
                int length = Mth.nextInt(random, 3, 7);
                for (int k = 0; k < length && GenUtil.get(level, pos.set(x, y - k, z)).isAir(); k++) {
                    boolean tip = k == length - 1 || !GenUtil.get(level, pos.set(x, y - k - 1, z)).isAir();
                    GenUtil.set(level, pos.set(x, y - k, z), ModBlocks.ROOT_CURTAIN.get().defaultBlockState().setValue(RootCurtainBlock.TIP, tip));
                    if (tip) {
                        break;
                    }
                }
            }
        }
    }
}
