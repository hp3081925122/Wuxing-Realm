package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record HangingColumnConfiguration(BlockState body, BlockState tip, IntProvider length, float thickChance)
        implements FeatureConfiguration {
    public static final Codec<HangingColumnConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("body").forGetter(HangingColumnConfiguration::body),
            BlockState.CODEC.fieldOf("tip").forGetter(HangingColumnConfiguration::tip),
            IntProvider.codec(1, 64).fieldOf("length").forGetter(HangingColumnConfiguration::length),
            Codec.floatRange(0.0f, 1.0f).fieldOf("thick_chance").forGetter(HangingColumnConfiguration::thickChance)
    ).apply(i, HangingColumnConfiguration::new));
}
