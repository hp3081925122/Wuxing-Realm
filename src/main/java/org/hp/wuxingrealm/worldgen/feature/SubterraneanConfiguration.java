package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record SubterraneanConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<SubterraneanConfiguration> CODEC = Type.CODEC.fieldOf("type")
            .xmap(SubterraneanConfiguration::new, SubterraneanConfiguration::type).codec();

    public enum Type implements StringRepresentable {
        WITHERED_ROOT_COLONNADE("withered_root_colonnade"),
        WITHERED_AMBER_SIPHON("withered_amber_siphon"),
        WITHERED_FOSSIL_OUTCROP("withered_fossil_outcrop"),
        WITHERED_RIBCAGE_ARENA("withered_ribcage_arena"),
        WITHERED_SPORE_MOUNDS("withered_spore_mounds"),
        WITHERED_SPORE_SANCTUARY("withered_spore_sanctuary"),
        WITHERED_GROUND_COVER("withered_ground_cover"),

        FROZEN_CASCADE_PILLARS("frozen_cascade_pillars"),
        FROZEN_GLACIAL_VAULT("frozen_glacial_vault"),
        FROZEN_PRISM_SPIRES("frozen_prism_spires"),
        FROZEN_EMBER_SANCTUM("frozen_ember_sanctum"),
        FROZEN_SNOW_RIDGES("frozen_snow_ridges"),
        FROZEN_HOARFROST_RING("frozen_hoarfrost_ring"),
        FROZEN_GROUND_COVER("frozen_ground_cover"),

        PARCHED_FULGURITE_SPIRES("parched_fulgurite_spires"),
        PARCHED_STEPWELL_SANCTUM("parched_stepwell_sanctum"),
        PARCHED_SALT_RIDGES("parched_salt_ridges"),
        PARCHED_MIRAGE_SANCTUARY("parched_mirage_sanctuary"),
        PARCHED_YARDANG_PILLARS("parched_yardang_pillars"),
        PARCHED_YARDANG_CITADEL("parched_yardang_citadel"),
        PARCHED_GROUND_COVER("parched_ground_cover");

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
