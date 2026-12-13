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
import org.hp.wuxingrealm.block.RustStalactiteBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class SubterraneanFeature extends Feature<SubterraneanConfiguration> {
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    public SubterraneanFeature() {
        super(SubterraneanConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<SubterraneanConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        return switch (context.config().type()) {
            case WITHERED_ROOT_COLONNADE -> witheredRootColonnade(level, random, origin);
            case WITHERED_AMBER_SIPHON -> witheredAmberSiphon(level, random, origin);
            case WITHERED_FOSSIL_OUTCROP -> witheredFossilOutcrop(level, random, origin);
            case WITHERED_RIBCAGE_ARENA -> witheredRibcageArena(level, random, origin);
            case WITHERED_SPORE_MOUNDS -> witheredSporeMounds(level, random, origin);
            case WITHERED_SPORE_SANCTUARY -> witheredSporeSanctuary(level, random, origin);
            case WITHERED_GROUND_COVER -> witheredGroundCover(level, random, new ChunkPos(origin));

            case FROZEN_CASCADE_PILLARS -> frozenCascadePillars(level, random, origin);
            case FROZEN_GLACIAL_VAULT -> frozenGlacialVault(level, random, origin);
            case FROZEN_PRISM_SPIRES -> frozenPrismSpires(level, random, origin);
            case FROZEN_EMBER_SANCTUM -> frozenEmberSanctum(level, random, origin);
            case FROZEN_SNOW_RIDGES -> frozenSnowRidges(level, random, origin);
            case FROZEN_HOARFROST_RING -> frozenHoarfrostRing(level, random, origin);
            case FROZEN_GROUND_COVER -> frozenGroundCover(level, random, new ChunkPos(origin));

            case PARCHED_FULGURITE_SPIRES -> parchedFulguriteSpires(level, random, origin);
            case PARCHED_STEPWELL_SANCTUM -> parchedStepwellSanctum(level, random, origin);
            case PARCHED_SALT_RIDGES -> parchedSaltRidges(level, random, origin);
            case PARCHED_MIRAGE_SANCTUARY -> parchedMirageSanctuary(level, random, origin);
            case PARCHED_YARDANG_PILLARS -> parchedYardangPillars(level, random, origin);
            case PARCHED_YARDANG_CITADEL -> parchedYardangCitadel(level, random, origin);
            case PARCHED_GROUND_COVER -> parchedGroundCover(level, random, new ChunkPos(origin));
        };
    }

    private boolean witheredRootColonnade(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inLakeArea(cx, cz, 24.0)) {
            return false;
        }
        int ceilY = RustCavernFeature.findCeiling(level, cx, origin.getY(), cz);
        if (ceilY == Integer.MIN_VALUE || ceilY >= WuxingWorld.SEAL_BOTTOM - 2) {
            return false;
        }
        int floorY = RustCavernFeature.findFloorBelow(level, cx, ceilY - 1, cz);
        if (floorY == Integer.MIN_VALUE || ceilY - floorY < 10) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState petrifiedY = ModBlocks.PETRIFIED_ROOT_STONE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockState bramble = ModBlocks.WITHERED_BRAMBLE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int span = ceilY - floorY;
        double bendAng = random.nextDouble() * Math.PI * 2.0;
        double bendAmp = 1.2 + random.nextDouble() * 1.4;
        for (int dy = -2; dy <= span + 2; dy++) {
            int y = floorY + dy;
            if (y >= WuxingWorld.SEAL_BOTTOM - 1 || y <= -122) {
                continue;
            }
            double t = Mth.clamp(dy / (double) Math.max(1, span), 0.0, 1.0);
            double ox = Math.cos(bendAng) * Math.sin(t * Math.PI) * bendAmp;
            double oz = Math.sin(bendAng) * Math.sin(t * Math.PI) * bendAmp;
            double flare = Math.max(0.0, 1.0 - t * 3.6) * 1.6 + Math.max(0.0, (t - 0.72) * 3.6) * 1.6;
            double rad = 1.15 + flare;
            int maxR = Mth.ceil(rad);
            int px = Mth.floor(cx + ox);
            int pz = Mth.floor(cz + oz);
            for (int dx = -maxR; dx <= maxR; dx++) {
                for (int dz = -maxR; dz <= maxR; dz++) {
                    if (Math.hypot(dx, dz) > rad && !(dx == 0 && dz == 0)) {
                        continue;
                    }
                    pos.set(px + dx, y, pz + dz);
                    BlockState pick;
                    if (t < 0.16 || t > 0.84) {
                        pick = random.nextFloat() < 0.55f ? rammed : (random.nextBoolean() ? loess : petrifiedY);
                    } else if (dx == 0 && dz == 0 && Math.abs(t - 0.5) < 0.12 && random.nextFloat() < 0.45f) {
                        pick = amber;
                    } else {
                        pick = petrifiedY;
                    }
                    setSafeWoodUnder(level, pos, pick);
                }
            }
        }

        int tendrilCount = Mth.nextInt(random, 3, 5);
        for (int i = 0; i < tendrilCount; i++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = 2.5 + random.nextDouble() * 3.2;
            int sx = cx + Mth.floor(Math.cos(ang) * dist);
            int sz = cz + Mth.floor(Math.sin(ang) * dist);
            int sCeil = RustCavernFeature.findCeiling(level, sx, ceilY + 4, sz);
            if (sCeil != Integer.MIN_VALUE && sCeil < WuxingWorld.SEAL_BOTTOM - 2) {
                int len = Mth.nextInt(random, 4, 9);
                for (int k = 0; k < len; k++) {
                    pos.set(sx, sCeil - k, sz);
                    if (k > 1 && !GenUtil.get(level, pos).isAir()) {
                        break;
                    }
                    setSafeWoodUnder(level, pos, k == 0 ? rammed : (k == len - 1 && random.nextFloat() < 0.25f ? amber : petrifiedY));
                }
            }
            int fy = RustCavernFeature.findFloorBelow(level, sx, floorY + 4, sz);
            if (fy != Integer.MIN_VALUE) {
                BlockPos top = new BlockPos(sx, fy + 1, sz);
                if (GenUtil.get(level, top).isAir() && bramble.canSurvive(level, top)) {
                    GenUtil.set(level, top, bramble);
                }
            }
        }
        return true;
    }

    private boolean witheredAmberSiphon(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inLakeArea(cx, cz, 28.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState loam = ModBlocks.DESICCATED_LOAM.get().defaultBlockState();
        BlockState petrifiedY = ModBlocks.PETRIFIED_ROOT_STONE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState petrifiedX = ModBlocks.PETRIFIED_ROOT_STONE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState petrifiedZ = ModBlocks.PETRIFIED_ROOT_STONE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.3) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int topY = d >= 7.6 ? baseFloor + 1 : baseFloor;
                for (int y = baseFloor - 3; y <= topY; y++) {
                    BlockState pick;
                    if (y < baseFloor) {
                        pick = rammed;
                    } else if (d <= 2.2) {
                        pick = d <= 1.1 ? amber : leyline;
                    } else if (d >= 7.6) {
                        pick = ((dx + dz) & 1) == 0 ? loess : rammed;
                    } else {
                        pick = random.nextFloat() < 0.65f ? loam : loess;
                    }
                    setSafeWoodUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = topY + 1; y <= baseFloor + 9; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        setSafeWoodUnder(level, pos, air);
                    }
                }
            }
        }

        for (int y = 1; y <= 3; y++) {
            setSafeWoodUnder(level, pos.set(cx, baseFloor + y, cz), y == 2 ? amber : petrifiedY);
        }

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            BlockState horiz = Math.abs(dirX) > Math.abs(dirZ) ? petrifiedX : petrifiedZ;
            for (int step = 0; step <= 11; step++) {
                double t = step / 11.0;
                double r = Mth.lerp(t, 8.4, 1.4);
                int y = baseFloor + 1 + Mth.floor(Math.sin(t * Math.PI * 0.78) * 6.5);
                int bx = Mth.floor(cx + dirX * r);
                int bz = Mth.floor(cz + dirZ * r);
                BlockState body = step <= 2 ? rammed : (step == 7 ? amber : (t < 0.55 ? petrifiedY : horiz));
                setSafeWoodUnder(level, pos.set(bx, y, bz), body);
                if (step <= 3) {
                    setSafeWoodUnder(level, pos.set(bx, y - 1, bz), rammed);
                }
            }
        }
        return true;
    }

    private boolean witheredFossilOutcrop(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        BlockState boneMain = ModBlocks.ANCIENT_BONE_ROCK.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState boneY = ModBlocks.ANCIENT_BONE_ROCK.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loam = ModBlocks.DESICCATED_LOAM.get().defaultBlockState();
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int halfLen = Mth.nextInt(random, 3, 5);
        for (int s = -halfLen; s <= halfLen; s++) {
            int bx = alongX ? cx + s : cx;
            int bz = alongX ? cz : cz + s;
            int spineY = baseFloor + 1 + (Math.abs(s) <= 1 ? 1 : 0);
            setSafeWoodUnder(level, pos.set(bx, baseFloor, bz), s % 2 == 0 ? rammed : loam);
            setSafeWoodUnder(level, pos.set(bx, spineY, bz), s == 0 ? amber : boneMain);
            if ((s & 1) == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    for (int h = 1; h <= 3; h++) {
                        int off = side * (h <= 2 ? 2 : 1);
                        int rx = alongX ? bx : bx + off;
                        int rz = alongX ? bz + off : bz;
                        setSafeWoodUnder(level, pos.set(rx, baseFloor + h, rz), boneY);
                    }
                }
            }
        }
        return true;
    }

    private boolean witheredRibcageArena(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState shale = ModBlocks.SIENNA_SHALE.get().defaultBlockState();
        BlockState loam = ModBlocks.DESICCATED_LOAM.get().defaultBlockState();
        BlockState boneSpine = ModBlocks.ANCIENT_BONE_ROCK.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState boneSide = ModBlocks.ANCIENT_BONE_ROCK.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.Z : Direction.Axis.X);
        BlockState boneY = ModBlocks.ANCIENT_BONE_ROCK.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockState bramble = ModBlocks.WITHERED_BRAMBLE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.5) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d > 7.6 ? shale : (random.nextFloat() < 0.7f ? loam : rammed));
                    setSafeWoodUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 9; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        setSafeWoodUnder(level, pos, air);
                    }
                }
            }
        }

        for (int s = -7; s <= 7; s++) {
            int bx = alongX ? cx + s : cx;
            int bz = alongX ? cz : cz + s;
            setSafeWoodUnder(level, pos.set(bx, baseFloor, bz), boneSpine);
            if (Math.abs(s) <= 1) {
                setSafeWoodUnder(level, pos.set(bx, baseFloor + 1, bz), s == 0 ? amber : boneSpine);
            }
        }

        int[] ribOffsets = {-6, -3, 0, 3, 6};
        for (int ro : ribOffsets) {
            int ribH = ro == 0 ? 8 : (Math.abs(ro) == 3 ? 7 : 6);
            int span = ro == 0 ? 7 : 6;
            for (int side = -1; side <= 1; side += 2) {
                for (int step = 0; step <= 12; step++) {
                    double t = step / 12.0;
                    double lat = side * (span * Math.sin(t * Math.PI * 0.76) + 1.2 * (1.0 - t));
                    int y = baseFloor + 1 + Mth.floor(Math.sin(t * Math.PI * 0.65) * ribH);
                    int bx = alongX ? cx + ro : cx + Mth.floor(lat);
                    int bz = alongX ? cz + Mth.floor(lat) : cz + ro;
                    BlockState seg = t < 0.55 ? boneY : boneSide;
                    setSafeWoodUnder(level, pos.set(bx, y, bz), step == 0 ? rammed : seg);
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            int rx = cx + Mth.nextInt(random, -6, 6);
            int rz = cz + Mth.nextInt(random, -6, 6);
            BlockPos bp = new BlockPos(rx, baseFloor + 1, rz);
            if (GenUtil.get(level, bp).isAir() && bramble.canSurvive(level, bp)) {
                GenUtil.set(level, bp, bramble);
            }
        }
        return true;
    }

    private boolean witheredSporeMounds(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState mycelium = ModBlocks.ASH_MYCELIUM_EARTH.get().defaultBlockState();
        BlockState spore = ModBlocks.PALLID_SPORE_CRUST.get().defaultBlockState();
        BlockState fungus = ModBlocks.CORPSE_LANTERN_FUNGUS.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int moundCount = Mth.nextInt(random, 2, 3);
        for (int m = 0; m < moundCount; m++) {
            int mx = cx + (m == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int mz = cz + (m == 0 ? 0 : Mth.nextInt(random, -4, 4));
            int fy = RustCavernFeature.findFloorBelow(level, mx, baseFloor + 4, mz);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }
            int h = Mth.nextInt(random, 3, 5);
            for (int y = 0; y <= h; y++) {
                double rad = (y == h ? 1.5 : (y == 0 ? 2.2 : 1.3));
                int maxR = Mth.ceil(rad);
                for (int dx = -maxR; dx <= maxR; dx++) {
                    for (int dz = -maxR; dz <= maxR; dz++) {
                        if (Math.hypot(dx, dz) > rad && !(dx == 0 && dz == 0)) {
                            continue;
                        }
                        BlockState pick = y == 0 ? rammed : (y >= h - 1 ? spore : mycelium);
                        setSafeWoodUnder(level, pos.set(mx + dx, fy + y, mz + dz), pick);
                    }
                }
            }
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (random.nextFloat() > 0.3f) {
                        continue;
                    }
                    int gfy = RustCavernFeature.findFloorBelow(level, mx + dx, fy + 3, mz + dz);
                    if (gfy != Integer.MIN_VALUE) {
                        setSafeWoodUnder(level, pos.set(mx + dx, gfy, mz + dz), mycelium);
                        BlockPos above = new BlockPos(mx + dx, gfy + 1, mz + dz);
                        if (GenUtil.get(level, above).isAir() && fungus.canSurvive(level, above)) {
                            GenUtil.set(level, above, fungus);
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean witheredSporeSanctuary(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WOOD)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState shale = ModBlocks.SIENNA_SHALE.get().defaultBlockState();
        BlockState mycelium = ModBlocks.ASH_MYCELIUM_EARTH.get().defaultBlockState();
        BlockState spore = ModBlocks.PALLID_SPORE_CRUST.get().defaultBlockState();
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockState fungus = ModBlocks.CORPSE_LANTERN_FUNGUS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.4) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d <= 2.4 ? spore : (d > 7.8 ? shale : mycelium));
                    setSafeWoodUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 8; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        setSafeWoodUnder(level, pos, air);
                    }
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    setSafeWoodUnder(level, pos.set(cx + dx, baseFloor + 1, cz + dz), dx == 0 && dz == 0 ? amber : spore);
                    if (dx == 0 && dz == 0) {
                        setSafeWoodUnder(level, pos.set(cx, baseFloor + 2, cz), spore);
                        BlockPos top = new BlockPos(cx, baseFloor + 3, cz);
                        if (fungus.canSurvive(level, top)) {
                            GenUtil.set(level, top, fungus);
                        }
                    }
                }
            }
        }

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            int px = cx + Mth.floor(Math.cos(ang) * 7.6);
            int pz = cz + Mth.floor(Math.sin(ang) * 7.6);
            int h = 4 + (i % 2);
            for (int y = 1; y <= h; y++) {
                setSafeWoodUnder(level, pos.set(px, baseFloor + y, pz), y == h ? spore : shale);
            }
            BlockPos cap = new BlockPos(px, baseFloor + h + 1, pz);
            if (fungus.canSurvive(level, cap)) {
                GenUtil.set(level, cap, fungus);
            }
        }

        for (int i = 0; i < 12; i++) {
            double ang = i * (Math.PI / 6.0);
            int fx = cx + Mth.floor(Math.cos(ang) * 5.2);
            int fz = cz + Mth.floor(Math.sin(ang) * 5.2);
            BlockPos fp = new BlockPos(fx, baseFloor + 1, fz);
            if (GenUtil.get(level, fp).isAir() && fungus.canSurvive(level, fp)) {
                GenUtil.set(level, fp, fungus);
            }
        }
        return true;
    }

    private boolean witheredGroundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk) {
        boolean placed = false;
        WuxingWorld world = GenUtil.world(level);
        BlockState bramble = ModBlocks.WITHERED_BRAMBLE.get().defaultBlockState();
        BlockState fungus = ModBlocks.CORPSE_LANTERN_FUNGUS.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockState amber = ModBlocks.FOSSIL_AMBER_ORE.get().defaultBlockState();
        BlockState spore = ModBlocks.PALLID_SPORE_CRUST.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 42; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            int floorY = RustCavernFeature.findFloorBelow(level, x, Mth.nextInt(random, -90, -42), z);
            if (floorY != Integer.MIN_VALUE && floorY < WuxingWorld.UNDERGROUND_TOP) {
                BlockPos target = new BlockPos(x, floorY + 1, z);
                if (level.getBiome(target).is(WuxingKeys.UNDER_WOOD) && GenUtil.get(level, target).isAir()
                        && GenUtil.get(level, target.below()).getFluidState().isEmpty()) {
                    int zone = world.underSubZone(x, z);
                    BlockState chosen = zone == WuxingWorld.SUBZONE_2
                            ? (random.nextFloat() < 0.72f ? fungus : bramble)
                            : (random.nextFloat() < 0.85f ? bramble : fungus);
                    if (chosen.canSurvive(level, target)) {
                        GenUtil.set(level, target, chosen);
                        placed = true;
                    }
                }
            }
        }

        for (int i = 0; i < 18; i++) {
            int x = chunk.getMinBlockX() + 1 + random.nextInt(14);
            int z = chunk.getMinBlockZ() + 1 + random.nextInt(14);
            int y = Mth.nextInt(random, -96, -44);
            pos.set(x, y, z);
            if (!level.getBiome(pos).is(WuxingKeys.UNDER_WOOD)) {
                continue;
            }
            if (isThickEarthOrWitheredRock(GenUtil.get(level, pos)) && RustCavernFeature.hasAdjacentAir(level, pos)) {
                int zone = world.underSubZone(x, z);
                BlockState glow = zone == WuxingWorld.SUBZONE_2
                        ? (random.nextFloat() < 0.6f ? spore : leyline)
                        : (random.nextFloat() < 0.45f ? amber : leyline);
                setSafeWoodUnder(level, pos, glow);
                placed = true;
            }
        }
        return placed;
    }

    private boolean frozenCascadePillars(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inVolcanoCrater(cx, cz, 26.0)) {
            return false;
        }
        int ceilY = RustCavernFeature.findCeiling(level, cx, origin.getY(), cz);
        if (ceilY == Integer.MIN_VALUE || ceilY >= WuxingWorld.SEAL_BOTTOM - 2) {
            return false;
        }
        int floorY = RustCavernFeature.findFloorBelow(level, cx, ceilY - 1, cz);
        int headroom = floorY == Integer.MIN_VALUE ? 22 : (ceilY - floorY);
        if (headroom < 11) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState permafrost = ModBlocks.PERMAFROST_LOESS.get().defaultBlockState();
        BlockState slate = ModBlocks.HOARFROST_SLATE.get().defaultBlockState();
        BlockState glacier = ModBlocks.ABYSSAL_GLACIER_ICE.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState icicleDown = ModBlocks.GLACIAL_ICICLE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        boolean fullSpan = floorY != Integer.MIN_VALUE && random.nextFloat() < 0.68f;
        int len = fullSpan ? headroom + 1 : Mth.clamp(Mth.nextInt(random, 10, 22), 8, headroom - 3);
        double baseR = 1.9 + random.nextDouble() * 1.1;
        double phase = random.nextDouble() * Math.PI * 2.0;

        for (int dy = -1; dy <= len; dy++) {
            int y = ceilY - dy;
            if (y >= WuxingWorld.SEAL_BOTTOM - 1 || y <= -122) {
                continue;
            }
            double t = Mth.clamp(dy / (double) Math.max(1, len), 0.0, 1.0);
            double rad = fullSpan
                    ? baseR * (0.72 + 0.45 * Math.pow(Math.abs(t - 0.5) * 2.0, 1.4))
                    : baseR * (1.0 - t * 0.78);
            int maxR = Mth.ceil(rad);
            for (int dx = -maxR; dx <= maxR; dx++) {
                for (int dz = -maxR; dz <= maxR; dz++) {
                    double dist = Math.hypot(dx, dz);
                    if (dist > rad && !(dx == 0 && dz == 0)) {
                        continue;
                    }
                    pos.set(cx + dx, y, cz + dz);
                    BlockState pick;
                    if (dy <= 0 || (fullSpan && dy >= len - 1)) {
                        pick = dist <= rad * 0.5 ? permafrost : rammed;
                    } else if (dy == 1 || (fullSpan && dy == len - 2)) {
                        pick = dist <= rad * 0.55 ? glacier : slate;
                    } else if (dist <= Math.max(0.65, rad * 0.42)) {
                        pick = prism;
                    } else {
                        double flute = Math.sin(Math.atan2(dz, dx) * 2.0 + dy * 0.28 + phase);
                        pick = flute > 0.78 ? prism : glacier;
                    }
                    GenUtil.set(level, pos, pick);
                }
            }
        }
        if (!fullSpan) {
            BlockPos tip = new BlockPos(cx, ceilY - len - 1, cz);
            if (GenUtil.get(level, tip).isAir() && icicleDown.canSurvive(level, tip)) {
                GenUtil.set(level, tip, icicleDown);
            }
        }

        for (int s = 0; s < 5; s++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = 2.2 + random.nextDouble() * 3.0;
            int sx = cx + Mth.floor(Math.cos(ang) * dist);
            int sz = cz + Mth.floor(Math.sin(ang) * dist);
            int sCeil = RustCavernFeature.findCeiling(level, sx, ceilY + 3, sz);
            if (sCeil != Integer.MIN_VALUE && sCeil < WuxingWorld.SEAL_BOTTOM - 2) {
                int sLen = Mth.nextInt(random, 3, 7);
                for (int k = 0; k < sLen; k++) {
                    pos.set(sx, sCeil - k, sz);
                    if (k > 1 && !GenUtil.get(level, pos).isAir()) {
                        break;
                    }
                    GenUtil.set(level, pos, k == 0 ? permafrost : glacier);
                }
                BlockPos hang = new BlockPos(sx, sCeil - sLen, sz);
                if (GenUtil.get(level, hang).isAir() && icicleDown.canSurvive(level, hang)) {
                    GenUtil.set(level, hang, icicleDown);
                }
            }
        }
        return true;
    }

    private boolean frozenGlacialVault(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inVolcanoCrater(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState permafrost = ModBlocks.PERMAFROST_LOESS.get().defaultBlockState();
        BlockState slate = ModBlocks.HOARFROST_SLATE.get().defaultBlockState();
        BlockState glacier = ModBlocks.ABYSSAL_GLACIER_ICE.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState ember = ModBlocks.FROZEN_EMBER_AMBER.get().defaultBlockState();
        BlockState icicleDown = ModBlocks.GLACIAL_ICICLE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.4) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d <= 2.4 ? slate : (d >= 7.6 ? permafrost : (((dx + dz) & 1) == 0 ? glacier : slate)));
                    GenUtil.set(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 8; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        GenUtil.set(level, pos.set(cx, baseFloor + 1, cz), slate);
        GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), ember);

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            int px = cx + Mth.floor(Math.cos(ang) * 7.8);
            int pz = cz + Mth.floor(Math.sin(ang) * 7.8);
            int ceil = RustCavernFeature.findCeiling(level, px, baseFloor + 28, pz);
            int topY = (ceil != Integer.MIN_VALUE && ceil < WuxingWorld.SEAL_BOTTOM - 2) ? ceil : baseFloor + 8;
            for (int y = baseFloor; y <= topY; y++) {
                BlockState body = (y <= baseFloor + 1 || y >= topY - 1) ? permafrost : (y % 3 == 0 ? prism : glacier);
                GenUtil.set(level, pos.set(px, y, pz), body);
            }
            for (Direction dir : HORIZONTAL) {
                BlockPos adj = new BlockPos(px + dir.getStepX(), topY - 2, pz + dir.getStepZ());
                if (GenUtil.get(level, adj).isAir()) {
                    GenUtil.set(level, adj, glacier);
                    BlockPos tip = adj.below();
                    if (GenUtil.get(level, tip).isAir() && icicleDown.canSurvive(level, tip)) {
                        GenUtil.set(level, tip, icicleDown);
                    }
                }
            }
        }
        return true;
    }

    private boolean frozenPrismSpires(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1 || world.inVolcanoCrater(cx, cz, 24.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        BlockState glacier = ModBlocks.ABYSSAL_GLACIER_ICE.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState lotus = ModBlocks.FROST_LOTUS_CRYSTAL.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int spireCount = Mth.nextInt(random, 2, 4);
        for (int s = 0; s < spireCount; s++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double tilt = 0.18 + random.nextDouble() * 0.25;
            double dxStep = Math.cos(ang) * Math.sin(tilt);
            double dzStep = Math.sin(ang) * Math.sin(tilt);
            double dyStep = Math.cos(tilt);
            int ox = s == 0 ? 0 : Mth.nextInt(random, -3, 3);
            int oz = s == 0 ? 0 : Mth.nextInt(random, -3, 3);
            int len = Mth.nextInt(random, 5, 9);
            for (double t = -1.0; t <= len; t += 0.5) {
                int bx = Mth.floor(cx + ox + dxStep * t);
                int by = Mth.floor(baseFloor + dyStep * t);
                int bz = Mth.floor(cz + oz + dzStep * t);
                if (by >= WuxingWorld.SEAL_BOTTOM - 3) {
                    break;
                }
                GenUtil.set(level, pos.set(bx, by, bz), t > len * 0.45 ? prism : glacier);
                if (t < 2.2) {
                    for (Direction dir : HORIZONTAL) {
                        if (random.nextBoolean()) {
                            GenUtil.set(level, pos.set(bx + dir.getStepX(), by, bz + dir.getStepZ()), glacier);
                        }
                    }
                }
            }
        }

        for (int i = 0; i < 5; i++) {
            int lx = cx + Mth.nextInt(random, -4, 4);
            int lz = cz + Mth.nextInt(random, -4, 4);
            int fy = RustCavernFeature.findFloorBelow(level, lx, baseFloor + 3, lz);
            if (fy != Integer.MIN_VALUE) {
                BlockPos lp = new BlockPos(lx, fy + 1, lz);
                if (GenUtil.get(level, lp).isAir() && lotus.canSurvive(level, lp)) {
                    GenUtil.set(level, lp, lotus);
                }
            }
        }
        return true;
    }

    private boolean frozenEmberSanctum(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1 || world.inVolcanoCrater(cx, cz, 28.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 9, 6);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState slate = ModBlocks.HOARFROST_SLATE.get().defaultBlockState();
        BlockState glacier = ModBlocks.ABYSSAL_GLACIER_ICE.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState ember = ModBlocks.FROZEN_EMBER_AMBER.get().defaultBlockState();
        BlockState lotus = ModBlocks.FROST_LOTUS_CRYSTAL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.4) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                boolean ray = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick;
                    if (y < baseFloor) {
                        pick = y == baseFloor - 1 ? slate : rammed;
                    } else if (d <= 2.2) {
                        pick = slate;
                    } else if (d >= 8.2) {
                        pick = slate;
                    } else {
                        pick = ray ? prism : glacier;
                    }
                    GenUtil.set(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 9; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    GenUtil.set(level, pos.set(cx + dx, baseFloor + 1, cz + dz), dx == 0 && dz == 0 ? ember : slate);
                }
            }
        }
        GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), ember);
        GenUtil.set(level, pos.set(cx, baseFloor + 3, cz), prism);

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            double px0 = cx + Math.cos(ang) * 8.2;
            double pz0 = cz + Math.sin(ang) * 8.2;
            int spireH = 7 + (i % 2);
            for (int step = 0; step <= spireH; step++) {
                double inward = step * 0.32;
                int bx = Mth.floor(px0 - Math.cos(ang) * inward);
                int bz = Mth.floor(pz0 - Math.sin(ang) * inward);
                int by = baseFloor + step;
                GenUtil.set(level, pos.set(bx, by, bz), step <= 1 ? slate : prism);
                if (step <= 2) {
                    GenUtil.set(level, pos.set(bx, by - 1, bz), glacier);
                }
            }
            int lx = cx + Mth.floor(Math.cos(ang + Math.PI / 6.0) * 5.2);
            int lz = cz + Mth.floor(Math.sin(ang + Math.PI / 6.0) * 5.2);
            BlockPos lp = new BlockPos(lx, baseFloor + 1, lz);
            if (lotus.canSurvive(level, lp)) {
                GenUtil.set(level, lp, lotus);
            }
        }
        return true;
    }

    private boolean frozenSnowRidges(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState permafrost = ModBlocks.PERMAFROST_LOESS.get().defaultBlockState();
        BlockState slate = ModBlocks.HOARFROST_SLATE.get().defaultBlockState();
        BlockState snow = ModBlocks.RIME_SNOW_DRIFT.get().defaultBlockState();
        BlockState icicleUp = ModBlocks.GLACIAL_ICICLE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, false);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        double ang = random.nextDouble() * Math.PI;
        double dirX = Math.cos(ang);
        double dirZ = Math.sin(ang);
        double sideX = -dirZ;
        double sideZ = dirX;
        int halfLen = Mth.nextInt(random, 4, 6);
        for (double s = -halfLen; s <= halfLen; s += 0.6) {
            double crest = (1.0 - Math.pow(Math.abs(s) / (halfLen + 0.5), 1.6)) * 3.6;
            for (double w = -2.2; w <= 2.2; w += 0.6) {
                int h = Mth.floor(crest * Math.max(0.0, 1.0 - Math.abs(w) / 2.4));
                if (h <= 0) {
                    continue;
                }
                int bx = Mth.floor(cx + dirX * s + sideX * w);
                int bz = Mth.floor(cz + dirZ * s + sideZ * w);
                int fy = RustCavernFeature.findFloorBelow(level, bx, baseFloor + 4, bz);
                if (fy == Integer.MIN_VALUE) {
                    continue;
                }
                for (int y = 0; y <= h; y++) {
                    BlockState pick = y == 0 ? rammed : (y == h ? (w > 0 ? snow : slate) : permafrost);
                    GenUtil.set(level, pos.set(bx, fy + y, bz), pick);
                }
                if (Math.abs(w) < 0.5 && random.nextFloat() < 0.25f) {
                    BlockPos tip = new BlockPos(bx, fy + h + 1, bz);
                    if (GenUtil.get(level, tip).isAir() && icicleUp.canSurvive(level, tip)) {
                        GenUtil.set(level, tip, icicleUp);
                    }
                }
            }
        }
        return true;
    }

    private boolean frozenHoarfrostRing(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_FIRE)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState permafrost = ModBlocks.PERMAFROST_LOESS.get().defaultBlockState();
        BlockState slate = ModBlocks.HOARFROST_SLATE.get().defaultBlockState();
        BlockState snow = ModBlocks.RIME_SNOW_DRIFT.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState ember = ModBlocks.FROZEN_EMBER_AMBER.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.4) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d <= 6.2 ? (((dx + dz) & 1) == 0 ? slate : permafrost) : snow);
                    GenUtil.set(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 8; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        GenUtil.set(level, pos.set(cx, baseFloor + 1, cz), slate);
        GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), ember);

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 8; i++) {
            double ang = baseAng + i * (Math.PI / 4.0);
            int px = cx + Mth.floor(Math.cos(ang) * 7.6);
            int pz = cz + Mth.floor(Math.sin(ang) * 7.6);
            int h = 4 + (i % 3);
            for (int y = 1; y <= h; y++) {
                BlockState body = y == 1 ? rammed : (y == h ? prism : (y % 2 == 0 ? permafrost : slate));
                GenUtil.set(level, pos.set(px, baseFloor + y, pz), body);
            }
        }
        return true;
    }

    private boolean frozenGroundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk) {
        boolean placed = false;
        WuxingWorld world = GenUtil.world(level);
        BlockState icicleUp = ModBlocks.GLACIAL_ICICLE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, false);
        BlockState icicleDown = ModBlocks.GLACIAL_ICICLE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockState lotus = ModBlocks.FROST_LOTUS_CRYSTAL.get().defaultBlockState();
        BlockState prism = ModBlocks.CRYO_PRISM_ICE.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 42; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            int zone = world.underSubZone(x, z);
            int floorY = RustCavernFeature.findFloorBelow(level, x, Mth.nextInt(random, -90, -42), z);
            if (floorY != Integer.MIN_VALUE && floorY < WuxingWorld.UNDERGROUND_TOP) {
                BlockPos target = new BlockPos(x, floorY + 1, z);
                if (level.getBiome(target).is(WuxingKeys.UNDER_FIRE) && GenUtil.get(level, target).isAir()
                        && GenUtil.get(level, target.below()).getFluidState().isEmpty()) {
                    BlockState chosen = zone == WuxingWorld.SUBZONE_0
                            ? (random.nextFloat() < 0.72f ? icicleUp : lotus)
                            : (random.nextFloat() < 0.65f ? lotus : icicleUp);
                    if (chosen.canSurvive(level, target)) {
                        GenUtil.set(level, target, chosen);
                        placed = true;
                    }
                }
            }
            int ceilY = RustCavernFeature.findCeiling(level, x, Mth.nextInt(random, -76, -39), z);
            if (ceilY != Integer.MIN_VALUE && ceilY < WuxingWorld.SEAL_BOTTOM - 2) {
                BlockPos hangPos = new BlockPos(x, ceilY, z);
                if (level.getBiome(hangPos).is(WuxingKeys.UNDER_FIRE) && GenUtil.get(level, hangPos).isAir() && icicleDown.canSurvive(level, hangPos)) {
                    GenUtil.set(level, hangPos, icicleDown);
                    placed = true;
                }
            }
        }

        for (int i = 0; i < 16; i++) {
            int x = chunk.getMinBlockX() + 1 + random.nextInt(14);
            int z = chunk.getMinBlockZ() + 1 + random.nextInt(14);
            int y = Mth.nextInt(random, -96, -44);
            pos.set(x, y, z);
            if (!level.getBiome(pos).is(WuxingKeys.UNDER_FIRE)) {
                continue;
            }
            if (isThickEarthOrFrozenRock(GenUtil.get(level, pos)) && RustCavernFeature.hasAdjacentAir(level, pos)) {
                GenUtil.set(level, pos, random.nextFloat() < 0.6f ? prism : leyline);
                placed = true;
            }
        }
        return placed;
    }

    private boolean parchedFulguriteSpires(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0
                || world.inSinkholeArea(cx, cz, 24.0) || world.inSkyfallArea(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        BlockState sand = ModBlocks.GILDED_DUNE_SAND.get().defaultBlockState();
        BlockState sandstone = ModBlocks.WIND_CARVED_SANDSTONE.get().defaultBlockState();
        BlockState fulguriteY = ModBlocks.FULGURITE_GLASS_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState rose = ModBlocks.DESERT_ROSE_CLUSTER.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) <= 2.3) {
                    setSafeWaterUnder(level, pos.set(cx + dx, baseFloor, cz + dz), Math.abs(dx) + Math.abs(dz) <= 1 ? sandstone : sand);
                }
            }
        }

        int mainH = Mth.nextInt(random, 5, 9);
        int curX = cx;
        int curZ = cz;
        for (int y = 1; y <= mainH; y++) {
            if (y > 2 && random.nextFloat() < 0.35f) {
                Direction step = HORIZONTAL[random.nextInt(4)];
                curX += step.getStepX();
                curZ += step.getStepZ();
            }
            setSafeWaterUnder(level, pos.set(curX, baseFloor + y, curZ), fulguriteY);
            if (y == mainH / 2) {
                Direction branch = HORIZONTAL[random.nextInt(4)];
                setSafeWaterUnder(level, pos.set(curX + branch.getStepX(), baseFloor + y, curZ + branch.getStepZ()), fulguriteY);
                setSafeWaterUnder(level, pos.set(curX + branch.getStepX(), baseFloor + y + 1, curZ + branch.getStepZ()), fulguriteY);
            }
        }

        for (int i = 0; i < 4; i++) {
            int rx = cx + Mth.nextInt(random, -3, 3);
            int rz = cz + Mth.nextInt(random, -3, 3);
            int fy = RustCavernFeature.findFloorBelow(level, rx, baseFloor + 3, rz);
            if (fy != Integer.MIN_VALUE) {
                BlockPos rp = new BlockPos(rx, fy + 1, rz);
                if (GenUtil.get(level, rp).isAir() && rose.canSurvive(level, rp)) {
                    GenUtil.set(level, rp, rose);
                }
            }
        }
        return true;
    }

    private boolean parchedStepwellSanctum(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0
                || world.inSinkholeArea(cx, cz, 28.0) || world.inSkyfallArea(cx, cz, 34.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState sandstone = ModBlocks.WIND_CARVED_SANDSTONE.get().defaultBlockState();
        BlockState halite = ModBlocks.HALITE_SALT_CRUST.get().defaultBlockState();
        BlockState mirage = ModBlocks.MIRAGE_SALT_CRYSTAL.get().defaultBlockState();
        BlockState fulguriteY = ModBlocks.FULGURITE_GLASS_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb > 9 || Math.abs(dx) + Math.abs(dz) > 14) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int stepOffset = cheb >= 8 ? 1 : (cheb >= 5 ? 0 : -1);
                int topY = baseFloor + stepOffset;
                for (int y = baseFloor - 4; y <= topY; y++) {
                    BlockState pick;
                    if (y < topY) {
                        pick = rammed;
                    } else if (cheb <= 1) {
                        pick = (dx == 0 && dz == 0) ? mirage : halite;
                    } else if (cheb < 5) {
                        pick = ((dx + dz) & 1) == 0 ? halite : sandstone;
                    } else {
                        pick = ((dx + dz) & 1) == 0 ? sandstone : loess;
                    }
                    setSafeWaterUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = topY + 1; y <= baseFloor + 8; y++) {
                    setSafeWaterUnder(level, pos.set(bx, y, bz), air);
                }
            }
        }

        setSafeWaterUnder(level, pos.set(cx, baseFloor, cz), mirage);
        setSafeWaterUnder(level, pos.set(cx, baseFloor + 1, cz), mirage);

        int[][] corners = {{-7, -7}, {-7, 7}, {7, -7}, {7, 7}};
        for (int[] c : corners) {
            int px = cx + c[0];
            int pz = cz + c[1];
            for (int y = 2; y <= 6; y++) {
                setSafeWaterUnder(level, pos.set(px, baseFloor + y, pz), y <= 3 ? sandstone : fulguriteY);
            }
        }
        return true;
    }

    private boolean parchedSaltRidges(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1
                || world.inSinkholeArea(cx, cz, 24.0) || world.inSkyfallArea(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 8 || baseFloor <= -118) {
            return false;
        }

        BlockState halite = ModBlocks.HALITE_SALT_CRUST.get().defaultBlockState();
        BlockState mirage = ModBlocks.MIRAGE_SALT_CRYSTAL.get().defaultBlockState();
        BlockState thorn = ModBlocks.SALT_THORN_CRYSTAL.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int arm = 0; arm < 3; arm++) {
            double ang = baseAng + arm * (Math.PI * 2.0 / 3.0);
            for (int step = 0; step <= 5; step++) {
                int bx = cx + Mth.floor(Math.cos(ang) * step);
                int bz = cz + Mth.floor(Math.sin(ang) * step);
                int fy = RustCavernFeature.findFloorBelow(level, bx, baseFloor + 3, bz);
                if (fy == Integer.MIN_VALUE) {
                    continue;
                }
                int h = step == 0 ? 4 : (step <= 2 ? 2 : 1);
                for (int y = 0; y <= h; y++) {
                    setSafeWaterUnder(level, pos.set(bx, fy + y, bz), (step <= 1 && y >= 2) ? mirage : halite);
                }
                BlockPos top = new BlockPos(bx, fy + h + 1, bz);
                if (random.nextFloat() < 0.4f && GenUtil.get(level, top).isAir() && thorn.canSurvive(level, top)) {
                    GenUtil.set(level, top, thorn);
                }
            }
        }
        return true;
    }

    private boolean parchedMirageSanctuary(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1
                || world.inSinkholeArea(cx, cz, 28.0) || world.inSkyfallArea(cx, cz, 34.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 9, 6);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState sandstone = ModBlocks.WIND_CARVED_SANDSTONE.get().defaultBlockState();
        BlockState halite = ModBlocks.HALITE_SALT_CRUST.get().defaultBlockState();
        BlockState mirage = ModBlocks.MIRAGE_SALT_CRYSTAL.get().defaultBlockState();
        BlockState thorn = ModBlocks.SALT_THORN_CRYSTAL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.4) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                boolean ring = Math.abs(d - 5.2) < 0.7 || Math.abs(d - 8.4) < 0.7;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d <= 2.2 ? sandstone : (ring ? mirage : halite));
                    setSafeWaterUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 9; y++) {
                    setSafeWaterUnder(level, pos.set(bx, y, bz), air);
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    setSafeWaterUnder(level, pos.set(cx + dx, baseFloor + 1, cz + dz), dx == 0 && dz == 0 ? mirage : sandstone);
                }
            }
        }
        setSafeWaterUnder(level, pos.set(cx, baseFloor + 2, cz), mirage);
        setSafeWaterUnder(level, pos.set(cx, baseFloor + 3, cz), mirage);

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            int px = cx + Mth.floor(Math.cos(ang) * 8.0);
            int pz = cz + Mth.floor(Math.sin(ang) * 8.0);
            int h = 6 + (i % 2);
            for (int y = 1; y <= h; y++) {
                setSafeWaterUnder(level, pos.set(px, baseFloor + y, pz), y <= 2 ? halite : mirage);
            }
            BlockPos tip = new BlockPos(px, baseFloor + h + 1, pz);
            if (thorn.canSurvive(level, tip)) {
                GenUtil.set(level, tip, thorn);
            }
        }
        return true;
    }

    private boolean parchedYardangPillars(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2
                || world.inSinkholeArea(cx, cz, 24.0) || world.inSkyfallArea(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.findFloorBelow(level, cx, origin.getY() + 5, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 10 || baseFloor <= -118) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState sandstone = ModBlocks.WIND_CARVED_SANDSTONE.get().defaultBlockState();
        BlockState shell = ModBlocks.OASIS_FOSSIL_SHELL.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int h = Mth.nextInt(random, 6, 10);
        for (int y = 0; y <= h; y++) {
            double rad;
            if (y <= 1) {
                rad = 2.0;
            } else if (y <= 3) {
                rad = 1.1;
            } else if (y <= h - 2) {
                rad = 2.5;
            } else {
                rad = 1.8;
            }
            int maxR = Mth.ceil(rad);
            for (int dx = -maxR; dx <= maxR; dx++) {
                for (int dz = -maxR; dz <= maxR; dz++) {
                    if (Math.hypot(dx * 0.85, dz * 1.15) > rad && !(dx == 0 && dz == 0)) {
                        continue;
                    }
                    BlockState pick = switch (y % 4) {
                        case 0 -> rammed;
                        case 1 -> sandstone;
                        case 2 -> shell;
                        default -> loess;
                    };
                    setSafeWaterUnder(level, pos.set(cx + dx, baseFloor + y, cz + dz), pick);
                }
            }
        }
        return true;
    }

    private boolean parchedYardangCitadel(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_WATER)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2
                || world.inSinkholeArea(cx, cz, 28.0) || world.inSkyfallArea(cx, cz, 34.0)) {
            return false;
        }
        int baseFloor = RustCavernFeature.checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 9, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState sandstone = ModBlocks.WIND_CARVED_SANDSTONE.get().defaultBlockState();
        BlockState shell = ModBlocks.OASIS_FOSSIL_SHELL.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockState sand = ModBlocks.GILDED_DUNE_SAND.get().defaultBlockState();
        BlockState rose = ModBlocks.DESERT_ROSE_CLUSTER.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 9.5) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                for (int y = baseFloor - 3; y <= baseFloor; y++) {
                    BlockState pick = y < baseFloor ? rammed : (d <= 2.4 ? shell : (((dx + dz) & 1) == 0 ? sandstone : sand));
                    setSafeWaterUnder(level, pos.set(bx, y, bz), pick);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 9; y++) {
                    setSafeWaterUnder(level, pos.set(bx, y, bz), air);
                }
            }
        }

        setSafeWaterUnder(level, pos.set(cx, baseFloor + 1, cz), shell);
        setSafeWaterUnder(level, pos.set(cx, baseFloor + 2, cz), leyline);

        boolean alongX = random.nextBoolean();
        for (int side = -1; side <= 1; side += 2) {
            for (int seg = -1; seg <= 1; seg += 2) {
                for (int s = 2; s <= 7; s++) {
                    int longitudinal = seg * s;
                    int lateral = side * 7;
                    for (int y = 1; y <= 7; y++) {
                        int overhang = (y >= 4 && y <= 6) ? -side : 0;
                        int bx = alongX ? cx + longitudinal : cx + lateral + overhang;
                        int bz = alongX ? cz + lateral + overhang : cz + longitudinal;
                        BlockState layer = y == 3 ? shell : (y == 5 ? leyline : (y % 2 == 0 ? sandstone : loess));
                        setSafeWaterUnder(level, pos.set(bx, baseFloor + y, bz), layer);
                    }
                }
            }
        }

        for (int i = 0; i < 6; i++) {
            int rx = cx + Mth.nextInt(random, -5, 5);
            int rz = cz + Mth.nextInt(random, -5, 5);
            BlockPos rp = new BlockPos(rx, baseFloor + 1, rz);
            if (GenUtil.get(level, rp).isAir() && rose.canSurvive(level, rp)) {
                GenUtil.set(level, rp, rose);
            }
        }
        return true;
    }

    private boolean parchedGroundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk) {
        boolean placed = false;
        WuxingWorld world = GenUtil.world(level);
        BlockState thorn = ModBlocks.SALT_THORN_CRYSTAL.get().defaultBlockState();
        BlockState rose = ModBlocks.DESERT_ROSE_CLUSTER.get().defaultBlockState();
        BlockState mirage = ModBlocks.MIRAGE_SALT_CRYSTAL.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 40; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            if (world.inSinkholeArea(x, z, 18.0) || world.inSkyfallArea(x, z, 24.0)) {
                continue;
            }
            int floorY = RustCavernFeature.findFloorBelow(level, x, Mth.nextInt(random, -92, -42), z);
            if (floorY != Integer.MIN_VALUE && floorY < WuxingWorld.UNDERGROUND_TOP) {
                BlockPos target = new BlockPos(x, floorY + 1, z);
                if (level.getBiome(target).is(WuxingKeys.UNDER_WATER) && GenUtil.get(level, target).isAir()
                        && GenUtil.get(level, target.below()).getFluidState().isEmpty()) {
                    int zone = world.underSubZone(x, z);
                    BlockState chosen = zone == WuxingWorld.SUBZONE_1
                            ? (random.nextFloat() < 0.75f ? thorn : rose)
                            : (random.nextFloat() < 0.8f ? rose : thorn);
                    if (chosen.canSurvive(level, target)) {
                        GenUtil.set(level, target, chosen);
                        placed = true;
                    }
                }
            }
        }

        for (int i = 0; i < 16; i++) {
            int x = chunk.getMinBlockX() + 1 + random.nextInt(14);
            int z = chunk.getMinBlockZ() + 1 + random.nextInt(14);
            int y = Mth.nextInt(random, -96, -44);
            pos.set(x, y, z);
            if (!level.getBiome(pos).is(WuxingKeys.UNDER_WATER)) {
                continue;
            }
            if (isThickEarthOrParchedRock(GenUtil.get(level, pos)) && RustCavernFeature.hasAdjacentAir(level, pos)) {
                int zone = world.underSubZone(x, z);
                GenUtil.set(level, pos, (zone == WuxingWorld.SUBZONE_1 && random.nextFloat() < 0.65f) ? mirage : leyline);
                placed = true;
            }
        }
        return placed;
    }

    private static void setSafeWoodUnder(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState cur = GenUtil.get(level, pos);
        if (cur.is(ModBlocks.VEINED_ROOTWOOD) || cur.is(ModBlocks.ROOTWOOD_LOG)
                || cur.is(ModBlocks.AMBER_RESIN_BLOCK) || cur.is(Blocks.LADDER)) {
            return;
        }
        GenUtil.set(level, pos, state);
    }

    private static void setSafeWaterUnder(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState cur = GenUtil.get(level, pos);
        if (cur.is(ModBlocks.UPDRAFT_WATER) || cur.is(ModBlocks.ABYSSAL_WATERFALL) || !cur.getFluidState().isEmpty()) {
            return;
        }
        GenUtil.set(level, pos, state);
    }

    private static boolean isThickEarthOrWitheredRock(BlockState state) {
        return state.is(ModBlocks.RAMMED_EARTH) || state.is(ModBlocks.OCHRE_LOESS_ROCK)
                || state.is(ModBlocks.SIENNA_SHALE) || state.is(ModBlocks.DESICCATED_LOAM)
                || state.is(ModBlocks.PETRIFIED_ROOT_STONE);
    }

    private static boolean isThickEarthOrFrozenRock(BlockState state) {
        return state.is(ModBlocks.RAMMED_EARTH) || state.is(ModBlocks.OCHRE_LOESS_ROCK)
                || state.is(ModBlocks.SIENNA_SHALE) || state.is(ModBlocks.PERMAFROST_LOESS)
                || state.is(ModBlocks.HOARFROST_SLATE) || state.is(ModBlocks.ABYSSAL_GLACIER_ICE);
    }

    private static boolean isThickEarthOrParchedRock(BlockState state) {
        return state.is(ModBlocks.RAMMED_EARTH) || state.is(ModBlocks.OCHRE_LOESS_ROCK)
                || state.is(ModBlocks.SIENNA_SHALE) || state.is(ModBlocks.WIND_CARVED_SANDSTONE)
                || state.is(ModBlocks.HALITE_SALT_CRUST) || state.is(ModBlocks.OASIS_FOSSIL_SHELL);
    }
}
