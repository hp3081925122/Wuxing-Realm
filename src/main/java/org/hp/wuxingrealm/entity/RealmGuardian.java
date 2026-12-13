package org.hp.wuxingrealm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import org.hp.wuxingrealm.Wuxingrealm;
import org.hp.wuxingrealm.config.WuxingConfig;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class RealmGuardian extends Monster implements GeoEntity {
    private static final String CONFIG_APPLIED = Wuxingrealm.MOD_ID + ":guardian_attributes_applied";
    private final CreatureMotion motion;
    private final WuxingConfig.GuardianStats stats;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public RealmGuardian(EntityType<? extends RealmGuardian> type, Level level,
                         WuxingConfig.GuardianStats stats, CreatureMotion motion) {
        super(type, level);
        this.stats = stats;
        this.motion = motion;
        navigation = motion.navigation(this, navigation);
        moveControl = motion.control(this, moveControl);
        if (motion.aquatic()) lookControl = new SmoothSwimmingLookControl(this, 25);
        motion.addRoaming(this);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        motion.returnToWater(this);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        // 地表精英不避光，出生点由地貌和地表高度决定。
        return 0;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return motion.aquatic() ? level.isUnobstructed(this) : super.checkSpawnObstruction(level);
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
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (level().isClientSide() || getPersistentData().getBoolean(CONFIG_APPLIED)) {
            return;
        }

        // 只初始化仍为默认值的属性，保留指令自定义的属性和残血状态。
        var health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getBaseValue() == stats.defaultHealth()) {
            boolean full = getHealth() == getMaxHealth();
            health.setBaseValue(stats.health().get());
            setHealth(full ? getMaxHealth() : Math.min(getHealth(), getMaxHealth()));
        }
        var damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null && damage.getBaseValue() == stats.defaultDamage()) {
            damage.setBaseValue(stats.damage().get());
        }
        getPersistentData().putBoolean(CONFIG_APPLIED, true);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(motion.locomotion(this),
                DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_STRIKE).transitionLength(0));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
