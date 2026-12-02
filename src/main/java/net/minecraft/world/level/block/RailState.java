package net.minecraft.world.level.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

public class RailState {
   private final Level level;
   private final BlockPos pos;
   private final BaseRailBlock block;
   private BlockState state;
   private final boolean isStraight;
   private final List<BlockPos> connections = Lists.newArrayList();

   @Nullable
   private RailState getRail(BlockPos arg0_m24f0226911cc04bd) {
      BlockState local2_1_m24f0226911cc04bd = this.level.getBlockState(arg0_m24f0226911cc04bd);
      if (BaseRailBlock.isRail(local2_1_m24f0226911cc04bd)) {
         return new RailState(this.level, arg0_m24f0226911cc04bd, local2_1_m24f0226911cc04bd);
      }

      BlockPos local3_3_m24f0226911cc04bd = arg0_m24f0226911cc04bd.above();
      local2_1_m24f0226911cc04bd = this.level.getBlockState(local3_3_m24f0226911cc04bd);
      if (BaseRailBlock.isRail(local2_1_m24f0226911cc04bd)) {
         return new RailState(this.level, local3_3_m24f0226911cc04bd, local2_1_m24f0226911cc04bd);
      }

      local3_3_m24f0226911cc04bd = arg0_m24f0226911cc04bd.below();
      local2_1_m24f0226911cc04bd = this.level.getBlockState(local3_3_m24f0226911cc04bd);
      return BaseRailBlock.isRail(local2_1_m24f0226911cc04bd) ? new RailState(this.level, local3_3_m24f0226911cc04bd, local2_1_m24f0226911cc04bd) : null;
   }

   private void removeSoftConnections() {
      for (int local1_1_m136d8534b8e0fcc2 = 0; local1_1_m136d8534b8e0fcc2 < this.connections.size(); local1_1_m136d8534b8e0fcc2++) {
         RailState local2_2_m136d8534b8e0fcc2 = this.getRail(this.connections.get(local1_1_m136d8534b8e0fcc2));
         if (local2_2_m136d8534b8e0fcc2 != null && local2_2_m136d8534b8e0fcc2.connectsTo(this)) {
            this.connections.set(local1_1_m136d8534b8e0fcc2, local2_2_m136d8534b8e0fcc2.pos);
         } else {
            this.connections.remove(local1_1_m136d8534b8e0fcc2--);
         }
      }
   }

   public List<BlockPos> getConnections() {
      return this.connections;
   }

   public BlockState getState() {
      return this.state;
   }

   public RailState place(boolean arg0_m1e8af6fd54d7f4b5, boolean arg1_m1e8af6fd54d7f4b5, RailShape arg2_m1e8af6fd54d7f4b5) {
      BlockPos local4_1_m1e8af6fd54d7f4b5 = this.pos.north();
      BlockPos local5_2_m1e8af6fd54d7f4b5 = this.pos.south();
      BlockPos local6_3_m1e8af6fd54d7f4b5 = this.pos.west();
      BlockPos local7_4_m1e8af6fd54d7f4b5 = this.pos.east();
      boolean local8_5_m1e8af6fd54d7f4b5 = this.hasNeighborRail(local4_1_m1e8af6fd54d7f4b5);
      boolean local9_6_m1e8af6fd54d7f4b5 = this.hasNeighborRail(local5_2_m1e8af6fd54d7f4b5);
      boolean local10_7_m1e8af6fd54d7f4b5 = this.hasNeighborRail(local6_3_m1e8af6fd54d7f4b5);
      boolean local11_8_m1e8af6fd54d7f4b5 = this.hasNeighborRail(local7_4_m1e8af6fd54d7f4b5);
      RailShape local12_9_m1e8af6fd54d7f4b5 = null;
      boolean local13_13_m1e8af6fd54d7f4b5 = local8_5_m1e8af6fd54d7f4b5 || local9_6_m1e8af6fd54d7f4b5;
      boolean local14_17_m1e8af6fd54d7f4b5 = local10_7_m1e8af6fd54d7f4b5 || local11_8_m1e8af6fd54d7f4b5;
      if (local13_13_m1e8af6fd54d7f4b5 && !local14_17_m1e8af6fd54d7f4b5) {
         local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_SOUTH;
      }

      if (local14_17_m1e8af6fd54d7f4b5 && !local13_13_m1e8af6fd54d7f4b5) {
         local12_9_m1e8af6fd54d7f4b5 = RailShape.EAST_WEST;
      }

      boolean local15_22_m1e8af6fd54d7f4b5 = local9_6_m1e8af6fd54d7f4b5 && local11_8_m1e8af6fd54d7f4b5;
      boolean local16_25_m1e8af6fd54d7f4b5 = local9_6_m1e8af6fd54d7f4b5 && local10_7_m1e8af6fd54d7f4b5;
      boolean local17_28_m1e8af6fd54d7f4b5 = local8_5_m1e8af6fd54d7f4b5 && local11_8_m1e8af6fd54d7f4b5;
      boolean local18_31_m1e8af6fd54d7f4b5 = local8_5_m1e8af6fd54d7f4b5 && local10_7_m1e8af6fd54d7f4b5;
      if (!this.isStraight) {
         if (local15_22_m1e8af6fd54d7f4b5 && !local8_5_m1e8af6fd54d7f4b5 && !local10_7_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_EAST;
         }

         if (local16_25_m1e8af6fd54d7f4b5 && !local8_5_m1e8af6fd54d7f4b5 && !local11_8_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_WEST;
         }

         if (local18_31_m1e8af6fd54d7f4b5 && !local9_6_m1e8af6fd54d7f4b5 && !local11_8_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_WEST;
         }

         if (local17_28_m1e8af6fd54d7f4b5 && !local9_6_m1e8af6fd54d7f4b5 && !local10_7_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_EAST;
         }
      }

      if (local12_9_m1e8af6fd54d7f4b5 == null) {
         if (local13_13_m1e8af6fd54d7f4b5 && local14_17_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = arg2_m1e8af6fd54d7f4b5;
         } else if (local13_13_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_SOUTH;
         } else if (local14_17_m1e8af6fd54d7f4b5) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.EAST_WEST;
         }

         if (!this.isStraight) {
            if (arg0_m1e8af6fd54d7f4b5) {
               if (local15_22_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_EAST;
               }

               if (local16_25_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_WEST;
               }

               if (local17_28_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_EAST;
               }

               if (local18_31_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_WEST;
               }
            } else {
               if (local18_31_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_WEST;
               }

               if (local17_28_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.NORTH_EAST;
               }

               if (local16_25_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_WEST;
               }

               if (local15_22_m1e8af6fd54d7f4b5) {
                  local12_9_m1e8af6fd54d7f4b5 = RailShape.SOUTH_EAST;
               }
            }
         }
      }

      if (local12_9_m1e8af6fd54d7f4b5 == RailShape.NORTH_SOUTH) {
         if (BaseRailBlock.isRail(this.level, local4_1_m1e8af6fd54d7f4b5.above())) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.ASCENDING_NORTH;
         }

         if (BaseRailBlock.isRail(this.level, local5_2_m1e8af6fd54d7f4b5.above())) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.ASCENDING_SOUTH;
         }
      }

      if (local12_9_m1e8af6fd54d7f4b5 == RailShape.EAST_WEST) {
         if (BaseRailBlock.isRail(this.level, local7_4_m1e8af6fd54d7f4b5.above())) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.ASCENDING_EAST;
         }

         if (BaseRailBlock.isRail(this.level, local6_3_m1e8af6fd54d7f4b5.above())) {
            local12_9_m1e8af6fd54d7f4b5 = RailShape.ASCENDING_WEST;
         }
      }

      if (local12_9_m1e8af6fd54d7f4b5 == null) {
         local12_9_m1e8af6fd54d7f4b5 = arg2_m1e8af6fd54d7f4b5;
      }

      this.updateConnections(local12_9_m1e8af6fd54d7f4b5);
      this.state = this.state.setValue(this.block.getShapeProperty(), local12_9_m1e8af6fd54d7f4b5);
      if (arg1_m1e8af6fd54d7f4b5 || this.level.getBlockState(this.pos) != this.state) {
         this.level.setBlock(this.pos, this.state, 3);

         for (int local19_53_m1e8af6fd54d7f4b5 = 0; local19_53_m1e8af6fd54d7f4b5 < this.connections.size(); local19_53_m1e8af6fd54d7f4b5++) {
            RailState local20_54_m1e8af6fd54d7f4b5 = this.getRail(this.connections.get(local19_53_m1e8af6fd54d7f4b5));
            if (local20_54_m1e8af6fd54d7f4b5 != null) {
               local20_54_m1e8af6fd54d7f4b5.removeSoftConnections();
               if (local20_54_m1e8af6fd54d7f4b5.canConnectTo(this)) {
                  local20_54_m1e8af6fd54d7f4b5.connectTo(this);
               }
            }
         }
      }

      return this;
   }

   protected int countPotentialConnections() {
      int local1_1_m55148a0a41a9a4b1 = 0;

      for (Direction local3_3_m55148a0a41a9a4b1 : Direction.Plane.HORIZONTAL) {
         if (this.hasRail(this.pos.relative(local3_3_m55148a0a41a9a4b1))) {
            local1_1_m55148a0a41a9a4b1++;
         }
      }

      return local1_1_m55148a0a41a9a4b1;
   }

   private void connectTo(RailState arg0_m58186163aa50aa0a) {
      this.connections.add(arg0_m58186163aa50aa0a.pos);
      BlockPos local2_1_m58186163aa50aa0a = this.pos.north();
      BlockPos local3_2_m58186163aa50aa0a = this.pos.south();
      BlockPos local4_3_m58186163aa50aa0a = this.pos.west();
      BlockPos local5_4_m58186163aa50aa0a = this.pos.east();
      boolean local6_5_m58186163aa50aa0a = this.hasConnection(local2_1_m58186163aa50aa0a);
      boolean local7_6_m58186163aa50aa0a = this.hasConnection(local3_2_m58186163aa50aa0a);
      boolean local8_7_m58186163aa50aa0a = this.hasConnection(local4_3_m58186163aa50aa0a);
      boolean local9_8_m58186163aa50aa0a = this.hasConnection(local5_4_m58186163aa50aa0a);
      RailShape local10_9_m58186163aa50aa0a = null;
      if (local6_5_m58186163aa50aa0a || local7_6_m58186163aa50aa0a) {
         local10_9_m58186163aa50aa0a = RailShape.NORTH_SOUTH;
      }

      if (local8_7_m58186163aa50aa0a || local9_8_m58186163aa50aa0a) {
         local10_9_m58186163aa50aa0a = RailShape.EAST_WEST;
      }

      if (!this.isStraight) {
         if (local7_6_m58186163aa50aa0a && local9_8_m58186163aa50aa0a && !local6_5_m58186163aa50aa0a && !local8_7_m58186163aa50aa0a) {
            local10_9_m58186163aa50aa0a = RailShape.SOUTH_EAST;
         }

         if (local7_6_m58186163aa50aa0a && local8_7_m58186163aa50aa0a && !local6_5_m58186163aa50aa0a && !local9_8_m58186163aa50aa0a) {
            local10_9_m58186163aa50aa0a = RailShape.SOUTH_WEST;
         }

         if (local6_5_m58186163aa50aa0a && local8_7_m58186163aa50aa0a && !local7_6_m58186163aa50aa0a && !local9_8_m58186163aa50aa0a) {
            local10_9_m58186163aa50aa0a = RailShape.NORTH_WEST;
         }

         if (local6_5_m58186163aa50aa0a && local9_8_m58186163aa50aa0a && !local7_6_m58186163aa50aa0a && !local8_7_m58186163aa50aa0a) {
            local10_9_m58186163aa50aa0a = RailShape.NORTH_EAST;
         }
      }

      if (local10_9_m58186163aa50aa0a == RailShape.NORTH_SOUTH) {
         if (BaseRailBlock.isRail(this.level, local2_1_m58186163aa50aa0a.above())) {
            local10_9_m58186163aa50aa0a = RailShape.ASCENDING_NORTH;
         }

         if (BaseRailBlock.isRail(this.level, local3_2_m58186163aa50aa0a.above())) {
            local10_9_m58186163aa50aa0a = RailShape.ASCENDING_SOUTH;
         }
      }

      if (local10_9_m58186163aa50aa0a == RailShape.EAST_WEST) {
         if (BaseRailBlock.isRail(this.level, local5_4_m58186163aa50aa0a.above())) {
            local10_9_m58186163aa50aa0a = RailShape.ASCENDING_EAST;
         }

         if (BaseRailBlock.isRail(this.level, local4_3_m58186163aa50aa0a.above())) {
            local10_9_m58186163aa50aa0a = RailShape.ASCENDING_WEST;
         }
      }

      if (local10_9_m58186163aa50aa0a == null) {
         local10_9_m58186163aa50aa0a = RailShape.NORTH_SOUTH;
      }

      this.state = this.state.setValue(this.block.getShapeProperty(), local10_9_m58186163aa50aa0a);
      this.level.setBlock(this.pos, this.state, 3);
   }

   private boolean hasNeighborRail(BlockPos arg0_m9ecc5bf4a03a865d) {
      RailState local2_1_m9ecc5bf4a03a865d = this.getRail(arg0_m9ecc5bf4a03a865d);
      if (local2_1_m9ecc5bf4a03a865d == null) {
         return false;
      }

      local2_1_m9ecc5bf4a03a865d.removeSoftConnections();
      return local2_1_m9ecc5bf4a03a865d.canConnectTo(this);
   }

   private boolean hasRail(BlockPos arg0_m1e045ae61fb7e54b) {
      return BaseRailBlock.isRail(this.level, arg0_m1e045ae61fb7e54b)
         || BaseRailBlock.isRail(this.level, arg0_m1e045ae61fb7e54b.above())
         || BaseRailBlock.isRail(this.level, arg0_m1e045ae61fb7e54b.below());
   }

   public RailState(Level arg0_m4ebcbffd037a1377, BlockPos arg1_m4ebcbffd037a1377, BlockState arg2_m4ebcbffd037a1377) {
      this.level = arg0_m4ebcbffd037a1377;
      this.pos = arg1_m4ebcbffd037a1377;
      this.state = arg2_m4ebcbffd037a1377;
      this.block = (BaseRailBlock)arg2_m4ebcbffd037a1377.getBlock();
      RailShape local4_1_m4ebcbffd037a1377 = arg2_m4ebcbffd037a1377.getValue(this.block.getShapeProperty());
      this.isStraight = this.block.isStraight();
      this.updateConnections(local4_1_m4ebcbffd037a1377);
   }

   private boolean connectsTo(RailState arg0_m011b1654d9508e09) {
      return this.hasConnection(arg0_m011b1654d9508e09.pos);
   }

   private boolean hasConnection(BlockPos arg0_m1a4b80a931a031c1) {
      for (int local2_1_m1a4b80a931a031c1 = 0; local2_1_m1a4b80a931a031c1 < this.connections.size(); local2_1_m1a4b80a931a031c1++) {
         BlockPos local3_2_m1a4b80a931a031c1 = this.connections.get(local2_1_m1a4b80a931a031c1);
         if (local3_2_m1a4b80a931a031c1.getX() == arg0_m1a4b80a931a031c1.getX() && local3_2_m1a4b80a931a031c1.getZ() == arg0_m1a4b80a931a031c1.getZ()) {
            return true;
         }
      }

      return false;
   }

   private boolean canConnectTo(RailState arg0_mc7c630e88af6e79c) {
      return this.connectsTo(arg0_mc7c630e88af6e79c) || this.connections.size() != 2;
   }

   private void updateConnections(RailShape arg0_mc0c416841ad0d257) {
      this.connections.clear();
      switch (arg0_mc0c416841ad0d257) {
         case NORTH_SOUTH:
            this.connections.add(this.pos.north());
            this.connections.add(this.pos.south());
            break;
         case EAST_WEST:
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.east());
            break;
         case ASCENDING_EAST:
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.east().above());
            break;
         case ASCENDING_WEST:
            this.connections.add(this.pos.west().above());
            this.connections.add(this.pos.east());
            break;
         case ASCENDING_NORTH:
            this.connections.add(this.pos.north().above());
            this.connections.add(this.pos.south());
            break;
         case ASCENDING_SOUTH:
            this.connections.add(this.pos.north());
            this.connections.add(this.pos.south().above());
            break;
         case SOUTH_EAST:
            this.connections.add(this.pos.east());
            this.connections.add(this.pos.south());
            break;
         case SOUTH_WEST:
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.south());
            break;
         case NORTH_WEST:
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.north());
            break;
         case NORTH_EAST:
            this.connections.add(this.pos.east());
            this.connections.add(this.pos.north());
      }
   }
}
