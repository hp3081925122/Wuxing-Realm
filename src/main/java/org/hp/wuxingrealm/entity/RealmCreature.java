package org.hp.wuxingrealm.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RealmCreature extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final CreatureMotion motion;

    public RealmCreature(EntityType<? extends RealmCreature> type, Level level, CreatureMotion motion) {
        super(type, level);
        this.motion = motion;
        navigation = motion.navigation(this, navigation);
        moveControl = motion.control(this, moveControl);
        if (motion.aquatic()) lookControl = new SmoothSwimmingLookControl(this, 20);
        motion.addRoaming(this);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.35) {
            @Override
            protected boolean findRandomPosition() {
                var attacker = mob.getLastHurtByMob();
                Vec3 destination = motion.aquatic() ? BehaviorUtils.getRandomSwimmablePos(mob, 8, 4)
                        : attacker == null ? null : DefaultRandomPos.getPosAway(mob, 10, 5, attacker.position());
                if (destination == null) return super.findRandomPosition();
                posX = destination.x;
                posY = destination.y;
                posZ = destination.z;
                return true;
            }
        });
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if ((motion == CreatureMotion.HOP || motion == CreatureMotion.FROG) && onGround()
                && !isInWater() && !navigation.isDone() && tickCount % 12 == 0) {
            getJumpControl().jump();
        }
        motion.returnToWater(this);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return motion.aquatic() || motion.amphibious() ? level.isUnobstructed(this) : super.checkSpawnObstruction(level);
    }

    @Override
    public boolean isPushedByFluid() {
        return !motion.aquatic() && super.isPushedByFluid();
    }

    @Override
    public void travel(Vec3 input) {
        if (!motion.swim(this, input)) super.travel(input);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(motion.locomotion(this));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
