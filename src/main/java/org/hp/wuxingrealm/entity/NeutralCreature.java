package org.hp.wuxingrealm.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;

public final class NeutralCreature extends RealmCreature {
    private static final int RETALIATION_TICKS = 15 * 20;

    public NeutralCreature(EntityType<? extends NeutralCreature> type, Level level, CreatureMotion motion) {
        super(type, level, motion);
    }

    @Override
    protected void registerGoals() {
        // 只追击伤害自己的目标，不向周围同类广播仇恨。
        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            private int lastHitTick;

            @Override
            public void start() {
                super.start();
                lastHitTick = mob.getLastHurtByMobTimestamp();
            }

            @Override
            public boolean canContinueToUse() {
                // 原版清空受击来源时也会更新时间戳，只有再次被当前目标击中才续时。
                var attacker = mob.getLastHurtByMob();
                if (attacker != null) {
                    if (attacker != targetMob) return false;
                    lastHitTick = mob.getLastHurtByMobTimestamp();
                }
                return mob.tickCount - lastHitTick < RETALIATION_TICKS && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
    }

    @Override
    public void aiStep() {
        // 普通寻路生物不会自行推进挥击计时，反击结束后需要复位才能播放下一次动作。
        updateSwingTime();
        super.aiStep();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controllers.add(DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_STRIKE).transitionLength(0));
    }
}
