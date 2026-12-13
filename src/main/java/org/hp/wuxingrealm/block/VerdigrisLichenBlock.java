package org.hp.wuxingrealm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VerdigrisLichenBlock extends Block {
    public static final MapCodec<VerdigrisLichenBlock> CODEC = simpleCodec(VerdigrisLichenBlock::new);
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    private static final VoxelShape FLOOR_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.5, 16.0);
    private static final VoxelShape CEILING_SHAPE = Block.box(0.0, 14.5, 0.0, 16.0, 16.0, 16.0);

    public VerdigrisLichenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HANGING, false));
    }

    @Override
    protected MapCodec<? extends VerdigrisLichenBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        if (face == Direction.DOWN) {
            BlockState hang = defaultBlockState().setValue(HANGING, true);
            if (hang.canSurvive(level, pos)) {
                return hang;
            }
        } else if (face == Direction.UP) {
            BlockState floor = defaultBlockState().setValue(HANGING, false);
            if (floor.canSurvive(level, pos)) {
                return floor;
            }
        }
        for (boolean h : new boolean[]{false, true}) {
            BlockState candidate = defaultBlockState().setValue(HANGING, h);
            if (candidate.canSurvive(level, pos)) {
                return candidate;
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HANGING)) {
            BlockPos above = pos.above();
            BlockState support = level.getBlockState(above);
            return Block.isFaceFull(support.getBlockSupportShape(level, above), Direction.DOWN);
        }
        BlockPos below = pos.below();
        BlockState support = level.getBlockState(below);
        return Block.isFaceFull(support.getBlockSupportShape(level, below), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        Direction needed = state.getValue(HANGING) ? Direction.UP : Direction.DOWN;
        if (facing == needed && !canSurvive(state, level, currentPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? CEILING_SHAPE : FLOOR_SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING);
    }
}
