package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;

public abstract class DiodeBlock extends HorizontalDirectionalBlock {
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   protected int getInputSignal(Level arg0_ma99c5476ed7fea74, BlockPos arg1_ma99c5476ed7fea74, BlockState arg2_ma99c5476ed7fea74) {
      Direction local4_1_ma99c5476ed7fea74 = arg2_ma99c5476ed7fea74.getValue(FACING);
      BlockPos local5_2_ma99c5476ed7fea74 = arg1_ma99c5476ed7fea74.relative(local4_1_ma99c5476ed7fea74);
      int local6_3_ma99c5476ed7fea74 = arg0_ma99c5476ed7fea74.getSignal(local5_2_ma99c5476ed7fea74, local4_1_ma99c5476ed7fea74);
      if (local6_3_ma99c5476ed7fea74 >= 15) {
         return local6_3_ma99c5476ed7fea74;
      }

      BlockState local7_5_ma99c5476ed7fea74 = arg0_ma99c5476ed7fea74.getBlockState(local5_2_ma99c5476ed7fea74);
      return Math.max(
         local6_3_ma99c5476ed7fea74, local7_5_ma99c5476ed7fea74.is(Blocks.REDSTONE_WIRE) ? local7_5_ma99c5476ed7fea74.getValue(RedStoneWireBlock.POWER) : 0
      );
   }

   public boolean shouldPrioritize(BlockGetter arg0_m15d6c2d1463b8f09, BlockPos arg1_m15d6c2d1463b8f09, BlockState arg2_m15d6c2d1463b8f09) {
      Direction local4_1_m15d6c2d1463b8f09 = arg2_m15d6c2d1463b8f09.getValue(FACING).getOpposite();
      BlockState local5_2_m15d6c2d1463b8f09 = arg0_m15d6c2d1463b8f09.getBlockState(arg1_m15d6c2d1463b8f09.relative(local4_1_m15d6c2d1463b8f09));
      return isDiode(local5_2_m15d6c2d1463b8f09) && local5_2_m15d6c2d1463b8f09.getValue(FACING) != local4_1_m15d6c2d1463b8f09;
   }

   protected void updateNeighborsInFront(Level arg0_m4ac689c740a3ca2d, BlockPos arg1_m4ac689c740a3ca2d, BlockState arg2_m4ac689c740a3ca2d) {
      Direction local4_1_m4ac689c740a3ca2d = arg2_m4ac689c740a3ca2d.getValue(FACING);
      BlockPos local5_2_m4ac689c740a3ca2d = arg1_m4ac689c740a3ca2d.relative(local4_1_m4ac689c740a3ca2d.getOpposite());
      Orientation local6_3_m4ac689c740a3ca2d = ExperimentalRedstoneUtils.initialOrientation(
         arg0_m4ac689c740a3ca2d, local4_1_m4ac689c740a3ca2d.getOpposite(), Direction.UP
      );
      arg0_m4ac689c740a3ca2d.neighborChanged(local5_2_m4ac689c740a3ca2d, this, local6_3_m4ac689c740a3ca2d);
      arg0_m4ac689c740a3ca2d.updateNeighborsAtExceptFromFacing(local5_2_m4ac689c740a3ca2d, this, local4_1_m4ac689c740a3ca2d, local6_3_m4ac689c740a3ca2d);
   }

   protected boolean sideInputDiodesOnly() {
      return false;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m100d98f76bd38375,
      Level arg1_m100d98f76bd38375,
      BlockPos arg2_m100d98f76bd38375,
      BlockState arg3_m100d98f76bd38375,
      boolean arg4_m100d98f76bd38375
   ) {
      this.updateNeighborsInFront(arg1_m100d98f76bd38375, arg2_m100d98f76bd38375, arg0_m100d98f76bd38375);
   }

   @Override
   protected int getSignal(
      BlockState arg0_ma1118ed729463f97, BlockGetter arg1_ma1118ed729463f97, BlockPos arg2_ma1118ed729463f97, Direction arg3_ma1118ed729463f97
   ) {
      if (!arg0_ma1118ed729463f97.getValue(POWERED)) {
         return 0;
      } else {
         return arg0_ma1118ed729463f97.getValue(FACING) == arg3_ma1118ed729463f97
            ? this.getOutputSignal(arg1_ma1118ed729463f97, arg2_ma1118ed729463f97, arg0_ma1118ed729463f97)
            : 0;
      }
   }

   protected boolean shouldTurnOn(Level arg0_m9bff3d9d5a125968, BlockPos arg1_m9bff3d9d5a125968, BlockState arg2_m9bff3d9d5a125968) {
      return this.getInputSignal(arg0_m9bff3d9d5a125968, arg1_m9bff3d9d5a125968, arg2_m9bff3d9d5a125968) > 0;
   }

   public static boolean isDiode(BlockState arg0_m89c254d4403d35b3) {
      return arg0_m89c254d4403d35b3.getBlock() instanceof DiodeBlock;
   }

   @Override
   protected void tick(
      BlockState arg0_mc507384749eddaba, ServerLevel arg1_mc507384749eddaba, BlockPos arg2_mc507384749eddaba, RandomSource arg3_mc507384749eddaba
   ) {
      if (!this.isLocked(arg1_mc507384749eddaba, arg2_mc507384749eddaba, arg0_mc507384749eddaba)) {
         boolean local5_1_mc507384749eddaba = arg0_mc507384749eddaba.getValue(POWERED);
         boolean local6_2_mc507384749eddaba = this.shouldTurnOn(arg1_mc507384749eddaba, arg2_mc507384749eddaba, arg0_mc507384749eddaba);
         if (local5_1_mc507384749eddaba && !local6_2_mc507384749eddaba) {
            arg1_mc507384749eddaba.setBlock(arg2_mc507384749eddaba, arg0_mc507384749eddaba.setValue(POWERED, false), 2);
         } else if (!local5_1_mc507384749eddaba) {
            arg1_mc507384749eddaba.setBlock(arg2_mc507384749eddaba, arg0_mc507384749eddaba.setValue(POWERED, true), 2);
            if (!local6_2_mc507384749eddaba) {
               arg1_mc507384749eddaba.scheduleTick(arg2_mc507384749eddaba, this, this.getDelay(arg0_mc507384749eddaba), TickPriority.VERY_HIGH);
            }
         }
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mc6416cbbef6853dd, LevelReader arg1_mc6416cbbef6853dd, BlockPos arg2_mc6416cbbef6853dd) {
      BlockPos local4_1_mc6416cbbef6853dd = arg2_mc6416cbbef6853dd.below();
      return this.canSurviveOn(arg1_mc6416cbbef6853dd, local4_1_mc6416cbbef6853dd, arg1_mc6416cbbef6853dd.getBlockState(local4_1_mc6416cbbef6853dd));
   }

   protected int getAlternateSignal(SignalGetter arg0_mc218bf9bd46da330, BlockPos arg1_mc218bf9bd46da330, BlockState arg2_mc218bf9bd46da330) {
      Direction local4_1_mc218bf9bd46da330 = arg2_mc218bf9bd46da330.getValue(FACING);
      Direction local5_2_mc218bf9bd46da330 = local4_1_mc218bf9bd46da330.getClockWise();
      Direction local6_3_mc218bf9bd46da330 = local4_1_mc218bf9bd46da330.getCounterClockWise();
      boolean local7_4_mc218bf9bd46da330 = this.sideInputDiodesOnly();
      return Math.max(
         arg0_mc218bf9bd46da330.getControlInputSignal(
            arg1_mc218bf9bd46da330.relative(local5_2_mc218bf9bd46da330), local5_2_mc218bf9bd46da330, local7_4_mc218bf9bd46da330
         ),
         arg0_mc218bf9bd46da330.getControlInputSignal(
            arg1_mc218bf9bd46da330.relative(local6_3_mc218bf9bd46da330), local6_3_mc218bf9bd46da330, local7_4_mc218bf9bd46da330
         )
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m68d3b40e42fdfc6a, BlockGetter arg1_m68d3b40e42fdfc6a, BlockPos arg2_m68d3b40e42fdfc6a, CollisionContext arg3_m68d3b40e42fdfc6a
   ) {
      return SHAPE;
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_mbf8282e61eba7422, BlockGetter arg1_mbf8282e61eba7422, BlockPos arg2_mbf8282e61eba7422, Direction arg3_mbf8282e61eba7422
   ) {
      return arg0_mbf8282e61eba7422.getSignal(arg1_mbf8282e61eba7422, arg2_mbf8282e61eba7422, arg3_mbf8282e61eba7422);
   }

   protected abstract int getDelay(BlockState var1);

   @Override
   protected void onRemove(
      BlockState arg0_m635e70dc1eef8183,
      Level arg1_m635e70dc1eef8183,
      BlockPos arg2_m635e70dc1eef8183,
      BlockState arg3_m635e70dc1eef8183,
      boolean arg4_m635e70dc1eef8183
   ) {
      if (!arg4_m635e70dc1eef8183 && !arg0_m635e70dc1eef8183.is(arg3_m635e70dc1eef8183.getBlock())) {
         super.onRemove(arg0_m635e70dc1eef8183, arg1_m635e70dc1eef8183, arg2_m635e70dc1eef8183, arg3_m635e70dc1eef8183, arg4_m635e70dc1eef8183);
         this.updateNeighborsInFront(arg1_m635e70dc1eef8183, arg2_m635e70dc1eef8183, arg0_m635e70dc1eef8183);
      }
   }

   protected DiodeBlock(BlockBehaviour.Properties arg0_m656bffe3c26168e7) {
      super(arg0_m656bffe3c26168e7);
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_mee28eda7f737e5c4,
      Level arg1_mee28eda7f737e5c4,
      BlockPos arg2_mee28eda7f737e5c4,
      Block arg3_mee28eda7f737e5c4,
      @Nullable Orientation arg4_mee28eda7f737e5c4,
      boolean arg5_mee28eda7f737e5c4
   ) {
      if (arg0_mee28eda7f737e5c4.canSurvive(arg1_mee28eda7f737e5c4, arg2_mee28eda7f737e5c4)) {
         this.checkTickOnNeighbor(arg1_mee28eda7f737e5c4, arg2_mee28eda7f737e5c4, arg0_mee28eda7f737e5c4);
      } else {
         BlockEntity local7_4_mee28eda7f737e5c4 = arg0_mee28eda7f737e5c4.hasBlockEntity()
            ? arg1_mee28eda7f737e5c4.getBlockEntity(arg2_mee28eda7f737e5c4)
            : null;
         dropResources(arg0_mee28eda7f737e5c4, arg1_mee28eda7f737e5c4, arg2_mee28eda7f737e5c4, local7_4_mee28eda7f737e5c4);
         arg1_mee28eda7f737e5c4.removeBlock(arg2_mee28eda7f737e5c4, false);

         for (Direction local11_6_mee28eda7f737e5c4 : Direction.values()) {
            arg1_mee28eda7f737e5c4.updateNeighborsAt(arg2_mee28eda7f737e5c4.relative(local11_6_mee28eda7f737e5c4), this);
         }
      }
   }

   @Override
   protected abstract MapCodec<? extends DiodeBlock> codec();

   @Override
   public void setPlacedBy(
      Level arg0_m99b71c2a5862932b,
      BlockPos arg1_m99b71c2a5862932b,
      BlockState arg2_m99b71c2a5862932b,
      LivingEntity arg3_m99b71c2a5862932b,
      ItemStack arg4_m99b71c2a5862932b
   ) {
      if (this.shouldTurnOn(arg0_m99b71c2a5862932b, arg1_m99b71c2a5862932b, arg2_m99b71c2a5862932b)) {
         arg0_m99b71c2a5862932b.scheduleTick(arg1_m99b71c2a5862932b, this, 1);
      }
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_me839fcac4a032dae) {
      return true;
   }

   protected int getOutputSignal(BlockGetter arg0_m28f24c8714ef3f9b, BlockPos arg1_m28f24c8714ef3f9b, BlockState arg2_m28f24c8714ef3f9b) {
      return 15;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_me13f15051f620045) {
      return this.defaultBlockState().setValue(FACING, arg0_me13f15051f620045.getHorizontalDirection().getOpposite());
   }

   public boolean isLocked(LevelReader arg0_m54349194cf2becfa, BlockPos arg1_m54349194cf2becfa, BlockState arg2_m54349194cf2becfa) {
      return false;
   }

   protected boolean canSurviveOn(LevelReader arg0_mf056ebaa6c73f5d3, BlockPos arg1_mf056ebaa6c73f5d3, BlockState arg2_mf056ebaa6c73f5d3) {
      return arg2_mf056ebaa6c73f5d3.isFaceSturdy(arg0_mf056ebaa6c73f5d3, arg1_mf056ebaa6c73f5d3, Direction.UP, SupportType.RIGID);
   }

   protected void checkTickOnNeighbor(Level arg0_m9557ed9ad92d6cda, BlockPos arg1_m9557ed9ad92d6cda, BlockState arg2_m9557ed9ad92d6cda) {
      if (!this.isLocked(arg0_m9557ed9ad92d6cda, arg1_m9557ed9ad92d6cda, arg2_m9557ed9ad92d6cda)) {
         boolean local4_1_m9557ed9ad92d6cda = arg2_m9557ed9ad92d6cda.getValue(POWERED);
         boolean local5_2_m9557ed9ad92d6cda = this.shouldTurnOn(arg0_m9557ed9ad92d6cda, arg1_m9557ed9ad92d6cda, arg2_m9557ed9ad92d6cda);
         if (local4_1_m9557ed9ad92d6cda != local5_2_m9557ed9ad92d6cda && !arg0_m9557ed9ad92d6cda.getBlockTicks().willTickThisTick(arg1_m9557ed9ad92d6cda, this)
            )
          {
            TickPriority local6_3_m9557ed9ad92d6cda = TickPriority.HIGH;
            if (this.shouldPrioritize(arg0_m9557ed9ad92d6cda, arg1_m9557ed9ad92d6cda, arg2_m9557ed9ad92d6cda)) {
               local6_3_m9557ed9ad92d6cda = TickPriority.EXTREMELY_HIGH;
            } else if (local4_1_m9557ed9ad92d6cda) {
               local6_3_m9557ed9ad92d6cda = TickPriority.VERY_HIGH;
            }

            arg0_m9557ed9ad92d6cda.scheduleTick(arg1_m9557ed9ad92d6cda, this, this.getDelay(arg2_m9557ed9ad92d6cda), local6_3_m9557ed9ad92d6cda);
         }
      }
   }
}
