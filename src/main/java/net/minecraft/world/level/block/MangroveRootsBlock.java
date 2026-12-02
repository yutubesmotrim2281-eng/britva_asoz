package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class MangroveRootsBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<MangroveRootsBlock> CODEC = simpleCodec(MangroveRootsBlock::new);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m7294b53dc7092916) {
      arg0_m7294b53dc7092916.add(WATERLOGGED);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m3a4d895e4882d883) {
      FluidState local2_1_m3a4d895e4882d883 = arg0_m3a4d895e4882d883.getLevel().getFluidState(arg0_m3a4d895e4882d883.getClickedPos());
      boolean local3_4_m3a4d895e4882d883 = local2_1_m3a4d895e4882d883.getType() == Fluids.WATER;
      return super.getStateForPlacement(arg0_m3a4d895e4882d883).setValue(WATERLOGGED, local3_4_m3a4d895e4882d883);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m786b3bf16c7e8aa6,
      LevelReader arg1_m786b3bf16c7e8aa6,
      ScheduledTickAccess arg2_m786b3bf16c7e8aa6,
      BlockPos arg3_m786b3bf16c7e8aa6,
      Direction arg4_m786b3bf16c7e8aa6,
      BlockPos arg5_m786b3bf16c7e8aa6,
      BlockState arg6_m786b3bf16c7e8aa6,
      RandomSource arg7_m786b3bf16c7e8aa6
   ) {
      if (arg0_m786b3bf16c7e8aa6.getValue(WATERLOGGED)) {
         arg2_m786b3bf16c7e8aa6.scheduleTick(arg3_m786b3bf16c7e8aa6, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m786b3bf16c7e8aa6));
      }

      return super.updateShape(
         arg0_m786b3bf16c7e8aa6,
         arg1_m786b3bf16c7e8aa6,
         arg2_m786b3bf16c7e8aa6,
         arg3_m786b3bf16c7e8aa6,
         arg4_m786b3bf16c7e8aa6,
         arg5_m786b3bf16c7e8aa6,
         arg6_m786b3bf16c7e8aa6,
         arg7_m786b3bf16c7e8aa6
      );
   }

   @Override
   protected boolean skipRendering(BlockState arg0_m8157c17b7137c56a, BlockState arg1_m8157c17b7137c56a, Direction arg2_m8157c17b7137c56a) {
      return arg1_m8157c17b7137c56a.is(Blocks.MANGROVE_ROOTS) && arg2_m8157c17b7137c56a.getAxis() == Direction.Axis.Y;
   }

   protected MangroveRootsBlock(BlockBehaviour.Properties arg0_m9f006f40727ad969) {
      super(arg0_m9f006f40727ad969);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
   }

   @Override
   public MapCodec<MangroveRootsBlock> codec() {
      return CODEC;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_mc4ff8a67c7e76623) {
      return arg0_mc4ff8a67c7e76623.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_mc4ff8a67c7e76623);
   }
}
