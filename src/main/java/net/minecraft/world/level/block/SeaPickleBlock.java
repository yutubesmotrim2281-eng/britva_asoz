package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SeaPickleBlock extends BushBlock implements BonemealableBlock, SimpleWaterloggedBlock {
   public static final MapCodec<SeaPickleBlock> CODEC = simpleCodec(SeaPickleBlock::new);
   public static final int MAX_PICKLES = 4;
   public static final IntegerProperty PICKLES = BlockStateProperties.PICKLES;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape ONE_AABB = Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0);
   protected static final VoxelShape TWO_AABB = Block.box(3.0, 0.0, 3.0, 13.0, 6.0, 13.0);
   protected static final VoxelShape THREE_AABB = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
   protected static final VoxelShape FOUR_AABB = Block.box(2.0, 0.0, 2.0, 14.0, 7.0, 14.0);

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m3dc8d0e500372d7e, BlockGetter arg1_m3dc8d0e500372d7e, BlockPos arg2_m3dc8d0e500372d7e) {
      return !arg0_m3dc8d0e500372d7e.getCollisionShape(arg1_m3dc8d0e500372d7e, arg2_m3dc8d0e500372d7e).getFaceShape(Direction.UP).isEmpty()
         || arg0_m3dc8d0e500372d7e.isFaceSturdy(arg1_m3dc8d0e500372d7e, arg2_m3dc8d0e500372d7e, Direction.UP);
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m23c2ef37963070a5, BlockPlaceContext arg1_m23c2ef37963070a5) {
      return !arg1_m23c2ef37963070a5.isSecondaryUseActive()
            && arg1_m23c2ef37963070a5.getItemInHand().is(this.asItem())
            && arg0_m23c2ef37963070a5.getValue(PICKLES) < 4
         ? true
         : super.canBeReplaced(arg0_m23c2ef37963070a5, arg1_m23c2ef37963070a5);
   }

   public static boolean isDead(BlockState arg0_m916c2de3ddbd7f68) {
      return !arg0_m916c2de3ddbd7f68.getValue(WATERLOGGED);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m14161fdac9cf08cf, BlockPos arg1_m14161fdac9cf08cf, BlockState arg2_m14161fdac9cf08cf) {
      return !isDead(arg2_m14161fdac9cf08cf) && arg0_m14161fdac9cf08cf.getBlockState(arg1_m14161fdac9cf08cf.below()).is(BlockTags.CORAL_BLOCKS);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mc58ab3596180e6b2, RandomSource arg1_mc58ab3596180e6b2, BlockPos arg2_mc58ab3596180e6b2, BlockState arg3_mc58ab3596180e6b2
   ) {
      return true;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m7b83c9b086b9ac8d) {
      BlockState local2_1_m7b83c9b086b9ac8d = arg0_m7b83c9b086b9ac8d.getLevel().getBlockState(arg0_m7b83c9b086b9ac8d.getClickedPos());
      if (local2_1_m7b83c9b086b9ac8d.is(this)) {
         return local2_1_m7b83c9b086b9ac8d.setValue(PICKLES, Math.min(4, local2_1_m7b83c9b086b9ac8d.getValue(PICKLES) + 1));
      }

      FluidState local3_3_m7b83c9b086b9ac8d = arg0_m7b83c9b086b9ac8d.getLevel().getFluidState(arg0_m7b83c9b086b9ac8d.getClickedPos());
      boolean local4_6_m7b83c9b086b9ac8d = local3_3_m7b83c9b086b9ac8d.getType() == Fluids.WATER;
      return super.getStateForPlacement(arg0_m7b83c9b086b9ac8d).setValue(WATERLOGGED, local4_6_m7b83c9b086b9ac8d);
   }

   @Override
   public MapCodec<SeaPickleBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m523407b818db588f, PathComputationType arg1_m523407b818db588f) {
      return false;
   }

   protected SeaPickleBlock(BlockBehaviour.Properties arg0_mb577b3cb09a1d0fc) {
      super(arg0_mb577b3cb09a1d0fc);
      this.registerDefaultState(this.stateDefinition.any().setValue(PICKLES, 1).setValue(WATERLOGGED, true));
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m1a7f024c8724696c) {
      return arg0_m1a7f024c8724696c.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m1a7f024c8724696c);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m5ff746a0658da613, BlockGetter arg1_m5ff746a0658da613, BlockPos arg2_m5ff746a0658da613, CollisionContext arg3_m5ff746a0658da613
   ) {
      switch (arg0_m5ff746a0658da613.getValue(PICKLES)) {
         case 1:
         default:
            return ONE_AABB;
         case 2:
            return TWO_AABB;
         case 3:
            return THREE_AABB;
         case 4:
            return FOUR_AABB;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc4654078c643d7e2) {
      arg0_mc4654078c643d7e2.add(PICKLES, WATERLOGGED);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m765527cc48485391,
      LevelReader arg1_m765527cc48485391,
      ScheduledTickAccess arg2_m765527cc48485391,
      BlockPos arg3_m765527cc48485391,
      Direction arg4_m765527cc48485391,
      BlockPos arg5_m765527cc48485391,
      BlockState arg6_m765527cc48485391,
      RandomSource arg7_m765527cc48485391
   ) {
      if (!arg0_m765527cc48485391.canSurvive(arg1_m765527cc48485391, arg3_m765527cc48485391)) {
         return Blocks.AIR.defaultBlockState();
      }

      if (arg0_m765527cc48485391.getValue(WATERLOGGED)) {
         arg2_m765527cc48485391.scheduleTick(arg3_m765527cc48485391, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m765527cc48485391));
      }

      return super.updateShape(
         arg0_m765527cc48485391,
         arg1_m765527cc48485391,
         arg2_m765527cc48485391,
         arg3_m765527cc48485391,
         arg4_m765527cc48485391,
         arg5_m765527cc48485391,
         arg6_m765527cc48485391,
         arg7_m765527cc48485391
      );
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m064999be96f5ca4c, LevelReader arg1_m064999be96f5ca4c, BlockPos arg2_m064999be96f5ca4c) {
      BlockPos local4_1_m064999be96f5ca4c = arg2_m064999be96f5ca4c.below();
      return this.mayPlaceOn(arg1_m064999be96f5ca4c.getBlockState(local4_1_m064999be96f5ca4c), arg1_m064999be96f5ca4c, local4_1_m064999be96f5ca4c);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_md9dcdc9300f0910b, RandomSource arg1_md9dcdc9300f0910b, BlockPos arg2_md9dcdc9300f0910b, BlockState arg3_md9dcdc9300f0910b
   ) {
      int local5_1_md9dcdc9300f0910b = 5;
      int local6_2_md9dcdc9300f0910b = 1;
      int local7_3_md9dcdc9300f0910b = 2;
      int local8_4_md9dcdc9300f0910b = 0;
      int local9_5_md9dcdc9300f0910b = arg2_md9dcdc9300f0910b.getX() - 2;
      int local10_6_md9dcdc9300f0910b = 0;

      for (int local11_7_md9dcdc9300f0910b = 0; local11_7_md9dcdc9300f0910b < 5; local11_7_md9dcdc9300f0910b++) {
         for (int local12_8_md9dcdc9300f0910b = 0; local12_8_md9dcdc9300f0910b < local6_2_md9dcdc9300f0910b; local12_8_md9dcdc9300f0910b++) {
            int local13_9_md9dcdc9300f0910b = 2 + arg2_md9dcdc9300f0910b.getY() - 1;

            for (int local14_10_md9dcdc9300f0910b = local13_9_md9dcdc9300f0910b - 2;
               local14_10_md9dcdc9300f0910b < local13_9_md9dcdc9300f0910b;
               local14_10_md9dcdc9300f0910b++
            ) {
               BlockPos local15_11_md9dcdc9300f0910b = new BlockPos(
                  local9_5_md9dcdc9300f0910b + local11_7_md9dcdc9300f0910b,
                  local14_10_md9dcdc9300f0910b,
                  arg2_md9dcdc9300f0910b.getZ() - local10_6_md9dcdc9300f0910b + local12_8_md9dcdc9300f0910b
               );
               if (local15_11_md9dcdc9300f0910b != arg2_md9dcdc9300f0910b
                  && arg1_md9dcdc9300f0910b.nextInt(6) == 0
                  && arg0_md9dcdc9300f0910b.getBlockState(local15_11_md9dcdc9300f0910b).is(Blocks.WATER)) {
                  BlockState local16_12_md9dcdc9300f0910b = arg0_md9dcdc9300f0910b.getBlockState(local15_11_md9dcdc9300f0910b.below());
                  if (local16_12_md9dcdc9300f0910b.is(BlockTags.CORAL_BLOCKS)) {
                     arg0_md9dcdc9300f0910b.setBlock(
                        local15_11_md9dcdc9300f0910b, Blocks.SEA_PICKLE.defaultBlockState().setValue(PICKLES, arg1_md9dcdc9300f0910b.nextInt(4) + 1), 3
                     );
                  }
               }
            }
         }

         if (local8_4_md9dcdc9300f0910b < 2) {
            local6_2_md9dcdc9300f0910b += 2;
            local10_6_md9dcdc9300f0910b++;
         } else {
            local6_2_md9dcdc9300f0910b -= 2;
            local10_6_md9dcdc9300f0910b--;
         }

         local8_4_md9dcdc9300f0910b++;
      }

      arg0_md9dcdc9300f0910b.setBlock(arg2_md9dcdc9300f0910b, arg3_md9dcdc9300f0910b.setValue(PICKLES, 4), 2);
   }
}
