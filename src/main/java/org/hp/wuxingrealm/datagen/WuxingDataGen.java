package org.hp.wuxingrealm.datagen;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.hp.wuxingrealm.Wuxingrealm;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModEntities;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.registry.ModWorldgen;
import org.hp.wuxingrealm.worldgen.WuxingBiomeSource;
import org.hp.wuxingrealm.worldgen.WuxingDensityFunction;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingNoises;
import org.hp.wuxingrealm.worldgen.WuxingWorld;
import org.hp.wuxingrealm.worldgen.feature.FireConfiguration;
import org.hp.wuxingrealm.worldgen.feature.FluidFillConfiguration;
import org.hp.wuxingrealm.worldgen.feature.GiantTreeConfiguration;
import org.hp.wuxingrealm.worldgen.feature.MetalConfiguration;
import org.hp.wuxingrealm.worldgen.feature.RustCavernConfiguration;
import org.hp.wuxingrealm.worldgen.feature.SubterraneanConfiguration;
import org.hp.wuxingrealm.worldgen.feature.SwordConfiguration;
import org.hp.wuxingrealm.worldgen.feature.VerdantConfiguration;
import org.hp.wuxingrealm.worldgen.feature.WaterConfiguration;

public final class WuxingDataGen {
    private static final ResourceKey<PlacedFeature> WATER_FILL = WuxingKeys.placed("water_fill");
    private static final ResourceKey<PlacedFeature> LAVA_FILL = WuxingKeys.placed("lava_fill");
    private static final ResourceKey<PlacedFeature> SEAL_LAYER = WuxingKeys.placed("seal_layer");
    private static final ResourceKey<PlacedFeature> COLOSSAL_SWORD = WuxingKeys.placed("colossal_sword");
    private static final ResourceKey<PlacedFeature> SWORD_LARGE = WuxingKeys.placed("broken_sword_large");
    private static final ResourceKey<PlacedFeature> SWORD_SMALL = WuxingKeys.placed("broken_sword_small");
    private static final ResourceKey<PlacedFeature> LODESTONE_PILLAR = WuxingKeys.placed("lodestone_pillar");
    private static final ResourceKey<PlacedFeature> METAL_BLADE_OUTCROP = WuxingKeys.placed("metal_blade_outcrop");
    private static final ResourceKey<PlacedFeature> METAL_STAR_CRATER = WuxingKeys.placed("metal_star_crater");
    private static final ResourceKey<PlacedFeature> METAL_FLOATING_RING = WuxingKeys.placed("metal_magnetic_floating_ring");
    private static final ResourceKey<PlacedFeature> METAL_FORGE_PILLARS = WuxingKeys.placed("metal_gilded_forge_pillars");
    private static final ResourceKey<PlacedFeature> METAL_SWORD_FORGE = WuxingKeys.placed("metal_ancient_sword_forge");
    private static final ResourceKey<PlacedFeature> METAL_GROUND_COVER = WuxingKeys.placed("metal_ground_cover");
    private static final ResourceKey<PlacedFeature> COLOSSAL_VOLCANO = WuxingKeys.placed("colossal_volcano");
    private static final ResourceKey<PlacedFeature> FIRE_OBSIDIAN_FLOW = WuxingKeys.placed("fire_obsidian_flow");
    private static final ResourceKey<PlacedFeature> FIRE_FLAME_ARCH = WuxingKeys.placed("fire_flame_arch");
    private static final ResourceKey<PlacedFeature> FIRE_MAGMA_CHIMNEY = WuxingKeys.placed("fire_magma_chimney");
    private static final ResourceKey<PlacedFeature> FIRE_BOILING_TERRACE = WuxingKeys.placed("fire_boiling_terrace");
    private static final ResourceKey<PlacedFeature> FIRE_BASALT_PILLARS = WuxingKeys.placed("fire_basalt_pillars");
    private static final ResourceKey<PlacedFeature> FIRE_VITRIFIED_SANCTUM = WuxingKeys.placed("fire_vitrified_sanctum");
    private static final ResourceKey<PlacedFeature> FIRE_GROUND_COVER = WuxingKeys.placed("fire_ground_cover");
    private static final ResourceKey<PlacedFeature> FIRE_VENT = WuxingKeys.placed("fire_vent");
    private static final ResourceKey<PlacedFeature> ABYSSAL_SINKHOLE = WuxingKeys.placed("abyssal_sinkhole");
    private static final ResourceKey<PlacedFeature> SKY_WATERFALL = WuxingKeys.placed("sky_waterfall");
    private static final ResourceKey<PlacedFeature> WATER_KARST_ARCH = WuxingKeys.placed("water_karst_arch");
    private static final ResourceKey<PlacedFeature> WATER_CORAL_REEF = WuxingKeys.placed("water_coral_shoal_reef");
    private static final ResourceKey<PlacedFeature> WATER_PEARL_SANCTUARY = WuxingKeys.placed("water_pearl_coral_sanctuary");
    private static final ResourceKey<PlacedFeature> WATER_SEA_STACKS = WuxingKeys.placed("water_mist_sea_stacks");
    private static final ResourceKey<PlacedFeature> WATER_MEDUSA_COURT = WuxingKeys.placed("water_floating_medusa_court");
    private static final ResourceKey<PlacedFeature> WATER_GROUND_COVER = WuxingKeys.placed("water_ground_cover");
    private static final ResourceKey<PlacedFeature> ORE_COAL = WuxingKeys.placed("ore_coal");
    private static final ResourceKey<PlacedFeature> ORE_IRON = WuxingKeys.placed("ore_iron");
    private static final ResourceKey<PlacedFeature> ORE_COPPER = WuxingKeys.placed("ore_copper");
    private static final ResourceKey<PlacedFeature> ORE_GOLD = WuxingKeys.placed("ore_gold");
    private static final ResourceKey<PlacedFeature> ORE_REDSTONE = WuxingKeys.placed("ore_redstone");
    private static final ResourceKey<PlacedFeature> ORE_LAPIS = WuxingKeys.placed("ore_lapis");
    private static final ResourceKey<PlacedFeature> ORE_DIAMOND = WuxingKeys.placed("ore_diamond");
    private static final ResourceKey<PlacedFeature> ORE_IRON_EXPOSED = WuxingKeys.placed("ore_iron_exposed");
    private static final ResourceKey<PlacedFeature> UNDER_ORE_COAL = WuxingKeys.placed("under_ore_coal");
    private static final ResourceKey<PlacedFeature> UNDER_ORE_IRON = WuxingKeys.placed("under_ore_iron");
    private static final ResourceKey<PlacedFeature> UNDER_ORE_COPPER = WuxingKeys.placed("under_ore_copper");
    private static final ResourceKey<PlacedFeature> UNDER_ORE_GOLD = WuxingKeys.placed("under_ore_gold");
    private static final ResourceKey<PlacedFeature> UNDER_ORE_DIAMOND = WuxingKeys.placed("under_ore_diamond");
    private static final ResourceKey<PlacedFeature> WOOD_CRYSTAL_ORE = WuxingKeys.placed("wood_crystal_ore");
    private static final ResourceKey<PlacedFeature> FIRE_CRYSTAL_ORE = WuxingKeys.placed("fire_crystal_ore");
    private static final ResourceKey<PlacedFeature> METAL_CRYSTAL_ORE = WuxingKeys.placed("metal_crystal_ore");
    private static final ResourceKey<PlacedFeature> WATER_CRYSTAL_ORE = WuxingKeys.placed("water_crystal_ore");
    private static final ResourceKey<PlacedFeature> EARTH_CRYSTAL_ORE = WuxingKeys.placed("earth_crystal_ore");
    private static final ResourceKey<PlacedFeature> DEEP_EARTH_CRYSTAL_ORE = WuxingKeys.placed("deep_earth_crystal_ore");

    private static final ResourceKey<PlacedFeature> RUST_STALACTITE_FOREST = WuxingKeys.placed("rust_stalactite_forest");
    private static final ResourceKey<PlacedFeature> RUST_STALACTITE_SANCTUM = WuxingKeys.placed("rust_stalactite_sanctum");
    private static final ResourceKey<PlacedFeature> RUST_ACID_TERRACE = WuxingKeys.placed("rust_acid_terrace");
    private static final ResourceKey<PlacedFeature> RUST_VITRIOL_SHRINE = WuxingKeys.placed("rust_vitriol_geode_shrine");
    private static final ResourceKey<PlacedFeature> RUST_HANGING_RELIQUARY = WuxingKeys.placed("rust_hanging_reliquary");
    private static final ResourceKey<PlacedFeature> RUST_SMELTERY_RUIN = WuxingKeys.placed("rust_ancient_smeltery_ruin");
    private static final ResourceKey<PlacedFeature> RUST_GROUND_COVER = WuxingKeys.placed("rust_ground_cover");

    private static final ResourceKey<PlacedFeature> WITHERED_ROOT_COLONNADE = WuxingKeys.placed("withered_root_colonnade");
    private static final ResourceKey<PlacedFeature> WITHERED_AMBER_SIPHON = WuxingKeys.placed("withered_amber_siphon");
    private static final ResourceKey<PlacedFeature> WITHERED_FOSSIL_OUTCROP = WuxingKeys.placed("withered_fossil_outcrop");
    private static final ResourceKey<PlacedFeature> WITHERED_RIBCAGE_ARENA = WuxingKeys.placed("withered_ribcage_arena");
    private static final ResourceKey<PlacedFeature> WITHERED_SPORE_MOUNDS = WuxingKeys.placed("withered_spore_mounds");
    private static final ResourceKey<PlacedFeature> WITHERED_SPORE_SANCTUARY = WuxingKeys.placed("withered_spore_sanctuary");
    private static final ResourceKey<PlacedFeature> WITHERED_GROUND_COVER = WuxingKeys.placed("withered_ground_cover");

    private static final ResourceKey<PlacedFeature> FROZEN_CASCADE_PILLARS = WuxingKeys.placed("frozen_cascade_pillars");
    private static final ResourceKey<PlacedFeature> FROZEN_GLACIAL_VAULT = WuxingKeys.placed("frozen_glacial_vault");
    private static final ResourceKey<PlacedFeature> FROZEN_PRISM_SPIRES = WuxingKeys.placed("frozen_prism_spires");
    private static final ResourceKey<PlacedFeature> FROZEN_EMBER_SANCTUM = WuxingKeys.placed("frozen_ember_sanctum");
    private static final ResourceKey<PlacedFeature> FROZEN_SNOW_RIDGES = WuxingKeys.placed("frozen_snow_ridges");
    private static final ResourceKey<PlacedFeature> FROZEN_HOARFROST_RING = WuxingKeys.placed("frozen_hoarfrost_ring");
    private static final ResourceKey<PlacedFeature> FROZEN_GROUND_COVER = WuxingKeys.placed("frozen_ground_cover");

    private static final ResourceKey<PlacedFeature> PARCHED_FULGURITE_SPIRES = WuxingKeys.placed("parched_fulgurite_spires");
    private static final ResourceKey<PlacedFeature> PARCHED_STEPWELL_SANCTUM = WuxingKeys.placed("parched_stepwell_sanctum");
    private static final ResourceKey<PlacedFeature> PARCHED_SALT_RIDGES = WuxingKeys.placed("parched_salt_ridges");
    private static final ResourceKey<PlacedFeature> PARCHED_MIRAGE_SANCTUARY = WuxingKeys.placed("parched_mirage_sanctuary");
    private static final ResourceKey<PlacedFeature> PARCHED_YARDANG_PILLARS = WuxingKeys.placed("parched_yardang_pillars");
    private static final ResourceKey<PlacedFeature> PARCHED_YARDANG_CITADEL = WuxingKeys.placed("parched_yardang_citadel");
    private static final ResourceKey<PlacedFeature> PARCHED_GROUND_COVER = WuxingKeys.placed("parched_ground_cover");

    private static final ResourceKey<PlacedFeature> GIANT_TREE_ENTRANCE = WuxingKeys.placed("giant_tree_entrance");
    private static final ResourceKey<PlacedFeature> GIANT_TREE = WuxingKeys.placed("giant_tree");
    private static final ResourceKey<PlacedFeature> SPORE_MUSHROOM = WuxingKeys.placed("spore_mushroom");
    private static final ResourceKey<PlacedFeature> ROOTWOOD_TREES = WuxingKeys.placed("rootwood_trees");
    private static final ResourceKey<PlacedFeature> ROOT_GRASS_PATCH = WuxingKeys.placed("root_grass_patch");
    private static final ResourceKey<PlacedFeature> JADE_FERN_PATCH = WuxingKeys.placed("jade_fern_patch");
    private static final ResourceKey<PlacedFeature> WOOD_WATER_FILL = WuxingKeys.placed("wood_water_fill");
    private static final ResourceKey<PlacedFeature> LAKE_TREE = WuxingKeys.placed("lake_tree");
    private static final ResourceKey<PlacedFeature> VERDANT_GROUND_COVER = WuxingKeys.placed("verdant_ground_cover");
    private static final ResourceKey<PlacedFeature> VERDANT_UMBRELLA = WuxingKeys.placed("verdant_umbrella");
    private static final ResourceKey<PlacedFeature> VERDANT_GIANT_FERN = WuxingKeys.placed("verdant_giant_fern");
    private static final ResourceKey<PlacedFeature> VERDANT_HORSETAIL = WuxingKeys.placed("verdant_horsetail");
    private static final ResourceKey<PlacedFeature> VERDANT_JADE_PAD = WuxingKeys.placed("verdant_jade_pad");
    private static final ResourceKey<PlacedFeature> VERDANT_ROOT_ARCH = WuxingKeys.placed("verdant_root_arch");
    private static final ResourceKey<PlacedFeature> VERDANT_FAIRY_RING = WuxingKeys.placed("verdant_fairy_flower_ring");
    private static final ResourceKey<PlacedFeature> VERDANT_BAMBOO_GROVE = WuxingKeys.placed("verdant_jade_bamboo_grove");
    private static final ResourceKey<PlacedFeature> VERDANT_GIANT_BAMBOO = WuxingKeys.placed("verdant_giant_bamboo_sanctuary");

    private static final List<Step> ORDER = List.of(
            new Step(GenerationStep.Decoration.RAW_GENERATION, SEAL_LAYER),
            new Step(GenerationStep.Decoration.LAKES, WATER_FILL, LAVA_FILL, WOOD_WATER_FILL),
            new Step(GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                    COLOSSAL_SWORD, COLOSSAL_VOLCANO, ABYSSAL_SINKHOLE, SKY_WATERFALL,
                    METAL_FLOATING_RING, METAL_SWORD_FORGE, METAL_BLADE_OUTCROP, METAL_STAR_CRATER, METAL_FORGE_PILLARS, SWORD_LARGE, SWORD_SMALL, LODESTONE_PILLAR,
                    FIRE_BOILING_TERRACE, FIRE_VITRIFIED_SANCTUM, FIRE_OBSIDIAN_FLOW, FIRE_FLAME_ARCH, FIRE_MAGMA_CHIMNEY, FIRE_BASALT_PILLARS, FIRE_VENT,
                    WATER_PEARL_SANCTUARY, WATER_MEDUSA_COURT, WATER_KARST_ARCH, WATER_CORAL_REEF, WATER_SEA_STACKS,
                    LAKE_TREE,
                    RUST_STALACTITE_SANCTUM, RUST_VITRIOL_SHRINE, RUST_SMELTERY_RUIN, RUST_ACID_TERRACE,
                    WITHERED_AMBER_SIPHON, WITHERED_RIBCAGE_ARENA, WITHERED_SPORE_SANCTUARY, WITHERED_FOSSIL_OUTCROP, WITHERED_SPORE_MOUNDS,
                    FROZEN_GLACIAL_VAULT, FROZEN_EMBER_SANCTUM, FROZEN_HOARFROST_RING, FROZEN_PRISM_SPIRES, FROZEN_SNOW_RIDGES,
                    PARCHED_STEPWELL_SANCTUM, PARCHED_MIRAGE_SANCTUARY, PARCHED_YARDANG_CITADEL, PARCHED_FULGURITE_SPIRES, PARCHED_SALT_RIDGES, PARCHED_YARDANG_PILLARS),
            new Step(GenerationStep.Decoration.UNDERGROUND_ORES, ORE_COAL, ORE_IRON, ORE_COPPER, ORE_GOLD, ORE_REDSTONE, ORE_LAPIS,
                    ORE_DIAMOND, ORE_IRON_EXPOSED, UNDER_ORE_COAL, UNDER_ORE_IRON, UNDER_ORE_COPPER, UNDER_ORE_GOLD, UNDER_ORE_DIAMOND,
                    WOOD_CRYSTAL_ORE, FIRE_CRYSTAL_ORE, METAL_CRYSTAL_ORE, WATER_CRYSTAL_ORE, EARTH_CRYSTAL_ORE, DEEP_EARTH_CRYSTAL_ORE),
            new Step(GenerationStep.Decoration.UNDERGROUND_DECORATION,
                    RUST_STALACTITE_FOREST, RUST_HANGING_RELIQUARY,
                    WITHERED_ROOT_COLONNADE, FROZEN_CASCADE_PILLARS),
            new Step(GenerationStep.Decoration.VEGETAL_DECORATION,
                    GIANT_TREE_ENTRANCE, GIANT_TREE, VERDANT_GIANT_BAMBOO, VERDANT_FAIRY_RING,
                    VERDANT_ROOT_ARCH, VERDANT_BAMBOO_GROVE,
                    VERDANT_UMBRELLA, VERDANT_GIANT_FERN, ROOTWOOD_TREES, SPORE_MUSHROOM, VERDANT_HORSETAIL,
                    VERDANT_JADE_PAD, VERDANT_GROUND_COVER, METAL_GROUND_COVER, FIRE_GROUND_COVER, WATER_GROUND_COVER,
                    RUST_GROUND_COVER, WITHERED_GROUND_COVER, FROZEN_GROUND_COVER, PARCHED_GROUND_COVER,
                    ROOT_GRASS_PATCH, JADE_FERN_PATCH)
    );

    private static final List<ResourceKey<PlacedFeature>> SURFACE_ORES = List.of(ORE_COAL, ORE_IRON, ORE_COPPER, ORE_GOLD, ORE_REDSTONE, ORE_LAPIS, ORE_DIAMOND, EARTH_CRYSTAL_ORE);
    private static final List<ResourceKey<PlacedFeature>> UNDER_ORES = List.of(UNDER_ORE_COAL, UNDER_ORE_IRON, UNDER_ORE_COPPER, UNDER_ORE_GOLD, UNDER_ORE_DIAMOND, DEEP_EARTH_CRYSTAL_ORE);

    private static final ResourceKey<StructureProcessorList> CRIMSON_DUNGEON_DEGRADATION = WuxingKeys.processorList("crimson_dungeon_degradation");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_START_POOL = WuxingKeys.templatePool("crimson_dungeon/start_pool");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_SHAFT_POOL = WuxingKeys.templatePool("crimson_dungeon/shaft");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_VESTIBULE_POOL = WuxingKeys.templatePool("crimson_dungeon/vestibule");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_MAIN_SPINE_POOL = WuxingKeys.templatePool("crimson_dungeon/main_spine");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_BOSS_POOL = WuxingKeys.templatePool("crimson_dungeon/boss_sanctum");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_WING_START_POOL = WuxingKeys.templatePool("crimson_dungeon/wing_start");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_CORRIDORS_ROOMS_POOL = WuxingKeys.templatePool("crimson_dungeon/corridors_and_rooms");
    private static final ResourceKey<StructureTemplatePool> CRIMSON_TERMINATORS_POOL = WuxingKeys.templatePool("crimson_dungeon/terminators");

    private WuxingDataGen() {
    }

    public static void gather(GatherDataEvent event) {
        RegistrySetBuilder builder = new RegistrySetBuilder()
                .add(Registries.NOISE, WuxingDataGen::noises)
                .add(Registries.CONFIGURED_FEATURE, WuxingDataGen::configured)
                .add(Registries.PLACED_FEATURE, WuxingDataGen::placed)
                .add(Registries.BIOME, WuxingDataGen::biomes)
                .add(Registries.PROCESSOR_LIST, WuxingDataGen::processorLists)
                .add(Registries.TEMPLATE_POOL, WuxingDataGen::templatePools)
                .add(Registries.STRUCTURE, WuxingDataGen::structures)
                .add(Registries.STRUCTURE_SET, WuxingDataGen::structureSets)
                .add(Registries.NOISE_SETTINGS, WuxingDataGen::noiseSettings)
                .add(Registries.DIMENSION_TYPE, WuxingDataGen::dimensionType)
                .add(Registries.LEVEL_STEM, WuxingDataGen::levelStem);
        event.createDatapackRegistryObjects(builder, Set.of(Wuxingrealm.MOD_ID));
    }

    private static void processorLists(BootstrapContext<StructureProcessorList> c) {
        c.register(CRIMSON_DUNGEON_DEGRADATION, new StructureProcessorList(List.of(
                new RuleProcessor(List.of(
                        new ProcessorRule(new RandomBlockMatchTest(Blocks.POLISHED_BLACKSTONE_BRICKS, 0.18F), AlwaysTrueTest.INSTANCE, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState()),
                        new ProcessorRule(new RandomBlockMatchTest(Blocks.POLISHED_BLACKSTONE_BRICKS, 0.03F), AlwaysTrueTest.INSTANCE, ModBlocks.EMBER_VEIN_ROCK.get().defaultBlockState()),
                        new ProcessorRule(new RandomBlockMatchTest(ModBlocks.CHARRED_ROCK.get(), 0.12F), AlwaysTrueTest.INSTANCE, ModBlocks.OCHRE_SCORIA.get().defaultBlockState())
                )),
                new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE)
        )));
    }

    private static void templatePools(BootstrapContext<StructureTemplatePool> c) {
        HolderGetter<StructureTemplatePool> pools = c.lookup(Registries.TEMPLATE_POOL);
        HolderGetter<StructureProcessorList> processors = c.lookup(Registries.PROCESSOR_LIST);
        Holder<StructureTemplatePool> empty = pools.getOrThrow(Pools.EMPTY);
        Holder<StructureProcessorList> deg = processors.getOrThrow(CRIMSON_DUNGEON_DEGRADATION);

        c.register(CRIMSON_TERMINATORS_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/terminator_niche", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        Holder<StructureTemplatePool> terminators = pools.getOrThrow(CRIMSON_TERMINATORS_POOL);

        c.register(CRIMSON_START_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/entrance_pavilion", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_SHAFT_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/spiral_shaft", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_VESTIBULE_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/central_vestibule", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_MAIN_SPINE_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/grand_approach", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_BOSS_POOL, new StructureTemplatePool(
                empty,
                List.of(Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/sanctum_boss_chamber", deg), 1)),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_WING_START_POOL, new StructureTemplatePool(
                terminators,
                List.of(
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_cross", deg), 4),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_t_junction", deg), 3),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_straight", deg), 3),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_geyser_trap", deg), 2),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_stairs_down", deg), 2)
                ),
                StructureTemplatePool.Projection.RIGID
        ));
        c.register(CRIMSON_CORRIDORS_ROOMS_POOL, new StructureTemplatePool(
                terminators,
                List.of(
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/alchemy_crucible_hall", deg), 4),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/smelting_armory", deg), 4),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/charred_scriptorium", deg), 4),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/sulfur_bath_quarters", deg), 3),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/cinder_prison", deg), 3),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_straight", deg), 3),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_geyser_trap", deg), 2),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_cross", deg), 2),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_t_junction", deg), 2),
                        Pair.of(StructurePoolElement.single("wuxingrealm:crimson_dungeon/corridor_stairs_down", deg), 2)
                ),
                StructureTemplatePool.Projection.RIGID
        ));
    }

    private static void structures(BootstrapContext<Structure> c) {
        HolderGetter<Biome> biomes = c.lookup(Registries.BIOME);
        HolderGetter<StructureTemplatePool> pools = c.lookup(Registries.TEMPLATE_POOL);

        Map<MobCategory, StructureSpawnOverride> overrides = new EnumMap<>(MobCategory.class);
        for (MobCategory category : MobCategory.values()) {
            if (category == MobCategory.MONSTER) {
                overrides.put(category, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.PIECE,
                        WeightedRandomList.create(
                                new MobSpawnSettings.SpawnerData(EntityType.BLAZE, 8, 1, 2),
                                new MobSpawnSettings.SpawnerData(EntityType.WITHER_SKELETON, 7, 1, 2),
                                new MobSpawnSettings.SpawnerData(EntityType.MAGMA_CUBE, 5, 1, 2)
                        )
                ));
            } else {
                overrides.put(category, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.PIECE,
                        WeightedRandomList.create()
                ));
            }
        }

        Structure.StructureSettings settings = new Structure.StructureSettings.Builder(biomes.getOrThrow(ModTags.HAS_CRIMSON_CRUCIBLE_DUNGEON))
                .spawnOverrides(overrides)
                .generationStep(GenerationStep.Decoration.UNDERGROUND_DECORATION)
                .terrainAdapation(TerrainAdjustment.NONE)
                .build();

        c.register(WuxingKeys.CRIMSON_CRUCIBLE_DUNGEON, new JigsawStructure(
                settings,
                pools.getOrThrow(CRIMSON_START_POOL),
                Optional.empty(),
                7,
                ConstantHeight.of(VerticalAnchor.absolute(-4)),
                false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                96,
                List.of(),
                new DimensionPadding(10),
                LiquidSettings.IGNORE_WATERLOGGING
        ));
    }

    private static void structureSets(BootstrapContext<StructureSet> c) {
        HolderGetter<Structure> structures = c.lookup(Registries.STRUCTURE);
        c.register(WuxingKeys.CRIMSON_CRUCIBLE_DUNGEONS, new StructureSet(
                structures.getOrThrow(WuxingKeys.CRIMSON_CRUCIBLE_DUNGEON),
                new RandomSpreadStructurePlacement(20, 8, RandomSpreadType.LINEAR, 74926183)
        ));
    }

    private static void noises(BootstrapContext<NormalNoise.NoiseParameters> c) {
        c.register(WuxingNoises.WARP_X, new NormalNoise.NoiseParameters(-10, 1.0, 1.0));
        c.register(WuxingNoises.WARP_Z, new NormalNoise.NoiseParameters(-10, 1.0, 1.0));
        c.register(WuxingNoises.DETAIL_X, new NormalNoise.NoiseParameters(-7, 1.0));
        c.register(WuxingNoises.DETAIL_Z, new NormalNoise.NoiseParameters(-7, 1.0));
        c.register(WuxingNoises.HILLS, new NormalNoise.NoiseParameters(-7, 1.0, 0.5, 0.25));
        c.register(WuxingNoises.RIDGE, new NormalNoise.NoiseParameters(-7, 1.0, 0.2));
        c.register(WuxingNoises.CREST, new NormalNoise.NoiseParameters(-6, 1.0, 0.5));
        c.register(WuxingNoises.FINE, new NormalNoise.NoiseParameters(-3, 1.0));
        c.register(WuxingNoises.ISLANDS, new NormalNoise.NoiseParameters(-6, 1.0, 0.5));
        c.register(WuxingNoises.CRACK, new NormalNoise.NoiseParameters(-8, 1.0));
        c.register(WuxingNoises.GULLY, new NormalNoise.NoiseParameters(-7, 1.0, 0.4));
        c.register(WuxingNoises.CAVERN, new NormalNoise.NoiseParameters(-5, 1.0, 0.5));
        c.register(WuxingNoises.HANG, new NormalNoise.NoiseParameters(-4, 1.0));
        c.register(WuxingNoises.PILLAR, new NormalNoise.NoiseParameters(-5, 1.0));
        c.register(WuxingNoises.SUBZONE_A, new NormalNoise.NoiseParameters(-9, 1.0, 0.45));
        c.register(WuxingNoises.SUBZONE_B, new NormalNoise.NoiseParameters(-9, 1.0, 0.45));
        c.register(WuxingNoises.UNDER_ZONE_A, new NormalNoise.NoiseParameters(-8, 1.0, 0.45));
        c.register(WuxingNoises.UNDER_ZONE_B, new NormalNoise.NoiseParameters(-8, 1.0, 0.45));
    }

    private static void configured(BootstrapContext<ConfiguredFeature<?, ?>> c) {
        HolderGetter<Biome> biomes = c.lookup(Registries.BIOME);
        register(c, "water_fill", ModWorldgen.FLUID_FILL.get(), new FluidFillConfiguration(Blocks.WATER.defaultBlockState(), WuxingWorld.WATER_LEVEL, 8,
                HolderSet.direct(biomes.getOrThrow(WuxingKeys.WATER))));
        register(c, "lava_fill", ModWorldgen.FLUID_FILL.get(), new FluidFillConfiguration(Blocks.LAVA.defaultBlockState(), WuxingWorld.LAVA_LEVEL, 10,
                HolderSet.direct(biomes.getOrThrow(WuxingKeys.FIRE))));
        register(c, "wood_water_fill", ModWorldgen.FLUID_FILL.get(), new FluidFillConfiguration(Blocks.WATER.defaultBlockState(), WuxingWorld.WATER_LEVEL, 12,
                HolderSet.direct(biomes.getOrThrow(WuxingKeys.WOOD))));
        register(c, "colossal_sword", ModWorldgen.COLOSSAL_SWORD.get(), NoneFeatureConfiguration.INSTANCE);
        register(c, "broken_sword_large", ModWorldgen.SWORD.get(), new SwordConfiguration(22, 32, 7, 3, 0.28f, false));
        register(c, "broken_sword_small", ModWorldgen.SWORD.get(), new SwordConfiguration(9, 16, 3, 1, 0.38f, false));
        register(c, "lodestone_pillar", ModWorldgen.LODESTONE_PILLAR.get(), NoneFeatureConfiguration.INSTANCE);
        for (MetalConfiguration.Type type : MetalConfiguration.Type.values()) {
            register(c, "metal_" + type.getSerializedName(), ModWorldgen.METAL.get(), new MetalConfiguration(type));
        }
        register(c, "seal_layer", ModWorldgen.SEAL_LAYER.get(), NoneFeatureConfiguration.INSTANCE);
        register(c, "colossal_volcano", ModWorldgen.COLOSSAL_VOLCANO.get(), NoneFeatureConfiguration.INSTANCE);
        for (FireConfiguration.Type type : FireConfiguration.Type.values()) {
            register(c, "fire_" + type.getSerializedName(), ModWorldgen.FIRE.get(), new FireConfiguration(type));
        }
        register(c, "fire_vent", ModWorldgen.FIRE_VENT.get(), NoneFeatureConfiguration.INSTANCE);
        register(c, "abyssal_sinkhole", ModWorldgen.ABYSSAL_SINKHOLE.get(), NoneFeatureConfiguration.INSTANCE);
        register(c, "sky_waterfall", ModWorldgen.SKY_WATERFALL.get(), NoneFeatureConfiguration.INSTANCE);
        for (WaterConfiguration.Type type : WaterConfiguration.Type.values()) {
            register(c, "water_" + type.getSerializedName(), ModWorldgen.WATER.get(), new WaterConfiguration(type));
        }
        register(c, "giant_tree_entrance", ModWorldgen.GIANT_TREE.get(), new GiantTreeConfiguration(true));
        register(c, "giant_tree", ModWorldgen.GIANT_TREE.get(), new GiantTreeConfiguration(false));
        register(c, "spore_mushroom", ModWorldgen.SPORE_MUSHROOM.get(), NoneFeatureConfiguration.INSTANCE);
        register(c, "lake_tree", ModWorldgen.LAKE_TREE.get(), NoneFeatureConfiguration.INSTANCE);
        for (VerdantConfiguration.Type type : VerdantConfiguration.Type.values()) {
            register(c, "verdant_" + type.getSerializedName(), ModWorldgen.VERDANT.get(), new VerdantConfiguration(type));
        }
        register(c, "rootwood_tree", Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(ModBlocks.ROOTWOOD_LOG.get().defaultBlockState(), 9)
                        .add(ModBlocks.VEINED_ROOTWOOD.get().defaultBlockState(), 1)),
                new FancyTrunkPlacer(5, 10, 0),
                new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(ModBlocks.ROOTWOOD_LEAVES.get().defaultBlockState(), 8)
                        .add(ModBlocks.FLOWERING_ROOTWOOD_LEAVES.get().defaultBlockState(), 2)),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                .dirt(BlockStateProvider.simple(ModBlocks.SPIRIT_LOAM.get()))
                .ignoreVines()
                .build());
        register(c, "root_grass_patch", Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(32,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.ROOT_GRASS.get())))));
        register(c, "jade_fern_patch", Feature.RANDOM_PATCH, FeatureUtils.simpleRandomPatchConfiguration(16,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.JADE_FERN.get())))));
        for (RustCavernConfiguration.Type type : RustCavernConfiguration.Type.values()) {
            register(c, "rust_" + type.getSerializedName(), ModWorldgen.RUST_CAVERN.get(), new RustCavernConfiguration(type));
        }
        for (SubterraneanConfiguration.Type type : SubterraneanConfiguration.Type.values()) {
            register(c, type.getSerializedName(), ModWorldgen.SUBTERRANEAN.get(), new SubterraneanConfiguration(type));
        }
        TagMatchTest terracotta = new TagMatchTest(ModTags.CAVERN_ORE_REPLACEABLES);
        register(c, "under_ore_coal", Feature.ORE, new OreConfiguration(terracotta, Blocks.COAL_ORE.defaultBlockState(), 14));
        register(c, "under_ore_iron", Feature.ORE, new OreConfiguration(terracotta, Blocks.IRON_ORE.defaultBlockState(), 9));
        register(c, "under_ore_copper", Feature.ORE, new OreConfiguration(terracotta, Blocks.COPPER_ORE.defaultBlockState(), 12));
        register(c, "under_ore_gold", Feature.ORE, new OreConfiguration(terracotta, Blocks.GOLD_ORE.defaultBlockState(), 8));
        register(c, "under_ore_diamond", Feature.ORE, new OreConfiguration(terracotta, Blocks.DIAMOND_ORE.defaultBlockState(), 5, 0.5f));
        register(c, "deep_earth_crystal_ore", Feature.ORE, new OreConfiguration(terracotta, ModBlocks.DEEP_EARTH_CRYSTAL_ORE.get().defaultBlockState(), 7));
        TagMatchTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        register(c, "wood_crystal_ore", Feature.ORE, new OreConfiguration(stone, ModBlocks.WOOD_CRYSTAL_ORE.get().defaultBlockState(), 5));
        register(c, "fire_crystal_ore", Feature.ORE, new OreConfiguration(stone, ModBlocks.FIRE_CRYSTAL_ORE.get().defaultBlockState(), 5));
        register(c, "metal_crystal_ore", Feature.ORE, new OreConfiguration(stone, ModBlocks.METAL_CRYSTAL_ORE.get().defaultBlockState(), 5));
        register(c, "water_crystal_ore", Feature.ORE, new OreConfiguration(stone, ModBlocks.WATER_CRYSTAL_ORE.get().defaultBlockState(), 5));
        register(c, "earth_crystal_ore", Feature.ORE, new OreConfiguration(stone, ModBlocks.EARTH_CRYSTAL_ORE.get().defaultBlockState(), 7));
    }

    private static void placed(BootstrapContext<PlacedFeature> c) {
        HolderGetter<ConfiguredFeature<?, ?>> cf = c.lookup(Registries.CONFIGURED_FEATURE);
        place(c, cf, WATER_FILL, "water_fill");
        place(c, cf, LAVA_FILL, "lava_fill");
        place(c, cf, SEAL_LAYER, "seal_layer");
        place(c, cf, COLOSSAL_SWORD, "colossal_sword");
        place(c, cf, SWORD_LARGE, "broken_sword_large", surfaceRare(8, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, SWORD_SMALL, "broken_sword_small", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, LODESTONE_PILLAR, "lodestone_pillar", surfaceRare(4, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_BLADE_OUTCROP, "metal_blade_outcrop", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_STAR_CRATER, "metal_star_crater", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_FLOATING_RING, "metal_magnetic_floating_ring", surfaceRare(7, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_FORGE_PILLARS, "metal_gilded_forge_pillars", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_SWORD_FORGE, "metal_ancient_sword_forge", surfaceRare(7, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, METAL_GROUND_COVER, "metal_ground_cover");
        place(c, cf, COLOSSAL_VOLCANO, "colossal_volcano");
        place(c, cf, FIRE_BOILING_TERRACE, "fire_boiling_terrace", surfaceRare(6, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_VITRIFIED_SANCTUM, "fire_vitrified_sanctum", surfaceRare(7, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_OBSIDIAN_FLOW, "fire_obsidian_flow", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_FLAME_ARCH, "fire_flame_arch", surfaceRare(6, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_MAGMA_CHIMNEY, "fire_magma_chimney", surfaceRare(4, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_BASALT_PILLARS, "fire_basalt_pillars", surfaceCount(2, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, FIRE_GROUND_COVER, "fire_ground_cover");
        place(c, cf, FIRE_VENT, "fire_vent", surfaceRare(3, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, ABYSSAL_SINKHOLE, "abyssal_sinkhole");
        place(c, cf, SKY_WATERFALL, "sky_waterfall");
        // 玄渊泽的地物共享选址，每区块只绘制落在自己边界内的部分。
        place(c, cf, WATER_KARST_ARCH, "water_karst_arch");
        place(c, cf, WATER_CORAL_REEF, "water_coral_shoal_reef");
        place(c, cf, WATER_PEARL_SANCTUARY, "water_pearl_coral_sanctuary");
        place(c, cf, WATER_SEA_STACKS, "water_mist_sea_stacks");
        place(c, cf, WATER_MEDUSA_COURT, "water_floating_medusa_court");
        place(c, cf, WATER_GROUND_COVER, "water_ground_cover");
        place(c, cf, GIANT_TREE_ENTRANCE, "giant_tree_entrance", surfaceRare(28, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, GIANT_TREE, "giant_tree", surfaceRare(10, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, SPORE_MUSHROOM, "spore_mushroom", surfaceCount(2, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, WOOD_WATER_FILL, "wood_water_fill");
        place(c, cf, LAKE_TREE, "lake_tree");
        place(c, cf, VERDANT_GROUND_COVER, "verdant_ground_cover");
        place(c, cf, VERDANT_UMBRELLA, "verdant_umbrella", surfaceCount(3, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));
        place(c, cf, VERDANT_GIANT_FERN, "verdant_giant_fern", surfaceCount(2, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));
        place(c, cf, VERDANT_HORSETAIL, "verdant_horsetail", surfaceCount(3, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));
        place(c, cf, VERDANT_JADE_PAD, "verdant_jade_pad", surfaceCount(12, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));
        place(c, cf, VERDANT_ROOT_ARCH, "verdant_root_arch", surfaceRare(5, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, VERDANT_FAIRY_RING, "verdant_fairy_flower_ring", surfaceRare(5, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, VERDANT_BAMBOO_GROVE, "verdant_jade_bamboo_grove", surfaceCount(5, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, VERDANT_GIANT_BAMBOO, "verdant_giant_bamboo_sanctuary", surfaceRare(5, PlacementUtils.HEIGHTMAP_OCEAN_FLOOR));
        place(c, cf, ROOTWOOD_TREES, "rootwood_tree", RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(),
                        ModBlocks.VERDANT_TURF.get(), ModBlocks.LEAF_MOLD.get())),
                PlacementUtils.filteredByBlockSurvival(ModBlocks.ROOTWOOD_SAPLING.get()), BiomeFilter.biome());
        place(c, cf, ROOT_GRASS_PATCH, "root_grass_patch", surfaceCount(4, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));
        place(c, cf, JADE_FERN_PATCH, "jade_fern_patch", surfaceCount(1, PlacementUtils.HEIGHTMAP_WORLD_SURFACE));

        placeVanilla(c, cf, ORE_COAL, OreFeatures.ORE_COAL, ore(18, 0, 140));
        placeVanilla(c, cf, ORE_IRON, OreFeatures.ORE_IRON, ore(12, -36, 110));
        placeVanilla(c, cf, ORE_COPPER, OreFeatures.ORE_COPPPER_SMALL, ore(10, -10, 100));
        placeVanilla(c, cf, ORE_GOLD, OreFeatures.ORE_GOLD, ore(4, -36, 40));
        placeVanilla(c, cf, ORE_REDSTONE, OreFeatures.ORE_REDSTONE, ore(5, -36, 20));
        placeVanilla(c, cf, ORE_LAPIS, OreFeatures.ORE_LAPIS, ore(2, -36, 30));
        placeVanilla(c, cf, ORE_DIAMOND, OreFeatures.ORE_DIAMOND_SMALL, ore(3, -36, -10));
        placeVanilla(c, cf, ORE_IRON_EXPOSED, OreFeatures.ORE_IRON, ore(30, 80, 220));
        place(c, cf, UNDER_ORE_COAL, "under_ore_coal", ore(16, -128, -20));
        place(c, cf, UNDER_ORE_IRON, "under_ore_iron", ore(12, -128, -20));
        place(c, cf, UNDER_ORE_COPPER, "under_ore_copper", ore(10, -128, -20));
        place(c, cf, UNDER_ORE_GOLD, "under_ore_gold", ore(5, -128, -20));
        place(c, cf, UNDER_ORE_DIAMOND, "under_ore_diamond", ore(3, -128, -90));
        place(c, cf, WOOD_CRYSTAL_ORE, "wood_crystal_ore", ore(4, -28, 64));
        place(c, cf, FIRE_CRYSTAL_ORE, "fire_crystal_ore", ore(4, 0, 72));
        place(c, cf, METAL_CRYSTAL_ORE, "metal_crystal_ore", ore(4, -28, 120));
        place(c, cf, WATER_CRYSTAL_ORE, "water_crystal_ore", ore(4, -28, 56));
        place(c, cf, EARTH_CRYSTAL_ORE, "earth_crystal_ore", ore(4, -28, 72));
        place(c, cf, DEEP_EARTH_CRYSTAL_ORE, "deep_earth_crystal_ore", ore(6, -128, -36));

        place(c, cf, RUST_STALACTITE_FOREST, "rust_stalactite_forest", cavernCeilingCount(3));
        place(c, cf, RUST_STALACTITE_SANCTUM, "rust_stalactite_sanctum", cavernArena(4));
        place(c, cf, RUST_ACID_TERRACE, "rust_acid_terrace", cavernArena(2));
        place(c, cf, RUST_VITRIOL_SHRINE, "rust_vitriol_geode_shrine", cavernArena(4));
        place(c, cf, RUST_HANGING_RELIQUARY, "rust_hanging_reliquary", cavernCeilingCount(2));
        place(c, cf, RUST_SMELTERY_RUIN, "rust_ancient_smeltery_ruin", cavernArena(4));
        place(c, cf, RUST_GROUND_COVER, "rust_ground_cover");

        place(c, cf, WITHERED_ROOT_COLONNADE, "withered_root_colonnade", cavernCeilingCount(3));
        place(c, cf, WITHERED_AMBER_SIPHON, "withered_amber_siphon", cavernArena(4));
        place(c, cf, WITHERED_FOSSIL_OUTCROP, "withered_fossil_outcrop", cavernFloorCount(2));
        place(c, cf, WITHERED_RIBCAGE_ARENA, "withered_ribcage_arena", cavernArena(4));
        place(c, cf, WITHERED_SPORE_MOUNDS, "withered_spore_mounds", cavernFloorCount(2));
        place(c, cf, WITHERED_SPORE_SANCTUARY, "withered_spore_sanctuary", cavernArena(4));
        place(c, cf, WITHERED_GROUND_COVER, "withered_ground_cover");

        place(c, cf, FROZEN_CASCADE_PILLARS, "frozen_cascade_pillars", cavernCeilingCount(3));
        place(c, cf, FROZEN_GLACIAL_VAULT, "frozen_glacial_vault", cavernArena(4));
        place(c, cf, FROZEN_PRISM_SPIRES, "frozen_prism_spires", cavernFloorCount(2));
        place(c, cf, FROZEN_EMBER_SANCTUM, "frozen_ember_sanctum", cavernArena(4));
        place(c, cf, FROZEN_SNOW_RIDGES, "frozen_snow_ridges", cavernFloorCount(2));
        place(c, cf, FROZEN_HOARFROST_RING, "frozen_hoarfrost_ring", cavernArena(4));
        place(c, cf, FROZEN_GROUND_COVER, "frozen_ground_cover");

        place(c, cf, PARCHED_FULGURITE_SPIRES, "parched_fulgurite_spires", cavernFloorCount(2));
        place(c, cf, PARCHED_STEPWELL_SANCTUM, "parched_stepwell_sanctum", cavernArena(4));
        place(c, cf, PARCHED_SALT_RIDGES, "parched_salt_ridges", cavernFloorCount(2));
        place(c, cf, PARCHED_MIRAGE_SANCTUARY, "parched_mirage_sanctuary", cavernArena(4));
        place(c, cf, PARCHED_YARDANG_PILLARS, "parched_yardang_pillars", cavernFloorCount(2));
        place(c, cf, PARCHED_YARDANG_CITADEL, "parched_yardang_citadel", cavernArena(4));
        place(c, cf, PARCHED_GROUND_COVER, "parched_ground_cover");
    }

    private static void biomes(BootstrapContext<Biome> c) {
        HolderGetter<PlacedFeature> pf = c.lookup(Registries.PLACED_FEATURE);
        HolderGetter<net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver<?>> carvers = c.lookup(Registries.CONFIGURED_CARVER);

        List<ResourceKey<PlacedFeature>> wood = new ArrayList<>(SURFACE_ORES);
        wood.addAll(List.of(SEAL_LAYER, WOOD_CRYSTAL_ORE));
        wood.addAll(List.of(WOOD_WATER_FILL, LAKE_TREE, GIANT_TREE_ENTRANCE, GIANT_TREE, VERDANT_GIANT_BAMBOO, VERDANT_FAIRY_RING,
                ROOTWOOD_TREES, SPORE_MUSHROOM, VERDANT_ROOT_ARCH, VERDANT_BAMBOO_GROVE,
                VERDANT_UMBRELLA, VERDANT_GIANT_FERN, VERDANT_HORSETAIL, VERDANT_JADE_PAD, VERDANT_GROUND_COVER));
        MobSpawnSettings.Builder woodSpawns = surfaceSpawns(WuxingKeys.WOOD);
        woodSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 8, 2, 4));
        woodSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.PIG, 6, 2, 4));
        woodSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 6, 2, 4));
        woodSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 2, 4));
        c.register(WuxingKeys.WOOD, biome(true, 0.8f, 0.9f,
                effects(0x9CD8C4, 0xD4ECDE, 0x3E9E86, 0x1C4F45).grassColorOverride(0x3F8F68).foliageColorOverride(0x2C7A62)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.SPORE_BLOSSOM_AIR, 0.004f)),
                woodSpawns, gen(pf, carvers, wood)));

        List<ResourceKey<PlacedFeature>> fire = new ArrayList<>(SURFACE_ORES);
        fire.addAll(List.of(SEAL_LAYER, FIRE_CRYSTAL_ORE));
        fire.addAll(List.of(LAVA_FILL, COLOSSAL_VOLCANO, FIRE_BOILING_TERRACE, FIRE_VITRIFIED_SANCTUM,
                FIRE_OBSIDIAN_FLOW, FIRE_FLAME_ARCH, FIRE_MAGMA_CHIMNEY, FIRE_BASALT_PILLARS, FIRE_VENT, FIRE_GROUND_COVER));
        c.register(WuxingKeys.FIRE, biome(false, 2.0f, 0.0f,
                effects(0x9E5038, 0x7A3828, 0x5A2E24, 0x2C1612).grassColorOverride(0x8C523E).foliageColorOverride(0x9C8E86)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.ASH, 0.024f)),
                surfaceSpawns(WuxingKeys.FIRE), gen(pf, carvers, fire)));

        List<ResourceKey<PlacedFeature>> metal = new ArrayList<>(SURFACE_ORES);
        metal.addAll(List.of(SEAL_LAYER, METAL_CRYSTAL_ORE));
        metal.addAll(List.of(COLOSSAL_SWORD, METAL_FLOATING_RING, METAL_SWORD_FORGE,
                METAL_BLADE_OUTCROP, METAL_STAR_CRATER, METAL_FORGE_PILLARS,
                SWORD_LARGE, SWORD_SMALL, LODESTONE_PILLAR, ORE_IRON_EXPOSED, METAL_GROUND_COVER));
        MobSpawnSettings.Builder metalSpawns = surfaceSpawns(WuxingKeys.METAL);
        metalSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 5, 1, 3));
        c.register(WuxingKeys.METAL, biome(true, 0.5f, 0.4f,
                effects(0xBCC8D6, 0xCFD8E2, 0x7A8C9C, 0x3C4854).grassColorOverride(0x9BA6AC).foliageColorOverride(0x88969E)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, 0.008f)),
                metalSpawns, gen(pf, carvers, metal)));

        List<ResourceKey<PlacedFeature>> water = new ArrayList<>(SURFACE_ORES);
        water.addAll(List.of(SEAL_LAYER, WATER_CRYSTAL_ORE));
        water.addAll(List.of(WATER_FILL, ABYSSAL_SINKHOLE, SKY_WATERFALL,
                WATER_PEARL_SANCTUARY, WATER_MEDUSA_COURT,
                WATER_KARST_ARCH, WATER_CORAL_REEF, WATER_SEA_STACKS, WATER_GROUND_COVER));
        MobSpawnSettings.Builder waterSpawns = surfaceSpawns(WuxingKeys.WATER);
        waterSpawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FROG, 8, 2, 5));
        waterSpawns.addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 4, 1, 4));
        waterSpawns.addSpawn(MobCategory.UNDERGROUND_WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.GLOW_SQUID, 6, 1, 3));
        c.register(WuxingKeys.WATER, biome(true, 0.6f, 1.0f,
                effects(0x75A8CC, 0x92B5C6, 0x235F79, 0x123A50).grassColorOverride(0x3D6E5C).foliageColorOverride(0x346152)
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.GLOW, 0.00045f)),
                waterSpawns, gen(pf, carvers, water)));

        List<ResourceKey<PlacedFeature>> underWood = new ArrayList<>(UNDER_ORES);
        underWood.addAll(List.of(SEAL_LAYER,
                WITHERED_AMBER_SIPHON, WITHERED_RIBCAGE_ARENA, WITHERED_SPORE_SANCTUARY,
                WITHERED_FOSSIL_OUTCROP, WITHERED_SPORE_MOUNDS,
                WITHERED_ROOT_COLONNADE, WITHERED_GROUND_COVER));
        c.register(WuxingKeys.UNDER_WOOD, biome(false, 1.2f, 0.0f,
                effects(0x6A5E50, 0x5E5248, 0x6A6A50, 0x3A3428).ambientParticle(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, 0.008f)),
                undergroundSpawns(EntityType.SKELETON), gen(pf, carvers, underWood)));

        List<ResourceKey<PlacedFeature>> underFire = new ArrayList<>(UNDER_ORES);
        underFire.addAll(List.of(SEAL_LAYER,
                FROZEN_GLACIAL_VAULT, FROZEN_EMBER_SANCTUM, FROZEN_HOARFROST_RING,
                FROZEN_PRISM_SPIRES, FROZEN_SNOW_RIDGES,
                FROZEN_CASCADE_PILLARS, FROZEN_GROUND_COVER));
        c.register(WuxingKeys.UNDER_FIRE, biome(false, -0.7f, 0.4f,
                effects(0xB8D4EA, 0xA9C8E0, 0x6FA8DC, 0x3A6A9A).ambientParticle(new AmbientParticleSettings(ParticleTypes.SNOWFLAKE, 0.006f)),
                undergroundSpawns(EntityType.STRAY), gen(pf, carvers, underFire)));

        List<ResourceKey<PlacedFeature>> underMetal = new ArrayList<>(List.of(UNDER_ORE_COAL, UNDER_ORE_DIAMOND, DEEP_EARTH_CRYSTAL_ORE));
        underMetal.addAll(List.of(SEAL_LAYER,
                RUST_STALACTITE_SANCTUM, RUST_VITRIOL_SHRINE, RUST_SMELTERY_RUIN,
                RUST_ACID_TERRACE, RUST_STALACTITE_FOREST, RUST_HANGING_RELIQUARY, RUST_GROUND_COVER));
        MobSpawnSettings.Builder rustSpawns = undergroundSpawns(EntityType.SKELETON);
        rustSpawns.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 60, 1, 3));
        rustSpawns.addMobCharge(EntityType.SLIME, 0.7, 0.15);
        c.register(WuxingKeys.UNDER_METAL, biome(false, 0.8f, 0.9f,
                effects(0x7A4A30, 0x6A3E2A, 0x348C76, 0x184238).ambientParticle(new AmbientParticleSettings(ParticleTypes.FALLING_WATER, 0.006f)),
                rustSpawns, gen(pf, carvers, underMetal)));

        List<ResourceKey<PlacedFeature>> underWater = new ArrayList<>(UNDER_ORES);
        underWater.addAll(List.of(SEAL_LAYER,
                PARCHED_STEPWELL_SANCTUM, PARCHED_MIRAGE_SANCTUARY, PARCHED_YARDANG_CITADEL,
                PARCHED_FULGURITE_SPIRES, PARCHED_SALT_RIDGES, PARCHED_YARDANG_PILLARS, PARCHED_GROUND_COVER));
        c.register(WuxingKeys.UNDER_WATER, biome(false, 2.0f, 0.0f,
                effects(0xD8B880, 0xC8A86A, 0x8AA8C0, 0x4A6070)
                        .ambientParticle(new AmbientParticleSettings(
                                new BlockParticleOption(ParticleTypes.FALLING_DUST, ModBlocks.GILDED_DUNE_SAND.get().defaultBlockState()), 0.004f)),
                undergroundSpawns(EntityType.SKELETON), gen(pf, carvers, underWater)));
    }

    private static void noiseSettings(BootstrapContext<NoiseGeneratorSettings> c) {
        HolderGetter<NormalNoise.NoiseParameters> noises = c.lookup(Registries.NOISE);
        DensityFunction zero = DensityFunctions.zero();
        DensityFunction biome = wuxing(noises, WuxingDensityFunction.Mode.BIOME);
        DensityFunction terrain = DensityFunctions.interpolated(wuxing(noises, WuxingDensityFunction.Mode.TERRAIN));
        DensityFunction preliminary = wuxing(noises, WuxingDensityFunction.Mode.PRELIMINARY);
        NoiseRouter router = new NoiseRouter(zero, zero, zero, zero, biome, zero, zero, zero, zero, zero, preliminary, terrain, zero, zero, zero);
        c.register(WuxingKeys.NOISE_SETTINGS, new NoiseGeneratorSettings(
                NoiseSettings.create(-128, 384, 1, 2),
                Blocks.STONE.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                router,
                WuxingSurfaceRules.build(),
                List.of(),
                -128,
                false,
                false,
                false,
                false));
    }

    private static void dimensionType(BootstrapContext<DimensionType> c) {
        c.register(WuxingKeys.DIMENSION_TYPE, new DimensionType(OptionalLong.empty(), true, false, false, true, 1.0, true, false,
                -128, 384, 384, BlockTags.INFINIBURN_OVERWORLD, BuiltinDimensionTypes.OVERWORLD_EFFECTS, 0.0f,
                new DimensionType.MonsterSettings(false, true, UniformInt.of(0, 7), 0)));
    }

    private static void levelStem(BootstrapContext<LevelStem> c) {
        HolderGetter<Biome> biomes = c.lookup(Registries.BIOME);
        HolderGetter<DimensionType> types = c.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<NoiseGeneratorSettings> settings = c.lookup(Registries.NOISE_SETTINGS);
        WuxingBiomeSource source = new WuxingBiomeSource(
                biomes.getOrThrow(WuxingKeys.WOOD), biomes.getOrThrow(WuxingKeys.FIRE), biomes.getOrThrow(WuxingKeys.METAL),
                biomes.getOrThrow(WuxingKeys.WATER),
                biomes.getOrThrow(WuxingKeys.UNDER_WOOD), biomes.getOrThrow(WuxingKeys.UNDER_FIRE),
                biomes.getOrThrow(WuxingKeys.UNDER_METAL), biomes.getOrThrow(WuxingKeys.UNDER_WATER));
        c.register(WuxingKeys.STEM, new LevelStem(types.getOrThrow(WuxingKeys.DIMENSION_TYPE),
                new NoiseBasedChunkGenerator(source, settings.getOrThrow(WuxingKeys.NOISE_SETTINGS))));
    }

    private static DensityFunction wuxing(HolderGetter<NormalNoise.NoiseParameters> noises, WuxingDensityFunction.Mode mode) {
        List<ResourceKey<NormalNoise.NoiseParameters>> keys = List.of(
                WuxingNoises.WARP_X, WuxingNoises.WARP_Z, WuxingNoises.DETAIL_X, WuxingNoises.DETAIL_Z,
                WuxingNoises.HILLS, WuxingNoises.RIDGE, WuxingNoises.CREST, WuxingNoises.FINE, WuxingNoises.ISLANDS,
                WuxingNoises.CRACK, WuxingNoises.GULLY, WuxingNoises.CAVERN, WuxingNoises.HANG, WuxingNoises.PILLAR,
                WuxingNoises.SUBZONE_A, WuxingNoises.SUBZONE_B, WuxingNoises.UNDER_ZONE_A, WuxingNoises.UNDER_ZONE_B);
        DensityFunction.NoiseHolder[] holders = keys.stream()
                .map(k -> new DensityFunction.NoiseHolder(noises.getOrThrow(k)))
                .toArray(DensityFunction.NoiseHolder[]::new);
        return new WuxingDensityFunction(mode, holders);
    }

    private static Biome biome(boolean rain, float temperature, float downfall, BiomeSpecialEffects.Builder effects,
                               MobSpawnSettings.Builder spawns, BiomeGenerationSettings.Builder generation) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(rain)
                .temperature(temperature)
                .downfall(downfall)
                .specialEffects(effects.build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build();
    }

    private static BiomeSpecialEffects.Builder effects(int sky, int fog, int water, int waterFog) {
        return new BiomeSpecialEffects.Builder()
                .skyColor(sky)
                .fogColor(fog)
                .waterColor(water)
                .waterFogColor(waterFog)
                .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS);
    }

    private static MobSpawnSettings.Builder surfaceSpawns(ResourceKey<Biome> biome) {
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.monsters(builder, 95, 5, 100, false);
        // 首次生成按整个群系抽取候选，三种地貌中只有一种符合落点，适当增加尝试机会。
        builder.creatureGenerationProbability(0.22F);
        for (var entry : ModEntities.entries()) {
            var population = entry.population();
            if (population.habitat().biome != biome) continue;
            var type = entry.type().get();
            builder.addSpawn(type.getCategory(), new MobSpawnSettings.SpawnerData(type, population.weight(),
                    population.minGroup(), population.maxGroup()));
        }
        return builder;
    }

    private static MobSpawnSettings.Builder undergroundSpawns(EntityType<?> skeleton) {
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        builder.addSpawn(MobCategory.AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.BAT, 10, 8, 8));
        builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE, 80, 2, 3));
        builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(skeleton, 80, 2, 3));
        builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SPIDER, 60, 1, 2));
        builder.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.CREEPER, 60, 1, 2));
        builder.addMobCharge(EntityType.ZOMBIE, 0.7, 0.15);
        builder.addMobCharge(skeleton, 0.7, 0.15);
        builder.addMobCharge(EntityType.SPIDER, 0.7, 0.15);
        builder.addMobCharge(EntityType.CREEPER, 0.7, 0.15);
        return builder;
    }

    private static BiomeGenerationSettings.Builder gen(HolderGetter<PlacedFeature> pf,
                                                       HolderGetter<net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver<?>> carvers,
                                                       List<ResourceKey<PlacedFeature>> features) {
        BiomeGenerationSettings.Builder builder = new BiomeGenerationSettings.Builder(pf, carvers);
        Set<ResourceKey<PlacedFeature>> wanted = new LinkedHashSet<>(features);
        for (Step step : ORDER) {
            for (ResourceKey<PlacedFeature> key : step.features()) {
                if (wanted.remove(key)) {
                    builder.addFeature(step.step(), key);
                }
            }
        }
        if (!wanted.isEmpty()) {
            throw new IllegalStateException("Features missing from generation order: " + wanted);
        }
        return builder;
    }

    private static List<PlacementModifier> surfaceRare(int chance, PlacementModifier heightmap) {
        return List.of(RarityFilter.onAverageOnceEvery(chance), InSquarePlacement.spread(), heightmap, BiomeFilter.biome());
    }

    private static List<PlacementModifier> surfaceCount(int count, PlacementModifier heightmap) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), heightmap, BiomeFilter.biome());
    }

    private static List<PlacementModifier> ore(int count, int minY, int maxY) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> cavernCeilingCount(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-68), VerticalAnchor.absolute(-39)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> cavernFloorCount(int count) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-98), VerticalAnchor.absolute(-72)), BiomeFilter.biome());
    }

    private static List<PlacementModifier> cavernArena(int chance) {
        return List.of(RarityFilter.onAverageOnceEvery(chance), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-98), VerticalAnchor.absolute(-72)), BiomeFilter.biome());
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> c, String name, F feature, FC config) {
        c.register(WuxingKeys.configured(name), new ConfiguredFeature<>(feature, config));
    }

    private static void place(BootstrapContext<PlacedFeature> c, HolderGetter<ConfiguredFeature<?, ?>> cf, ResourceKey<PlacedFeature> key,
                              String configured, PlacementModifier... modifiers) {
        place(c, cf, key, configured, List.of(modifiers));
    }

    private static void place(BootstrapContext<PlacedFeature> c, HolderGetter<ConfiguredFeature<?, ?>> cf, ResourceKey<PlacedFeature> key,
                              String configured, List<PlacementModifier> modifiers) {
        c.register(key, new PlacedFeature(cf.getOrThrow(WuxingKeys.configured(configured)), modifiers));
    }

    private static void placeVanilla(BootstrapContext<PlacedFeature> c, HolderGetter<ConfiguredFeature<?, ?>> cf, ResourceKey<PlacedFeature> key,
                                     ResourceKey<ConfiguredFeature<?, ?>> configured, List<PlacementModifier> modifiers) {
        Holder<ConfiguredFeature<?, ?>> holder = cf.getOrThrow(configured);
        c.register(key, new PlacedFeature(holder, modifiers));
    }

    private record Step(GenerationStep.Decoration step, List<ResourceKey<PlacedFeature>> features) {
        @SafeVarargs
        Step(GenerationStep.Decoration step, ResourceKey<PlacedFeature>... features) {
            this(step, List.of(features));
        }
    }
}
