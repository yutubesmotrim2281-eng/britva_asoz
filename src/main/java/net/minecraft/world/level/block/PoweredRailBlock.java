package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;

public class PoweredRailBlock extends BaseRailBlock {
   public static final MapCodec<PoweredRailBlock> CODEC = simpleCodec(PoweredRailBlock::new);
   public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   protected boolean findPoweredRailSignal(
      Level arg0_m6191f2ed959284d9,
      BlockPos arg1_m6191f2ed959284d9,
      BlockState arg2_m6191f2ed959284d9,
      boolean arg3_m6191f2ed959284d9,
      int arg4_m6191f2ed959284d9
   ) {
      if (arg4_m6191f2ed959284d9 >= 8) {
         return false;
      }

      int local6_2_m6191f2ed959284d9 = arg1_m6191f2ed959284d9.getX();
      int local7_3_m6191f2ed959284d9 = arg1_m6191f2ed959284d9.getY();
      int local8_4_m6191f2ed959284d9 = arg1_m6191f2ed959284d9.getZ();
      boolean local9_5_m6191f2ed959284d9 = true;
      RailShape local10_6_m6191f2ed959284d9 = arg2_m6191f2ed959284d9.getValue(SHAPE);
      switch (local10_6_m6191f2ed959284d9) {
         case NORTH_SOUTH:
            if (arg3_m6191f2ed959284d9) {
               local8_4_m6191f2ed959284d9++;
            } else {
               local8_4_m6191f2ed959284d9--;
            }
            break;
         case EAST_WEST:
            if (arg3_m6191f2ed959284d9) {
               local6_2_m6191f2ed959284d9--;
            } else {
               local6_2_m6191f2ed959284d9++;
            }
            break;
         case ASCENDING_EAST:
            if (arg3_m6191f2ed959284d9) {
               local6_2_m6191f2ed959284d9--;
            } else {
               local6_2_m6191f2ed959284d9++;
               local7_3_m6191f2ed959284d9++;
               local9_5_m6191f2ed959284d9 = false;
            }

            local10_6_m6191f2ed959284d9 = RailShape.EAST_WEST;
            break;
         case ASCENDING_WEST:
            if (arg3_m6191f2ed959284d9) {
               local6_2_m6191f2ed959284d9--;
               local7_3_m6191f2ed959284d9++;
               local9_5_m6191f2ed959284d9 = false;
            } else {
               local6_2_m6191f2ed959284d9++;
            }

            local10_6_m6191f2ed959284d9 = RailShape.EAST_WEST;
            break;
         case ASCENDING_NORTH:
            if (arg3_m6191f2ed959284d9) {
               local8_4_m6191f2ed959284d9++;
            } else {
               local8_4_m6191f2ed959284d9--;
               local7_3_m6191f2ed959284d9++;
               local9_5_m6191f2ed959284d9 = false;
            }

            local10_6_m6191f2ed959284d9 = RailShape.NORTH_SOUTH;
            break;
         case ASCENDING_SOUTH:
            if (arg3_m6191f2ed959284d9) {
               local8_4_m6191f2ed959284d9++;
               local7_3_m6191f2ed959284d9++;
               local9_5_m6191f2ed959284d9 = false;
            } else {
               local8_4_m6191f2ed959284d9--;
            }

            local10_6_m6191f2ed959284d9 = RailShape.NORTH_SOUTH;
      }

      return this.isSameRailWithPower(
            arg0_m6191f2ed959284d9,
            new BlockPos(local6_2_m6191f2ed959284d9, local7_3_m6191f2ed959284d9, local8_4_m6191f2ed959284d9),
            arg3_m6191f2ed959284d9,
            arg4_m6191f2ed959284d9,
            local10_6_m6191f2ed959284d9
         )
         ? true
         : local9_5_m6191f2ed959284d9
            && this.isSameRailWithPower(
               arg0_m6191f2ed959284d9,
               new BlockPos(local6_2_m6191f2ed959284d9, local7_3_m6191f2ed959284d9 - 1, local8_4_m6191f2ed959284d9),
               arg3_m6191f2ed959284d9,
               arg4_m6191f2ed959284d9,
               local10_6_m6191f2ed959284d9
            );
   }

   @Override
   public MapCodec<PoweredRailBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m653f98baaadd0891) {
      arg0_m653f98baaadd0891.add(SHAPE, POWERED, WATERLOGGED);
   }

   @Override
   protected BlockState mirror(BlockState arg0_mf642e1fa5e50f695, Mirror arg1_mf642e1fa5e50f695) {
      RailShape local3_1_mf642e1fa5e50f695 = arg0_mf642e1fa5e50f695.getValue(SHAPE);
      switch (arg1_mf642e1fa5e50f695) {
         case LEFT_RIGHT:
            switch (local3_1_mf642e1fa5e50f695) {
               case ASCENDING_NORTH:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_SOUTH:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case SOUTH_EAST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.NORTH_EAST);
               case SOUTH_WEST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.NORTH_WEST);
               case NORTH_WEST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.SOUTH_WEST);
               case NORTH_EAST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.SOUTH_EAST);
               default:
                  return super.mirror(arg0_mf642e1fa5e50f695, arg1_mf642e1fa5e50f695);
            }
         case FRONT_BACK:
            switch (local3_1_mf642e1fa5e50f695) {
               case ASCENDING_EAST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_WEST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_NORTH:
               case ASCENDING_SOUTH:
               default:
                  break;
               case SOUTH_EAST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.SOUTH_WEST);
               case SOUTH_WEST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_WEST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_EAST:
                  return arg0_mf642e1fa5e50f695.setValue(SHAPE, RailShape.NORTH_WEST);
            }
         default:
            return super.mirror(arg0_mf642e1fa5e50f695, arg1_mf642e1fa5e50f695);
      }
   }

   @Override
   protected void updateState(BlockState arg0_m287ef0a20de120d1, Level arg1_m287ef0a20de120d1, BlockPos arg2_m287ef0a20de120d1, Block arg3_m287ef0a20de120d1) {
      boolean local5_1_m287ef0a20de120d1 = arg0_m287ef0a20de120d1.getValue(POWERED);
      boolean local6_5_m287ef0a20de120d1 = arg1_m287ef0a20de120d1.hasNeighborSignal(arg2_m287ef0a20de120d1)
         || this.findPoweredRailSignal(arg1_m287ef0a20de120d1, arg2_m287ef0a20de120d1, arg0_m287ef0a20de120d1, true, 0)
         || this.findPoweredRailSignal(arg1_m287ef0a20de120d1, arg2_m287ef0a20de120d1, arg0_m287ef0a20de120d1, false, 0);
      if (local6_5_m287ef0a20de120d1 != local5_1_m287ef0a20de120d1) {
         arg1_m287ef0a20de120d1.setBlock(arg2_m287ef0a20de120d1, arg0_m287ef0a20de120d1.setValue(POWERED, local6_5_m287ef0a20de120d1), 3);
         arg1_m287ef0a20de120d1.updateNeighborsAt(arg2_m287ef0a20de120d1.below(), this);
         if (arg0_m287ef0a20de120d1.getValue(SHAPE).isSlope()) {
            arg1_m287ef0a20de120d1.updateNeighborsAt(arg2_m287ef0a20de120d1.above(), this);
         }
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_mdedc5c96c6b33543, Rotation arg1_mdedc5c96c6b33543) {
      switch (arg1_mdedc5c96c6b33543) {
         case CLOCKWISE_180:
            switch ((RailShape)arg0_mdedc5c96c6b33543.getValue(SHAPE)) {
               case ASCENDING_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_NORTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_SOUTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case SOUTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_WEST);
               case SOUTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_WEST);
            }
         case COUNTERCLOCKWISE_90:
            switch ((RailShape)arg0_mdedc5c96c6b33543.getValue(SHAPE)) {
               case NORTH_SOUTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.EAST_WEST);
               case EAST_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_SOUTH);
               case ASCENDING_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case ASCENDING_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_NORTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_SOUTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case SOUTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_EAST);
               case SOUTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_WEST);
               case NORTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_WEST);
            }
         case CLOCKWISE_90:
            switch ((RailShape)arg0_mdedc5c96c6b33543.getValue(SHAPE)) {
               case NORTH_SOUTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.EAST_WEST);
               case EAST_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_SOUTH);
               case ASCENDING_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case ASCENDING_NORTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_SOUTH:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case SOUTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_WEST);
               case SOUTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_WEST);
               case NORTH_WEST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_EAST:
                  return arg0_mdedc5c96c6b33543.setValue(SHAPE, RailShape.SOUTH_EAST);
            }
         default:
            return arg0_mdedc5c96c6b33543;
      }
   }

   protected PoweredRailBlock(BlockBehaviour.Properties arg0_mdb97e151d23cfb35) {
      super(true, arg0_mdb97e151d23cfb35);
      this.registerDefaultState(this.stateDefinition.any().setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(POWERED, false).setValue(WATERLOGGED, false));
   }

   protected boolean isSameRailWithPower(
      Level arg0_mba77ec9a6a4cf261,
      BlockPos arg1_mba77ec9a6a4cf261,
      boolean arg2_mba77ec9a6a4cf261,
      int arg3_mba77ec9a6a4cf261,
      RailShape arg4_mba77ec9a6a4cf261
   ) {
      BlockState local6_1_mba77ec9a6a4cf261 = arg0_mba77ec9a6a4cf261.getBlockState(arg1_mba77ec9a6a4cf261);
      if (!local6_1_mba77ec9a6a4cf261.is(this)) {
         return false;
      }

      RailShape local7_3_mba77ec9a6a4cf261 = local6_1_mba77ec9a6a4cf261.getValue(SHAPE);
      if (arg4_mba77ec9a6a4cf261 != RailShape.EAST_WEST
         || local7_3_mba77ec9a6a4cf261 != RailShape.NORTH_SOUTH
            && local7_3_mba77ec9a6a4cf261 != RailShape.ASCENDING_NORTH
            && local7_3_mba77ec9a6a4cf261 != RailShape.ASCENDING_SOUTH) {
         if (arg4_mba77ec9a6a4cf261 != RailShape.NORTH_SOUTH
            || local7_3_mba77ec9a6a4cf261 != RailShape.EAST_WEST
               && local7_3_mba77ec9a6a4cf261 != RailShape.ASCENDING_EAST
               && local7_3_mba77ec9a6a4cf261 != RailShape.ASCENDING_WEST) {
            if (!local6_1_mba77ec9a6a4cf261.getValue(POWERED)) {
               return false;
            } else {
               return arg0_mba77ec9a6a4cf261.hasNeighborSignal(arg1_mba77ec9a6a4cf261)
                  ? true
                  : this.findPoweredRailSignal(
                     arg0_mba77ec9a6a4cf261, arg1_mba77ec9a6a4cf261, local6_1_mba77ec9a6a4cf261, arg2_mba77ec9a6a4cf261, arg3_mba77ec9a6a4cf261 + 1
                  );
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public Property<RailShape> getShapeProperty() {
      return SHAPE;
   }
}
