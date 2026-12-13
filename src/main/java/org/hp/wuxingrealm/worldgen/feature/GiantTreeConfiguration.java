package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record GiantTreeConfiguration(boolean entrance) implements FeatureConfiguration {
    public static final Codec<GiantTreeConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("entrance").forGetter(GiantTreeConfiguration::entrance)
    ).apply(i, GiantTreeConfiguration::new));
}
