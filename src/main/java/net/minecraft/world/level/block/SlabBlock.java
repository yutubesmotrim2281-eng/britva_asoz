package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlabBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<SlabBlock> CODEC = simpleCodec(SlabBlock::new);
   public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape BOTTOM_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   protected static final VoxelShape TOP_AABB = Block.box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);

   @Override
   public boolean canPlaceLiquid(
      @Nullable Player arg0_m6687fb224a152999,
      BlockGetter arg1_m6687fb224a152999,
      BlockPos arg2_m6687fb224a152999,
      BlockState arg3_m6687fb224a152999,
      Fluid arg4_m6687fb224a152999
   ) {
      return arg3_m6687fb224a152999.getValue(TYPE) != SlabType.DOUBLE
         ? SimpleWaterloggedBlock.super.canPlaceLiquid(
            arg0_m6687fb224a152999, arg1_m6687fb224a152999, arg2_m6687fb224a152999, arg3_m6687fb224a152999, arg4_m6687fb224a152999
         )
         : false;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_ma6bfe389191064da) {
      return arg0_ma6bfe389191064da.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_ma6bfe389191064da);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m3cb2b5c731c96ff0, PathComputationType arg1_m3cb2b5c731c96ff0) {
      switch (arg1_m3cb2b5c731c96ff0) {
         case LAND:
            return false;
         case WATER:
            return arg0_m3cb2b5c731c96ff0.getFluidState().is(FluidTags.WATER);
         case AIR:
            return false;
         default:
            return false;
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mb8904ab3b4b4a785,
      LevelReader arg1_mb8904ab3b4b4a785,
      ScheduledTickAccess arg2_mb8904ab3b4b4a785,
      BlockPos arg3_mb8904ab3b4b4a785,
      Direction arg4_mb8904ab3b4b4a785,
      BlockPos arg5_mb8904ab3b4b4a785,
      BlockState arg6_mb8904ab3b4b4a785,
      RandomSource arg7_mb8904ab3b4b4a785
   ) {
      if (arg0_mb8904ab3b4b4a785.getValue(WATERLOGGED)) {
         arg2_mb8904ab3b4b4a785.scheduleTick(arg3_mb8904ab3b4b4a785, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mb8904ab3b4b4a785));
      }

      return super.updateShape(
         arg0_mb8904ab3b4b4a785,
         arg1_mb8904ab3b4b4a785,
         arg2_mb8904ab3b4b4a785,
         arg3_mb8904ab3b4b4a785,
         arg4_mb8904ab3b4b4a785,
         arg5_mb8904ab3b4b4a785,
         arg6_mb8904ab3b4b4a785,
         arg7_mb8904ab3b4b4a785
      );
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_me020c247c57be144) {
      return arg0_me020c247c57be144.getValue(TYPE) != SlabType.DOUBLE;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m5c8687cd36b38b71) {
      BlockPos local2_1_m5c8687cd36b38b71 = arg0_m5c8687cd36b38b71.getClickedPos();
      BlockState local3_2_m5c8687cd36b38b71 = arg0_m5c8687cd36b38b71.getLevel().getBlockState(local2_1_m5c8687cd36b38b71);
      if (local3_2_m5c8687cd36b38b71.is(this)) {
         return local3_2_m5c8687cd36b38b71.setValue(TYPE, SlabType.DOUBLE).setValue(WATERLOGGED, false);
      }

      FluidState local4_4_m5c8687cd36b38b71 = arg0_m5c8687cd36b38b71.getLevel().getFluidState(local2_1_m5c8687cd36b38b71);
      BlockState local5_7_m5c8687cd36b38b71 = this.defaultBlockState()
         .setValue(TYPE, SlabType.BOTTOM)
         .setValue(WATERLOGGED, local4_4_m5c8687cd36b38b71.getType() == Fluids.WATER);
      Direction local6_8_m5c8687cd36b38b71 = arg0_m5c8687cd36b38b71.getClickedFace();
      return local6_8_m5c8687cd36b38b71 == Direction.DOWN
            || local6_8_m5c8687cd36b38b71 != Direction.UP && arg0_m5c8687cd36b38b71.getClickLocation().y - local2_1_m5c8687cd36b38b71.getY() > 0.5
         ? local5_7_m5c8687cd36b38b71.setValue(TYPE, SlabType.TOP)
         : local5_7_m5c8687cd36b38b71;
   }

   @Override
   public boolean placeLiquid(
      LevelAccessor arg0_med16fdb8ad17dfd2, BlockPos arg1_med16fdb8ad17dfd2, BlockState arg2_med16fdb8ad17dfd2, FluidState arg3_med16fdb8ad17dfd2
   ) {
      return arg2_med16fdb8ad17dfd2.getValue(TYPE) != SlabType.DOUBLE
         ? SimpleWaterloggedBlock.super.placeLiquid(arg0_med16fdb8ad17dfd2, arg1_med16fdb8ad17dfd2, arg2_med16fdb8ad17dfd2, arg3_med16fdb8ad17dfd2)
         : false;
   }

   @Override
   public MapCodec<? extends SlabBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m90dec4bfd7df551a, BlockGetter arg1_m90dec4bfd7df551a, BlockPos arg2_m90dec4bfd7df551a, CollisionContext arg3_m90dec4bfd7df551a
   ) {
      SlabType local5_1_m90dec4bfd7df551a = arg0_m90dec4bfd7df551a.getValue(TYPE);
      switch (local5_1_m90dec4bfd7df551a) {
         case DOUBLE:
            return Shapes.block();
         case TOP:
            return TOP_AABB;
         default:
            return BOTTOM_AABB;
      }
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m9a41c01f2ad6d9a9, BlockPlaceContext arg1_m9a41c01f2ad6d9a9) {
      ItemStack local3_1_m9a41c01f2ad6d9a9 = arg1_m9a41c01f2ad6d9a9.getItemInHand();
      SlabType local4_2_m9a41c01f2ad6d9a9 = arg0_m9a41c01f2ad6d9a9.getValue(TYPE);
      if (local4_2_m9a41c01f2ad6d9a9 == SlabType.DOUBLE || !local3_1_m9a41c01f2ad6d9a9.is(this.asItem())) {
         return false;
      } else if (arg1_m9a41c01f2ad6d9a9.replacingClickedOnBlock()) {
         boolean local5_7_m9a41c01f2ad6d9a9 = arg1_m9a41c01f2ad6d9a9.getClickLocation().y - arg1_m9a41c01f2ad6d9a9.getClickedPos().getY() > 0.5;
         Direction local6_8_m9a41c01f2ad6d9a9 = arg1_m9a41c01f2ad6d9a9.getClickedFace();
         return local4_2_m9a41c01f2ad6d9a9 == SlabType.BOTTOM
            ? local6_8_m9a41c01f2ad6d9a9 == Direction.UP || local5_7_m9a41c01f2ad6d9a9 && local6_8_m9a41c01f2ad6d9a9.getAxis().isHorizontal()
            : local6_8_m9a41c01f2ad6d9a9 == Direction.DOWN || !local5_7_m9a41c01f2ad6d9a9 && local6_8_m9a41c01f2ad6d9a9.getAxis().isHorizontal();
      } else {
         return true;
      }
   }

   public SlabBlock(BlockBehaviour.Properties arg0_ma8e374b30ca49293) {
      super(arg0_ma8e374b30ca49293);
      this.registerDefaultState(this.defaultBlockState().setValue(TYPE, SlabType.BOTTOM).setValue(WATERLOGGED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m80a0903e7e9d4bed) {
      arg0_m80a0903e7e9d4bed.add(TYPE, WATERLOGGED);
   }
}
