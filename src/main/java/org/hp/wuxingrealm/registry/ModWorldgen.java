package org.hp.wuxingrealm.registry;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hp.wuxingrealm.Wuxingrealm;
import org.hp.wuxingrealm.worldgen.WuxingBiomeSource;
import org.hp.wuxingrealm.worldgen.WuxingDensityFunction;
import org.hp.wuxingrealm.worldgen.feature.AbyssalSinkholeFeature;
import org.hp.wuxingrealm.worldgen.feature.ColossalSwordFeature;
import org.hp.wuxingrealm.worldgen.feature.ColossalVolcanoFeature;
import org.hp.wuxingrealm.worldgen.feature.FireConfiguration;
import org.hp.wuxingrealm.worldgen.feature.FireFeature;
import org.hp.wuxingrealm.worldgen.feature.FireVentFeature;
import org.hp.wuxingrealm.worldgen.feature.FluidFillConfiguration;
import org.hp.wuxingrealm.worldgen.feature.FluidFillFeature;
import org.hp.wuxingrealm.worldgen.feature.GiantTreeConfiguration;
import org.hp.wuxingrealm.worldgen.feature.GiantTreeFeature;
import org.hp.wuxingrealm.worldgen.feature.HangingColumnConfiguration;
import org.hp.wuxingrealm.worldgen.feature.HangingColumnFeature;
import org.hp.wuxingrealm.worldgen.feature.LakeTreeFeature;
import org.hp.wuxingrealm.worldgen.feature.LodestonePillarFeature;
import org.hp.wuxingrealm.worldgen.feature.MetalConfiguration;
import org.hp.wuxingrealm.worldgen.feature.MetalFeature;
import org.hp.wuxingrealm.worldgen.feature.RustCavernConfiguration;
import org.hp.wuxingrealm.worldgen.feature.RustCavernFeature;
import org.hp.wuxingrealm.worldgen.feature.SealLayerFeature;
import org.hp.wuxingrealm.worldgen.feature.SkyWaterfallFeature;
import org.hp.wuxingrealm.worldgen.feature.SporeMushroomFeature;
import org.hp.wuxingrealm.worldgen.feature.SubterraneanConfiguration;
import org.hp.wuxingrealm.worldgen.feature.SubterraneanFeature;
import org.hp.wuxingrealm.worldgen.feature.SwordConfiguration;
import org.hp.wuxingrealm.worldgen.feature.SwordFeature;
import org.hp.wuxingrealm.worldgen.feature.VerdantConfiguration;
import org.hp.wuxingrealm.worldgen.feature.VerdantFeature;
import org.hp.wuxingrealm.worldgen.feature.WaterConfiguration;
import org.hp.wuxingrealm.worldgen.feature.WaterFeature;

public final class ModWorldgen {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Wuxingrealm.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES = DeferredRegister.create(Registries.BIOME_SOURCE, Wuxingrealm.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTIONS = DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, Wuxingrealm.MOD_ID);

    public static final Supplier<Feature<FluidFillConfiguration>> FLUID_FILL = FEATURES.register("fluid_fill", FluidFillFeature::new);
    public static final Supplier<Feature<SwordConfiguration>> SWORD = FEATURES.register("sword", SwordFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> LODESTONE_PILLAR = FEATURES.register("lodestone_pillar", LodestonePillarFeature::new);
    public static final Supplier<Feature<GiantTreeConfiguration>> GIANT_TREE = FEATURES.register("giant_tree", GiantTreeFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> SPORE_MUSHROOM = FEATURES.register("spore_mushroom", SporeMushroomFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> FIRE_VENT = FEATURES.register("fire_vent", FireVentFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> SEAL_LAYER = FEATURES.register("seal_layer", SealLayerFeature::new);
    public static final Supplier<Feature<HangingColumnConfiguration>> HANGING_COLUMN = FEATURES.register("hanging_column", HangingColumnFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> LAKE_TREE = FEATURES.register("lake_tree", LakeTreeFeature::new);
    public static final Supplier<Feature<VerdantConfiguration>> VERDANT = FEATURES.register("verdant", VerdantFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> COLOSSAL_SWORD = FEATURES.register("colossal_sword", ColossalSwordFeature::new);
    public static final Supplier<Feature<MetalConfiguration>> METAL = FEATURES.register("metal", MetalFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> COLOSSAL_VOLCANO = FEATURES.register("colossal_volcano", ColossalVolcanoFeature::new);
    public static final Supplier<Feature<FireConfiguration>> FIRE = FEATURES.register("fire", FireFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> ABYSSAL_SINKHOLE = FEATURES.register("abyssal_sinkhole", AbyssalSinkholeFeature::new);
    public static final Supplier<Feature<NoneFeatureConfiguration>> SKY_WATERFALL = FEATURES.register("sky_waterfall", SkyWaterfallFeature::new);
    public static final Supplier<Feature<WaterConfiguration>> WATER = FEATURES.register("water", WaterFeature::new);
    public static final Supplier<Feature<RustCavernConfiguration>> RUST_CAVERN = FEATURES.register("rust_cavern", RustCavernFeature::new);
    public static final Supplier<Feature<SubterraneanConfiguration>> SUBTERRANEAN = FEATURES.register("subterranean", SubterraneanFeature::new);

    static {
        BIOME_SOURCES.register("wuxing", () -> WuxingBiomeSource.CODEC);
        DENSITY_FUNCTIONS.register("wuxing", () -> WuxingDensityFunction.DATA_CODEC);
    }

    private ModWorldgen() {
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
        BIOME_SOURCES.register(bus);
        DENSITY_FUNCTIONS.register(bus);
    }
}
