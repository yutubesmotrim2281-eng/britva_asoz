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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CocoaBlock extends HorizontalDirectionalBlock implements BonemealableBlock {
   public static final MapCodec<CocoaBlock> CODEC = simpleCodec(CocoaBlock::new);
   public static final int MAX_AGE = 2;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
   protected static final int AGE_0_WIDTH = 4;
   protected static final int AGE_0_HEIGHT = 5;
   protected static final int AGE_0_HALFWIDTH = 2;
   protected static final int AGE_1_WIDTH = 6;
   protected static final int AGE_1_HEIGHT = 7;
   protected static final int AGE_1_HALFWIDTH = 3;
   protected static final int AGE_2_WIDTH = 8;
   protected static final int AGE_2_HEIGHT = 9;
   protected static final int AGE_2_HALFWIDTH = 4;
   protected static final VoxelShape[] EAST_AABB = new VoxelShape[]{
      Block.box(11.0, 7.0, 6.0, 15.0, 12.0, 10.0), Block.box(9.0, 5.0, 5.0, 15.0, 12.0, 11.0), Block.box(7.0, 3.0, 4.0, 15.0, 12.0, 12.0)
   };
   protected static final VoxelShape[] WEST_AABB = new VoxelShape[]{
      Block.box(1.0, 7.0, 6.0, 5.0, 12.0, 10.0), Block.box(1.0, 5.0, 5.0, 7.0, 12.0, 11.0), Block.box(1.0, 3.0, 4.0, 9.0, 12.0, 12.0)
   };
   protected static final VoxelShape[] NORTH_AABB = new VoxelShape[]{
      Block.box(6.0, 7.0, 1.0, 10.0, 12.0, 5.0), Block.box(5.0, 5.0, 1.0, 11.0, 12.0, 7.0), Block.box(4.0, 3.0, 1.0, 12.0, 12.0, 9.0)
   };
   protected static final VoxelShape[] SOUTH_AABB = new VoxelShape[]{
      Block.box(6.0, 7.0, 11.0, 10.0, 12.0, 15.0), Block.box(5.0, 5.0, 9.0, 11.0, 12.0, 15.0), Block.box(4.0, 3.0, 7.0, 12.0, 12.0, 15.0)
   };

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m19f19799ce3f20f0, RandomSource arg1_m19f19799ce3f20f0, BlockPos arg2_m19f19799ce3f20f0, BlockState arg3_m19f19799ce3f20f0
   ) {
      return true;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m6b18f4a0eb3656eb) {
      arg0_m6b18f4a0eb3656eb.add(FACING, AGE);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m85113a1a05622948,
      LevelReader arg1_m85113a1a05622948,
      ScheduledTickAccess arg2_m85113a1a05622948,
      BlockPos arg3_m85113a1a05622948,
      Direction arg4_m85113a1a05622948,
      BlockPos arg5_m85113a1a05622948,
      BlockState arg6_m85113a1a05622948,
      RandomSource arg7_m85113a1a05622948
   ) {
      return arg4_m85113a1a05622948 == arg0_m85113a1a05622948.getValue(FACING)
            && !arg0_m85113a1a05622948.canSurvive(arg1_m85113a1a05622948, arg3_m85113a1a05622948)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m85113a1a05622948,
            arg1_m85113a1a05622948,
            arg2_m85113a1a05622948,
            arg3_m85113a1a05622948,
            arg4_m85113a1a05622948,
            arg5_m85113a1a05622948,
            arg6_m85113a1a05622948,
            arg7_m85113a1a05622948
         );
   }

   public CocoaBlock(BlockBehaviour.Properties arg0_md3fadd3df0502310) {
      super(arg0_md3fadd3df0502310);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AGE, 0));
   }

   @Override
   protected void randomTick(
      BlockState arg0_m5f7161c8764b68cd, ServerLevel arg1_m5f7161c8764b68cd, BlockPos arg2_m5f7161c8764b68cd, RandomSource arg3_m5f7161c8764b68cd
   ) {
      if (arg1_m5f7161c8764b68cd.random.nextInt(5) == 0) {
         int local5_1_m5f7161c8764b68cd = arg0_m5f7161c8764b68cd.getValue(AGE);
         if (local5_1_m5f7161c8764b68cd < 2) {
            arg1_m5f7161c8764b68cd.setBlock(arg2_m5f7161c8764b68cd, arg0_m5f7161c8764b68cd.setValue(AGE, local5_1_m5f7161c8764b68cd + 1), 2);
         }
      }
   }

   @Override
   public MapCodec<CocoaBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_m801532b4659d339d) {
      return arg0_m801532b4659d339d.getValue(AGE) < 2;
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m4c422450b20e368f, BlockPos arg1_m4c422450b20e368f, BlockState arg2_m4c422450b20e368f) {
      return arg2_m4c422450b20e368f.getValue(AGE) < 2;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_md59e8903bf51aafb, RandomSource arg1_md59e8903bf51aafb, BlockPos arg2_md59e8903bf51aafb, BlockState arg3_md59e8903bf51aafb
   ) {
      arg0_md59e8903bf51aafb.setBlock(arg2_md59e8903bf51aafb, arg3_md59e8903bf51aafb.setValue(AGE, arg3_md59e8903bf51aafb.getValue(AGE) + 1), 2);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mff8c1256b1afef08, BlockGetter arg1_mff8c1256b1afef08, BlockPos arg2_mff8c1256b1afef08, CollisionContext arg3_mff8c1256b1afef08
   ) {
      int local5_1_mff8c1256b1afef08 = arg0_mff8c1256b1afef08.getValue(AGE);
      switch ((Direction)arg0_mff8c1256b1afef08.getValue(FACING)) {
         case SOUTH:
            return SOUTH_AABB[local5_1_mff8c1256b1afef08];
         case NORTH:
         default:
            return NORTH_AABB[local5_1_mff8c1256b1afef08];
         case WEST:
            return WEST_AABB[local5_1_mff8c1256b1afef08];
         case EAST:
            return EAST_AABB[local5_1_mff8c1256b1afef08];
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m0509ad078a9d4541, LevelReader arg1_m0509ad078a9d4541, BlockPos arg2_m0509ad078a9d4541) {
      BlockState local4_1_m0509ad078a9d4541 = arg1_m0509ad078a9d4541.getBlockState(arg2_m0509ad078a9d4541.relative(arg0_m0509ad078a9d4541.getValue(FACING)));
      return local4_1_m0509ad078a9d4541.is(BlockTags.JUNGLE_LOGS);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_ma05f7211b53fd23a) {
      BlockState local2_1_ma05f7211b53fd23a = this.defaultBlockState();
      LevelReader local3_2_ma05f7211b53fd23a = arg0_ma05f7211b53fd23a.getLevel();
      BlockPos local4_3_ma05f7211b53fd23a = arg0_ma05f7211b53fd23a.getClickedPos();

      for (Direction local8_5_ma05f7211b53fd23a : arg0_ma05f7211b53fd23a.getNearestLookingDirections()) {
         if (local8_5_ma05f7211b53fd23a.getAxis().isHorizontal()) {
            local2_1_ma05f7211b53fd23a = local2_1_ma05f7211b53fd23a.setValue(FACING, local8_5_ma05f7211b53fd23a);
            if (local2_1_ma05f7211b53fd23a.canSurvive(local3_2_ma05f7211b53fd23a, local4_3_ma05f7211b53fd23a)) {
               return local2_1_ma05f7211b53fd23a;
            }
         }
      }

      return null;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m9d87fb384692a852, PathComputationType arg1_m9d87fb384692a852) {
      return false;
   }
}
