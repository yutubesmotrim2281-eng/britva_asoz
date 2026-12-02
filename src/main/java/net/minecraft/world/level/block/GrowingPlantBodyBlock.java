package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantBodyBlock extends GrowingPlantBlock implements BonemealableBlock {
   @Override
   protected boolean canBeReplaced(BlockState arg0_m45b96ae909f42dd7, BlockPlaceContext arg1_m45b96ae909f42dd7) {
      boolean local3_1_m45b96ae909f42dd7 = super.canBeReplaced(arg0_m45b96ae909f42dd7, arg1_m45b96ae909f42dd7);
      return local3_1_m45b96ae909f42dd7 && arg1_m45b96ae909f42dd7.getItemInHand().is(this.getHeadBlock().asItem()) ? false : local3_1_m45b96ae909f42dd7;
   }

   private Optional<BlockPos> getHeadPos(BlockGetter arg0_mb79bf264b16b02e6, BlockPos arg1_mb79bf264b16b02e6, Block arg2_mb79bf264b16b02e6) {
      return BlockUtil.getTopConnectedBlock(arg0_mb79bf264b16b02e6, arg1_mb79bf264b16b02e6, arg2_mb79bf264b16b02e6, this.growthDirection, this.getHeadBlock());
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m06130b199e44ddfa, BlockPos arg1_m06130b199e44ddfa, BlockState arg2_m06130b199e44ddfa) {
      Optional<BlockPos> local4_1_m06130b199e44ddfa = this.getHeadPos(arg0_m06130b199e44ddfa, arg1_m06130b199e44ddfa, arg2_m06130b199e44ddfa.getBlock());
      return local4_1_m06130b199e44ddfa.isPresent()
         && this.getHeadBlock().canGrowInto(arg0_m06130b199e44ddfa.getBlockState(local4_1_m06130b199e44ddfa.get().relative(this.growthDirection)));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m041458d5d0349517,
      LevelReader arg1_m041458d5d0349517,
      ScheduledTickAccess arg2_m041458d5d0349517,
      BlockPos arg3_m041458d5d0349517,
      Direction arg4_m041458d5d0349517,
      BlockPos arg5_m041458d5d0349517,
      BlockState arg6_m041458d5d0349517,
      RandomSource arg7_m041458d5d0349517
   ) {
      if (arg4_m041458d5d0349517 == this.growthDirection.getOpposite() && !arg0_m041458d5d0349517.canSurvive(arg1_m041458d5d0349517, arg3_m041458d5d0349517)) {
         arg2_m041458d5d0349517.scheduleTick(arg3_m041458d5d0349517, this, 1);
      }

      GrowingPlantHeadBlock local9_2_m041458d5d0349517 = this.getHeadBlock();
      if (arg4_m041458d5d0349517 == this.growthDirection && !arg6_m041458d5d0349517.is(this) && !arg6_m041458d5d0349517.is(local9_2_m041458d5d0349517)) {
         return this.updateHeadAfterConvertedFromBody(arg0_m041458d5d0349517, local9_2_m041458d5d0349517.getStateForPlacement(arg7_m041458d5d0349517));
      }

      if (this.scheduleFluidTicks) {
         arg2_m041458d5d0349517.scheduleTick(arg3_m041458d5d0349517, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m041458d5d0349517));
      }

      return super.updateShape(
         arg0_m041458d5d0349517,
         arg1_m041458d5d0349517,
         arg2_m041458d5d0349517,
         arg3_m041458d5d0349517,
         arg4_m041458d5d0349517,
         arg5_m041458d5d0349517,
         arg6_m041458d5d0349517,
         arg7_m041458d5d0349517
      );
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m2963cec3ba2a7a07, BlockPos arg1_m2963cec3ba2a7a07, BlockState arg2_m2963cec3ba2a7a07, boolean arg3_m2963cec3ba2a7a07
   ) {
      return new ItemStack(this.getHeadBlock());
   }

   protected BlockState updateHeadAfterConvertedFromBody(BlockState arg0_m9d8b72ed9875dd0b, BlockState arg1_m9d8b72ed9875dd0b) {
      return arg1_m9d8b72ed9875dd0b;
   }

   @Override
   protected Block getBodyBlock() {
      return this;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_ma9f094eb623869b4, RandomSource arg1_ma9f094eb623869b4, BlockPos arg2_ma9f094eb623869b4, BlockState arg3_ma9f094eb623869b4
   ) {
      Optional<BlockPos> local5_1_ma9f094eb623869b4 = this.getHeadPos(arg0_ma9f094eb623869b4, arg2_ma9f094eb623869b4, arg3_ma9f094eb623869b4.getBlock());
      if (local5_1_ma9f094eb623869b4.isPresent()) {
         BlockState local6_2_ma9f094eb623869b4 = arg0_ma9f094eb623869b4.getBlockState(local5_1_ma9f094eb623869b4.get());
         ((GrowingPlantHeadBlock)local6_2_ma9f094eb623869b4.getBlock())
            .performBonemeal(arg0_ma9f094eb623869b4, arg1_ma9f094eb623869b4, local5_1_ma9f094eb623869b4.get(), local6_2_ma9f094eb623869b4);
      }
   }

   @Override
   protected abstract MapCodec<? extends GrowingPlantBodyBlock> codec();

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m04ec4abfb115bde5, RandomSource arg1_m04ec4abfb115bde5, BlockPos arg2_m04ec4abfb115bde5, BlockState arg3_m04ec4abfb115bde5
   ) {
      return true;
   }

   protected GrowingPlantBodyBlock(
      BlockBehaviour.Properties arg0_m121e6f9471e408ac, Direction arg1_m121e6f9471e408ac, VoxelShape arg2_m121e6f9471e408ac, boolean arg3_m121e6f9471e408ac
   ) {
      super(arg0_m121e6f9471e408ac, arg1_m121e6f9471e408ac, arg2_m121e6f9471e408ac, arg3_m121e6f9471e408ac);
   }
}
