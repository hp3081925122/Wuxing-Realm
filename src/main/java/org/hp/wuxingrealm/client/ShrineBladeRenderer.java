package org.hp.wuxingrealm.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.hp.wuxingrealm.entity.BladePose;
import org.hp.wuxingrealm.entity.ShrineBlade;
import org.hp.wuxingrealm.registry.ModEntities;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

final class ShrineBladeRenderer extends GeoEntityRenderer<ShrineBlade> {
    ShrineBladeRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = ModEntities.SHRINE_BLADE.shadow();
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    protected void applyRotations(ShrineBlade entity, PoseStack stack, float age, float yaw, float partialTick, float scale) {
        // 根节点固定朝南，寻敌转向只作用在剑上。
        super.applyRotations(entity, stack, age, 0, partialTick, scale);
    }

    private static final class Model extends DefaultedEntityGeoModel<ShrineBlade> {
        Model() {
            super(ModEntities.SHRINE_BLADE.type().getId());
        }

        @Override
        public void setCustomAnimations(ShrineBlade entity, long id, AnimationState<ShrineBlade> state) {
            BladePose pose = entity.bladePose(state.getPartialTick());
            getBone("sword").ifPresent(sword -> {
                // 根节点绕 Y 旋转半圈，GeckoLib 位移还会对 X 取反。
                sword.updatePosition((float) pose.center().x * 16,
                        ((float) pose.center().y - BladePose.PIVOT_Y) * 16, (float) -pose.center().z * 16);
                sword.updateRotation((float) Math.toRadians(pose.tilt()), (float) Math.toRadians(pose.yaw()), 0);
            });
            // 翻剑只绕剑的长轴转动，不改变剑尖所在的直线。
            float roll = Math.min(1, pose.tilt() / 60);
            getBone("profile").ifPresent(profile -> profile.setRotY(-roll * (float) Math.PI / 2));
            float wave = (float) Math.sin((entity.tickCount + state.getPartialTick()) * 0.42F);
            getBone("ribbon").ifPresent(ribbon -> ribbon.setRotZ(roll * (-1.78F + 0.14F * wave)));
        }
    }
}
