package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.hp.wuxingrealm.block.BrokenBladeBlock;
import org.hp.wuxingrealm.block.RustStalactiteBlock;
import org.hp.wuxingrealm.block.VerdigrisLichenBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public class RustCavernFeature extends Feature<RustCavernConfiguration> {
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    public RustCavernFeature() {
        super(RustCavernConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<RustCavernConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        return switch (context.config().type()) {
            case STALACTITE_FOREST -> stalactiteForest(level, random, origin);
            case STALACTITE_SANCTUM -> stalactiteSanctum(level, random, origin);
            case ACID_TERRACE -> acidTerrace(level, random, origin);
            case VITRIOL_GEODE_SHRINE -> vitriolGeodeShrine(level, random, origin);
            case HANGING_RELIQUARY -> hangingReliquary(level, random, origin);
            case ANCIENT_SMELTERY_RUIN -> ancientSmelteryRuin(level, random, origin);
            case GROUND_COVER -> groundCover(level, random, new ChunkPos(origin));
        };
    }

    private boolean stalactiteForest(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inSwordShrineArea(cx, cz, 26.0)) {
            return false;
        }
        int ceilY = findCeiling(level, cx, origin.getY(), cz);
        if (ceilY == Integer.MIN_VALUE || ceilY >= WuxingWorld.SEAL_BOTTOM - 2) {
            return false;
        }
        int floorY = findFloorBelow(level, cx, ceilY - 1, cz);
        int headroom = floorY == Integer.MIN_VALUE ? 22 : (ceilY - floorY);
        if (headroom < 12) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState loess = ModBlocks.OCHRE_LOESS_ROCK.get().defaultBlockState();
        BlockState shale = ModBlocks.SIENNA_SHALE.get().defaultBlockState();
        BlockState ochre = ModBlocks.OXIDIZED_OCHRE_ROCK.get().defaultBlockState();
        BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
        BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
        BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
        BlockState mire = ModBlocks.RUST_MIRE.get().defaultBlockState();
        BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockState spikeUp = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, false);
        BlockState lichenFloor = ModBlocks.VERDIGRIS_LICHEN.get().defaultBlockState().setValue(VerdigrisLichenBlock.HANGING, false);

        int mainLen = Mth.clamp(Mth.nextInt(random, 10, 24), 8, Math.max(8, headroom - 5));
        double baseR = 2.1 + random.nextDouble() * 1.1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dy = -2; dy < mainLen; dy++) {
            int y = ceilY - dy;
            if (y >= WuxingWorld.SEAL_BOTTOM - 1 || y <= -122) {
                continue;
            }
            double t = Math.max(0.0, dy / (double) mainLen);
            double rad = baseR * Math.pow(1.0 - t * 0.88, 1.25);
            int maxR = Mth.ceil(rad);
            for (int dx = -maxR; dx <= maxR; dx++) {
                for (int dz = -maxR; dz <= maxR; dz++) {
                    double d = Math.hypot(dx, dz) + (random.nextDouble() - 0.5) * 0.28;
                    if (d > rad && !(dx == 0 && dz == 0)) {
                        continue;
                    }
                    pos.set(cx + dx, y, cz + dz);
                    BlockState pick;
                    if (t < 0.38) {
                        pick = random.nextFloat() < 0.5f ? rammed : (random.nextBoolean() ? loess : shale);
                    } else if (t < 0.72) {
                        pick = random.nextFloat() < 0.52f ? ochre : (random.nextFloat() < 0.7f ? verdigris : loess);
                    } else if (dx == 0 && dz == 0 && dy >= mainLen - 4 && dy <= mainLen - 2) {
                        pick = patina;
                    } else {
                        pick = random.nextFloat() < 0.48f ? verdigris : slag;
                    }
                    GenUtil.set(level, pos, pick);
                }
            }
        }
        pos.set(cx, ceilY - mainLen, cz);
        if (GenUtil.get(level, pos).isAir() && spikeDown.canSurvive(level, pos)) {
            GenUtil.set(level, pos, spikeDown);
        }

        int satCount = Mth.nextInt(random, 3, 6);
        for (int s = 0; s < satCount; s++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = 2.6 + random.nextDouble() * 3.8;
            int sx = cx + Mth.floor(Math.cos(ang) * dist);
            int sz = cz + Mth.floor(Math.sin(ang) * dist);
            int sCeil = findCeiling(level, sx, ceilY + 4, sz);
            if (sCeil == Integer.MIN_VALUE || sCeil >= WuxingWorld.SEAL_BOTTOM - 2) {
                continue;
            }
            int sLen = Mth.nextInt(random, 4, Math.max(5, mainLen / 2 + 2));
            for (int k = 0; k < sLen; k++) {
                pos.set(sx, sCeil - k, sz);
                if (k > 1 && !GenUtil.get(level, pos).isAir()) {
                    break;
                }
                BlockState body = k < sLen / 2 ? (random.nextBoolean() ? rammed : ochre) : (k == sLen - 1 && random.nextFloat() < 0.3f ? patina : verdigris);
                GenUtil.set(level, pos, body);
            }
            pos.set(sx, sCeil - sLen, sz);
            if (GenUtil.get(level, pos).isAir() && spikeDown.canSurvive(level, pos)) {
                GenUtil.set(level, pos, spikeDown);
            }
        }

        if (floorY != Integer.MIN_VALUE && headroom >= 14) {
            int moundH = Mth.clamp(Mth.nextInt(random, 4, 8), 3, headroom - mainLen - 2);
            for (int y = -2; y < moundH; y++) {
                double t = Math.max(0.0, y / (double) moundH);
                double rad = 2.2 * (1.0 - t * 0.78);
                int maxR = Mth.ceil(rad);
                for (int dx = -maxR; dx <= maxR; dx++) {
                    for (int dz = -maxR; dz <= maxR; dz++) {
                        if (Math.hypot(dx, dz) > rad && !(dx == 0 && dz == 0)) {
                            continue;
                        }
                        pos.set(cx + dx, floorY + y, cz + dz);
                        BlockState pick = y <= 1 ? (random.nextBoolean() ? rammed : ochre)
                                : (y == moundH - 1 && dx == 0 && dz == 0 && random.nextFloat() < 0.35f ? patina : verdigris);
                        GenUtil.set(level, pos, pick);
                    }
                }
            }
            pos.set(cx, floorY + moundH, cz);
            if (GenUtil.get(level, pos).isAir() && spikeUp.canSurvive(level, pos)) {
                GenUtil.set(level, pos, spikeUp);
            }
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double r = Math.hypot(dx, dz);
                    if (r < 2.0 || r > 4.2 || random.nextFloat() > 0.45f) {
                        continue;
                    }
                    int fy = findFloorBelow(level, cx + dx, floorY + 4, cz + dz);
                    if (fy != Integer.MIN_VALUE) {
                        pos.set(cx + dx, fy, cz + dz);
                        if (!GenUtil.get(level, pos).getFluidState().isEmpty()) {
                            continue;
                        }
                        if (random.nextBoolean()) {
                            GenUtil.set(level, pos, mire);
                        }
                        BlockPos above = pos.above();
                        if (GenUtil.get(level, above).isAir() && random.nextFloat() < 0.4f && lichenFloor.canSurvive(level, above)) {
                            GenUtil.set(level, above, lichenFloor);
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean stalactiteSanctum(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_0 || world.inSwordShrineArea(cx, cz, 32.0)) {
            return false;
        }
        int baseFloor = checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState ochre = ModBlocks.OXIDIZED_OCHRE_ROCK.get().defaultBlockState();
        BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
        BlockState rustIron = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
        BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
        BlockState mire = ModBlocks.RUST_MIRE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState spikeUp = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, false);
        BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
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
                    BlockState floorBlock;
                    if (y < baseFloor) {
                        floorBlock = rammed;
                    } else if (d <= 2.6) {
                        floorBlock = d <= 1.2 ? patina : rustIron;
                    } else if (d >= 5.6 && d <= 7.4) {
                        floorBlock = random.nextFloat() < 0.65f ? mire : ochre;
                    } else {
                        floorBlock = ((dx + dz) & 1) == 0 ? ochre : verdigris;
                    }
                    GenUtil.set(level, pos.set(bx, y, bz), floorBlock);
                }
                for (int y = baseFloor + 1; y <= baseFloor + 7; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        GenUtil.set(level, pos.set(cx, baseFloor + 1, cz), rustIron);
        GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), patina);
        BlockPos topSpike = new BlockPos(cx, baseFloor + 3, cz);
        if (spikeUp.canSurvive(level, topSpike)) {
            GenUtil.set(level, topSpike, spikeUp);
        }

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            int px = cx + Mth.floor(Math.cos(ang) * 7.8);
            int pz = cz + Mth.floor(Math.sin(ang) * 7.8);
            int h = 5 + (i % 3);
            for (int y = 0; y <= h; y++) {
                int r = y <= 1 ? 1 : 0;
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        if (Math.abs(ox) + Math.abs(oz) > 1) {
                            continue;
                        }
                        BlockState body = y <= 2 ? rammed : (y == h - 1 ? patina : (y % 2 == 0 ? ochre : verdigris));
                        GenUtil.set(level, pos.set(px + ox, baseFloor + y, pz + oz), body);
                    }
                }
            }
            BlockPos tip = new BlockPos(px, baseFloor + h + 1, pz);
            if (GenUtil.get(level, tip).isAir() && spikeUp.canSurvive(level, tip)) {
                GenUtil.set(level, tip, spikeUp);
            }
            int ceil = findCeiling(level, px, baseFloor + 26, pz);
            if (ceil != Integer.MIN_VALUE && ceil < WuxingWorld.SEAL_BOTTOM - 2) {
                for (int k = 0; k < 4; k++) {
                    GenUtil.set(level, pos.set(px, ceil - k, pz), k < 2 ? rammed : ochre);
                }
                BlockPos hang = new BlockPos(px, ceil - 4, pz);
                if (GenUtil.get(level, hang).isAir() && spikeDown.canSurvive(level, hang)) {
                    GenUtil.set(level, hang, spikeDown);
                }
            }
        }
        return true;
    }

    private boolean acidTerrace(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1 || world.inSwordShrineArea(cx, cz, 26.0)) {
            return false;
        }
        int baseFloor = findFloorBelow(level, cx, origin.getY() + 4, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 10 || baseFloor <= -118) {
            return false;
        }
        int minF = baseFloor;
        int maxF = baseFloor;
        for (int dx = -6; dx <= 6; dx += 6) {
            for (int dz = -6; dz <= 6; dz += 6) {
                int f = findFloorBelow(level, cx + dx, baseFloor + 6, cz + dz);
                if (f == Integer.MIN_VALUE) {
                    return false;
                }
                minF = Math.min(minF, f);
                maxF = Math.max(maxF, f);
            }
        }
        if (maxF - minF > 6) {
            return false;
        }

        BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
        BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
        BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
        BlockState vitriol = ModBlocks.COPPER_VITRIOL_CRYSTAL.get().defaultBlockState();
        BlockState vitriolCluster = ModBlocks.VITRIOL_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState ochre = ModBlocks.OXIDIZED_OCHRE_ROCK.get().defaultBlockState();
        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState mire = ModBlocks.RUST_MIRE.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState lichen = ModBlocks.VERDIGRIS_LICHEN.get().defaultBlockState().setValue(VerdigrisLichenBlock.HANGING, false);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int poolCount = Mth.nextInt(random, 2, 3);
        double baseAng = random.nextDouble() * Math.PI * 2.0;

        for (int p = 0; p < poolCount; p++) {
            double ang = baseAng + p * (Math.PI * 2.0 / poolCount) + (random.nextDouble() - 0.5) * 0.4;
            double offset = p == 0 ? 0.0 : (4.2 + random.nextDouble() * 2.2);
            int px = cx + Mth.floor(Math.cos(ang) * offset);
            int pz = cz + Mth.floor(Math.sin(ang) * offset);
            int waterY = baseFloor + (poolCount - 1 - p);
            double radX = 3.8 + random.nextDouble() * 1.8;
            double radZ = 3.6 + random.nextDouble() * 1.8;
            int bound = Mth.ceil(Math.max(radX, radZ)) + 2;

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    double norm = Math.hypot(dx / radX, dz / radZ) + (random.nextDouble() - 0.5) * 0.12;
                    if (norm > 1.34) {
                        continue;
                    }
                    int bx = px + dx;
                    int bz = pz + dz;
                    int localF = findFloorBelow(level, bx, waterY + 5, bz);
                    int botY = localF == Integer.MIN_VALUE ? waterY - 4 : Math.min(localF - 2, waterY - 3);

                    if (norm <= 0.86) {
                        for (int y = botY; y <= waterY - 1; y++) {
                            BlockState bed = y == waterY - 1
                                    ? (random.nextFloat() < 0.28f ? vitriol : (random.nextFloat() < 0.45f ? patina : verdigris))
                                    : rammed;
                            GenUtil.set(level, pos.set(bx, y, bz), bed);
                        }
                        GenUtil.set(level, pos.set(bx, waterY, bz), water);
                        for (int y = waterY + 1; y <= waterY + 4; y++) {
                            if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                                GenUtil.set(level, pos, air);
                            }
                        }
                    } else {
                        for (int y = botY; y <= waterY; y++) {
                            if (y == waterY && GenUtil.get(level, pos.set(bx, y, bz)).is(Blocks.WATER)) {
                                continue;
                            }
                            BlockState rim = y == waterY
                                    ? (norm > 1.15 && random.nextFloat() < 0.35f ? mire : (random.nextFloat() < 0.35f ? vitriol : (random.nextFloat() < 0.6f ? verdigris : slag)))
                                    : (y >= waterY - 2 ? ochre : rammed);
                            GenUtil.set(level, pos.set(bx, y, bz), rim);
                        }
                        for (int y = waterY + 1; y <= waterY + 3; y++) {
                            if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                                GenUtil.set(level, pos, air);
                            }
                        }
                        BlockPos topPos = new BlockPos(bx, waterY + 1, bz);
                        if (GenUtil.get(level, topPos).isAir()) {
                            if (random.nextFloat() < 0.24f && vitriolCluster.canSurvive(level, topPos)) {
                                GenUtil.set(level, topPos, vitriolCluster);
                            } else if (random.nextFloat() < 0.14f && lichen.canSurvive(level, topPos)) {
                                GenUtil.set(level, topPos, lichen);
                            }
                        }
                    }
                }
            }
        }

        double crystalAng = random.nextDouble() * Math.PI * 2.0;
        double tilt = 0.28 + random.nextDouble() * 0.22;
        double dirX = Math.cos(crystalAng) * Math.sin(tilt);
        double dirZ = Math.sin(crystalAng) * Math.sin(tilt);
        double dirY = Math.cos(tilt);
        int spireLen = Mth.nextInt(random, 5, 8);
        for (double s = -1.0; s <= spireLen; s += 0.45) {
            int r = s < 2.2 ? 1 : 0;
            int bx = Mth.floor(cx + dirX * s);
            int by = Mth.floor(baseFloor + dirY * s);
            int bz = Mth.floor(cz + dirZ * s);
            if (by >= WuxingWorld.SEAL_BOTTOM - 3) {
                continue;
            }
            for (int ox = -r; ox <= r; ox++) {
                for (int oz = -r; oz <= r; oz++) {
                    if (Math.abs(ox) + Math.abs(oz) > 1) {
                        continue;
                    }
                    BlockState pick = (ox == 0 && oz == 0) ? vitriol : verdigris;
                    GenUtil.set(level, pos.set(bx + ox, by, bz + oz), pick);
                }
            }
        }
        return true;
    }

    private boolean vitriolGeodeShrine(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_1 || world.inSwordShrineArea(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
        BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
        BlockState vitriol = ModBlocks.COPPER_VITRIOL_CRYSTAL.get().defaultBlockState();
        BlockState vitriolCluster = ModBlocks.VITRIOL_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 10.2) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                boolean moat = d > 4.6 && d <= 7.8 && Math.abs(dx) > 1 && Math.abs(dz) > 1;
                for (int y = baseFloor - 3; y <= baseFloor - 1; y++) {
                    GenUtil.set(level, pos.set(bx, y, bz), y == baseFloor - 1 && moat ? (random.nextFloat() < 0.4f ? patina : verdigris) : rammed);
                }
                if (moat) {
                    GenUtil.set(level, pos.set(bx, baseFloor, bz), water);
                } else {
                    BlockState top = d <= 2.2 ? vitriol : (d <= 4.6 ? verdigris : (random.nextFloat() < 0.35f ? vitriol : slag));
                    GenUtil.set(level, pos.set(bx, baseFloor, bz), top);
                    if (d <= 2.2) {
                        GenUtil.set(level, pos.set(bx, baseFloor + 1, bz), d <= 0.9 ? patina : verdigris);
                    }
                }
                int clearStart = d <= 2.2 ? baseFloor + 2 : baseFloor + 1;
                for (int y = clearStart; y <= baseFloor + 8; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), vitriol);
        BlockPos crown = new BlockPos(cx, baseFloor + 3, cz);
        if (vitriolCluster.canSurvive(level, crown)) {
            GenUtil.set(level, crown, vitriolCluster);
        }

        double baseAng = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 6; i++) {
            double ang = baseAng + i * (Math.PI / 3.0);
            double px0 = cx + Math.cos(ang) * 8.6;
            double pz0 = cz + Math.sin(ang) * 8.6;
            int spireH = 6 + (i % 3);
            for (int step = 0; step <= spireH; step++) {
                double inward = step * 0.25;
                int bx = Mth.floor(px0 - Math.cos(ang) * inward);
                int bz = Mth.floor(pz0 - Math.sin(ang) * inward);
                int by = baseFloor + step;
                int r = step <= 1 ? 1 : 0;
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        if (Math.abs(ox) + Math.abs(oz) > 1) {
                            continue;
                        }
                        BlockState body = step == 0 ? verdigris : (step == spireH - 1 ? patina : vitriol);
                        GenUtil.set(level, pos.set(bx + ox, by, bz + oz), body);
                    }
                }
                if (step == spireH) {
                    BlockPos tip = new BlockPos(bx, by + 1, bz);
                    if (GenUtil.get(level, tip).isAir() && vitriolCluster.canSurvive(level, tip)) {
                        GenUtil.set(level, tip, vitriolCluster);
                    }
                }
            }
        }
        return true;
    }

    private boolean hangingReliquary(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2 || world.inSwordShrineArea(cx, cz, 26.0)) {
            return false;
        }
        int ceilY = findCeiling(level, cx, origin.getY(), cz);
        if (ceilY == Integer.MIN_VALUE || ceilY >= WuxingWorld.SEAL_BOTTOM - 2) {
            return false;
        }
        int floorY = findFloorBelow(level, cx, ceilY - 1, cz);
        int headroom = floorY == Integer.MIN_VALUE ? 22 : (ceilY - floorY);
        if (headroom < 15) {
            return false;
        }

        BlockState chainY = ModBlocks.CORRODED_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
        BlockState gear = ModBlocks.GILDED_BRONZE_GEAR_BLOCK.get().defaultBlockState();
        BlockState slagGlass = ModBlocks.ALCHEMICAL_SLAG_GLASS.get().defaultBlockState();
        BlockState verdigris = ModBlocks.VERDIGRIS_SLATE.get().defaultBlockState();
        BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int mainChain = Mth.clamp(Mth.nextInt(random, 5, 12), 4, headroom - 8);
        GenUtil.set(level, pos.set(cx, ceilY + 1, cz), gear);
        for (int k = 0; k < mainChain; k++) {
            GenUtil.set(level, pos.set(cx, ceilY - k, cz), chainY);
        }
        int cageTop = ceilY - mainChain;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int manhattan = Math.abs(dx) + Math.abs(dz);
                int bx = cx + dx;
                int bz = cz + dz;
                if (manhattan <= 1) {
                    GenUtil.set(level, pos.set(bx, cageTop, bz), manhattan == 0 ? gear : slag);
                    GenUtil.set(level, pos.set(bx, cageTop - 3, bz), manhattan == 0 ? gear : verdigris);
                }
                if (dx == 0 && dz == 0) {
                    GenUtil.set(level, pos.set(bx, cageTop - 1, bz), slagGlass);
                    GenUtil.set(level, pos.set(bx, cageTop - 2, bz), slagGlass);
                    BlockPos tip = new BlockPos(bx, cageTop - 4, bz);
                    if (GenUtil.get(level, tip).isAir() && spikeDown.canSurvive(level, tip)) {
                        GenUtil.set(level, tip, spikeDown);
                    }
                } else if (manhattan == 2 || random.nextFloat() < 0.65f) {
                    GenUtil.set(level, pos.set(bx, cageTop - 1, bz), chainY);
                    if (random.nextFloat() < 0.75f) {
                        GenUtil.set(level, pos.set(bx, cageTop - 2, bz), chainY);
                    }
                }
            }
        }

        int extraChains = Mth.nextInt(random, 4, 7);
        for (int c = 0; c < extraChains; c++) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double dist = 2.2 + random.nextDouble() * 4.5;
            int sx = cx + Mth.floor(Math.cos(ang) * dist);
            int sz = cz + Mth.floor(Math.sin(ang) * dist);
            int sCeil = findCeiling(level, sx, ceilY + 4, sz);
            if (sCeil == Integer.MIN_VALUE || sCeil >= WuxingWorld.SEAL_BOTTOM - 2) {
                continue;
            }
            int len = Mth.nextInt(random, 4, Math.min(16, Math.max(5, headroom - 5)));
            for (int k = 0; k < len; k++) {
                pos.set(sx, sCeil - k, sz);
                if (!GenUtil.get(level, pos).isAir()) {
                    break;
                }
                GenUtil.set(level, pos, chainY);
            }
        }

        if (floorY != Integer.MIN_VALUE) {
            for (int i = 0; i < 5; i++) {
                int rx = cx + Mth.nextInt(random, -3, 3);
                int rz = cz + Mth.nextInt(random, -3, 3);
                int fy = findFloorBelow(level, rx, floorY + 4, rz);
                if (fy != Integer.MIN_VALUE) {
                    BlockPos above = new BlockPos(rx, fy + 1, rz);
                    if (GenUtil.get(level, above).isAir()) {
                        BlockState relic = ModBlocks.CORRODED_RELIC.get().defaultBlockState()
                                .setValue(BrokenBladeBlock.FACING, HORIZONTAL[random.nextInt(4)]);
                        if (relic.canSurvive(level, above)) {
                            GenUtil.set(level, above, relic);
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean ancientSmelteryRuin(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (!level.getBiome(origin).is(WuxingKeys.UNDER_METAL)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        WuxingWorld world = GenUtil.world(level);
        if (world.underSubZone(cx, cz) != WuxingWorld.SUBZONE_2 || world.inSwordShrineArea(cx, cz, 30.0)) {
            return false;
        }
        int baseFloor = checkFlatCavernFloor(level, cx, origin.getY() + 6, cz, 8, 7);
        if (baseFloor == Integer.MIN_VALUE) {
            return false;
        }

        BlockState rammed = ModBlocks.RAMMED_EARTH.get().defaultBlockState();
        BlockState shale = ModBlocks.SIENNA_SHALE.get().defaultBlockState();
        BlockState slag = ModBlocks.SLAG_CRUST_BLOCK.get().defaultBlockState();
        BlockState gear = ModBlocks.GILDED_BRONZE_GEAR_BLOCK.get().defaultBlockState();
        BlockState slagGlass = ModBlocks.ALCHEMICAL_SLAG_GLASS.get().defaultBlockState();
        BlockState rustIron = ModBlocks.ANCIENT_RUSTED_IRON.get().defaultBlockState();
        BlockState chainY = ModBlocks.CORRODED_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                int oct = Math.max(Math.abs(dx), Math.abs(dz)) + (Math.abs(dx) + Math.abs(dz)) / 3;
                if (oct > 10) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                boolean rim = oct >= 9;
                int topY = rim ? baseFloor + 1 : baseFloor;
                for (int y = baseFloor - 3; y <= topY; y++) {
                    BlockState pick;
                    if (y < baseFloor) {
                        pick = rammed;
                    } else if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                        pick = (dx == 0 && dz == 0) ? slagGlass : gear;
                    } else if (rim) {
                        pick = y == topY ? (oct == 9 && (dx == 0 || dz == 0) ? slag : ((dx + dz) & 1) == 0 ? gear : shale) : rammed;
                    } else {
                        pick = ((dx + dz) & 1) == 0 ? slag : (random.nextFloat() < 0.22f ? gear : rustIron);
                    }
                    GenUtil.set(level, pos.set(bx, y, bz), pick);
                }
                for (int y = topY + 1; y <= baseFloor + 8; y++) {
                    if (GenUtil.get(level, pos.set(bx, y, bz)).getFluidState().isEmpty()) {
                        GenUtil.set(level, pos, air);
                    }
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    GenUtil.set(level, pos.set(cx, baseFloor + 1, cz), slagGlass);
                    GenUtil.set(level, pos.set(cx, baseFloor + 2, cz), slagGlass);
                } else if (Math.abs(dx) + Math.abs(dz) == 1) {
                    GenUtil.set(level, pos.set(cx + dx, baseFloor + 1, cz + dz), gear);
                }
            }
        }

        int[][] corners = {{-6, -6}, {-6, 6}, {6, -6}, {6, 6}};
        for (int[] c : corners) {
            int px = cx + c[0];
            int pz = cz + c[1];
            for (int y = 1; y <= 6; y++) {
                BlockState body = (y == 2 || y == 5) ? gear : (y == 6 ? slagGlass : slag);
                GenUtil.set(level, pos.set(px, baseFloor + y, pz), body);
            }
            int ceil = findCeiling(level, px, baseFloor + 28, pz);
            if (ceil != Integer.MIN_VALUE && ceil < WuxingWorld.SEAL_BOTTOM - 2) {
                for (int y = baseFloor + 7; y <= ceil; y++) {
                    if (GenUtil.get(level, pos.set(px, y, pz)).isAir()) {
                        GenUtil.set(level, pos, chainY);
                    }
                }
            }
        }
        return true;
    }

    private boolean groundCover(WorldGenLevel level, RandomSource random, ChunkPos chunk) {
        boolean placed = false;
        WuxingWorld world = GenUtil.world(level);
        BlockState lichenFloor = ModBlocks.VERDIGRIS_LICHEN.get().defaultBlockState().setValue(VerdigrisLichenBlock.HANGING, false);
        BlockState lichenCeil = ModBlocks.VERDIGRIS_LICHEN.get().defaultBlockState().setValue(VerdigrisLichenBlock.HANGING, true);
        BlockState spikeUp = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, false);
        BlockState spikeDown = ModBlocks.RUST_STALACTITE.get().defaultBlockState().setValue(RustStalactiteBlock.HANGING, true);
        BlockState vitriolCluster = ModBlocks.VITRIOL_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState vitriolBlock = ModBlocks.COPPER_VITRIOL_CRYSTAL.get().defaultBlockState();
        BlockState slagGlass = ModBlocks.ALCHEMICAL_SLAG_GLASS.get().defaultBlockState();
        BlockState leyline = ModBlocks.LEYLINE_EARTH_STONE.get().defaultBlockState();
        BlockState patina = ModBlocks.PATINA_GLOW_ROCK.get().defaultBlockState();
        BlockState chainY = ModBlocks.CORRODED_CHAIN.get().defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 44; i++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            int zone = world.underSubZone(x, z);
            int startY = Mth.nextInt(random, -92, -42);
            int floorY = findFloorBelow(level, x, startY, z);
            if (floorY != Integer.MIN_VALUE && floorY < WuxingWorld.UNDERGROUND_TOP) {
                BlockPos target = new BlockPos(x, floorY + 1, z);
                if (level.getBiome(target).is(WuxingKeys.UNDER_METAL) && GenUtil.get(level, target).isAir()
                        && GenUtil.get(level, target.below()).getFluidState().isEmpty()) {
                    float roll = random.nextFloat();
                    BlockState chosen;
                    if (zone == WuxingWorld.SUBZONE_1) {
                        chosen = roll < 0.58f ? vitriolCluster : lichenFloor;
                    } else if (zone == WuxingWorld.SUBZONE_2) {
                        chosen = roll < 0.62f
                                ? ModBlocks.CORRODED_RELIC.get().defaultBlockState().setValue(BrokenBladeBlock.FACING, HORIZONTAL[random.nextInt(4)])
                                : lichenFloor;
                    } else {
                        chosen = roll < 0.52f ? spikeUp : lichenFloor;
                    }
                    if (chosen.canSurvive(level, target)) {
                        GenUtil.set(level, target, chosen);
                        placed = true;
                    }
                }
            }

            int ceilY = findCeiling(level, x, Mth.nextInt(random, -76, -39), z);
            if (ceilY != Integer.MIN_VALUE && ceilY < WuxingWorld.SEAL_BOTTOM - 2) {
                BlockPos hangPos = new BlockPos(x, ceilY, z);
                if (level.getBiome(hangPos).is(WuxingKeys.UNDER_METAL) && GenUtil.get(level, hangPos).isAir()) {
                    if (zone == WuxingWorld.SUBZONE_2 && random.nextFloat() < 0.35f) {
                        int len = 1 + random.nextInt(3);
                        for (int k = 0; k < len; k++) {
                            BlockPos cp = hangPos.below(k);
                            if (!GenUtil.get(level, cp).isAir()) {
                                break;
                            }
                            GenUtil.set(level, cp, chainY);
                            placed = true;
                        }
                    } else {
                        BlockState chosen = (zone == WuxingWorld.SUBZONE_0 && random.nextFloat() < 0.62f) ? spikeDown : lichenCeil;
                        if (chosen.canSurvive(level, hangPos)) {
                            GenUtil.set(level, hangPos, chosen);
                            placed = true;
                        }
                    }
                }
            }
        }

        for (int i = 0; i < 18; i++) {
            int x = chunk.getMinBlockX() + 1 + random.nextInt(14);
            int z = chunk.getMinBlockZ() + 1 + random.nextInt(14);
            int y = Mth.nextInt(random, -96, -44);
            pos.set(x, y, z);
            if (!level.getBiome(pos).is(WuxingKeys.UNDER_METAL)) {
                continue;
            }
            int zone = world.underSubZone(x, z);
            BlockState host = GenUtil.get(level, pos);
            if (isCavernRock(host) && hasAdjacentAir(level, pos)) {
                BlockState glow = zone == WuxingWorld.SUBZONE_1
                        ? (random.nextFloat() < 0.55f ? vitriolBlock : patina)
                        : (zone == WuxingWorld.SUBZONE_2
                                ? (random.nextFloat() < 0.55f ? slagGlass : leyline)
                                : (random.nextFloat() < 0.6f ? leyline : patina));
                GenUtil.set(level, pos, glow);
                Direction step = HORIZONTAL[random.nextInt(4)];
                BlockPos next = pos.relative(step).above(random.nextInt(3) - 1);
                if (isCavernRock(GenUtil.get(level, next))) {
                    GenUtil.set(level, next, glow);
                }
                placed = true;
            }
        }
        return placed;
    }

    static int checkFlatCavernFloor(WorldGenLevel level, int cx, int scanY, int cz, int radius, int maxDelta) {
        int baseFloor = findFloorBelow(level, cx, scanY, cz);
        if (baseFloor == Integer.MIN_VALUE || baseFloor >= WuxingWorld.SEAL_BOTTOM - 10 || baseFloor <= -116) {
            return Integer.MIN_VALUE;
        }
        int minF = baseFloor;
        int maxF = baseFloor;
        for (int dx = -radius; dx <= radius; dx += radius) {
            for (int dz = -radius; dz <= radius; dz += radius) {
                int f = findFloorBelow(level, cx + dx, baseFloor + 7, cz + dz);
                if (f == Integer.MIN_VALUE) {
                    return Integer.MIN_VALUE;
                }
                minF = Math.min(minF, f);
                maxF = Math.max(maxF, f);
            }
        }
        if (maxF - minF > maxDelta) {
            return Integer.MIN_VALUE;
        }
        int ceilY = findCeiling(level, cx, baseFloor + 26, cz);
        if (ceilY != Integer.MIN_VALUE && ceilY - baseFloor < 10) {
            return Integer.MIN_VALUE;
        }
        return baseFloor;
    }

    private static boolean isCavernRock(BlockState state) {
        return state.is(ModBlocks.RAMMED_EARTH) || state.is(ModBlocks.OCHRE_LOESS_ROCK)
                || state.is(ModBlocks.SIENNA_SHALE) || state.is(ModBlocks.OXIDIZED_OCHRE_ROCK)
                || state.is(ModBlocks.VERDIGRIS_SLATE) || state.is(ModBlocks.SLAG_CRUST_BLOCK)
                || state.is(ModBlocks.GILDED_BRONZE_GEAR_BLOCK);
    }

    static boolean hasAdjacentAir(WorldGenLevel level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (GenUtil.get(level, pos.relative(dir)).isAir()) {
                return true;
            }
        }
        return false;
    }

    static int findCeiling(WorldGenLevel level, int x, int startY, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int scanStart = Math.min(WuxingWorld.SEAL_BOTTOM - 2, Math.max(startY, -42));
        for (int y = scanStart; y >= -92; y--) {
            pos.set(x, y, z);
            BlockState cur = GenUtil.get(level, pos);
            if (cur.isAir()) {
                BlockPos above = pos.above();
                BlockState sup = GenUtil.get(level, above);
                if (!sup.isAir() && !sup.is(ModBlocks.SEAL_STONE) && Block.isFaceFull(sup.getBlockSupportShape(level, above), Direction.DOWN)) {
                    return y;
                }
            }
        }
        return Integer.MIN_VALUE;
    }

    static int findFloorBelow(WorldGenLevel level, int x, int startY, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Math.min(startY, WuxingWorld.SEAL_BOTTOM - 4); y >= -116; y--) {
            pos.set(x, y, z);
            BlockState cur = GenUtil.get(level, pos);
            if (!cur.isAir() && (Block.isFaceFull(cur.getBlockSupportShape(level, pos), Direction.UP) || !cur.getFluidState().isEmpty())) {
                if (GenUtil.get(level, pos.above()).isAir()) {
                    return y;
                }
            }
        }
        return Integer.MIN_VALUE;
    }
}
