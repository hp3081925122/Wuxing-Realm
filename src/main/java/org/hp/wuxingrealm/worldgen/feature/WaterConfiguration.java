package org.hp.wuxingrealm.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record WaterConfiguration(Type type) implements FeatureConfiguration {
    public static final Codec<WaterConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Type.CODEC.fieldOf("type").forGetter(WaterConfiguration::type)
    ).apply(i, WaterConfiguration::new));

    public enum Type implements StringRepresentable {
        KARST_ARCH("karst_arch"),
        CORAL_SHOAL_REEF("coral_shoal_reef"),
        PEARL_CORAL_SANCTUARY("pearl_coral_sanctuary"),
        MIST_SEA_STACKS("mist_sea_stacks"),
        FLOATING_MEDUSA_COURT("floating_medusa_court"),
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
