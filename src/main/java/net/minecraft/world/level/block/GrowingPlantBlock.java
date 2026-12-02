package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantBlock extends Block {
   protected final Direction growthDirection;
   protected final boolean scheduleFluidTicks;
   protected final VoxelShape shape;

   @Override
   protected abstract MapCodec<? extends GrowingPlantBlock> codec();

   @Override
   protected boolean canSurvive(BlockState arg0_m30596826c7fbbc81, LevelReader arg1_m30596826c7fbbc81, BlockPos arg2_m30596826c7fbbc81) {
      BlockPos local4_1_m30596826c7fbbc81 = arg2_m30596826c7fbbc81.relative(this.growthDirection.getOpposite());
      BlockState local5_2_m30596826c7fbbc81 = arg1_m30596826c7fbbc81.getBlockState(local4_1_m30596826c7fbbc81);
      return !this.canAttachTo(local5_2_m30596826c7fbbc81)
         ? false
         : local5_2_m30596826c7fbbc81.is(this.getHeadBlock())
            || local5_2_m30596826c7fbbc81.is(this.getBodyBlock())
            || local5_2_m30596826c7fbbc81.isFaceSturdy(arg1_m30596826c7fbbc81, local4_1_m30596826c7fbbc81, this.growthDirection);
   }

   protected boolean canAttachTo(BlockState arg0_mc5f5ec2af8f40fc5) {
      return true;
   }

   protected GrowingPlantBlock(
      BlockBehaviour.Properties arg0_m6204142cc695d726, Direction arg1_m6204142cc695d726, VoxelShape arg2_m6204142cc695d726, boolean arg3_m6204142cc695d726
   ) {
      super(arg0_m6204142cc695d726);
      this.growthDirection = arg1_m6204142cc695d726;
      this.shape = arg2_m6204142cc695d726;
      this.scheduleFluidTicks = arg3_m6204142cc695d726;
   }

   public BlockState getStateForPlacement(RandomSource arg0_mbdb5b9bdda9aa61b) {
      return this.defaultBlockState();
   }

   protected abstract Block getBodyBlock();

   protected abstract GrowingPlantHeadBlock getHeadBlock();

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mb46bc982c17855ea) {
      BlockState local2_1_mb46bc982c17855ea = arg0_mb46bc982c17855ea.getLevel()
         .getBlockState(arg0_mb46bc982c17855ea.getClickedPos().relative(this.growthDirection));
      return !local2_1_mb46bc982c17855ea.is(this.getHeadBlock()) && !local2_1_mb46bc982c17855ea.is(this.getBodyBlock())
         ? this.getStateForPlacement(arg0_mb46bc982c17855ea.getLevel().random)
         : this.getBodyBlock().defaultBlockState();
   }

   @Override
   protected void tick(
      BlockState arg0_mce686f991b40f198, ServerLevel arg1_mce686f991b40f198, BlockPos arg2_mce686f991b40f198, RandomSource arg3_mce686f991b40f198
   ) {
      if (!arg0_mce686f991b40f198.canSurvive(arg1_mce686f991b40f198, arg2_mce686f991b40f198)) {
         arg1_mce686f991b40f198.destroyBlock(arg2_mce686f991b40f198, true);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_maa4aeb50544e0885, BlockGetter arg1_maa4aeb50544e0885, BlockPos arg2_maa4aeb50544e0885, CollisionContext arg3_maa4aeb50544e0885
   ) {
      return this.shape;
   }
}
