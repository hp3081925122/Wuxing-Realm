package org.hp.wuxingrealm.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;

public final class WuxingBiomeSource extends BiomeSource {
    public static final MapCodec<WuxingBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.CODEC.fieldOf("wood").forGetter(s -> s.surface[0]),
            Biome.CODEC.fieldOf("fire").forGetter(s -> s.surface[1]),
            Biome.CODEC.fieldOf("metal").forGetter(s -> s.surface[2]),
            Biome.CODEC.fieldOf("water").forGetter(s -> s.surface[3]),
            Biome.CODEC.fieldOf("under_wood").forGetter(s -> s.under[0]),
            Biome.CODEC.fieldOf("under_fire").forGetter(s -> s.under[1]),
            Biome.CODEC.fieldOf("under_metal").forGetter(s -> s.under[2]),
            Biome.CODEC.fieldOf("under_water").forGetter(s -> s.under[3])
    ).apply(i, WuxingBiomeSource::new));

    private final Holder<Biome>[] surface;
    private final Holder<Biome>[] under;

    @SuppressWarnings("unchecked")
    public WuxingBiomeSource(Holder<Biome> wood, Holder<Biome> fire, Holder<Biome> metal, Holder<Biome> water,
                             Holder<Biome> underWood, Holder<Biome> underFire, Holder<Biome> underMetal, Holder<Biome> underWater) {
        this.surface = new Holder[]{wood, fire, metal, water};
        this.under = new Holder[]{underWood, underFire, underMetal, underWater};
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(Stream.of(surface), Stream.of(under));
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        int blockX = QuartPos.toBlock(x);
        int blockY = QuartPos.toBlock(y);
        int blockZ = QuartPos.toBlock(z);
        int code = (int) Math.round(sampler.temperature().compute(new DensityFunction.SinglePointContext(blockX, blockY, blockZ)));
        int sector = code & 3;
        return blockY < WuxingWorld.UNDERGROUND_TOP ? under[sector] : surface[sector];
    }
}
