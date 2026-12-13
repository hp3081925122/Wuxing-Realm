package org.hp.wuxingrealm.worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public enum SurfaceHabitat {
    OLD_FOREST(WuxingKeys.WOOD, WuxingWorld.SUBZONE_0), // 千根古森
    MEADOW(WuxingKeys.WOOD, WuxingWorld.SUBZONE_1), // 灵穗花甸
    BAMBOO(WuxingKeys.WOOD, WuxingWorld.SUBZONE_2), // 苍玉竹海
    RIFT(WuxingKeys.FIRE, WuxingWorld.SUBZONE_0), // 劫火裂谷
    SPRINGS(WuxingKeys.FIRE, WuxingWorld.SUBZONE_1), // 硫华沸泉滩
    BASALT(WuxingKeys.FIRE, WuxingWorld.SUBZONE_2), // 玄武琉璃柱林
    SWORD_RIDGE(WuxingKeys.METAL, WuxingWorld.SUBZONE_0), // 万剑锋脊与古剑冢
    MAGNETIC_PLAIN(WuxingKeys.METAL, WuxingWorld.SUBZONE_1), // 天磁星陨雷原
    FOUNDRY(WuxingKeys.METAL, WuxingWorld.SUBZONE_2), // 百炼古铸剑台
    MIRROR_LAKE(WuxingKeys.WATER, WuxingWorld.SUBZONE_0), // 幽渊天瀑镜泽
    CORAL_SHOAL(WuxingKeys.WATER, WuxingWorld.SUBZONE_1), // 珠贝灵珊浅滩
    MIST_KARST(WuxingKeys.WATER, WuxingWorld.SUBZONE_2); // 烟雨冥母石林

    public final ResourceKey<Biome> biome;
    public final int zone;

    SurfaceHabitat(ResourceKey<Biome> biome, int zone) {
        this.biome = biome;
        this.zone = zone;
    }
}
