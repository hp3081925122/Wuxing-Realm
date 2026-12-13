package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class IronThornBlock extends MetalPlantBlock {
    public static final MapCodec<IronThornBlock> CODEC = simpleCodec(IronThornBlock::new);

    public IronThornBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MetalPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity && entity.getType() != EntityType.GOAT) {
            entity.makeStuckInBlock(state, new Vec3(0.9, 0.85, 0.9));
            if (!level.isClientSide && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())) {
                double dx = Math.abs(entity.getX() - entity.xOld);
                double dz = Math.abs(entity.getZ() - entity.zOld);
                if (dx >= 0.003F || dz >= 0.003F) {
                    entity.hurt(level.damageSources().cactus(), 1.0F);
                }
            }
        }
    }
}
