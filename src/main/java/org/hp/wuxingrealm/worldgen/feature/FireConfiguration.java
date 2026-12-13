package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record FireConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<FireConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Type.CODEC.fieldOf("type").forGetter(FireConfiguration::type)
    ).apply(i, FireConfiguration::new));

    public enum Type implements StringRepresentable {
        OBSIDIAN_FLOW("obsidian_flow"),
        FLAME_ARCH("flame_arch"),
        MAGMA_CHIMNEY("magma_chimney"),
        BOILING_TERRACE("boiling_terrace"),
        BASALT_PILLARS("basalt_pillars"),
        VITRIFIED_SANCTUM("vitrified_sanctum"),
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
