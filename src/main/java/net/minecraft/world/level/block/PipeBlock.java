package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class PipeBlock extends Block {
   private static final Direction[] DIRECTIONS = Direction.values();
   public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
   public static final BooleanProperty EAST = BlockStateProperties.EAST;
   public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
   public static final BooleanProperty WEST = BlockStateProperties.WEST;
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(
      Util.make(Maps.newEnumMap(Direction.class), arg0_m3a91a593040f5b09 -> {
         arg0_m3a91a593040f5b09.put(Direction.NORTH, NORTH);
         arg0_m3a91a593040f5b09.put(Direction.EAST, EAST);
         arg0_m3a91a593040f5b09.put(Direction.SOUTH, SOUTH);
         arg0_m3a91a593040f5b09.put(Direction.WEST, WEST);
         arg0_m3a91a593040f5b09.put(Direction.UP, UP);
         arg0_m3a91a593040f5b09.put(Direction.DOWN, DOWN);
      })
   );
   protected final VoxelShape[] shapeByIndex;

   protected int getAABBIndex(BlockState arg0_mfd7d105f1ab26b4f) {
      int local2_1_mfd7d105f1ab26b4f = 0;

      for (int local3_2_mfd7d105f1ab26b4f = 0; local3_2_mfd7d105f1ab26b4f < DIRECTIONS.length; local3_2_mfd7d105f1ab26b4f++) {
         if (arg0_mfd7d105f1ab26b4f.getValue(PROPERTY_BY_DIRECTION.get(DIRECTIONS[local3_2_mfd7d105f1ab26b4f]))) {
            local2_1_mfd7d105f1ab26b4f |= 1 << local3_2_mfd7d105f1ab26b4f;
         }
      }

      return local2_1_mfd7d105f1ab26b4f;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m3f1a70ba3cb28e17, BlockGetter arg1_m3f1a70ba3cb28e17, BlockPos arg2_m3f1a70ba3cb28e17, CollisionContext arg3_m3f1a70ba3cb28e17
   ) {
      return this.shapeByIndex[this.getAABBIndex(arg0_m3f1a70ba3cb28e17)];
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_me43cd9473fe5023f) {
      return false;
   }

   private VoxelShape[] makeShapes(float arg0_md7b2fb63bf8de92d) {
      float local2_1_md7b2fb63bf8de92d = 0.5F - arg0_md7b2fb63bf8de92d;
      float local3_2_md7b2fb63bf8de92d = 0.5F + arg0_md7b2fb63bf8de92d;
      VoxelShape local4_3_md7b2fb63bf8de92d = Block.box(
         local2_1_md7b2fb63bf8de92d * 16.0F,
         local2_1_md7b2fb63bf8de92d * 16.0F,
         local2_1_md7b2fb63bf8de92d * 16.0F,
         local3_2_md7b2fb63bf8de92d * 16.0F,
         local3_2_md7b2fb63bf8de92d * 16.0F,
         local3_2_md7b2fb63bf8de92d * 16.0F
      );
      VoxelShape[] local5_4_md7b2fb63bf8de92d = new VoxelShape[DIRECTIONS.length];

      for (int local6_5_md7b2fb63bf8de92d = 0; local6_5_md7b2fb63bf8de92d < DIRECTIONS.length; local6_5_md7b2fb63bf8de92d++) {
         Direction local7_6_md7b2fb63bf8de92d = DIRECTIONS[local6_5_md7b2fb63bf8de92d];
         local5_4_md7b2fb63bf8de92d[local6_5_md7b2fb63bf8de92d] = Shapes.box(
            0.5 + Math.min(-arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepX() * 0.5),
            0.5 + Math.min(-arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepY() * 0.5),
            0.5 + Math.min(-arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepZ() * 0.5),
            0.5 + Math.max(arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepX() * 0.5),
            0.5 + Math.max(arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepY() * 0.5),
            0.5 + Math.max(arg0_md7b2fb63bf8de92d, local7_6_md7b2fb63bf8de92d.getStepZ() * 0.5)
         );
      }

      VoxelShape[] local6_9_md7b2fb63bf8de92d = new VoxelShape[64];

      for (int local7_10_md7b2fb63bf8de92d = 0; local7_10_md7b2fb63bf8de92d < 64; local7_10_md7b2fb63bf8de92d++) {
         VoxelShape local8_11_md7b2fb63bf8de92d = local4_3_md7b2fb63bf8de92d;

         for (int local9_12_md7b2fb63bf8de92d = 0; local9_12_md7b2fb63bf8de92d < DIRECTIONS.length; local9_12_md7b2fb63bf8de92d++) {
            if ((local7_10_md7b2fb63bf8de92d & 1 << local9_12_md7b2fb63bf8de92d) != 0) {
               local8_11_md7b2fb63bf8de92d = Shapes.or(local8_11_md7b2fb63bf8de92d, local5_4_md7b2fb63bf8de92d[local9_12_md7b2fb63bf8de92d]);
            }
         }

         local6_9_md7b2fb63bf8de92d[local7_10_md7b2fb63bf8de92d] = local8_11_md7b2fb63bf8de92d;
      }

      return local6_9_md7b2fb63bf8de92d;
   }

   protected PipeBlock(float arg0_m3d51401b6217193c, BlockBehaviour.Properties arg1_m3d51401b6217193c) {
      super(arg1_m3d51401b6217193c);
      this.shapeByIndex = this.makeShapes(arg0_m3d51401b6217193c);
   }

   @Override
   protected abstract MapCodec<? extends PipeBlock> codec();
}
