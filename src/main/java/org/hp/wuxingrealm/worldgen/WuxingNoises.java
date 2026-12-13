package org.hp.wuxingrealm.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.hp.wuxingrealm.Wuxingrealm;

public final class WuxingNoises {
    public static final ResourceKey<NormalNoise.NoiseParameters> WARP_X = key("layout_warp_x");
    public static final ResourceKey<NormalNoise.NoiseParameters> WARP_Z = key("layout_warp_z");
    public static final ResourceKey<NormalNoise.NoiseParameters> DETAIL_X = key("layout_detail_x");
    public static final ResourceKey<NormalNoise.NoiseParameters> DETAIL_Z = key("layout_detail_z");

    public static final ResourceKey<NormalNoise.NoiseParameters> HILLS = key("terrain_hills");
    public static final ResourceKey<NormalNoise.NoiseParameters> RIDGE = key("terrain_ridge");
    public static final ResourceKey<NormalNoise.NoiseParameters> CREST = key("terrain_crest");
    public static final ResourceKey<NormalNoise.NoiseParameters> FINE = key("terrain_fine");
    public static final ResourceKey<NormalNoise.NoiseParameters> ISLANDS = key("terrain_islands");
    public static final ResourceKey<NormalNoise.NoiseParameters> CRACK = key("terrain_crack");
    public static final ResourceKey<NormalNoise.NoiseParameters> GULLY = key("terrain_gully");
    public static final ResourceKey<NormalNoise.NoiseParameters> CAVERN = key("terrain_cavern");
    public static final ResourceKey<NormalNoise.NoiseParameters> HANG = key("terrain_hang");
    public static final ResourceKey<NormalNoise.NoiseParameters> PILLAR = key("terrain_pillar");

    public static final ResourceKey<NormalNoise.NoiseParameters> SUBZONE_A = key("subzone_a");
    public static final ResourceKey<NormalNoise.NoiseParameters> SUBZONE_B = key("subzone_b");
    public static final ResourceKey<NormalNoise.NoiseParameters> UNDER_ZONE_A = key("under_zone_a");
    public static final ResourceKey<NormalNoise.NoiseParameters> UNDER_ZONE_B = key("under_zone_b");

    private WuxingNoises() {
    }

    private static ResourceKey<NormalNoise.NoiseParameters> key(String name) {
        return ResourceKey.create(Registries.NOISE, ResourceLocation.fromNamespaceAndPath(Wuxingrealm.MOD_ID, name));
    }
}
