package org.hp.wuxingrealm;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.hp.wuxingrealm.client.RealmRenderer;
import org.hp.wuxingrealm.config.WuxingConfig;
import org.hp.wuxingrealm.datagen.WuxingDataGen;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModEntities;
import org.hp.wuxingrealm.registry.ModTabs;
import org.hp.wuxingrealm.registry.ModWorldgen;
import org.hp.wuxingrealm.worldgen.SurfaceSpawns;

@Mod(Wuxingrealm.MOD_ID)
public final class Wuxingrealm {
    public static final String MOD_ID = "wuxingrealm";

    public Wuxingrealm(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.register(modEventBus);
        SurfaceSpawns.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModTabs.register(modEventBus);
        ModWorldgen.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, WuxingConfig.SPEC);
        modEventBus.register(WuxingConfig.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.register(RealmRenderer.class);
        }
        modEventBus.addListener(WuxingDataGen::gather);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModBlocks::registerFlammables));
    }
}
