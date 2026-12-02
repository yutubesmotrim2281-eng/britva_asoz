package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;

public class ChorusPlantBlock extends PipeBlock {
   public static final MapCodec<ChorusPlantBlock> CODEC = simpleCodec(ChorusPlantBlock::new);

   @Override
   protected boolean canSurvive(BlockState arg0_m62406f8fff48c166, LevelReader arg1_m62406f8fff48c166, BlockPos arg2_m62406f8fff48c166) {
      BlockState local4_1_m62406f8fff48c166 = arg1_m62406f8fff48c166.getBlockState(arg2_m62406f8fff48c166.below());
      boolean local5_4_m62406f8fff48c166 = !arg1_m62406f8fff48c166.getBlockState(arg2_m62406f8fff48c166.above()).isAir() && !local4_1_m62406f8fff48c166.isAir();

      for (Direction local7_6_m62406f8fff48c166 : Direction.Plane.HORIZONTAL) {
         BlockPos local8_7_m62406f8fff48c166 = arg2_m62406f8fff48c166.relative(local7_6_m62406f8fff48c166);
         BlockState local9_8_m62406f8fff48c166 = arg1_m62406f8fff48c166.getBlockState(local8_7_m62406f8fff48c166);
         if (local9_8_m62406f8fff48c166.is(this)) {
            if (local5_4_m62406f8fff48c166) {
               return false;
            }

            BlockState local10_10_m62406f8fff48c166 = arg1_m62406f8fff48c166.getBlockState(local8_7_m62406f8fff48c166.below());
            if (local10_10_m62406f8fff48c166.is(this) || local10_10_m62406f8fff48c166.is(Blocks.END_STONE)) {
               return true;
            }
         }
      }

      return local4_1_m62406f8fff48c166.is(this) || local4_1_m62406f8fff48c166.is(Blocks.END_STONE);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mfc4a1586f1742029) {
      return getStateWithConnections(arg0_mfc4a1586f1742029.getLevel(), arg0_mfc4a1586f1742029.getClickedPos(), this.defaultBlockState());
   }

   @Override
   public MapCodec<ChorusPlantBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mf426d90c59b6d29b,
      LevelReader arg1_mf426d90c59b6d29b,
      ScheduledTickAccess arg2_mf426d90c59b6d29b,
      BlockPos arg3_mf426d90c59b6d29b,
      Direction arg4_mf426d90c59b6d29b,
      BlockPos arg5_mf426d90c59b6d29b,
      BlockState arg6_mf426d90c59b6d29b,
      RandomSource arg7_mf426d90c59b6d29b
   ) {
      if (!arg0_mf426d90c59b6d29b.canSurvive(arg1_mf426d90c59b6d29b, arg3_mf426d90c59b6d29b)) {
         arg2_mf426d90c59b6d29b.scheduleTick(arg3_mf426d90c59b6d29b, this, 1);
         return super.updateShape(
            arg0_mf426d90c59b6d29b,
            arg1_mf426d90c59b6d29b,
            arg2_mf426d90c59b6d29b,
            arg3_mf426d90c59b6d29b,
            arg4_mf426d90c59b6d29b,
            arg5_mf426d90c59b6d29b,
            arg6_mf426d90c59b6d29b,
            arg7_mf426d90c59b6d29b
         );
      } else {
         boolean local9_5_mf426d90c59b6d29b = arg6_mf426d90c59b6d29b.is(this)
            || arg6_mf426d90c59b6d29b.is(Blocks.CHORUS_FLOWER)
            || arg4_mf426d90c59b6d29b == Direction.DOWN && arg6_mf426d90c59b6d29b.is(Blocks.END_STONE);
         return arg0_mf426d90c59b6d29b.setValue(PROPERTY_BY_DIRECTION.get(arg4_mf426d90c59b6d29b), local9_5_mf426d90c59b6d29b);
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m37d2796e59232da8, PathComputationType arg1_m37d2796e59232da8) {
      return false;
   }

   protected ChorusPlantBlock(BlockBehaviour.Properties arg0_m99374e7d36879204) {
      super(0.3125F, arg0_m99374e7d36879204);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
            .setValue(UP, false)
            .setValue(DOWN, false)
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m529b444fd40e67d9) {
      arg0_m529b444fd40e67d9.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
   }

   @Override
   protected void tick(
      BlockState arg0_m7a201e6d6f4f7b98, ServerLevel arg1_m7a201e6d6f4f7b98, BlockPos arg2_m7a201e6d6f4f7b98, RandomSource arg3_m7a201e6d6f4f7b98
   ) {
      if (!arg0_m7a201e6d6f4f7b98.canSurvive(arg1_m7a201e6d6f4f7b98, arg2_m7a201e6d6f4f7b98)) {
         arg1_m7a201e6d6f4f7b98.destroyBlock(arg2_m7a201e6d6f4f7b98, true);
      }
   }

   public static BlockState getStateWithConnections(BlockGetter arg0_ma90155b3a761e02d, BlockPos arg1_ma90155b3a761e02d, BlockState arg2_ma90155b3a761e02d) {
      BlockState local3_1_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.below());
      BlockState local4_2_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.above());
      BlockState local5_3_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.north());
      BlockState local6_4_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.east());
      BlockState local7_5_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.south());
      BlockState local8_6_ma90155b3a761e02d = arg0_ma90155b3a761e02d.getBlockState(arg1_ma90155b3a761e02d.west());
      Block local9_7_ma90155b3a761e02d = arg2_ma90155b3a761e02d.getBlock();
      return arg2_ma90155b3a761e02d.trySetValue(
            DOWN,
            local3_1_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d)
               || local3_1_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER)
               || local3_1_ma90155b3a761e02d.is(Blocks.END_STONE)
         )
         .trySetValue(UP, local4_2_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d) || local4_2_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER))
         .trySetValue(NORTH, local5_3_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d) || local5_3_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER))
         .trySetValue(EAST, local6_4_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d) || local6_4_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER))
         .trySetValue(SOUTH, local7_5_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d) || local7_5_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER))
         .trySetValue(WEST, local8_6_ma90155b3a761e02d.is(local9_7_ma90155b3a761e02d) || local8_6_ma90155b3a761e02d.is(Blocks.CHORUS_FLOWER));
   }
}
