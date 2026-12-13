package org.hp.wuxingrealm.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

// 仅用于拾取和受击。由宿主统一追踪，部件不入存档、不生成独立实体。
final class BladePart extends PartEntity<ShrineBlade> {
    BladePart(ShrineBlade parent) {
        super(parent);
    }

    void moveBox(AABB bounds) {
        setOldPosAndRot();
        Vec3 center = bounds.getCenter();
        setPos(center.x, bounds.minY, center.z);
        setBoundingBox(bounds);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return getParent().hurtBlade(source, amount);
    }

    @Override
    public boolean isPickable() {
        return getParent().isAlive();
    }

    @Override
    public ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override
    public boolean is(Entity entity) {
        return entity == this || entity == getParent();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
