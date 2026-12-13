package org.hp.wuxingrealm.worldgen;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.hp.wuxingrealm.entity.CreatureMotion;
import org.hp.wuxingrealm.registry.ModEntities;

public final class SurfaceSpawns {
    private static final Heightmap.Types SURFACE = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
    private static final Map<EntityType<?>, SurfaceHabitat> HABITATS = new IdentityHashMap<>();

    private SurfaceSpawns() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(SurfaceSpawns::placements);
        NeoForge.EVENT_BUS.addListener(SurfaceSpawns::filterCandidates);
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        for (var entry : ModEntities.entries()) {
            var type = entry.type().get();
            var population = entry.population();
            HABITATS.put(type, population.habitat());
            CreatureMotion motion = population.motion();
            SpawnPlacementType placement = motion.aquatic() ? SpawnPlacementTypes.IN_WATER
                    : motion.airborne() || motion.amphibious() ? SpawnPlacementTypes.NO_RESTRICTIONS
                    : SpawnPlacementTypes.ON_GROUND;
            event.register(type, placement, SURFACE, (candidate, level, reason, pos, random) ->
                    canSpawn(candidate, population, level, reason, pos), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    // 原版会以同一条目复核生成组中的其他位置，只剔除不属于当前地貌的自有条目。
    private static void filterCandidates(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != WuxingKeys.LEVEL) return;
        BlockPos pos = event.getPos();
        if (pos.getY() < WuxingWorld.UNDERGROUND_TOP) return;
        int zone = -1;
        var candidates = event.getSpawnerDataList();
        for (int i = candidates.size() - 1; i >= 0; i--) {
            var data = candidates.get(i);
            SurfaceHabitat habitat = HABITATS.get(data.type);
            if (habitat == null) continue;
            if (zone == -1) zone = zoneAt(level, pos);
            if (habitat.zone != zone) event.removeSpawnerData(data);
        }
    }

    private static int zoneAt(ServerLevel level, BlockPos pos) {
        return WuxingWorld.of(level.getChunkSource().randomState()).surfaceSubZone(pos.getX(), pos.getZ());
    }

    private static boolean canSpawn(EntityType<?> type, ModEntities.Population population,
                                    ServerLevelAccessor level, MobSpawnType reason, BlockPos pos) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
        ServerLevel server = level.getLevel();
        SurfaceHabitat habitat = population.habitat();
        if (server.dimension() != WuxingKeys.LEVEL || pos.getY() < 0 || !level.getWorldBorder().isWithinBounds(pos)
                || !level.getBiome(pos).is(habitat.biome) || zoneAt(server, pos) != habitat.zone) return false;

        if (!suitableTerrain(type, population.motion(), level, pos)) return false;
        if (type.getCategory() != MobCategory.MONSTER) return true;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;

        // 精英与剑灵仅在已通过地形检查的自然刷新点查重，不在区块生成线程查询活动实体。
        if (reason == MobSpawnType.NATURAL) {
            double spacing = population.motion() == CreatureMotion.STATIONARY ? 32 : 48;
            return server.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(spacing, 24, spacing),
                    mob -> mob.isAlive() && mob.getType() == type).isEmpty();
        }
        return true;
    }

    private static boolean suitableTerrain(EntityType<?> type, CreatureMotion motion,
                                           ServerLevelAccessor level, BlockPos pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        int surface = level.getHeight(SURFACE, x, z);
        if (motion.aquatic() || motion.amphibious() && level.getFluidState(pos).is(FluidTags.WATER)) {
            // 岩层之下的积水不算地表水域。潮池允许一格深，游鱼则需要相邻水层。
            int bottom = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            if (y < bottom || y < surface - 18 || !SpawnPlacementTypes.IN_WATER.isSpawnPositionOk(level, pos, type)) return false;
            if (motion == CreatureMotion.BOTTOM && y > bottom + 1) return false;
            if (type.getHeight() > 1 && !level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
            return motion != CreatureMotion.SWIM || level.getFluidState(pos.below()).is(FluidTags.WATER)
                    || level.getFluidState(pos.above()).is(FluidTags.WATER);
        }
        if (motion.airborne() || motion.amphibious() && level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            if (y < surface || y > surface + (motion.airborne() ? 3 : 0)) return false;
            var state = level.getBlockState(pos);
            return NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), type);
        }
        if (y != surface || !SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, type)) return false;
        // 底座的碰撞箱只有半格多，剑柄上方还要留下出鞘空间。
        return motion != CreatureMotion.STATIONARY
                || level.getBlockState(pos.above(2)).isAir() && level.getBlockState(pos.above(3)).isAir();
    }
}
