package org.hp.wuxingrealm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class ShrineBlade extends Monster implements GeoEntity {
    private enum Phase { REST, DRAW, AIM, THRUST, RECALL, SHEATHE }

    private static final EntityDataAccessor<Vector3f> CENTER = SynchedEntityData.defineId(ShrineBlade.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> ANGLES = SynchedEntityData.defineId(ShrineBlade.class, EntityDataSerializers.VECTOR3);
    private static final BladePose RAISED = new BladePose(BladePose.READY, 0, 0);
    private static final int RANGE = 8;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final BladePart[] parts = {new BladePart(this), new BladePart(this)};
    private BladePose previous = BladePose.REST;
    private BladePose blade = BladePose.REST;
    private BladePose start = BladePose.REST;
    private Vec3 partAnchor = Vec3.ZERO;
    private Phase phase = Phase.REST;
    private int age;
    private double travel;
    private int provokerId;
    private int provokedUntil;
    private boolean poseChanged;

    public ShrineBlade(EntityType<? extends ShrineBlade> type, Level level) {
        super(type, level);
        // 沿用末影龙的连续编号方式，服务端与客户端使用相同的部件顺序。
        setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36)
                .add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.FOLLOW_RANGE, RANGE)
                .add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CENTER, BladePose.REST.center().toVector3f());
        builder.define(ANGLES, new Vector3f());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == CENTER || key == ANGLES) poseChanged = true;
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        positionParts();
    }

    @Override
    public void tick() {
        previous = blade;
        super.tick();
        if (level().isClientSide()) {
            if (poseChanged) {
                Vector3f center = entityData.get(CENTER);
                Vector3f angles = entityData.get(ANGLES);
                blade = new BladePose(new Vec3(center.x, center.y, center.z), angles.x, angles.y);
                poseChanged = false;
            }
        } else if (blade != previous) {
            entityData.set(CENTER, blade.center().toVector3f());
            entityData.set(ANGLES, new Vector3f(blade.yaw(), blade.tilt(), 0));
        }
        if (previous != blade || !partAnchor.equals(position())) positionParts();
    }

    private void positionParts() {
        partAnchor = position();
        Vec3 pivot = partAnchor.add(blade.center());
        Vec3 axis = blade.direction();
        // 把长剑分为前后两段，斜飞时不让一个大包围盒覆盖大片空白区域。
        Vec3 tip = pivot.add(axis.scale(BladePose.TIP - 0.18));
        AABB edge = new AABB(pivot, tip).inflate(0.18);
        if (blade.tilt() == 0) {
            edge = new AABB(edge.minX, Math.max(getBoundingBox().maxY, edge.minY), edge.minZ,
                    edge.maxX, edge.maxY, edge.maxZ);
        }
        parts[0].moveBox(edge);
        parts[1].moveBox(new AABB(pivot, pivot.subtract(axis.scale(BladePose.POMMEL - 0.26))).inflate(0.26));
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().minmax(parts[0].getBoundingBox()).minmax(parts[1].getBoundingBox()).inflate(0.8);
    }

    public BladePose bladePose(float partialTick) {
        return previous.interpolate(blade, partialTick);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // 摔落、燃烧等环境伤害没有命中部位，范围爆炸也只由本体结算一次。
        boolean direct = source.getDirectEntity() != null && !source.is(DamageTypeTags.IS_EXPLOSION);
        return takeHit(source, direct ? amount * 0.75F : amount);
    }

    boolean hurtBlade(DamageSource source, float amount) {
        return !source.is(DamageTypeTags.IS_EXPLOSION) && takeHit(source, amount * 1.25F);
    }

    private boolean takeHit(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide() && isAlive() && source.getEntity() instanceof Player player
                && !player.isCreative() && !player.isSpectator() && !isAlliedTo(player)) {
            provokerId = player.getId();
            provokedUntil = tickCount + 300;
            if (getTarget() != player && validTarget(player)) {
                if (phase == Phase.THRUST) enter(Phase.RECALL);
                setTarget(player);
            }
        }
        return true;
    }

    private boolean validTarget(LivingEntity target) {
        if (target == null || target == this || target instanceof ShrineBlade || target.level() != level()
                || !canAttack(target) || isAlliedTo(target) || distanceToSqr(target) > RANGE * RANGE) return false;
        if (target instanceof Player player) {
            return !player.isCreative() && player.getId() == provokerId && tickCount < provokedUntil;
        }
        return target instanceof Mob;
    }

    private boolean clearPath(Vec3 from, Vec3 to) {
        return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
                .getType() == HitResult.Type.MISS;
    }

    private LivingEntity nearestEnemy() {
        LivingEntity best = null;
        double distance = RANGE * RANGE;
        Vec3 origin = position().add(BladePose.READY);
        for (Mob mob : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(RANGE), this::validTarget)) {
            double candidate = distanceToSqr(mob);
            if (candidate <= distance && clearPath(origin, mob.getBoundingBox().getCenter())) {
                best = mob;
                distance = candidate;
            }
        }
        return best;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (phase == Phase.REST && getTarget() == null) {
            if ((tickCount + getId()) % 10 != 0) return;
            LivingEntity enemy = nearestEnemy();
            if (enemy == null) return;
            setTarget(enemy);
        }
        LivingEntity target = getTarget();
        if (!validTarget(target) || !clearPath(position().add(BladePose.READY), target.getBoundingBox().getCenter())) {
            if (target != null) setTarget(null);
            target = null;
            if (phase == Phase.THRUST || phase == Phase.AIM) enter(Phase.RECALL);
            if (phase == Phase.DRAW) enter(Phase.SHEATHE);
        }
        age++;
        switch (phase) {
            case REST -> {
                if (target != null && clearPath(position().add(0, getBbHeight(), 0),
                        position().add(0, BladePose.READY.y + BladePose.POMMEL, 0))) {
                    playSound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.7F, 1.35F);
                    enter(Phase.DRAW);
                }
            }
            case DRAW -> {
                blade = start.interpolate(RAISED, ease(8));
                if (age >= 8) enter(Phase.AIM);
            }
            case AIM -> {
                Vec3 destination = target.getBoundingBox().getCenter().subtract(position());
                blade = start.interpolate(BladePose.aimAt(destination), ease(10));
                if (age >= 10) {
                    // 蓄势结束后锁定方向，不追踪已经躲开的目标。
                    travel = Math.max(0, destination.distanceTo(BladePose.READY) - BladePose.TIP + 0.12);
                    playSound(SoundEvents.IRON_GOLEM_ATTACK, 0.6F, 1.5F);
                    enter(Phase.THRUST);
                }
            }
            case THRUST -> thrust(target);
            case RECALL -> {
                BladePose hover = new BladePose(BladePose.READY, start.yaw(), start.tilt());
                blade = start.interpolate(hover, ease(8));
                if (age >= 8) enter(target == null ? Phase.SHEATHE : Phase.AIM);
            }
            case SHEATHE -> {
                blade = start.interpolate(BladePose.REST, ease(10));
                if (age >= 10) {
                    playSound(SoundEvents.TRIDENT_HIT_GROUND, 0.55F, 1.3F);
                    enter(Phase.REST);
                }
            }
        }
    }

    private void thrust(LivingEntity target) {
        Vec3 direction = start.direction();
        double step = Math.min(travel, age * 1.15);
        Vec3 next = start.center().add(direction.scale(step));
        Vec3 tip = position().add(next).add(direction.scale(BladePose.TIP));
        Vec3 from = position().add(blade.center());
        if (!clearPath(from, tip)) {
            enter(Phase.RECALL);
            return;
        }
        blade = new BladePose(next, start.yaw(), start.tilt());
        AABB hit = target.getBoundingBox().inflate(0.15);
        if (hit.contains(from) || hit.clip(from, tip).isPresent()) {
            doHurtTarget(target);
            enter(Phase.RECALL);
        } else if (step >= travel) {
            enter(Phase.RECALL);
        }
    }

    private float ease(int ticks) {
        float t = Math.min(1.0F, age / (float) ticks);
        return t * t * (3 - 2 * t);
    }

    private void enter(Phase next) {
        phase = next;
        age = 0;
        start = blade;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 仅给穗带增加轻摆，剑身的出鞘和突刺仍完全由服务端同步的位姿驱动。
        controllers.add(DefaultAnimations.genericIdleController(this));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
