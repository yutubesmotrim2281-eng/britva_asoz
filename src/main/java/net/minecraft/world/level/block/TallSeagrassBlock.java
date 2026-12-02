package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TallSeagrassBlock extends DoublePlantBlock implements LiquidBlockContainer {
   public static final MapCodec<TallSeagrassBlock> CODEC = simpleCodec(TallSeagrassBlock::new);
   public static final EnumProperty<DoubleBlockHalf> HALF = DoublePlantBlock.HALF;
   protected static final float AABB_OFFSET = 6.0F;
   protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m66cc4497b625acd2, BlockGetter arg1_m66cc4497b625acd2, BlockPos arg2_m66cc4497b625acd2, CollisionContext arg3_m66cc4497b625acd2
   ) {
      return SHAPE;
   }

   public TallSeagrassBlock(BlockBehaviour.Properties arg0_m58113503c29050a5) {
      super(arg0_m58113503c29050a5);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_md48ee6e66b4eb515, BlockPos arg1_md48ee6e66b4eb515, BlockState arg2_md48ee6e66b4eb515, boolean arg3_md48ee6e66b4eb515
   ) {
      return new ItemStack(Blocks.SEAGRASS);
   }

   @Override
   public MapCodec<TallSeagrassBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m7ce1c73a4c9f3304, BlockGetter arg1_m7ce1c73a4c9f3304, BlockPos arg2_m7ce1c73a4c9f3304) {
      return arg0_m7ce1c73a4c9f3304.isFaceSturdy(arg1_m7ce1c73a4c9f3304, arg2_m7ce1c73a4c9f3304, Direction.UP)
         && !arg0_m7ce1c73a4c9f3304.is(Blocks.MAGMA_BLOCK);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m781f281043367966) {
      return Fluids.WATER.getSource(false);
   }

   @Override
   public boolean placeLiquid(
      LevelAccessor arg0_m1503d0b724750899, BlockPos arg1_m1503d0b724750899, BlockState arg2_m1503d0b724750899, FluidState arg3_m1503d0b724750899
   ) {
      return false;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m66635669f9a24e34) {
      BlockState local2_1_m66635669f9a24e34 = super.getStateForPlacement(arg0_m66635669f9a24e34);
      if (local2_1_m66635669f9a24e34 != null) {
         FluidState local3_2_m66635669f9a24e34 = arg0_m66635669f9a24e34.getLevel().getFluidState(arg0_m66635669f9a24e34.getClickedPos().above());
         if (local3_2_m66635669f9a24e34.is(FluidTags.WATER) && local3_2_m66635669f9a24e34.getAmount() == 8) {
            return local2_1_m66635669f9a24e34;
         }
      }

      return null;
   }

   @Override
   public boolean canPlaceLiquid(
      @Nullable Player arg0_m1dfa0f01824a7cb8,
      BlockGetter arg1_m1dfa0f01824a7cb8,
      BlockPos arg2_m1dfa0f01824a7cb8,
      BlockState arg3_m1dfa0f01824a7cb8,
      Fluid arg4_m1dfa0f01824a7cb8
   ) {
      return false;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m72b33fe72dcaf81e, LevelReader arg1_m72b33fe72dcaf81e, BlockPos arg2_m72b33fe72dcaf81e) {
      if (arg0_m72b33fe72dcaf81e.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockState local4_1_m72b33fe72dcaf81e = arg1_m72b33fe72dcaf81e.getBlockState(arg2_m72b33fe72dcaf81e.below());
         return local4_1_m72b33fe72dcaf81e.is(this) && local4_1_m72b33fe72dcaf81e.getValue(HALF) == DoubleBlockHalf.LOWER;
      } else {
         FluidState local4_5_m72b33fe72dcaf81e = arg1_m72b33fe72dcaf81e.getFluidState(arg2_m72b33fe72dcaf81e);
         return super.canSurvive(arg0_m72b33fe72dcaf81e, arg1_m72b33fe72dcaf81e, arg2_m72b33fe72dcaf81e)
            && local4_5_m72b33fe72dcaf81e.is(FluidTags.WATER)
            && local4_5_m72b33fe72dcaf81e.getAmount() == 8;
      }
   }
}
