package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class CrossCollisionBlock extends Block implements SimpleWaterloggedBlock {
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(arg0_m123fe040ef5d79d4 -> arg0_m123fe040ef5d79d4.getKey().getAxis().isHorizontal())
      .collect(Util.toMap());
   protected final VoxelShape[] collisionShapeByIndex;
   protected final VoxelShape[] shapeByIndex;
   private final Object2IntMap<BlockState> stateToIndex = new Object2IntOpenHashMap<>();

   @Override
   protected FluidState getFluidState(BlockState arg0_m7b9c59632c065ff4) {
      return arg0_m7b9c59632c065ff4.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m7b9c59632c065ff4);
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m333657fdaddb0b86) {
      return !arg0_m333657fdaddb0b86.getValue(WATERLOGGED);
   }

   protected int getAABBIndex(BlockState arg0_m9b636fd001467186) {
      return this.stateToIndex.computeIntIfAbsent(arg0_m9b636fd001467186, arg0_mead1385014be5e11 -> {
         int local1_1_mead1385014be5e11 = 0;
         if (arg0_mead1385014be5e11.getValue(NORTH)) {
            local1_1_mead1385014be5e11 |= indexFor(Direction.NORTH);
         }

         if (arg0_mead1385014be5e11.getValue(EAST)) {
            local1_1_mead1385014be5e11 |= indexFor(Direction.EAST);
         }

         if (arg0_mead1385014be5e11.getValue(SOUTH)) {
            local1_1_mead1385014be5e11 |= indexFor(Direction.SOUTH);
         }

         if (arg0_mead1385014be5e11.getValue(WEST)) {
            local1_1_mead1385014be5e11 |= indexFor(Direction.WEST);
         }

         return local1_1_mead1385014be5e11;
      });
   }

   @Override
   protected BlockState mirror(BlockState arg0_m1622911a22ceeec5, Mirror arg1_m1622911a22ceeec5) {
      switch (arg1_m1622911a22ceeec5) {
         case LEFT_RIGHT:
            return arg0_m1622911a22ceeec5.setValue(NORTH, arg0_m1622911a22ceeec5.getValue(SOUTH)).setValue(SOUTH, arg0_m1622911a22ceeec5.getValue(NORTH));
         case FRONT_BACK:
            return arg0_m1622911a22ceeec5.setValue(EAST, arg0_m1622911a22ceeec5.getValue(WEST)).setValue(WEST, arg0_m1622911a22ceeec5.getValue(EAST));
         default:
            return super.mirror(arg0_m1622911a22ceeec5, arg1_m1622911a22ceeec5);
      }
   }

   private static int indexFor(Direction arg0_m653e95148b5f444e) {
      return 1 << arg0_m653e95148b5f444e.get2DDataValue();
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m50c4a6a3120d36d0, PathComputationType arg1_m50c4a6a3120d36d0) {
      return false;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mb8670d94877100e0, BlockGetter arg1_mb8670d94877100e0, BlockPos arg2_mb8670d94877100e0, CollisionContext arg3_mb8670d94877100e0
   ) {
      return this.shapeByIndex[this.getAABBIndex(arg0_mb8670d94877100e0)];
   }

   @Override
   protected abstract MapCodec<? extends CrossCollisionBlock> codec();

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m875a1a6fe02d3498, BlockGetter arg1_m875a1a6fe02d3498, BlockPos arg2_m875a1a6fe02d3498, CollisionContext arg3_m875a1a6fe02d3498
   ) {
      return this.collisionShapeByIndex[this.getAABBIndex(arg0_m875a1a6fe02d3498)];
   }

   @Override
   protected BlockState rotate(BlockState arg0_m79cdf094fc4e6fb8, Rotation arg1_m79cdf094fc4e6fb8) {
      switch (arg1_m79cdf094fc4e6fb8) {
         case CLOCKWISE_180:
            return arg0_m79cdf094fc4e6fb8.setValue(NORTH, arg0_m79cdf094fc4e6fb8.getValue(SOUTH))
               .setValue(EAST, arg0_m79cdf094fc4e6fb8.getValue(WEST))
               .setValue(SOUTH, arg0_m79cdf094fc4e6fb8.getValue(NORTH))
               .setValue(WEST, arg0_m79cdf094fc4e6fb8.getValue(EAST));
         case COUNTERCLOCKWISE_90:
            return arg0_m79cdf094fc4e6fb8.setValue(NORTH, arg0_m79cdf094fc4e6fb8.getValue(EAST))
               .setValue(EAST, arg0_m79cdf094fc4e6fb8.getValue(SOUTH))
               .setValue(SOUTH, arg0_m79cdf094fc4e6fb8.getValue(WEST))
               .setValue(WEST, arg0_m79cdf094fc4e6fb8.getValue(NORTH));
         case CLOCKWISE_90:
            return arg0_m79cdf094fc4e6fb8.setValue(NORTH, arg0_m79cdf094fc4e6fb8.getValue(WEST))
               .setValue(EAST, arg0_m79cdf094fc4e6fb8.getValue(NORTH))
               .setValue(SOUTH, arg0_m79cdf094fc4e6fb8.getValue(EAST))
               .setValue(WEST, arg0_m79cdf094fc4e6fb8.getValue(SOUTH));
         default:
            return arg0_m79cdf094fc4e6fb8;
      }
   }

   protected CrossCollisionBlock(
      float arg0_m9a1ac31f3ec12b74,
      float arg1_m9a1ac31f3ec12b74,
      float arg2_m9a1ac31f3ec12b74,
      float arg3_m9a1ac31f3ec12b74,
      float arg4_m9a1ac31f3ec12b74,
      BlockBehaviour.Properties arg5_m9a1ac31f3ec12b74
   ) {
      super(arg5_m9a1ac31f3ec12b74);
      this.collisionShapeByIndex = this.makeShapes(arg0_m9a1ac31f3ec12b74, arg1_m9a1ac31f3ec12b74, arg4_m9a1ac31f3ec12b74, 0.0F, arg4_m9a1ac31f3ec12b74);
      this.shapeByIndex = this.makeShapes(arg0_m9a1ac31f3ec12b74, arg1_m9a1ac31f3ec12b74, arg2_m9a1ac31f3ec12b74, 0.0F, arg3_m9a1ac31f3ec12b74);

      for (BlockState local8_2_m9a1ac31f3ec12b74 : this.stateDefinition.getPossibleStates()) {
         this.getAABBIndex(local8_2_m9a1ac31f3ec12b74);
      }
   }

   protected VoxelShape[] makeShapes(
      float arg0_m367d97c64fa7b5d5, float arg1_m367d97c64fa7b5d5, float arg2_m367d97c64fa7b5d5, float arg3_m367d97c64fa7b5d5, float arg4_m367d97c64fa7b5d5
   ) {
      float local6_1_m367d97c64fa7b5d5 = 8.0F - arg0_m367d97c64fa7b5d5;
      float local7_2_m367d97c64fa7b5d5 = 8.0F + arg0_m367d97c64fa7b5d5;
      float local8_3_m367d97c64fa7b5d5 = 8.0F - arg1_m367d97c64fa7b5d5;
      float local9_4_m367d97c64fa7b5d5 = 8.0F + arg1_m367d97c64fa7b5d5;
      VoxelShape local10_5_m367d97c64fa7b5d5 = Block.box(
         local6_1_m367d97c64fa7b5d5, 0.0, local6_1_m367d97c64fa7b5d5, local7_2_m367d97c64fa7b5d5, arg2_m367d97c64fa7b5d5, local7_2_m367d97c64fa7b5d5
      );
      VoxelShape local11_6_m367d97c64fa7b5d5 = Block.box(
         local8_3_m367d97c64fa7b5d5, arg3_m367d97c64fa7b5d5, 0.0, local9_4_m367d97c64fa7b5d5, arg4_m367d97c64fa7b5d5, local9_4_m367d97c64fa7b5d5
      );
      VoxelShape local12_7_m367d97c64fa7b5d5 = Block.box(
         local8_3_m367d97c64fa7b5d5, arg3_m367d97c64fa7b5d5, local8_3_m367d97c64fa7b5d5, local9_4_m367d97c64fa7b5d5, arg4_m367d97c64fa7b5d5, 16.0
      );
      VoxelShape local13_8_m367d97c64fa7b5d5 = Block.box(
         0.0, arg3_m367d97c64fa7b5d5, local8_3_m367d97c64fa7b5d5, local9_4_m367d97c64fa7b5d5, arg4_m367d97c64fa7b5d5, local9_4_m367d97c64fa7b5d5
      );
      VoxelShape local14_9_m367d97c64fa7b5d5 = Block.box(
         local8_3_m367d97c64fa7b5d5, arg3_m367d97c64fa7b5d5, local8_3_m367d97c64fa7b5d5, 16.0, arg4_m367d97c64fa7b5d5, local9_4_m367d97c64fa7b5d5
      );
      VoxelShape local15_10_m367d97c64fa7b5d5 = Shapes.or(local11_6_m367d97c64fa7b5d5, local14_9_m367d97c64fa7b5d5);
      VoxelShape local16_11_m367d97c64fa7b5d5 = Shapes.or(local12_7_m367d97c64fa7b5d5, local13_8_m367d97c64fa7b5d5);
      VoxelShape[] local17_12_m367d97c64fa7b5d5 = new VoxelShape[]{
         Shapes.empty(),
         local12_7_m367d97c64fa7b5d5,
         local13_8_m367d97c64fa7b5d5,
         local16_11_m367d97c64fa7b5d5,
         local11_6_m367d97c64fa7b5d5,
         Shapes.or(local12_7_m367d97c64fa7b5d5, local11_6_m367d97c64fa7b5d5),
         Shapes.or(local13_8_m367d97c64fa7b5d5, local11_6_m367d97c64fa7b5d5),
         Shapes.or(local16_11_m367d97c64fa7b5d5, local11_6_m367d97c64fa7b5d5),
         local14_9_m367d97c64fa7b5d5,
         Shapes.or(local12_7_m367d97c64fa7b5d5, local14_9_m367d97c64fa7b5d5),
         Shapes.or(local13_8_m367d97c64fa7b5d5, local14_9_m367d97c64fa7b5d5),
         Shapes.or(local16_11_m367d97c64fa7b5d5, local14_9_m367d97c64fa7b5d5),
         local15_10_m367d97c64fa7b5d5,
         Shapes.or(local12_7_m367d97c64fa7b5d5, local15_10_m367d97c64fa7b5d5),
         Shapes.or(local13_8_m367d97c64fa7b5d5, local15_10_m367d97c64fa7b5d5),
         Shapes.or(local16_11_m367d97c64fa7b5d5, local15_10_m367d97c64fa7b5d5)
      };

      for (int local18_13_m367d97c64fa7b5d5 = 0; local18_13_m367d97c64fa7b5d5 < 16; local18_13_m367d97c64fa7b5d5++) {
         local17_12_m367d97c64fa7b5d5[local18_13_m367d97c64fa7b5d5] = Shapes.or(
            local10_5_m367d97c64fa7b5d5, local17_12_m367d97c64fa7b5d5[local18_13_m367d97c64fa7b5d5]
         );
      }

      return local17_12_m367d97c64fa7b5d5;
   }
}
