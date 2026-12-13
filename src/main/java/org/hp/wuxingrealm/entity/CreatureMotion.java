package org.hp.wuxingrealm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DefaultAnimations;

public enum CreatureMotion {
    LAND, HOP, FROG, SHORE, FLIGHT, HOVER, SWIM, BOTTOM, STATIONARY;

    public boolean airborne() {
        return this == FLIGHT || this == HOVER;
    }

    public boolean aquatic() {
        return this == SWIM || this == BOTTOM;
    }

    public boolean amphibious() {
        return this == FROG || this == SHORE;
    }

    // 原版在父类构造期间先创建陆地导航，待移动类型可用后再替换。漂浮目标必须绑定最终的导航。
    PathNavigation navigation(PathfinderMob mob, PathNavigation ground) {
        if (airborne()) {
            var path = new FlyingPathNavigation(mob, mob.level());
            path.setCanOpenDoors(false);
            path.setCanFloat(true);
            path.setCanPassDoors(true);
            if (this == HOVER) mob.setNoGravity(true);
            return path;
        }
        if (aquatic() || amphibious()) {
            mob.setPathfindingMalus(PathType.WATER, 0);
            return amphibious() ? new AmphibiousPathNavigation(mob, mob.level())
                    : new WaterBoundPathNavigation(mob, mob.level());
        }
        return ground;
    }

    MoveControl control(PathfinderMob mob, MoveControl ground) {
        if (airborne()) return new FlyingMoveControl(mob, 20, this == HOVER);
        if (aquatic()) return new SmoothSwimmingMoveControl(mob, 85, 12, 0.025F, 0.1F, false);
        if (amphibious()) return new SmoothSwimmingMoveControl(mob, 65, 20, 0.15F, 1.0F, true);
        return ground;
    }

    void addRoaming(PathfinderMob mob) {
        if (mob.level().isClientSide()) return;
        if (!aquatic() && !amphibious()) mob.goalSelector.addGoal(0, new FloatGoal(mob));
        if (airborne()) {
            var flight = new WaterAvoidingRandomFlyingGoal(mob, 0.9);
            flight.setInterval(this == HOVER ? 45 : 85);
            mob.goalSelector.addGoal(6, flight);
        } else if (aquatic()) {
            mob.goalSelector.addGoal(6, this == BOTTOM ? new ReefStroll(mob) : new RandomSwimmingGoal(mob, 1, 30));
        } else {
            if (amphibious()) mob.goalSelector.addGoal(5, new RandomSwimmingGoal(mob, 1, 65));
            mob.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(mob, 0.85));
        }
        if (!aquatic()) {
            mob.goalSelector.addGoal(7, new LookAtPlayerGoal(mob, Player.class, 6));
            mob.goalSelector.addGoal(8, new RandomLookAroundGoal(mob));
        }
    }

    boolean swim(PathfinderMob mob, Vec3 input) {
        if (!(aquatic() || amphibious()) || !mob.isEffectiveAi() || !mob.isInWater()) return false;
        mob.moveRelative(mob.getSpeed(), input);
        mob.move(MoverType.SELF, mob.getDeltaMovement());
        Vec3 velocity = mob.getDeltaMovement().scale(0.9);
        if (this == BOTTOM && mob.getNavigation().isDone()) velocity = velocity.add(0, -0.004, 0);
        mob.setDeltaMovement(velocity);
        return true;
    }

    void returnToWater(PathfinderMob mob) {
        if (!aquatic() || mob.isInWater() || !mob.onGround() || (mob.tickCount + mob.getId()) % 20 != 0) return;
        // 搁浅时只查近岸一小片区域，朝最近的水面挪动。
        BlockPos.findClosestMatch(mob.blockPosition(), 3, 1, pos -> mob.level().getFluidState(pos).is(FluidTags.WATER))
                .ifPresent(pos -> {
                    Vec3 direction = Vec3.atCenterOf(pos).subtract(mob.position()).normalize();
                    mob.setDeltaMovement(direction.x * 0.18, 0.28, direction.z * 0.18);
                    mob.setOnGround(false);
                    mob.hasImpulse = true;
                });
    }

    <T extends PathfinderMob & GeoEntity> AnimationController<T> locomotion(T mob) {
        return new AnimationController<>(mob, "locomotion", 3, state -> {
            boolean moving = state.isMoving();
            if (aquatic() || amphibious() && mob.isInWater()) {
                return state.setAndContinue(moving || Math.abs(mob.getDeltaMovement().y) > 0.025
                        ? DefaultAnimations.SWIM : DefaultAnimations.IDLE);
            }
            if (this == FLIGHT && !mob.onGround() || this == HOVER && moving) {
                return state.setAndContinue(DefaultAnimations.FLY);
            }
            return state.setAndContinue(moving ? DefaultAnimations.WALK : DefaultAnimations.IDLE);
        });
    }

    // 先找可达的水域，再把目标压到礁面附近。限制下探次数，避免在深水中扫整列方块。
    private static final class ReefStroll extends RandomSwimmingGoal {
        ReefStroll(PathfinderMob mob) {
            super(mob, 0.9, 48);
        }

        @Override
        protected Vec3 getPosition() {
            Vec3 water = super.getPosition();
            if (water == null) return null;
            BlockPos pos = BlockPos.containing(water);
            for (int i = 0; i < 5 && mob.level().getFluidState(pos.below()).is(FluidTags.WATER); i++) {
                pos = pos.below();
            }
            return Vec3.atBottomCenterOf(pos);
        }
    }
}
