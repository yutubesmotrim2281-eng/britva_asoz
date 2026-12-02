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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SnowLayerBlock extends Block {
   public static final MapCodec<SnowLayerBlock> CODEC = simpleCodec(SnowLayerBlock::new);
   public static final int MAX_HEIGHT = 8;
   public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
   protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[]{
      Shapes.empty(),
      Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
   };
   public static final int HEIGHT_IMPASSABLE = 5;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mfb48507a21ac24c9) {
      arg0_mfb48507a21ac24c9.add(LAYERS);
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m512a9a2e0c7582a2) {
      return true;
   }

   protected SnowLayerBlock(BlockBehaviour.Properties arg0_m7e2af28e0671cd49) {
      super(arg0_m7e2af28e0671cd49);
      this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m02f857f6e8e257ee,
      LevelReader arg1_m02f857f6e8e257ee,
      ScheduledTickAccess arg2_m02f857f6e8e257ee,
      BlockPos arg3_m02f857f6e8e257ee,
      Direction arg4_m02f857f6e8e257ee,
      BlockPos arg5_m02f857f6e8e257ee,
      BlockState arg6_m02f857f6e8e257ee,
      RandomSource arg7_m02f857f6e8e257ee
   ) {
      return !arg0_m02f857f6e8e257ee.canSurvive(arg1_m02f857f6e8e257ee, arg3_m02f857f6e8e257ee)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m02f857f6e8e257ee,
            arg1_m02f857f6e8e257ee,
            arg2_m02f857f6e8e257ee,
            arg3_m02f857f6e8e257ee,
            arg4_m02f857f6e8e257ee,
            arg5_m02f857f6e8e257ee,
            arg6_m02f857f6e8e257ee,
            arg7_m02f857f6e8e257ee
         );
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_me5a6357bea748d06, BlockGetter arg1_me5a6357bea748d06, BlockPos arg2_me5a6357bea748d06, CollisionContext arg3_me5a6357bea748d06
   ) {
      return SHAPE_BY_LAYER[arg0_me5a6357bea748d06.getValue(LAYERS)];
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m86e34bc102862be8, BlockGetter arg1_m86e34bc102862be8, BlockPos arg2_m86e34bc102862be8, CollisionContext arg3_m86e34bc102862be8
   ) {
      return SHAPE_BY_LAYER[arg0_m86e34bc102862be8.getValue(LAYERS) - 1];
   }

   @Override
   protected VoxelShape getVisualShape(
      BlockState arg0_m2666320e67d991fa, BlockGetter arg1_m2666320e67d991fa, BlockPos arg2_m2666320e67d991fa, CollisionContext arg3_m2666320e67d991fa
   ) {
      return SHAPE_BY_LAYER[arg0_m2666320e67d991fa.getValue(LAYERS)];
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_m1b01e7376c58f933, BlockGetter arg1_m1b01e7376c58f933, BlockPos arg2_m1b01e7376c58f933) {
      return SHAPE_BY_LAYER[arg0_m1b01e7376c58f933.getValue(LAYERS)];
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m07e62177b51748da, BlockPlaceContext arg1_m07e62177b51748da) {
      int local3_1_m07e62177b51748da = arg0_m07e62177b51748da.getValue(LAYERS);
      if (arg1_m07e62177b51748da.getItemInHand().is(this.asItem()) && local3_1_m07e62177b51748da < 8) {
         return arg1_m07e62177b51748da.replacingClickedOnBlock() ? arg1_m07e62177b51748da.getClickedFace() == Direction.UP : true;
      } else {
         return local3_1_m07e62177b51748da == 1;
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m9784e0fce9d58840, LevelReader arg1_m9784e0fce9d58840, BlockPos arg2_m9784e0fce9d58840) {
      BlockState local4_1_m9784e0fce9d58840 = arg1_m9784e0fce9d58840.getBlockState(arg2_m9784e0fce9d58840.below());
      if (local4_1_m9784e0fce9d58840.is(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON)) {
         return false;
      } else {
         return local4_1_m9784e0fce9d58840.is(BlockTags.SNOW_LAYER_CAN_SURVIVE_ON)
            ? true
            : Block.isFaceFull(local4_1_m9784e0fce9d58840.getCollisionShape(arg1_m9784e0fce9d58840, arg2_m9784e0fce9d58840.below()), Direction.UP)
               || local4_1_m9784e0fce9d58840.is(this) && local4_1_m9784e0fce9d58840.getValue(LAYERS) == 8;
      }
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m5a05e72c6b618fac) {
      BlockState local2_1_m5a05e72c6b618fac = arg0_m5a05e72c6b618fac.getLevel().getBlockState(arg0_m5a05e72c6b618fac.getClickedPos());
      if (local2_1_m5a05e72c6b618fac.is(this)) {
         int local3_2_m5a05e72c6b618fac = local2_1_m5a05e72c6b618fac.getValue(LAYERS);
         return local2_1_m5a05e72c6b618fac.setValue(LAYERS, Math.min(8, local3_2_m5a05e72c6b618fac + 1));
      } else {
         return super.getStateForPlacement(arg0_m5a05e72c6b618fac);
      }
   }

   @Override
   protected void randomTick(
      BlockState arg0_m7509a028d5f0f581, ServerLevel arg1_m7509a028d5f0f581, BlockPos arg2_m7509a028d5f0f581, RandomSource arg3_m7509a028d5f0f581
   ) {
      if (arg1_m7509a028d5f0f581.getBrightness(LightLayer.BLOCK, arg2_m7509a028d5f0f581) > 11) {
         dropResources(arg0_m7509a028d5f0f581, arg1_m7509a028d5f0f581, arg2_m7509a028d5f0f581);
         arg1_m7509a028d5f0f581.removeBlock(arg2_m7509a028d5f0f581, false);
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_me050e6ce7a65e407, PathComputationType arg1_me050e6ce7a65e407) {
      switch (arg1_me050e6ce7a65e407) {
         case LAND:
            return arg0_me050e6ce7a65e407.getValue(LAYERS) < 5;
         case WATER:
            return false;
         case AIR:
            return false;
         default:
            return false;
      }
   }

   @Override
   protected float getShadeBrightness(BlockState arg0_m0bb112dca99b42de, BlockGetter arg1_m0bb112dca99b42de, BlockPos arg2_m0bb112dca99b42de) {
      return arg0_m0bb112dca99b42de.getValue(LAYERS) == 8 ? 0.2F : 1.0F;
   }

   @Override
   public MapCodec<SnowLayerBlock> codec() {
      return CODEC;
   }
}
