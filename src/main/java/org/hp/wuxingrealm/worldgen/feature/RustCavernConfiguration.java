package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record RustCavernConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<RustCavernConfiguration> CODEC = Type.CODEC.fieldOf("type")
            .xmap(RustCavernConfiguration::new, RustCavernConfiguration::type).codec();

    public enum Type implements StringRepresentable {
        STALACTITE_FOREST("stalactite_forest"),
        STALACTITE_SANCTUM("stalactite_sanctum"),
        ACID_TERRACE("acid_terrace"),
        VITRIOL_GEODE_SHRINE("vitriol_geode_shrine"),
        HANGING_RELIQUARY("hanging_reliquary"),
        ANCIENT_SMELTERY_RUIN("ancient_smeltery_ruin"),
        GROUND_COVER("ground_cover");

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
