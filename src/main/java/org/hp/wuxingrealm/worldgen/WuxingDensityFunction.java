package org.hp.wuxingrealm.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;

public final class WuxingDensityFunction implements DensityFunction {
    public static final MapCodec<WuxingDensityFunction> DATA_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Mode.CODEC.fieldOf("mode").forGetter(f -> f.mode),
            NoiseHolder.CODEC.listOf().fieldOf("noises").forGetter(f -> Arrays.asList(f.noises))
    ).apply(i, (mode, list) -> new WuxingDensityFunction(mode, list.toArray(NoiseHolder[]::new))));
    public static final KeyDispatchDataCodec<WuxingDensityFunction> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);

    private final Mode mode;
    private final NoiseHolder[] noises;
    private final WuxingWorld world;

    public WuxingDensityFunction(Mode mode, NoiseHolder[] noises) {
        this.mode = mode;
        this.noises = noises;
        this.world = new WuxingWorld(
                noises[0].noise(), noises[1].noise(), noises[2].noise(), noises[3].noise(),
                noises[4].noise(), noises[5].noise(), noises[6].noise(), noises[7].noise(),
                noises[8].noise(), noises[9].noise(), noises[10].noise(), noises[11].noise(),
                noises[12].noise(), noises[13].noise(),
                noises.length > 14 ? noises[14].noise() : null,
                noises.length > 15 ? noises[15].noise() : null,
                noises.length > 16 ? noises[16].noise() : null,
                noises.length > 17 ? noises[17].noise() : null);
    }

    public WuxingDensityFunction(Mode mode, List<NoiseHolder> list) {
        this(mode, list.toArray(NoiseHolder[]::new));
    }

    @Override
    public double compute(FunctionContext context) {
        return switch (mode) {
            case BIOME -> world.biomeCode(context.blockX(), context.blockZ());
            case TERRAIN -> world.density(context.blockX(), context.blockY(), context.blockZ());
            case PRELIMINARY -> world.preliminary(context.blockX(), context.blockY(), context.blockZ());
        };
    }

    @Override
    public void fillArray(double[] array, ContextProvider provider) {
        provider.fillAllDirectly(array, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        NoiseHolder[] wired = Arrays.stream(noises).map(visitor::visitNoise).toArray(NoiseHolder[]::new);
        return visitor.apply(new WuxingDensityFunction(mode, wired));
    }

    @Override
    public double minValue() {
        return mode == Mode.BIOME ? 0.0 : -32.0;
    }

    @Override
    public double maxValue() {
        return mode == Mode.BIOME ? 3.0 : 32.0;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    public enum Mode implements StringRepresentable {
        BIOME("biome"),
        TERRAIN("terrain"),
        PRELIMINARY("preliminary");

        public static final com.mojang.serialization.Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
