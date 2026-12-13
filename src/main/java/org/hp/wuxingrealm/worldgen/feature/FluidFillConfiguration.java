package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record FluidFillConfiguration(BlockState fluid, int level, int maxDepth, HolderSet<Biome> biomes) implements FeatureConfiguration {
    public static final Codec<FluidFillConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("fluid").forGetter(FluidFillConfiguration::fluid),
            Codec.INT.fieldOf("level").forGetter(FluidFillConfiguration::level),
            Codec.intRange(1, 64).fieldOf("max_depth").forGetter(FluidFillConfiguration::maxDepth),
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(FluidFillConfiguration::biomes)
    ).apply(i, FluidFillConfiguration::new));
}
