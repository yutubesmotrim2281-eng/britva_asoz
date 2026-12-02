package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChainBlock extends RotatedPillarBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<ChainBlock> CODEC = simpleCodec(ChainBlock::new);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final float AABB_MIN = 6.5F;
   protected static final float AABB_MAX = 9.5F;
   protected static final VoxelShape Y_AXIS_AABB = Block.box(6.5, 0.0, 6.5, 9.5, 16.0, 9.5);
   protected static final VoxelShape Z_AXIS_AABB = Block.box(6.5, 6.5, 0.0, 9.5, 9.5, 16.0);
   protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 6.5, 6.5, 16.0, 9.5, 9.5);

   @Override
   public MapCodec<ChainBlock> codec() {
      return CODEC;
   }

   public ChainBlock(BlockBehaviour.Properties arg0_m55b0198b73ba9196) {
      super(arg0_m55b0198b73ba9196);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(AXIS, Direction.Axis.Y));
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m475f092d23c8154e, PathComputationType arg1_m475f092d23c8154e) {
      return false;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m4d0a7d23fc22df12, BlockGetter arg1_m4d0a7d23fc22df12, BlockPos arg2_m4d0a7d23fc22df12, CollisionContext arg3_m4d0a7d23fc22df12
   ) {
      switch ((Direction.Axis)arg0_m4d0a7d23fc22df12.getValue(AXIS)) {
         case X:
         default:
            return X_AXIS_AABB;
         case Z:
            return Z_AXIS_AABB;
         case Y:
            return Y_AXIS_AABB;
      }
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m75a7e955c9e9b967) {
      return arg0_m75a7e955c9e9b967.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m75a7e955c9e9b967);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m15b0a6b144e08134,
      LevelReader arg1_m15b0a6b144e08134,
      ScheduledTickAccess arg2_m15b0a6b144e08134,
      BlockPos arg3_m15b0a6b144e08134,
      Direction arg4_m15b0a6b144e08134,
      BlockPos arg5_m15b0a6b144e08134,
      BlockState arg6_m15b0a6b144e08134,
      RandomSource arg7_m15b0a6b144e08134
   ) {
      if (arg0_m15b0a6b144e08134.getValue(WATERLOGGED)) {
         arg2_m15b0a6b144e08134.scheduleTick(arg3_m15b0a6b144e08134, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m15b0a6b144e08134));
      }

      return super.updateShape(
         arg0_m15b0a6b144e08134,
         arg1_m15b0a6b144e08134,
         arg2_m15b0a6b144e08134,
         arg3_m15b0a6b144e08134,
         arg4_m15b0a6b144e08134,
         arg5_m15b0a6b144e08134,
         arg6_m15b0a6b144e08134,
         arg7_m15b0a6b144e08134
      );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m2ebc993195acb446) {
      FluidState local2_1_m2ebc993195acb446 = arg0_m2ebc993195acb446.getLevel().getFluidState(arg0_m2ebc993195acb446.getClickedPos());
      boolean local3_4_m2ebc993195acb446 = local2_1_m2ebc993195acb446.getType() == Fluids.WATER;
      return super.getStateForPlacement(arg0_m2ebc993195acb446).setValue(WATERLOGGED, local3_4_m2ebc993195acb446);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc40241b6189c0fb3) {
      arg0_mc40241b6189c0fb3.add(WATERLOGGED).add(AXIS);
   }
}
