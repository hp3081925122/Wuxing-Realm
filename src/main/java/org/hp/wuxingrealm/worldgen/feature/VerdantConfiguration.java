package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record VerdantConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<VerdantConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Type.CODEC.fieldOf("plant").forGetter(VerdantConfiguration::type)
    ).apply(i, VerdantConfiguration::new));

    public enum Type implements StringRepresentable {
        GROUND_COVER("ground_cover"),
        UMBRELLA("umbrella"),
        GIANT_FERN("giant_fern"),
        HORSETAIL("horsetail"),
        JADE_PAD("jade_pad"),
        ROOT_ARCH("root_arch"),
        FAIRY_FLOWER_RING("fairy_flower_ring"),
        JADE_BAMBOO_GROVE("jade_bamboo_grove"),
        GIANT_BAMBOO_SANCTUARY("giant_bamboo_sanctuary");

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
