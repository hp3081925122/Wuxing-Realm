package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record MetalConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<MetalConfiguration> CODEC = Type.CODEC.fieldOf("type")
            .xmap(MetalConfiguration::new, MetalConfiguration::type).codec();

    public enum Type implements StringRepresentable {
        GROUND_COVER("ground_cover"),
        BLADE_OUTCROP("blade_outcrop"),
        STAR_CRATER("star_crater"),
        MAGNETIC_FLOATING_RING("magnetic_floating_ring"),
        GILDED_FORGE_PILLARS("gilded_forge_pillars"),
        ANCIENT_SWORD_FORGE("ancient_sword_forge");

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
