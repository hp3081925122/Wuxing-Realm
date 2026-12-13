package org.hp.wuxingrealm.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import org.hp.wuxingrealm.Wuxingrealm;

public final class WuxingKeys {
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, id("wuxing_realm"));
    public static final ResourceKey<LevelStem> STEM = ResourceKey.create(Registries.LEVEL_STEM, id("wuxing_realm"));
    public static final ResourceKey<DimensionType> DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, id("wuxing_realm"));
    public static final ResourceKey<NoiseGeneratorSettings> NOISE_SETTINGS = ResourceKey.create(Registries.NOISE_SETTINGS, id("wuxing_realm"));

    public static final ResourceKey<Biome> WOOD = biome("thousand_root_forest");
    public static final ResourceKey<Biome> FIRE = biome("ember_plains");
    public static final ResourceKey<Biome> METAL = biome("blade_ridges");
    public static final ResourceKey<Biome> WATER = biome("abyssal_marsh");
    public static final ResourceKey<Biome> UNDER_WOOD = biome("withered_soil");
    public static final ResourceKey<Biome> UNDER_FIRE = biome("frozen_depths");
    public static final ResourceKey<Biome> UNDER_METAL = biome("rust_abyss");
    public static final ResourceKey<Biome> UNDER_WATER = biome("parched_sands");

    public static final ResourceKey<Structure> CRIMSON_CRUCIBLE_DUNGEON = structure("crimson_crucible_dungeon");
    public static final ResourceKey<StructureSet> CRIMSON_CRUCIBLE_DUNGEONS = structureSet("crimson_crucible_dungeons");

    private WuxingKeys() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Wuxingrealm.MOD_ID, path);
    }

    private static ResourceKey<Biome> biome(String name) {
        return ResourceKey.create(Registries.BIOME, id(name));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> configured(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, id(name));
    }

    public static ResourceKey<PlacedFeature> placed(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, id(name));
    }

    public static ResourceKey<StructureProcessorList> processorList(String name) {
        return ResourceKey.create(Registries.PROCESSOR_LIST, id(name));
    }

    public static ResourceKey<StructureTemplatePool> templatePool(String name) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, id(name));
    }

    public static ResourceKey<Structure> structure(String name) {
        return ResourceKey.create(Registries.STRUCTURE, id(name));
    }

    public static ResourceKey<StructureSet> structureSet(String name) {
        return ResourceKey.create(Registries.STRUCTURE_SET, id(name));
    }
}
