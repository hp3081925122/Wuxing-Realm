package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FireGeyserBlock extends Block {
    public static final MapCodec<FireGeyserBlock> CODEC = simpleCodec(FireGeyserBlock::new);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 7);

    public FireGeyserBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected MapCodec<? extends FireGeyserBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, 40 + level.random.nextInt(80));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 10 + random.nextInt(50));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(STAGE);
        if (stage == 0) {
            if (openHeight(level, pos) < 1) {
                level.scheduleTick(pos, this, 120 + random.nextInt(80));
                return;
            }
            level.setBlock(pos, state.setValue(STAGE, 1), 3);
            level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.7F, 0.6F + random.nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 6, 0.18, 0.15, 0.18, 0.03);
            level.scheduleTick(pos, this, 26);
        } else if (stage == 1) {
            level.setBlock(pos, state.setValue(STAGE, 2), 3);
            level.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.9F, 0.65F + random.nextFloat() * 0.15F);
            eruptColumn(level, pos, random);
            level.scheduleTick(pos, this, 5);
        } else if (stage < 7) {
            level.setBlock(pos, state.setValue(STAGE, stage + 1), 3);
            eruptColumn(level, pos, random);
            level.scheduleTick(pos, this, 5);
        } else {
            eruptColumn(level, pos, random);
            level.setBlock(pos, state.setValue(STAGE, 0), 3);
            level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.35F, 0.75F + random.nextFloat() * 0.2F);
            level.scheduleTick(pos, this, 90 + random.nextInt(70));
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && state.getValue(STAGE) >= 2) {
            launchEntity(level, entity);
        }
        super.stepOn(level, pos, state, entity);
    }

    private static int openHeight(Level level, BlockPos pos) {
        int h = 0;
        for (int dy = 1; dy <= 9; dy++) {
            BlockPos check = pos.above(dy);
            if (level.getBlockState(check).isCollisionShapeFullBlock(level, check)) {
                break;
            }
            h = dy;
        }
        return h;
    }

    private static void eruptColumn(ServerLevel level, BlockPos pos, RandomSource random) {
        int maxH = openHeight(level, pos);
        if (maxH < 1) {
            return;
        }
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        for (int dy = 1; dy <= maxH; dy++) {
            level.sendParticles(ParticleTypes.FLAME, cx, pos.getY() + dy + 0.1, cz, 3, 0.18, 0.35, 0.18, 0.04);
        }
        level.sendParticles(ParticleTypes.LAVA, cx, pos.getY() + 1.1, cz, 2, 0.15, 0.2, 0.15, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, pos.getY() + maxH + 0.2, cz, 3, 0.25, 0.25, 0.25, 0.03);
        AABB plume = new AABB(pos.getX() - 0.3, pos.getY() + 0.9, pos.getZ() - 0.3,
                pos.getX() + 1.3, pos.getY() + maxH + 0.8, pos.getZ() + 1.3);
        List<Entity> entities = level.getEntities((Entity) null, plume, Entity::isAlive);
        for (Entity entity : entities) {
            if (!entity.isSpectator()) {
                launchEntity(level, entity);
            }
        }
    }

    private static void launchEntity(Level level, Entity entity) {
        Vec3 motion = entity.getDeltaMovement();
        double targetY = Math.min(1.34, Math.max(motion.y + 0.52, 1.18));
        entity.setDeltaMovement(motion.x * 0.92, targetY, motion.z * 0.92);
        entity.hurtMarked = true;
        entity.resetFallDistance();
        if (entity instanceof LivingEntity living
                && !living.fireImmune()
                && !living.hasEffect(MobEffects.FIRE_RESISTANCE)
                && living.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            living.hurt(level.damageSources().hotFloor(), 1.5F);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(STAGE);
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        if (stage == 0) {
            if (random.nextInt(4) == 0 && level.isEmptyBlock(pos.above())) {
                level.addParticle(ParticleTypes.SMOKE,
                        cx + (random.nextDouble() - 0.5) * 0.3,
                        pos.getY() + 1.05,
                        cz + (random.nextDouble() - 0.5) * 0.3,
                        0.0, 0.03, 0.0);
            }
        } else if (stage == 1) {
            if (level.isEmptyBlock(pos.above())) {
                for (int i = 0; i < 2; i++) {
                    level.addParticle(ParticleTypes.LARGE_SMOKE,
                            cx + (random.nextDouble() - 0.5) * 0.4,
                            pos.getY() + 1.05,
                            cz + (random.nextDouble() - 0.5) * 0.4,
                            0.0, 0.08 + random.nextDouble() * 0.05, 0.0);
                }
                level.addParticle(ParticleTypes.FLAME,
                        cx + (random.nextDouble() - 0.5) * 0.3,
                        pos.getY() + 1.05,
                        cz + (random.nextDouble() - 0.5) * 0.3,
                        0.0, 0.12, 0.0);
            }
        } else {
            int maxH = openHeight(level, pos);
            if (maxH >= 1) {
                for (int i = 0; i < 5; i++) {
                    level.addParticle(ParticleTypes.FLAME,
                            cx + (random.nextDouble() - 0.5) * 0.45,
                            pos.getY() + 1.05 + random.nextDouble() * Math.min(3.0, maxH),
                            cz + (random.nextDouble() - 0.5) * 0.45,
                            (random.nextDouble() - 0.5) * 0.03,
                            0.38 + random.nextDouble() * 0.24,
                            (random.nextDouble() - 0.5) * 0.03);
                }
                if (random.nextBoolean()) {
                    level.addParticle(ParticleTypes.LAVA, cx, pos.getY() + 1.1, cz, 0.0, 0.25, 0.0);
                }
            }
        }
    }
}
