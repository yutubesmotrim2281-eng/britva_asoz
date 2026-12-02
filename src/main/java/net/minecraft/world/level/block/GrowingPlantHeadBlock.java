package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantHeadBlock extends GrowingPlantBlock implements BonemealableBlock {
   public static final IntegerProperty AGE = BlockStateProperties.AGE_25;
   public static final int MAX_AGE = 25;
   private final double growPerTickProbability;

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m10e3d0d2d21b7cf9, BlockPos arg1_m10e3d0d2d21b7cf9, BlockState arg2_m10e3d0d2d21b7cf9) {
      return this.canGrowInto(arg0_m10e3d0d2d21b7cf9.getBlockState(arg1_m10e3d0d2d21b7cf9.relative(this.growthDirection)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mbe976f807080d75c) {
      arg0_mbe976f807080d75c.add(AGE);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mdff6d347ac4474c8, RandomSource arg1_mdff6d347ac4474c8, BlockPos arg2_mdff6d347ac4474c8, BlockState arg3_mdff6d347ac4474c8
   ) {
      return true;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mac9ec811c851012f,
      LevelReader arg1_mac9ec811c851012f,
      ScheduledTickAccess arg2_mac9ec811c851012f,
      BlockPos arg3_mac9ec811c851012f,
      Direction arg4_mac9ec811c851012f,
      BlockPos arg5_mac9ec811c851012f,
      BlockState arg6_mac9ec811c851012f,
      RandomSource arg7_mac9ec811c851012f
   ) {
      if (arg4_mac9ec811c851012f == this.growthDirection.getOpposite() && !arg0_mac9ec811c851012f.canSurvive(arg1_mac9ec811c851012f, arg3_mac9ec811c851012f)) {
         arg2_mac9ec811c851012f.scheduleTick(arg3_mac9ec811c851012f, this, 1);
      }

      if (arg4_mac9ec811c851012f != this.growthDirection || !arg6_mac9ec811c851012f.is(this) && !arg6_mac9ec811c851012f.is(this.getBodyBlock())) {
         if (this.scheduleFluidTicks) {
            arg2_mac9ec811c851012f.scheduleTick(arg3_mac9ec811c851012f, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mac9ec811c851012f));
         }

         return super.updateShape(
            arg0_mac9ec811c851012f,
            arg1_mac9ec811c851012f,
            arg2_mac9ec811c851012f,
            arg3_mac9ec811c851012f,
            arg4_mac9ec811c851012f,
            arg5_mac9ec811c851012f,
            arg6_mac9ec811c851012f,
            arg7_mac9ec811c851012f
         );
      } else {
         return this.updateBodyAfterConvertedFromHead(arg0_mac9ec811c851012f, this.getBodyBlock().defaultBlockState());
      }
   }

   @Override
   protected abstract MapCodec<? extends GrowingPlantHeadBlock> codec();

   protected BlockState getGrowIntoState(BlockState arg0_mc4e65a81c32c26b0, RandomSource arg1_mc4e65a81c32c26b0) {
      return arg0_mc4e65a81c32c26b0.cycle(AGE);
   }

   protected abstract int getBlocksToGrowWhenBonemealed(RandomSource var1);

   public BlockState getMaxAgeState(BlockState arg0_mdd1d88a633bcc264) {
      return arg0_mdd1d88a633bcc264.setValue(AGE, 25);
   }

   @Override
   protected void randomTick(
      BlockState arg0_mb5e9fb0032271c84, ServerLevel arg1_mb5e9fb0032271c84, BlockPos arg2_mb5e9fb0032271c84, RandomSource arg3_mb5e9fb0032271c84
   ) {
      if (arg0_mb5e9fb0032271c84.getValue(AGE) < 25 && arg3_mb5e9fb0032271c84.nextDouble() < this.growPerTickProbability) {
         BlockPos local5_1_mb5e9fb0032271c84 = arg2_mb5e9fb0032271c84.relative(this.growthDirection);
         if (this.canGrowInto(arg1_mb5e9fb0032271c84.getBlockState(local5_1_mb5e9fb0032271c84))) {
            arg1_mb5e9fb0032271c84.setBlockAndUpdate(local5_1_mb5e9fb0032271c84, this.getGrowIntoState(arg0_mb5e9fb0032271c84, arg1_mb5e9fb0032271c84.random));
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(RandomSource arg0_m0349a8cc7dece9b5) {
      return this.defaultBlockState().setValue(AGE, arg0_m0349a8cc7dece9b5.nextInt(25));
   }

   protected abstract boolean canGrowInto(BlockState var1);

   public boolean isMaxAge(BlockState arg0_mdd2b96596967dcda) {
      return arg0_mdd2b96596967dcda.getValue(AGE) == 25;
   }

   protected GrowingPlantHeadBlock(
      BlockBehaviour.Properties arg0_maff4566477bf460c,
      Direction arg1_maff4566477bf460c,
      VoxelShape arg2_maff4566477bf460c,
      boolean arg3_maff4566477bf460c,
      double arg4_maff4566477bf460c
   ) {
      super(arg0_maff4566477bf460c, arg1_maff4566477bf460c, arg2_maff4566477bf460c, arg3_maff4566477bf460c);
      this.growPerTickProbability = arg4_maff4566477bf460c;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_m6c69d1ecfb95cb55) {
      return arg0_m6c69d1ecfb95cb55.getValue(AGE) < 25;
   }

   protected BlockState updateBodyAfterConvertedFromHead(BlockState arg0_m2a66d28af6349906, BlockState arg1_m2a66d28af6349906) {
      return arg1_m2a66d28af6349906;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m6e680e1dd27b76d0, RandomSource arg1_m6e680e1dd27b76d0, BlockPos arg2_m6e680e1dd27b76d0, BlockState arg3_m6e680e1dd27b76d0
   ) {
      BlockPos local5_1_m6e680e1dd27b76d0 = arg2_m6e680e1dd27b76d0.relative(this.growthDirection);
      int local6_2_m6e680e1dd27b76d0 = Math.min(arg3_m6e680e1dd27b76d0.getValue(AGE) + 1, 25);
      int local7_3_m6e680e1dd27b76d0 = this.getBlocksToGrowWhenBonemealed(arg1_m6e680e1dd27b76d0);

      for (int local8_4_m6e680e1dd27b76d0 = 0;
         local8_4_m6e680e1dd27b76d0 < local7_3_m6e680e1dd27b76d0 && this.canGrowInto(arg0_m6e680e1dd27b76d0.getBlockState(local5_1_m6e680e1dd27b76d0));
         local8_4_m6e680e1dd27b76d0++
      ) {
         arg0_m6e680e1dd27b76d0.setBlockAndUpdate(local5_1_m6e680e1dd27b76d0, arg3_m6e680e1dd27b76d0.setValue(AGE, local6_2_m6e680e1dd27b76d0));
         local5_1_m6e680e1dd27b76d0 = local5_1_m6e680e1dd27b76d0.relative(this.growthDirection);
         local6_2_m6e680e1dd27b76d0 = Math.min(local6_2_m6e680e1dd27b76d0 + 1, 25);
      }
   }

   @Override
   protected GrowingPlantHeadBlock getHeadBlock() {
      return this;
   }
}
