package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record SwordConfiguration(int minLength, int maxLength, int width, int thickness, float maxTilt, boolean entrance)
        implements FeatureConfiguration {
    public static final Codec<SwordConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(4, 256).fieldOf("min_length").forGetter(SwordConfiguration::minLength),
            Codec.intRange(4, 256).fieldOf("max_length").forGetter(SwordConfiguration::maxLength),
            Codec.intRange(1, 11).fieldOf("width").forGetter(SwordConfiguration::width),
            Codec.intRange(1, 7).fieldOf("thickness").forGetter(SwordConfiguration::thickness),
            Codec.floatRange(0.0f, 0.8f).fieldOf("max_tilt").forGetter(SwordConfiguration::maxTilt),
            Codec.BOOL.fieldOf("entrance").forGetter(SwordConfiguration::entrance)
    ).apply(i, SwordConfiguration::new));
}
