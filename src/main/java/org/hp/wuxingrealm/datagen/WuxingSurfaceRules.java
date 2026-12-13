package org.hp.wuxingrealm.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingNoises;
import org.hp.wuxingrealm.worldgen.WuxingWorld;

public final class WuxingSurfaceRules {
    private static final int CAVERN_STRATA_BOTTOM = -100;

    private WuxingSurfaceRules() {
    }

    public static Block[] earthPalette() {
        return new Block[]{
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.SIENNA_SHALE.get(),
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.CRACKED_LOESS.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.SIENNA_SHALE.get()
        };
    }

    public static Block[] frozenPalette() {
        return new Block[]{
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.PERMAFROST_LOESS.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.HOARFROST_SLATE.get(),
                ModBlocks.SIENNA_SHALE.get(),
                ModBlocks.ABYSSAL_GLACIER_ICE.get(),
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.PERMAFROST_LOESS.get()
        };
    }

    public static Block[] witheredPalette() {
        return new Block[]{
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.DESICCATED_LOAM.get(),
                ModBlocks.SIENNA_SHALE.get(),
                ModBlocks.PETRIFIED_ROOT_STONE.get(),
                ModBlocks.CRACKED_LOESS.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.DESICCATED_LOAM.get()
        };
    }

    public static Block[] parchedPalette() {
        return new Block[]{
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.WIND_CARVED_SANDSTONE.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.OASIS_FOSSIL_SHELL.get(),
                ModBlocks.SIENNA_SHALE.get(),
                ModBlocks.HALITE_SALT_CRUST.get(),
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.WIND_CARVED_SANDSTONE.get()
        };
    }

    public static Block[] rustPalette() {
        return new Block[]{
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.OXIDIZED_OCHRE_ROCK.get(),
                ModBlocks.RAMMED_EARTH.get(),
                ModBlocks.SIENNA_SHALE.get(),
                ModBlocks.VERDIGRIS_SLATE.get(),
                ModBlocks.CRACKED_LOESS.get(),
                ModBlocks.OCHRE_LOESS_ROCK.get(),
                ModBlocks.SLAG_CRUST_BLOCK.get(),
                ModBlocks.RAMMED_EARTH.get()
        };
    }

    public static SurfaceRules.RuleSource build() {
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("wuxingrealm:bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), state(Blocks.BEDROCK)),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.UNDER_WOOD, WuxingKeys.UNDER_FIRE, WuxingKeys.UNDER_METAL, WuxingKeys.UNDER_WATER), underground()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.METAL), metal()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.WOOD), wood()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.WATER), water()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.FIRE), fire())
        );
    }

    private static SurfaceRules.RuleSource underground() {
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.UNDER_FIRE), frozen()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.UNDER_WOOD), withered()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.UNDER_WATER), parched()),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(WuxingKeys.UNDER_METAL), rust()),
                strata(-128, -20, earthPalette(), 0x7E41L, 2, 6)
        );
    }

    private static SurfaceRules.RuleSource frozen() {
        SurfaceRules.ConditionSource zone2 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource zone1 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        SurfaceRules.ConditionSource fineLo = SurfaceRules.noiseCondition(WuxingNoises.FINE, -1.0, -0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.44, 0.58), state(Blocks.POWDER_SNOW)),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.HOARFROST_SLATE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.24), state(ModBlocks.PERMAFROST_LOESS.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.38), state(ModBlocks.HOARFROST_SLATE.get())),
                                state(ModBlocks.RIME_SNOW_DRIFT.get()))),
                        SurfaceRules.ifTrue(zone1, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.032, 0.032), state(ModBlocks.CRYO_PRISM_ICE.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.HOARFROST_SLATE.get())),
                                SurfaceRules.ifTrue(fineLo, state(ModBlocks.CRYO_PRISM_ICE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.36), state(ModBlocks.HOARFROST_SLATE.get())),
                                state(ModBlocks.ABYSSAL_GLACIER_ICE.get()))),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.HOARFROST_SLATE.get())),
                        SurfaceRules.ifTrue(fineLo, state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.26), state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.32), state(ModBlocks.HOARFROST_SLATE.get())),
                        state(ModBlocks.PERMAFROST_LOESS.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, state(ModBlocks.PERMAFROST_LOESS.get())),
                        SurfaceRules.ifTrue(zone1, state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                        state(ModBlocks.PERMAFROST_LOESS.get()))),
                SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.02, 0.02), state(ModBlocks.LEYLINE_EARTH_STONE.get())),
                        SurfaceRules.ifTrue(zone1, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                                state(ModBlocks.CRYO_PRISM_ICE.get()))),
                        SurfaceRules.ifTrue(fineLo, state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.22), state(ModBlocks.ABYSSAL_GLACIER_ICE.get())),
                        state(ModBlocks.HOARFROST_SLATE.get()))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(CAVERN_STRATA_BOTTOM), 0),
                        strata(CAVERN_STRATA_BOTTOM, -20, frozenPalette(), 0x1CEL, 2, 5))
        );
    }

    private static SurfaceRules.RuleSource withered() {
        SurfaceRules.ConditionSource zone2 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource zone1 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        SurfaceRules.ConditionSource fineLo = SurfaceRules.noiseCondition(WuxingNoises.FINE, -1.0, -0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.028, 0.028), state(ModBlocks.PALLID_SPORE_CRUST.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.DESICCATED_LOAM.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.34), state(ModBlocks.DESICCATED_LOAM.get())),
                                state(ModBlocks.ASH_MYCELIUM_EARTH.get()))),
                        SurfaceRules.ifTrue(zone1, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.46, 0.58), state(ModBlocks.SINKING_LOESS.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.026, 0.026), state(ModBlocks.ANCIENT_BONE_ROCK.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.CRACKED_LOESS.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.28), state(ModBlocks.CRACKED_LOESS.get())),
                                state(ModBlocks.DESICCATED_LOAM.get()))),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.RAMMED_EARTH.get())),
                        SurfaceRules.ifTrue(fineLo, state(ModBlocks.CRACKED_LOESS.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.30), state(ModBlocks.RAMMED_EARTH.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.38), state(ModBlocks.CRACKED_LOESS.get())),
                        state(ModBlocks.DESICCATED_LOAM.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, state(ModBlocks.DESICCATED_LOAM.get())),
                        state(ModBlocks.CRACKED_LOESS.get()))),
                SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.02, 0.02), state(ModBlocks.LEYLINE_EARTH_STONE.get())),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.PETRIFIED_ROOT_STONE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.20), state(ModBlocks.PETRIFIED_ROOT_STONE.get())),
                        state(ModBlocks.RAMMED_EARTH.get()))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(CAVERN_STRATA_BOTTOM), 0),
                        strata(CAVERN_STRATA_BOTTOM, -20, witheredPalette(), 0xD3ADL, 2, 5))
        );
    }

    private static SurfaceRules.RuleSource parched() {
        SurfaceRules.ConditionSource saltFlat = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(WuxingWorld.SALT_FLAT_LEVEL), 0));
        SurfaceRules.ConditionSource zone2 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource zone1 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        SurfaceRules.ConditionSource fineLo = SurfaceRules.noiseCondition(WuxingNoises.FINE, -1.0, -0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.030, 0.030), state(ModBlocks.OASIS_FOSSIL_SHELL.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.OCHRE_LOESS_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.26), state(ModBlocks.RAMMED_EARTH.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.42), state(ModBlocks.GILDED_DUNE_SAND.get())),
                                state(ModBlocks.WIND_CARVED_SANDSTONE.get()))),
                        SurfaceRules.ifTrue(zone1, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.032, 0.032), state(ModBlocks.MIRAGE_SALT_CRYSTAL.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.GILDED_DUNE_SAND.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.36), state(ModBlocks.OASIS_FOSSIL_SHELL.get())),
                                state(ModBlocks.HALITE_SALT_CRUST.get()))),
                        SurfaceRules.ifTrue(saltFlat, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.030, 0.030), state(ModBlocks.MIRAGE_SALT_CRYSTAL.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.GILDED_DUNE_SAND.get())),
                                state(ModBlocks.HALITE_SALT_CRUST.get()))),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.45, 0.58), state(ModBlocks.SINKING_LOESS.get())),
                        SurfaceRules.ifTrue(fineLo, state(ModBlocks.WIND_CARVED_SANDSTONE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.46), state(ModBlocks.WIND_CARVED_SANDSTONE.get())),
                        state(ModBlocks.GILDED_DUNE_SAND.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, state(ModBlocks.WIND_CARVED_SANDSTONE.get())),
                        SurfaceRules.ifTrue(zone1, state(ModBlocks.HALITE_SALT_CRUST.get())),
                        SurfaceRules.ifTrue(saltFlat, state(ModBlocks.HALITE_SALT_CRUST.get())),
                        state(ModBlocks.WIND_CARVED_SANDSTONE.get()))),
                SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.02, 0.02), state(ModBlocks.LEYLINE_EARTH_STONE.get())),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.OCHRE_LOESS_ROCK.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.24), state(ModBlocks.OASIS_FOSSIL_SHELL.get())),
                        state(ModBlocks.WIND_CARVED_SANDSTONE.get()))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(CAVERN_STRATA_BOTTOM), 0),
                        strata(CAVERN_STRATA_BOTTOM, -20, parchedPalette(), 0x5A2DL, 2, 5))
        );
    }

    private static SurfaceRules.RuleSource rust() {
        SurfaceRules.ConditionSource cavernZone = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(-98), 0);
        SurfaceRules.ConditionSource zone2 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource zone1 = SurfaceRules.noiseCondition(WuxingNoises.UNDER_ZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        SurfaceRules.ConditionSource fineLo = SurfaceRules.noiseCondition(WuxingNoises.FINE, -1.0, -0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.026, 0.026), state(ModBlocks.ALCHEMICAL_SLAG_GLASS.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.OXIDIZED_OCHRE_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.26), state(ModBlocks.GILDED_BRONZE_GEAR_BLOCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.36), state(ModBlocks.RAMMED_EARTH.get())),
                                state(ModBlocks.SLAG_CRUST_BLOCK.get()))),
                        SurfaceRules.ifTrue(zone1, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.030, 0.030), state(ModBlocks.COPPER_VITRIOL_CRYSTAL.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.OXIDIZED_OCHRE_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.28), state(ModBlocks.RUST_SILT.get())),
                                state(ModBlocks.VERDIGRIS_SLATE.get()))),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.46, 0.58), state(ModBlocks.SINKING_LOESS.get())),
                        SurfaceRules.ifTrue(fineLo, state(ModBlocks.RUST_SILT.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.22), state(ModBlocks.RUST_MIRE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.45), state(ModBlocks.RUST_SILT.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.05, 0.22), state(ModBlocks.RAMMED_EARTH.get())),
                        state(ModBlocks.OXIDIZED_OCHRE_ROCK.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(zone2, state(ModBlocks.SLAG_CRUST_BLOCK.get())),
                        SurfaceRules.ifTrue(zone1, state(ModBlocks.VERDIGRIS_SLATE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.22), state(ModBlocks.RUST_SILT.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.3), state(ModBlocks.RAMMED_EARTH.get())),
                        state(ModBlocks.OXIDIZED_OCHRE_ROCK.get()))),
                SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.02, 0.02), state(ModBlocks.LEYLINE_EARTH_STONE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.26), state(ModBlocks.VERDIGRIS_SLATE.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.24), state(ModBlocks.OXIDIZED_OCHRE_ROCK.get())),
                        state(ModBlocks.RAMMED_EARTH.get()))),
                SurfaceRules.ifTrue(cavernZone,
                        SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(-40), 0)),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.013, 0.013),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.28), state(ModBlocks.LEYLINE_EARTH_STONE.get()))))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(CAVERN_STRATA_BOTTOM), 0),
                        strata(CAVERN_STRATA_BOTTOM, -20, rustPalette(), 0x2057L, 2, 5))
        );
    }

    private static SurfaceRules.RuleSource metal() {
        Block[] ridgeStrata = {
                ModBlocks.FERRIC_STONE.get(),
                ModBlocks.FROST_BLADE_ROCK.get(),
                ModBlocks.FERRIC_STONE.get(),
                ModBlocks.RUSTED_STONE.get(),
                ModBlocks.FERRIC_STONE.get(),
                ModBlocks.GILDED_FERRIC_ROCK.get(),
                ModBlocks.FROST_BLADE_ROCK.get(),
                ModBlocks.RUSTED_STONE.get()
        };
        Block[] peakStrata = {
                ModBlocks.FROST_BLADE_ROCK.get(),
                ModBlocks.FROST_BLADE_ROCK.get(),
                ModBlocks.FERRIC_STONE.get(),
                ModBlocks.FROST_BLADE_ROCK.get(),
                ModBlocks.GILDED_FERRIC_ROCK.get()
        };
        SurfaceRules.ConditionSource valleyFloor = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(89), 0));
        SurfaceRules.ConditionSource forgeZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource magnetZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        SurfaceRules.ConditionSource fineLo = SurfaceRules.noiseCondition(WuxingNoises.FINE, -1.0, -0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(forgeZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.028, 0.028), state(ModBlocks.QUENCHED_ANVIL_BLOCK.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.GILDED_FERRIC_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.24), state(ModBlocks.TEMPERED_BRONZE_PLATE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.42), state(ModBlocks.GILDED_FERRIC_ROCK.get())),
                                state(ModBlocks.AURIC_SLAG_ROCK.get()))),
                        SurfaceRules.ifTrue(magnetZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.032, 0.032), state(ModBlocks.POLARIZED_MAGNET_STONE.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.FERRIC_STONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.28), state(ModBlocks.POLARIZED_MAGNET_STONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.46), state(ModBlocks.FERRIC_STONE.get())),
                                state(ModBlocks.STAR_IRON_REGOLITH.get()))),
                        SurfaceRules.ifTrue(valleyFloor, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineLo, state(ModBlocks.FERRIC_STONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.42), state(ModBlocks.RUSTED_STONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.95, -0.45), state(ModBlocks.FERRIC_STONE.get())),
                                state(ModBlocks.FERRIC_SCREE.get()))))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(forgeZone, state(ModBlocks.AURIC_SLAG_ROCK.get())),
                        SurfaceRules.ifTrue(magnetZone, state(ModBlocks.STAR_IRON_REGOLITH.get())),
                        SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(87), 0)), state(ModBlocks.FERRIC_STONE.get())))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(134), 0), strata(134, 256, peakStrata, 0x7F1CL, 2, 5)),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(80), 0), strata(80, 136, ridgeStrata, 0x3E7AL, 2, 5))
        );
    }

    private static SurfaceRules.RuleSource wood() {
        SurfaceRules.ConditionSource lakeBed = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(WuxingWorld.WATER_LEVEL), 0));
        SurfaceRules.ConditionSource bambooZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource meadowZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.38);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(lakeBed, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.SPIRIT_LOAM.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.32), state(ModBlocks.JADE_MOSS.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.45), state(ModBlocks.SPIRIT_LOAM.get())),
                                state(ModBlocks.POND_SILT.get()))),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, state(ModBlocks.POND_SILT.get())))),
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(bambooZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.LEAF_MOLD.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.34), state(ModBlocks.JADE_MOSS.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.42), state(ModBlocks.LEAF_MOLD.get())),
                                state(ModBlocks.BAMBOO_LITTER.get()))),
                        SurfaceRules.ifTrue(meadowZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.VERDANT_TURF.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.44), state(ModBlocks.JADE_MOSS.get())),
                                state(ModBlocks.MEADOW_TURF.get()))),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.LEAF_MOLD.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.42), state(ModBlocks.LEAF_MOLD.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.95, -0.38), state(ModBlocks.JADE_MOSS.get())),
                        state(ModBlocks.VERDANT_TURF.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, state(ModBlocks.SPIRIT_LOAM.get()))
        );
    }

    private static SurfaceRules.RuleSource water() {
        Block[] karstStrata = {
                ModBlocks.ABYSSAL_SLATE.get(),
                ModBlocks.MIST_LIMESTONE.get(),
                ModBlocks.ABYSSAL_SLATE.get(),
                ModBlocks.WEATHERED_ABYSS_KARST.get(),
                ModBlocks.MIST_LIMESTONE.get(),
                ModBlocks.TIDAL_PRISM_ROCK.get(),
                ModBlocks.ABYSSAL_SLATE.get()
        };
        SurfaceRules.ConditionSource belowWater = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(WuxingWorld.WATER_LEVEL), 0));
        SurfaceRules.ConditionSource highKarst = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(WuxingWorld.WATER_LEVEL + 4), 0);
        SurfaceRules.ConditionSource stacksZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource shoalZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(stacksZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(belowWater, SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.68), state(ModBlocks.BARNACLE_REEF_ROCK.get())),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.12), state(ModBlocks.ABYSSAL_SILT.get())),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.012, 0.012), state(ModBlocks.TIDAL_PRISM_ROCK.get())),
                                        state(ModBlocks.ABYSSAL_SLATE.get()))),
                                SurfaceRules.ifTrue(highKarst, SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.MIST_LIMESTONE.get())),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.38), state(ModBlocks.WEATHERED_ABYSS_KARST.get())),
                                        state(ModBlocks.MARSH_TURF.get()))),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.MIST_LIMESTONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.32), state(ModBlocks.ABYSSAL_SILT.get())),
                                state(ModBlocks.MARSH_TURF.get()))),
                        SurfaceRules.ifTrue(shoalZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(belowWater, SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.032, 0.032), state(ModBlocks.AZURE_SPIRIT_CORAL_BLOCK.get())),
                                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.ABYSSAL_SILT.get())),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.36), state(ModBlocks.ROSY_PLUME_CORAL_BLOCK.get())),
                                        state(ModBlocks.PEARL_SHELL_SAND.get()))),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.024, 0.024), state(ModBlocks.TIDAL_PRISM_ROCK.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.MARSH_TURF.get())),
                                state(ModBlocks.PEARL_SHELL_SAND.get()))),
                        SurfaceRules.ifTrue(belowWater, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.ABYSSAL_SLATE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.34), state(ModBlocks.ABYSSAL_SLATE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.025, 0.025), state(ModBlocks.TIDAL_PRISM_ROCK.get())),
                                state(ModBlocks.ABYSSAL_SILT.get()))),
                        SurfaceRules.ifTrue(highKarst, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.MIST_LIMESTONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.25), state(ModBlocks.MIST_LIMESTONE.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.35), state(ModBlocks.ABYSSAL_SLATE.get())),
                                state(ModBlocks.MARSH_TURF.get()))),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.ABYSSAL_SILT.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.38), state(ModBlocks.ABYSSAL_SILT.get())),
                        state(ModBlocks.MARSH_TURF.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(stacksZone, state(ModBlocks.MIST_LIMESTONE.get())),
                        SurfaceRules.ifTrue(shoalZone, state(ModBlocks.PEARL_SHELL_SAND.get())),
                        SurfaceRules.ifTrue(highKarst, state(ModBlocks.MIST_LIMESTONE.get())),
                        state(ModBlocks.ABYSSAL_SILT.get()))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(55), 0), strata(55, 160, karstStrata, 0x6B29L, 2, 4))
        );
    }

    private static SurfaceRules.RuleSource fire() {
        Block[] fireStrata = {
                ModBlocks.CHARRED_ROCK.get(),
                ModBlocks.OCHRE_SCORIA.get(),
                ModBlocks.CHARRED_ROCK.get(),
                ModBlocks.OBSIDIAN_FLOW_STONE.get(),
                ModBlocks.OCHRE_SCORIA.get(),
                ModBlocks.EMBER_VEIN_ROCK.get(),
                ModBlocks.COLUMNAR_BASALT_ROCK.get(),
                ModBlocks.CHARRED_ROCK.get()
        };
        Block[] coneStrata = {
                ModBlocks.CHARRED_ROCK.get(),
                ModBlocks.OBSIDIAN_FLOW_STONE.get(),
                ModBlocks.CHARRED_ROCK.get(),
                ModBlocks.EMBER_VEIN_ROCK.get(),
                ModBlocks.ASH_SOIL.get()
        };
        SurfaceRules.ConditionSource pillarsZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_A, WuxingWorld.SUBZONE_A_SPLIT);
        SurfaceRules.ConditionSource sinterZone = SurfaceRules.noiseCondition(WuxingNoises.SUBZONE_B, WuxingWorld.SUBZONE_B_SPLIT);
        SurfaceRules.ConditionSource fineHi = SurfaceRules.noiseCondition(WuxingNoises.FINE, 0.36);
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(WuxingWorld.LAVA_LEVEL + 3), 0)),
                                SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.EMBER_VEIN_ROCK.get())),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.25), state(ModBlocks.EMBER_VEIN_ROCK.get())),
                                        state(ModBlocks.MOLTEN_CRUST.get()))),
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(102), 0), SurfaceRules.sequence(
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.ASH_SOIL.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.22), state(ModBlocks.ASH_SOIL.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.04, 0.04), state(ModBlocks.OBSIDIAN_FLOW_STONE.get())),
                                state(ModBlocks.CHARRED_ROCK.get()))),
                        SurfaceRules.ifTrue(pillarsZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.028, 0.028), state(ModBlocks.VITRIFIED_SLAG_GLASS.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.CHARRED_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.28), state(ModBlocks.COLUMNAR_BASALT_ROCK.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.44), state(ModBlocks.OBSIDIAN_FLOW_STONE.get())),
                                state(ModBlocks.ASH_SOIL.get()))),
                        SurfaceRules.ifTrue(sinterZone, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.032, 0.032), state(ModBlocks.FUMAROLE_VENT_ROCK.get())),
                                SurfaceRules.ifTrue(fineHi, state(ModBlocks.GEYSER_CRUST.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.20), state(ModBlocks.GEYSER_CRUST.get())),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.46), state(ModBlocks.OCHRE_SCORIA.get())),
                                state(ModBlocks.SULFUR_SINTER_BLOCK.get()))),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.CALCITE, -0.035, 0.035), state(ModBlocks.OBSIDIAN_FLOW_STONE.get())),
                        SurfaceRules.ifTrue(fineHi, state(ModBlocks.OCHRE_SCORIA.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.36), state(ModBlocks.ASH_SOIL.get())),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -1.0, -0.35), state(ModBlocks.OCHRE_SCORIA.get())),
                        state(ModBlocks.SCORCHED_EARTH.get()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(100), 0), state(ModBlocks.CHARRED_ROCK.get())),
                        SurfaceRules.ifTrue(pillarsZone, state(ModBlocks.COLUMNAR_BASALT_ROCK.get())),
                        SurfaceRules.ifTrue(sinterZone, state(ModBlocks.GEYSER_CRUST.get())),
                        state(ModBlocks.OCHRE_SCORIA.get()))),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(104), 0), strata(104, 256, coneStrata, 0x71E2L, 2, 5)),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(66), 0), strata(66, 106, fireStrata, 0x4A9CL, 2, 4))
        );
    }

    private static SurfaceRules.RuleSource strata(int fromY, int toY, Block[] palette, long seed, int minThick, int maxThick) {
        Random random = new Random(seed);
        List<Integer> starts = new ArrayList<>();
        List<Block> blocks = new ArrayList<>();
        int y = fromY;
        int last = -1;
        while (y < toY) {
            int index = random.nextInt(palette.length);
            if (index == last) {
                index = (index + 1) % palette.length;
            }
            starts.add(y);
            blocks.add(palette[index]);
            y += minThick + random.nextInt(maxThick - minThick + 1);
            last = index;
        }
        return tree(starts, blocks, 0, starts.size() - 1);
    }

    private static SurfaceRules.RuleSource tree(List<Integer> starts, List<Block> blocks, int lo, int hi) {
        if (lo == hi) {
            return state(blocks.get(lo));
        }
        int mid = (lo + hi + 1) / 2;
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(starts.get(mid)), 0), tree(starts, blocks, mid, hi)),
                tree(starts, blocks, lo, mid - 1));
        }

    private static SurfaceRules.RuleSource state(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
