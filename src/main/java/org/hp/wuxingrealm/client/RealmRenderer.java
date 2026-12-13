package org.hp.wuxingrealm.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.hp.wuxingrealm.registry.ModEntities;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public final class RealmRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    private RealmRenderer(EntityRendererProvider.Context context, ModEntities.Entry<T> entry) {
        super(context, entry.type().get());
        shadowRadius = entry.shadow();
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var entry : ModEntities.entries()) {
            if (entry == ModEntities.SHRINE_BLADE) {
                event.registerEntityRenderer(ModEntities.SHRINE_BLADE.type().get(), ShrineBladeRenderer::new);
            } else {
                register(event, entry);
            }
        }
    }

    private static <T extends Mob & GeoEntity> void register(EntityRenderersEvent.RegisterRenderers event, ModEntities.Entry<T> entry) {
        event.registerEntityRenderer(entry.type().get(), context -> new RealmRenderer<>(context, entry));
    }
}
