package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BambooStalkBlock extends Block implements BonemealableBlock {
   public static final MapCodec<BambooStalkBlock> CODEC = simpleCodec(BambooStalkBlock::new);
   protected static final float SMALL_LEAVES_AABB_OFFSET = 3.0F;
   protected static final float LARGE_LEAVES_AABB_OFFSET = 5.0F;
   protected static final float COLLISION_AABB_OFFSET = 1.5F;
   protected static final VoxelShape SMALL_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0);
   protected static final VoxelShape LARGE_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
   protected static final VoxelShape COLLISION_SHAPE = Block.box(6.5, 0.0, 6.5, 9.5, 16.0, 9.5);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
   public static final EnumProperty<BambooLeaves> LEAVES = BlockStateProperties.BAMBOO_LEAVES;
   public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
   public static final int MAX_HEIGHT = 16;
   public static final int STAGE_GROWING = 0;
   public static final int STAGE_DONE_GROWING = 1;
   public static final int AGE_THIN_BAMBOO = 0;
   public static final int AGE_THICK_BAMBOO = 1;

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_mc1328bc7ae549aa8) {
      return arg0_mc1328bc7ae549aa8.getValue(STAGE) == 0;
   }

   @Override
   protected void tick(
      BlockState arg0_m61ced53cb4e37a9c, ServerLevel arg1_m61ced53cb4e37a9c, BlockPos arg2_m61ced53cb4e37a9c, RandomSource arg3_m61ced53cb4e37a9c
   ) {
      if (!arg0_m61ced53cb4e37a9c.canSurvive(arg1_m61ced53cb4e37a9c, arg2_m61ced53cb4e37a9c)) {
         arg1_m61ced53cb4e37a9c.destroyBlock(arg2_m61ced53cb4e37a9c, true);
      }
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mf2172d5230ab7803, RandomSource arg1_mf2172d5230ab7803, BlockPos arg2_mf2172d5230ab7803, BlockState arg3_mf2172d5230ab7803
   ) {
      return true;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mcd615629e619e6bf, PathComputationType arg1_mcd615629e619e6bf) {
      return false;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m6de1d3b3d50e22db) {
      FluidState local2_1_m6de1d3b3d50e22db = arg0_m6de1d3b3d50e22db.getLevel().getFluidState(arg0_m6de1d3b3d50e22db.getClickedPos());
      if (!local2_1_m6de1d3b3d50e22db.isEmpty()) {
         return null;
      }

      BlockState local3_3_m6de1d3b3d50e22db = arg0_m6de1d3b3d50e22db.getLevel().getBlockState(arg0_m6de1d3b3d50e22db.getClickedPos().below());
      if (local3_3_m6de1d3b3d50e22db.is(BlockTags.BAMBOO_PLANTABLE_ON)) {
         if (local3_3_m6de1d3b3d50e22db.is(Blocks.BAMBOO_SAPLING)) {
            return this.defaultBlockState().setValue(AGE, 0);
         } else if (local3_3_m6de1d3b3d50e22db.is(Blocks.BAMBOO)) {
            int local4_7_m6de1d3b3d50e22db = local3_3_m6de1d3b3d50e22db.getValue(AGE) > 0 ? 1 : 0;
            return this.defaultBlockState().setValue(AGE, local4_7_m6de1d3b3d50e22db);
         } else {
            BlockState local4_9_m6de1d3b3d50e22db = arg0_m6de1d3b3d50e22db.getLevel().getBlockState(arg0_m6de1d3b3d50e22db.getClickedPos().above());
            return local4_9_m6de1d3b3d50e22db.is(Blocks.BAMBOO)
               ? this.defaultBlockState().setValue(AGE, local4_9_m6de1d3b3d50e22db.getValue(AGE))
               : Blocks.BAMBOO_SAPLING.defaultBlockState();
         }
      } else {
         return null;
      }
   }

   protected int getHeightAboveUpToMax(BlockGetter arg0_m888d73617c48235d, BlockPos arg1_m888d73617c48235d) {
      int local3_1_m888d73617c48235d = 0;

      while (
         local3_1_m888d73617c48235d < 16
            && arg0_m888d73617c48235d.getBlockState(arg1_m888d73617c48235d.above(local3_1_m888d73617c48235d + 1)).is(Blocks.BAMBOO)
      ) {
         local3_1_m888d73617c48235d++;
      }

      return local3_1_m888d73617c48235d;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m069bd75589b72b57, RandomSource arg1_m069bd75589b72b57, BlockPos arg2_m069bd75589b72b57, BlockState arg3_m069bd75589b72b57
   ) {
      int local5_1_m069bd75589b72b57 = this.getHeightAboveUpToMax(arg0_m069bd75589b72b57, arg2_m069bd75589b72b57);
      int local6_2_m069bd75589b72b57 = this.getHeightBelowUpToMax(arg0_m069bd75589b72b57, arg2_m069bd75589b72b57);
      int local7_3_m069bd75589b72b57 = local5_1_m069bd75589b72b57 + local6_2_m069bd75589b72b57 + 1;
      int local8_4_m069bd75589b72b57 = 1 + arg1_m069bd75589b72b57.nextInt(2);

      for (int local9_5_m069bd75589b72b57 = 0; local9_5_m069bd75589b72b57 < local8_4_m069bd75589b72b57; local9_5_m069bd75589b72b57++) {
         BlockPos local10_6_m069bd75589b72b57 = arg2_m069bd75589b72b57.above(local5_1_m069bd75589b72b57);
         BlockState local11_7_m069bd75589b72b57 = arg0_m069bd75589b72b57.getBlockState(local10_6_m069bd75589b72b57);
         if (local7_3_m069bd75589b72b57 >= 16
            || local11_7_m069bd75589b72b57.getValue(STAGE) == 1
            || !arg0_m069bd75589b72b57.isEmptyBlock(local10_6_m069bd75589b72b57.above())) {
            return;
         }

         this.growBamboo(local11_7_m069bd75589b72b57, arg0_m069bd75589b72b57, local10_6_m069bd75589b72b57, arg1_m069bd75589b72b57, local7_3_m069bd75589b72b57);
         local5_1_m069bd75589b72b57++;
         local7_3_m069bd75589b72b57++;
      }
   }

   protected void growBamboo(
      BlockState arg0_m0880319ccd7cad40,
      Level arg1_m0880319ccd7cad40,
      BlockPos arg2_m0880319ccd7cad40,
      RandomSource arg3_m0880319ccd7cad40,
      int arg4_m0880319ccd7cad40
   ) {
      BlockState local6_1_m0880319ccd7cad40 = arg1_m0880319ccd7cad40.getBlockState(arg2_m0880319ccd7cad40.below());
      BlockPos local7_2_m0880319ccd7cad40 = arg2_m0880319ccd7cad40.below(2);
      BlockState local8_3_m0880319ccd7cad40 = arg1_m0880319ccd7cad40.getBlockState(local7_2_m0880319ccd7cad40);
      BambooLeaves local9_4_m0880319ccd7cad40 = BambooLeaves.NONE;
      if (arg4_m0880319ccd7cad40 >= 1) {
         if (!local6_1_m0880319ccd7cad40.is(Blocks.BAMBOO) || local6_1_m0880319ccd7cad40.getValue(LEAVES) == BambooLeaves.NONE) {
            local9_4_m0880319ccd7cad40 = BambooLeaves.SMALL;
         } else if (local6_1_m0880319ccd7cad40.is(Blocks.BAMBOO) && local6_1_m0880319ccd7cad40.getValue(LEAVES) != BambooLeaves.NONE) {
            local9_4_m0880319ccd7cad40 = BambooLeaves.LARGE;
            if (local8_3_m0880319ccd7cad40.is(Blocks.BAMBOO)) {
               arg1_m0880319ccd7cad40.setBlock(arg2_m0880319ccd7cad40.below(), local6_1_m0880319ccd7cad40.setValue(LEAVES, BambooLeaves.SMALL), 3);
               arg1_m0880319ccd7cad40.setBlock(local7_2_m0880319ccd7cad40, local8_3_m0880319ccd7cad40.setValue(LEAVES, BambooLeaves.NONE), 3);
            }
         }
      }

      int local10_10_m0880319ccd7cad40 = arg0_m0880319ccd7cad40.getValue(AGE) != 1 && !local8_3_m0880319ccd7cad40.is(Blocks.BAMBOO) ? 0 : 1;
      int local11_14_m0880319ccd7cad40 = (arg4_m0880319ccd7cad40 < 11 || !(arg3_m0880319ccd7cad40.nextFloat() < 0.25F)) && arg4_m0880319ccd7cad40 != 15 ? 0 : 1;
      arg1_m0880319ccd7cad40.setBlock(
         arg2_m0880319ccd7cad40.above(),
         this.defaultBlockState()
            .setValue(AGE, local10_10_m0880319ccd7cad40)
            .setValue(LEAVES, local9_4_m0880319ccd7cad40)
            .setValue(STAGE, local11_14_m0880319ccd7cad40),
         3
      );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mab32db52b987d913, BlockGetter arg1_mab32db52b987d913, BlockPos arg2_mab32db52b987d913, CollisionContext arg3_mab32db52b987d913
   ) {
      VoxelShape local5_3_mab32db52b987d913 = arg0_mab32db52b987d913.getValue(LEAVES) == BambooLeaves.LARGE ? LARGE_SHAPE : SMALL_SHAPE;
      Vec3 local6_4_mab32db52b987d913 = arg0_mab32db52b987d913.getOffset(arg2_mab32db52b987d913);
      return local5_3_mab32db52b987d913.move(local6_4_mab32db52b987d913.x, local6_4_mab32db52b987d913.y, local6_4_mab32db52b987d913.z);
   }

   @Override
   public MapCodec<BambooStalkBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m6d40c15b9d026826, BlockGetter arg1_m6d40c15b9d026826, BlockPos arg2_m6d40c15b9d026826, CollisionContext arg3_m6d40c15b9d026826
   ) {
      Vec3 local5_1_m6d40c15b9d026826 = arg0_m6d40c15b9d026826.getOffset(arg2_m6d40c15b9d026826);
      return COLLISION_SHAPE.move(local5_1_m6d40c15b9d026826.x, local5_1_m6d40c15b9d026826.y, local5_1_m6d40c15b9d026826.z);
   }

   protected int getHeightBelowUpToMax(BlockGetter arg0_m82490055c1afbaff, BlockPos arg1_m82490055c1afbaff) {
      int local3_1_m82490055c1afbaff = 0;

      while (
         local3_1_m82490055c1afbaff < 16
            && arg0_m82490055c1afbaff.getBlockState(arg1_m82490055c1afbaff.below(local3_1_m82490055c1afbaff + 1)).is(Blocks.BAMBOO)
      ) {
         local3_1_m82490055c1afbaff++;
      }

      return local3_1_m82490055c1afbaff;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mfd9ded0333061e94) {
      arg0_mfd9ded0333061e94.add(AGE, LEAVES, STAGE);
   }

   @Override
   protected boolean isCollisionShapeFullBlock(BlockState arg0_m73bd1b19d824f334, BlockGetter arg1_m73bd1b19d824f334, BlockPos arg2_m73bd1b19d824f334) {
      return false;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mb2b775d9750e590d,
      LevelReader arg1_mb2b775d9750e590d,
      ScheduledTickAccess arg2_mb2b775d9750e590d,
      BlockPos arg3_mb2b775d9750e590d,
      Direction arg4_mb2b775d9750e590d,
      BlockPos arg5_mb2b775d9750e590d,
      BlockState arg6_mb2b775d9750e590d,
      RandomSource arg7_mb2b775d9750e590d
   ) {
      if (!arg0_mb2b775d9750e590d.canSurvive(arg1_mb2b775d9750e590d, arg3_mb2b775d9750e590d)) {
         arg2_mb2b775d9750e590d.scheduleTick(arg3_mb2b775d9750e590d, this, 1);
      }

      return arg4_mb2b775d9750e590d == Direction.UP
            && arg6_mb2b775d9750e590d.is(Blocks.BAMBOO)
            && arg6_mb2b775d9750e590d.getValue(AGE) > arg0_mb2b775d9750e590d.getValue(AGE)
         ? arg0_mb2b775d9750e590d.cycle(AGE)
         : super.updateShape(
            arg0_mb2b775d9750e590d,
            arg1_mb2b775d9750e590d,
            arg2_mb2b775d9750e590d,
            arg3_mb2b775d9750e590d,
            arg4_mb2b775d9750e590d,
            arg5_mb2b775d9750e590d,
            arg6_mb2b775d9750e590d,
            arg7_mb2b775d9750e590d
         );
   }

   @Override
   protected float getDestroyProgress(
      BlockState arg0_mbe78d6851fbeb706, Player arg1_mbe78d6851fbeb706, BlockGetter arg2_mbe78d6851fbeb706, BlockPos arg3_mbe78d6851fbeb706
   ) {
      return arg1_mbe78d6851fbeb706.getMainHandItem().getItem() instanceof SwordItem
         ? 1.0F
         : super.getDestroyProgress(arg0_mbe78d6851fbeb706, arg1_mbe78d6851fbeb706, arg2_mbe78d6851fbeb706, arg3_mbe78d6851fbeb706);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mc64ce79e07f4ecd7, LevelReader arg1_mc64ce79e07f4ecd7, BlockPos arg2_mc64ce79e07f4ecd7) {
      return arg1_mc64ce79e07f4ecd7.getBlockState(arg2_mc64ce79e07f4ecd7.below()).is(BlockTags.BAMBOO_PLANTABLE_ON);
   }

   @Override
   protected void randomTick(
      BlockState arg0_mf4b74dc7606a7367, ServerLevel arg1_mf4b74dc7606a7367, BlockPos arg2_mf4b74dc7606a7367, RandomSource arg3_mf4b74dc7606a7367
   ) {
      if (arg0_mf4b74dc7606a7367.getValue(STAGE) == 0
         && arg3_mf4b74dc7606a7367.nextInt(3) == 0
         && arg1_mf4b74dc7606a7367.isEmptyBlock(arg2_mf4b74dc7606a7367.above())
         && arg1_mf4b74dc7606a7367.getRawBrightness(arg2_mf4b74dc7606a7367.above(), 0) >= 9) {
         int local5_1_mf4b74dc7606a7367 = this.getHeightBelowUpToMax(arg1_mf4b74dc7606a7367, arg2_mf4b74dc7606a7367) + 1;
         if (local5_1_mf4b74dc7606a7367 < 16) {
            this.growBamboo(arg0_mf4b74dc7606a7367, arg1_mf4b74dc7606a7367, arg2_mf4b74dc7606a7367, arg3_mf4b74dc7606a7367, local5_1_mf4b74dc7606a7367);
         }
      }
   }

   public BambooStalkBlock(BlockBehaviour.Properties arg0_m4d498d51f09812e3) {
      super(arg0_m4d498d51f09812e3);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(LEAVES, BambooLeaves.NONE).setValue(STAGE, 0));
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m47e6c5e3144d8364) {
      return true;
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m66ee05fc7556e71d, BlockPos arg1_m66ee05fc7556e71d, BlockState arg2_m66ee05fc7556e71d) {
      int local4_1_m66ee05fc7556e71d = this.getHeightAboveUpToMax(arg0_m66ee05fc7556e71d, arg1_m66ee05fc7556e71d);
      int local5_2_m66ee05fc7556e71d = this.getHeightBelowUpToMax(arg0_m66ee05fc7556e71d, arg1_m66ee05fc7556e71d);
      return local4_1_m66ee05fc7556e71d + local5_2_m66ee05fc7556e71d + 1 < 16
         && arg0_m66ee05fc7556e71d.getBlockState(arg1_m66ee05fc7556e71d.above(local4_1_m66ee05fc7556e71d)).getValue(STAGE) != 1;
   }
}
