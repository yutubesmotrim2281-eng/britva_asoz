package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StairBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<StairBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md73e0b89152cf7ee -> arg0_md73e0b89152cf7ee.group(
            BlockState.CODEC.fieldOf("base_state").forGetter(arg0_md5dd7bcd2683dc3d -> arg0_md5dd7bcd2683dc3d.baseState), propertiesCodec()
         )
         .apply(arg0_md73e0b89152cf7ee, StairBlock::new)
   );
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
   public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape TOP_AABB = SlabBlock.TOP_AABB;
   protected static final VoxelShape BOTTOM_AABB = SlabBlock.BOTTOM_AABB;
   protected static final VoxelShape OCTET_NNN = Block.box(0.0, 0.0, 0.0, 8.0, 8.0, 8.0);
   protected static final VoxelShape OCTET_NNP = Block.box(0.0, 0.0, 8.0, 8.0, 8.0, 16.0);
   protected static final VoxelShape OCTET_NPN = Block.box(0.0, 8.0, 0.0, 8.0, 16.0, 8.0);
   protected static final VoxelShape OCTET_NPP = Block.box(0.0, 8.0, 8.0, 8.0, 16.0, 16.0);
   protected static final VoxelShape OCTET_PNN = Block.box(8.0, 0.0, 0.0, 16.0, 8.0, 8.0);
   protected static final VoxelShape OCTET_PNP = Block.box(8.0, 0.0, 8.0, 16.0, 8.0, 16.0);
   protected static final VoxelShape OCTET_PPN = Block.box(8.0, 8.0, 0.0, 16.0, 16.0, 8.0);
   protected static final VoxelShape OCTET_PPP = Block.box(8.0, 8.0, 8.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape[] TOP_SHAPES = makeShapes(TOP_AABB, OCTET_NNN, OCTET_PNN, OCTET_NNP, OCTET_PNP);
   protected static final VoxelShape[] BOTTOM_SHAPES = makeShapes(BOTTOM_AABB, OCTET_NPN, OCTET_PPN, OCTET_NPP, OCTET_PPP);
   private static final int[] SHAPE_BY_STATE = new int[]{12, 5, 3, 10, 14, 13, 7, 11, 13, 7, 11, 14, 8, 4, 1, 2, 4, 1, 2, 8};
   private final Block base;
   protected final BlockState baseState;

   private static boolean canTakeShape(
      BlockState arg0_m7d1f6659064178ec, BlockGetter arg1_m7d1f6659064178ec, BlockPos arg2_m7d1f6659064178ec, Direction arg3_m7d1f6659064178ec
   ) {
      BlockState local4_1_m7d1f6659064178ec = arg1_m7d1f6659064178ec.getBlockState(arg2_m7d1f6659064178ec.relative(arg3_m7d1f6659064178ec));
      return !isStairs(local4_1_m7d1f6659064178ec)
         || local4_1_m7d1f6659064178ec.getValue(FACING) != arg0_m7d1f6659064178ec.getValue(FACING)
         || local4_1_m7d1f6659064178ec.getValue(HALF) != arg0_m7d1f6659064178ec.getValue(HALF);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m80112faa1e19f331) {
      arg0_m80112faa1e19f331.add(FACING, HALF, SHAPE, WATERLOGGED);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mdf5dc32482225e94,
      LevelReader arg1_mdf5dc32482225e94,
      ScheduledTickAccess arg2_mdf5dc32482225e94,
      BlockPos arg3_mdf5dc32482225e94,
      Direction arg4_mdf5dc32482225e94,
      BlockPos arg5_mdf5dc32482225e94,
      BlockState arg6_mdf5dc32482225e94,
      RandomSource arg7_mdf5dc32482225e94
   ) {
      if (arg0_mdf5dc32482225e94.getValue(WATERLOGGED)) {
         arg2_mdf5dc32482225e94.scheduleTick(arg3_mdf5dc32482225e94, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mdf5dc32482225e94));
      }

      return arg4_mdf5dc32482225e94.getAxis().isHorizontal()
         ? arg0_mdf5dc32482225e94.setValue(SHAPE, getStairsShape(arg0_mdf5dc32482225e94, arg1_mdf5dc32482225e94, arg3_mdf5dc32482225e94))
         : super.updateShape(
            arg0_mdf5dc32482225e94,
            arg1_mdf5dc32482225e94,
            arg2_mdf5dc32482225e94,
            arg3_mdf5dc32482225e94,
            arg4_mdf5dc32482225e94,
            arg5_mdf5dc32482225e94,
            arg6_mdf5dc32482225e94,
            arg7_mdf5dc32482225e94
         );
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_mb2c5eea49d1dd28a) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mca5364fe7c6d1c47, BlockGetter arg1_mca5364fe7c6d1c47, BlockPos arg2_mca5364fe7c6d1c47, CollisionContext arg3_mca5364fe7c6d1c47
   ) {
      return (arg0_mca5364fe7c6d1c47.getValue(HALF) == Half.TOP ? TOP_SHAPES : BOTTOM_SHAPES)[SHAPE_BY_STATE[this.getShapeIndex(arg0_mca5364fe7c6d1c47)]];
   }

   private static VoxelShape makeStairShape(
      int arg0_m4f5099e6d3c782b9,
      VoxelShape arg1_m4f5099e6d3c782b9,
      VoxelShape arg2_m4f5099e6d3c782b9,
      VoxelShape arg3_m4f5099e6d3c782b9,
      VoxelShape arg4_m4f5099e6d3c782b9,
      VoxelShape arg5_m4f5099e6d3c782b9
   ) {
      VoxelShape local6_1_m4f5099e6d3c782b9 = arg1_m4f5099e6d3c782b9;
      if ((arg0_m4f5099e6d3c782b9 & 1) != 0) {
         local6_1_m4f5099e6d3c782b9 = Shapes.or(arg1_m4f5099e6d3c782b9, arg2_m4f5099e6d3c782b9);
      }

      if ((arg0_m4f5099e6d3c782b9 & 2) != 0) {
         local6_1_m4f5099e6d3c782b9 = Shapes.or(local6_1_m4f5099e6d3c782b9, arg3_m4f5099e6d3c782b9);
      }

      if ((arg0_m4f5099e6d3c782b9 & 4) != 0) {
         local6_1_m4f5099e6d3c782b9 = Shapes.or(local6_1_m4f5099e6d3c782b9, arg4_m4f5099e6d3c782b9);
      }

      if ((arg0_m4f5099e6d3c782b9 & 8) != 0) {
         local6_1_m4f5099e6d3c782b9 = Shapes.or(local6_1_m4f5099e6d3c782b9, arg5_m4f5099e6d3c782b9);
      }

      return local6_1_m4f5099e6d3c782b9;
   }

   private int getShapeIndex(BlockState arg0_mdc67298526e243ae) {
      return arg0_mdc67298526e243ae.getValue(SHAPE).ordinal() * 4 + arg0_mdc67298526e243ae.getValue(FACING).get2DDataValue();
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m01f0986cf08da7ac) {
      return arg0_m01f0986cf08da7ac.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m01f0986cf08da7ac);
   }

   @Override
   public MapCodec<? extends StairBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m14506f1dbe1a527f) {
      Direction local2_1_m14506f1dbe1a527f = arg0_m14506f1dbe1a527f.getClickedFace();
      BlockPos local3_2_m14506f1dbe1a527f = arg0_m14506f1dbe1a527f.getClickedPos();
      FluidState local4_3_m14506f1dbe1a527f = arg0_m14506f1dbe1a527f.getLevel().getFluidState(local3_2_m14506f1dbe1a527f);
      BlockState local5_9_m14506f1dbe1a527f = this.defaultBlockState()
         .setValue(FACING, arg0_m14506f1dbe1a527f.getHorizontalDirection())
         .setValue(
            HALF,
            local2_1_m14506f1dbe1a527f == Direction.DOWN
                  || local2_1_m14506f1dbe1a527f != Direction.UP && arg0_m14506f1dbe1a527f.getClickLocation().y - local3_2_m14506f1dbe1a527f.getY() > 0.5
               ? Half.TOP
               : Half.BOTTOM
         )
         .setValue(WATERLOGGED, local4_3_m14506f1dbe1a527f.getType() == Fluids.WATER);
      return local5_9_m14506f1dbe1a527f.setValue(
         SHAPE, getStairsShape(local5_9_m14506f1dbe1a527f, arg0_m14506f1dbe1a527f.getLevel(), local3_2_m14506f1dbe1a527f)
      );
   }

   private static StairsShape getStairsShape(BlockState arg0_mad22deebf6d6df7a, BlockGetter arg1_mad22deebf6d6df7a, BlockPos arg2_mad22deebf6d6df7a) {
      Direction local3_1_mad22deebf6d6df7a = arg0_mad22deebf6d6df7a.getValue(FACING);
      BlockState local4_2_mad22deebf6d6df7a = arg1_mad22deebf6d6df7a.getBlockState(arg2_mad22deebf6d6df7a.relative(local3_1_mad22deebf6d6df7a));
      if (isStairs(local4_2_mad22deebf6d6df7a) && arg0_mad22deebf6d6df7a.getValue(HALF) == local4_2_mad22deebf6d6df7a.getValue(HALF)) {
         Direction local5_3_mad22deebf6d6df7a = local4_2_mad22deebf6d6df7a.getValue(FACING);
         if (local5_3_mad22deebf6d6df7a.getAxis() != arg0_mad22deebf6d6df7a.getValue(FACING).getAxis()
            && canTakeShape(arg0_mad22deebf6d6df7a, arg1_mad22deebf6d6df7a, arg2_mad22deebf6d6df7a, local5_3_mad22deebf6d6df7a.getOpposite())) {
            if (local5_3_mad22deebf6d6df7a == local3_1_mad22deebf6d6df7a.getCounterClockWise()) {
               return StairsShape.OUTER_LEFT;
            }

            return StairsShape.OUTER_RIGHT;
         }
      }

      BlockState local5_6_mad22deebf6d6df7a = arg1_mad22deebf6d6df7a.getBlockState(arg2_mad22deebf6d6df7a.relative(local3_1_mad22deebf6d6df7a.getOpposite()));
      if (isStairs(local5_6_mad22deebf6d6df7a) && arg0_mad22deebf6d6df7a.getValue(HALF) == local5_6_mad22deebf6d6df7a.getValue(HALF)) {
         Direction local6_7_mad22deebf6d6df7a = local5_6_mad22deebf6d6df7a.getValue(FACING);
         if (local6_7_mad22deebf6d6df7a.getAxis() != arg0_mad22deebf6d6df7a.getValue(FACING).getAxis()
            && canTakeShape(arg0_mad22deebf6d6df7a, arg1_mad22deebf6d6df7a, arg2_mad22deebf6d6df7a, local6_7_mad22deebf6d6df7a)) {
            if (local6_7_mad22deebf6d6df7a == local3_1_mad22deebf6d6df7a.getCounterClockWise()) {
               return StairsShape.INNER_LEFT;
            }

            return StairsShape.INNER_RIGHT;
         }
      }

      return StairsShape.STRAIGHT;
   }

   @Override
   protected BlockState mirror(BlockState arg0_m8986391d73168b8f, Mirror arg1_m8986391d73168b8f) {
      Direction local3_1_m8986391d73168b8f = arg0_m8986391d73168b8f.getValue(FACING);
      StairsShape local4_2_m8986391d73168b8f = arg0_m8986391d73168b8f.getValue(SHAPE);
      switch (arg1_m8986391d73168b8f) {
         case LEFT_RIGHT:
            if (local3_1_m8986391d73168b8f.getAxis() == Direction.Axis.Z) {
               switch (local4_2_m8986391d73168b8f) {
                  case INNER_LEFT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case INNER_RIGHT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case OUTER_LEFT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  default:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180);
               }
            }
            break;
         case FRONT_BACK:
            if (local3_1_m8986391d73168b8f.getAxis() == Direction.Axis.X) {
               switch (local4_2_m8986391d73168b8f) {
                  case INNER_LEFT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_LEFT);
                  case INNER_RIGHT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.INNER_RIGHT);
                  case OUTER_LEFT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_RIGHT);
                  case OUTER_RIGHT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, StairsShape.OUTER_LEFT);
                  case STRAIGHT:
                     return arg0_m8986391d73168b8f.rotate(Rotation.CLOCKWISE_180);
               }
            }
      }

      return super.mirror(arg0_m8986391d73168b8f, arg1_m8986391d73168b8f);
   }

   protected StairBlock(BlockState arg0_m4b2b29cdc6814fb3, BlockBehaviour.Properties arg1_m4b2b29cdc6814fb3) {
      super(arg1_m4b2b29cdc6814fb3);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(HALF, Half.BOTTOM)
            .setValue(SHAPE, StairsShape.STRAIGHT)
            .setValue(WATERLOGGED, false)
      );
      this.base = arg0_m4b2b29cdc6814fb3.getBlock();
      this.baseState = arg0_m4b2b29cdc6814fb3;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mf82b1d4fbeb2488d, PathComputationType arg1_mf82b1d4fbeb2488d) {
      return false;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m60a2dcaa87b982a1, Rotation arg1_m60a2dcaa87b982a1) {
      return arg0_m60a2dcaa87b982a1.setValue(FACING, arg1_m60a2dcaa87b982a1.rotate(arg0_m60a2dcaa87b982a1.getValue(FACING)));
   }

   public static boolean isStairs(BlockState arg0_mfca4418873b9243f) {
      return arg0_mfca4418873b9243f.getBlock() instanceof StairBlock;
   }

   @Override
   public float getExplosionResistance() {
      return this.base.getExplosionResistance();
   }

   private static VoxelShape[] makeShapes(
      VoxelShape arg0_m6e8c29c61dafa54e,
      VoxelShape arg1_m6e8c29c61dafa54e,
      VoxelShape arg2_m6e8c29c61dafa54e,
      VoxelShape arg3_m6e8c29c61dafa54e,
      VoxelShape arg4_m6e8c29c61dafa54e
   ) {
      return IntStream.range(0, 16)
         .mapToObj(
            arg5_m1ba48439d724d3e6 -> makeStairShape(
               arg5_m1ba48439d724d3e6, arg0_m6e8c29c61dafa54e, arg1_m6e8c29c61dafa54e, arg2_m6e8c29c61dafa54e, arg3_m6e8c29c61dafa54e, arg4_m6e8c29c61dafa54e
            )
         )
         .toArray(VoxelShape[]::new);
   }
}
