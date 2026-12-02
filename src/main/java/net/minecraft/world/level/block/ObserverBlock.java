package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

public class ObserverBlock extends DirectionalBlock {
   public static final MapCodec<ObserverBlock> CODEC = simpleCodec(ObserverBlock::new);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   @Override
   protected BlockState updateShape(
      BlockState arg0_m10406cbbf4c71e21,
      LevelReader arg1_m10406cbbf4c71e21,
      ScheduledTickAccess arg2_m10406cbbf4c71e21,
      BlockPos arg3_m10406cbbf4c71e21,
      Direction arg4_m10406cbbf4c71e21,
      BlockPos arg5_m10406cbbf4c71e21,
      BlockState arg6_m10406cbbf4c71e21,
      RandomSource arg7_m10406cbbf4c71e21
   ) {
      if (arg0_m10406cbbf4c71e21.getValue(FACING) == arg4_m10406cbbf4c71e21 && !arg0_m10406cbbf4c71e21.getValue(POWERED)) {
         this.startSignal(arg1_m10406cbbf4c71e21, arg2_m10406cbbf4c71e21, arg3_m10406cbbf4c71e21);
      }

      return super.updateShape(
         arg0_m10406cbbf4c71e21,
         arg1_m10406cbbf4c71e21,
         arg2_m10406cbbf4c71e21,
         arg3_m10406cbbf4c71e21,
         arg4_m10406cbbf4c71e21,
         arg5_m10406cbbf4c71e21,
         arg6_m10406cbbf4c71e21,
         arg7_m10406cbbf4c71e21
      );
   }

   private void startSignal(LevelReader arg0_mae16aaeb4cabfe12, ScheduledTickAccess arg1_mae16aaeb4cabfe12, BlockPos arg2_mae16aaeb4cabfe12) {
      if (!arg0_mae16aaeb4cabfe12.isClientSide() && !arg1_mae16aaeb4cabfe12.getBlockTicks().hasScheduledTick(arg2_mae16aaeb4cabfe12, this)) {
         arg1_mae16aaeb4cabfe12.scheduleTick(arg2_mae16aaeb4cabfe12, this, 2);
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_md65475fc21df0409, Mirror arg1_md65475fc21df0409) {
      return arg0_md65475fc21df0409.rotate(arg1_md65475fc21df0409.getRotation(arg0_md65475fc21df0409.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m07fe17bcf98ca426) {
      arg0_m07fe17bcf98ca426.add(FACING, POWERED);
   }

   public ObserverBlock(BlockBehaviour.Properties arg0_m19951f8a04452e9b) {
      super(arg0_m19951f8a04452e9b);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(POWERED, false));
   }

   @Override
   protected int getSignal(
      BlockState arg0_m7086f8280c509334, BlockGetter arg1_m7086f8280c509334, BlockPos arg2_m7086f8280c509334, Direction arg3_m7086f8280c509334
   ) {
      return arg0_m7086f8280c509334.getValue(POWERED) && arg0_m7086f8280c509334.getValue(FACING) == arg3_m7086f8280c509334 ? 15 : 0;
   }

   @Override
   protected void onPlace(
      BlockState arg0_mff5b73a4382a6833,
      Level arg1_mff5b73a4382a6833,
      BlockPos arg2_mff5b73a4382a6833,
      BlockState arg3_mff5b73a4382a6833,
      boolean arg4_mff5b73a4382a6833
   ) {
      if (!arg0_mff5b73a4382a6833.is(arg3_mff5b73a4382a6833.getBlock())
         && !arg1_mff5b73a4382a6833.isClientSide()
         && arg0_mff5b73a4382a6833.getValue(POWERED)
         && !arg1_mff5b73a4382a6833.getBlockTicks().hasScheduledTick(arg2_mff5b73a4382a6833, this)) {
         BlockState local6_1_mff5b73a4382a6833 = arg0_mff5b73a4382a6833.setValue(POWERED, false);
         arg1_mff5b73a4382a6833.setBlock(arg2_mff5b73a4382a6833, local6_1_mff5b73a4382a6833, 18);
         this.updateNeighborsInFront(arg1_mff5b73a4382a6833, arg2_mff5b73a4382a6833, local6_1_mff5b73a4382a6833);
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m5b547f5ce8bb194b) {
      return this.defaultBlockState().setValue(FACING, arg0_m5b547f5ce8bb194b.getNearestLookingDirection().getOpposite().getOpposite());
   }

   @Override
   protected void tick(
      BlockState arg0_m78aedf5a25d28703, ServerLevel arg1_m78aedf5a25d28703, BlockPos arg2_m78aedf5a25d28703, RandomSource arg3_m78aedf5a25d28703
   ) {
      if (arg0_m78aedf5a25d28703.getValue(POWERED)) {
         arg1_m78aedf5a25d28703.setBlock(arg2_m78aedf5a25d28703, arg0_m78aedf5a25d28703.setValue(POWERED, false), 2);
      } else {
         arg1_m78aedf5a25d28703.setBlock(arg2_m78aedf5a25d28703, arg0_m78aedf5a25d28703.setValue(POWERED, true), 2);
         arg1_m78aedf5a25d28703.scheduleTick(arg2_m78aedf5a25d28703, this, 2);
      }

      this.updateNeighborsInFront(arg1_m78aedf5a25d28703, arg2_m78aedf5a25d28703, arg0_m78aedf5a25d28703);
   }

   @Override
   protected void onRemove(
      BlockState arg0_mc24699c78c47122b,
      Level arg1_mc24699c78c47122b,
      BlockPos arg2_mc24699c78c47122b,
      BlockState arg3_mc24699c78c47122b,
      boolean arg4_mc24699c78c47122b
   ) {
      if (!arg0_mc24699c78c47122b.is(arg3_mc24699c78c47122b.getBlock())
         && !arg1_mc24699c78c47122b.isClientSide
         && arg0_mc24699c78c47122b.getValue(POWERED)
         && arg1_mc24699c78c47122b.getBlockTicks().hasScheduledTick(arg2_mc24699c78c47122b, this)) {
         this.updateNeighborsInFront(arg1_mc24699c78c47122b, arg2_mc24699c78c47122b, arg0_mc24699c78c47122b.setValue(POWERED, false));
      }
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_mcbe1294d9e4bd7f0) {
      return true;
   }

   @Override
   protected BlockState rotate(BlockState arg0_ma6186a9c7d168946, Rotation arg1_ma6186a9c7d168946) {
      return arg0_ma6186a9c7d168946.setValue(FACING, arg1_ma6186a9c7d168946.rotate(arg0_ma6186a9c7d168946.getValue(FACING)));
   }

   @Override
   public MapCodec<ObserverBlock> codec() {
      return CODEC;
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_md18b7604fcf754f0, BlockGetter arg1_md18b7604fcf754f0, BlockPos arg2_md18b7604fcf754f0, Direction arg3_md18b7604fcf754f0
   ) {
      return arg0_md18b7604fcf754f0.getSignal(arg1_md18b7604fcf754f0, arg2_md18b7604fcf754f0, arg3_md18b7604fcf754f0);
   }

   protected void updateNeighborsInFront(Level arg0_m280d5f1b34bc9c4a, BlockPos arg1_m280d5f1b34bc9c4a, BlockState arg2_m280d5f1b34bc9c4a) {
      Direction local4_1_m280d5f1b34bc9c4a = arg2_m280d5f1b34bc9c4a.getValue(FACING);
      BlockPos local5_2_m280d5f1b34bc9c4a = arg1_m280d5f1b34bc9c4a.relative(local4_1_m280d5f1b34bc9c4a.getOpposite());
      Orientation local6_3_m280d5f1b34bc9c4a = ExperimentalRedstoneUtils.initialOrientation(
         arg0_m280d5f1b34bc9c4a, local4_1_m280d5f1b34bc9c4a.getOpposite(), null
      );
      arg0_m280d5f1b34bc9c4a.neighborChanged(local5_2_m280d5f1b34bc9c4a, this, local6_3_m280d5f1b34bc9c4a);
      arg0_m280d5f1b34bc9c4a.updateNeighborsAtExceptFromFacing(local5_2_m280d5f1b34bc9c4a, this, local4_1_m280d5f1b34bc9c4a, local6_3_m280d5f1b34bc9c4a);
   }
}
