package net.minecraft.world.level.redstone;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

public class ExperimentalRedstoneWireEvaluator extends RedstoneWireEvaluator {
   private final Deque<BlockPos> wiresToTurnOff = new ArrayDeque<>();
   private final Deque<BlockPos> wiresToTurnOn = new ArrayDeque<>();
   private final Object2IntMap<BlockPos> updatedWires = new Object2IntLinkedOpenHashMap<>();

   private static boolean isConnected(BlockState arg0_ma8aa550414841e35, Direction arg1_ma8aa550414841e35) {
      EnumProperty<RedstoneSide> local2_1_ma8aa550414841e35 = RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(arg1_ma8aa550414841e35);
      return local2_1_ma8aa550414841e35 == null
         ? arg1_ma8aa550414841e35 == Direction.DOWN
         : arg0_ma8aa550414841e35.getValue(local2_1_ma8aa550414841e35).isConnected();
   }

   public ExperimentalRedstoneWireEvaluator(RedStoneWireBlock arg0_ma951f6630c5e056f) {
      super(arg0_ma951f6630c5e056f);
   }

   private void causeNeighborUpdates(Level arg0_m536efc70d99246ff) {
      this.updatedWires
         .forEach(
            (arg1_m43f1d32e2ede0660, arg2_m43f1d32e2ede0660) -> {
               Orientation local4_1_m43f1d32e2ede0660 = unpackOrientation(arg2_m43f1d32e2ede0660);
               BlockState local5_2_m43f1d32e2ede0660 = arg0_m536efc70d99246ff.getBlockState(arg1_m43f1d32e2ede0660);

               for (Direction local7_4_m43f1d32e2ede0660 : local4_1_m43f1d32e2ede0660.getDirections()) {
                  if (isConnected(local5_2_m43f1d32e2ede0660, local7_4_m43f1d32e2ede0660)) {
                     BlockPos local8_5_m43f1d32e2ede0660 = arg1_m43f1d32e2ede0660.relative(local7_4_m43f1d32e2ede0660);
                     BlockState local9_6_m43f1d32e2ede0660 = arg0_m536efc70d99246ff.getBlockState(local8_5_m43f1d32e2ede0660);
                     Orientation local10_7_m43f1d32e2ede0660 = local4_1_m43f1d32e2ede0660.withFrontPreserveUp(local7_4_m43f1d32e2ede0660);
                     arg0_m536efc70d99246ff.neighborChanged(
                        local9_6_m43f1d32e2ede0660, local8_5_m43f1d32e2ede0660, this.wireBlock, local10_7_m43f1d32e2ede0660, false
                     );
                     if (local9_6_m43f1d32e2ede0660.isRedstoneConductor(arg0_m536efc70d99246ff, local8_5_m43f1d32e2ede0660)) {
                        for (Direction local12_9_m43f1d32e2ede0660 : local10_7_m43f1d32e2ede0660.getDirections()) {
                           if (local12_9_m43f1d32e2ede0660 != local7_4_m43f1d32e2ede0660.getOpposite()) {
                              arg0_m536efc70d99246ff.neighborChanged(
                                 local8_5_m43f1d32e2ede0660.relative(local12_9_m43f1d32e2ede0660),
                                 this.wireBlock,
                                 local10_7_m43f1d32e2ede0660.withFrontPreserveUp(local12_9_m43f1d32e2ede0660)
                              );
                           }
                        }
                     }
                  }
               }
            }
         );
   }

   private void propagateChangeToNeighbors(
      Level arg0_m8aa918a2935f5ee4,
      BlockPos arg1_m8aa918a2935f5ee4,
      int arg2_m8aa918a2935f5ee4,
      Orientation arg3_m8aa918a2935f5ee4,
      boolean arg4_m8aa918a2935f5ee4
   ) {
      for (Direction local7_2_m8aa918a2935f5ee4 : arg3_m8aa918a2935f5ee4.getHorizontalDirections()) {
         BlockPos local8_3_m8aa918a2935f5ee4 = arg1_m8aa918a2935f5ee4.relative(local7_2_m8aa918a2935f5ee4);
         this.enqueueNeighborWire(
            arg0_m8aa918a2935f5ee4,
            local8_3_m8aa918a2935f5ee4,
            arg2_m8aa918a2935f5ee4,
            arg3_m8aa918a2935f5ee4.withFront(local7_2_m8aa918a2935f5ee4),
            arg4_m8aa918a2935f5ee4
         );
      }

      for (Direction local7_7_m8aa918a2935f5ee4 : arg3_m8aa918a2935f5ee4.getVerticalDirections()) {
         BlockPos local8_8_m8aa918a2935f5ee4 = arg1_m8aa918a2935f5ee4.relative(local7_7_m8aa918a2935f5ee4);
         boolean local9_9_m8aa918a2935f5ee4 = arg0_m8aa918a2935f5ee4.getBlockState(local8_8_m8aa918a2935f5ee4)
            .isRedstoneConductor(arg0_m8aa918a2935f5ee4, local8_8_m8aa918a2935f5ee4);

         for (Direction local11_11_m8aa918a2935f5ee4 : arg3_m8aa918a2935f5ee4.getHorizontalDirections()) {
            BlockPos local12_12_m8aa918a2935f5ee4 = arg1_m8aa918a2935f5ee4.relative(local11_11_m8aa918a2935f5ee4);
            if (local7_7_m8aa918a2935f5ee4 == Direction.UP && !local9_9_m8aa918a2935f5ee4) {
               BlockPos local13_13_m8aa918a2935f5ee4 = local8_8_m8aa918a2935f5ee4.relative(local11_11_m8aa918a2935f5ee4);
               this.enqueueNeighborWire(
                  arg0_m8aa918a2935f5ee4,
                  local13_13_m8aa918a2935f5ee4,
                  arg2_m8aa918a2935f5ee4,
                  arg3_m8aa918a2935f5ee4.withFront(local11_11_m8aa918a2935f5ee4),
                  arg4_m8aa918a2935f5ee4
               );
            } else if (local7_7_m8aa918a2935f5ee4 == Direction.DOWN
               && !arg0_m8aa918a2935f5ee4.getBlockState(local12_12_m8aa918a2935f5ee4).isRedstoneConductor(arg0_m8aa918a2935f5ee4, local12_12_m8aa918a2935f5ee4)
               )
             {
               BlockPos local13_16_m8aa918a2935f5ee4 = local8_8_m8aa918a2935f5ee4.relative(local11_11_m8aa918a2935f5ee4);
               this.enqueueNeighborWire(
                  arg0_m8aa918a2935f5ee4,
                  local13_16_m8aa918a2935f5ee4,
                  arg2_m8aa918a2935f5ee4,
                  arg3_m8aa918a2935f5ee4.withFront(local11_11_m8aa918a2935f5ee4),
                  arg4_m8aa918a2935f5ee4
               );
            }
         }
      }
   }

   private static int packOrientationAndPower(Orientation arg0_m51e2eb3754766a3a, int arg1_m51e2eb3754766a3a) {
      return arg0_m51e2eb3754766a3a.getIndex() << 4 | arg1_m51e2eb3754766a3a;
   }

   @Override
   public void updatePowerStrength(
      Level arg0_m67f94222f34d1e5c,
      BlockPos arg1_m67f94222f34d1e5c,
      BlockState arg2_m67f94222f34d1e5c,
      @Nullable Orientation arg3_m67f94222f34d1e5c,
      boolean arg4_m67f94222f34d1e5c
   ) {
      Orientation local6_1_m67f94222f34d1e5c = getInitialOrientation(arg0_m67f94222f34d1e5c, arg3_m67f94222f34d1e5c);
      this.calculateCurrentChanges(arg0_m67f94222f34d1e5c, arg1_m67f94222f34d1e5c, local6_1_m67f94222f34d1e5c);
      ObjectIterator<Entry<BlockPos>> local7_2_m67f94222f34d1e5c = this.updatedWires.object2IntEntrySet().iterator();

      for (boolean local8_3_m67f94222f34d1e5c = true; local7_2_m67f94222f34d1e5c.hasNext(); local8_3_m67f94222f34d1e5c = false) {
         Entry<BlockPos> local9_4_m67f94222f34d1e5c = local7_2_m67f94222f34d1e5c.next();
         BlockPos local10_5_m67f94222f34d1e5c = local9_4_m67f94222f34d1e5c.getKey();
         int local11_6_m67f94222f34d1e5c = local9_4_m67f94222f34d1e5c.getIntValue();
         int local12_7_m67f94222f34d1e5c = unpackPower(local11_6_m67f94222f34d1e5c);
         BlockState local13_8_m67f94222f34d1e5c = arg0_m67f94222f34d1e5c.getBlockState(local10_5_m67f94222f34d1e5c);
         if (local13_8_m67f94222f34d1e5c.is(this.wireBlock)
            && !local13_8_m67f94222f34d1e5c.getValue(RedStoneWireBlock.POWER).equals(local12_7_m67f94222f34d1e5c)) {
            int local14_9_m67f94222f34d1e5c = 2;
            if (!arg4_m67f94222f34d1e5c || !local8_3_m67f94222f34d1e5c) {
               local14_9_m67f94222f34d1e5c |= 128;
            }

            arg0_m67f94222f34d1e5c.setBlock(
               local10_5_m67f94222f34d1e5c,
               local13_8_m67f94222f34d1e5c.setValue(RedStoneWireBlock.POWER, local12_7_m67f94222f34d1e5c),
               local14_9_m67f94222f34d1e5c
            );
         } else {
            local7_2_m67f94222f34d1e5c.remove();
         }
      }

      this.causeNeighborUpdates(arg0_m67f94222f34d1e5c);
   }

   private static Orientation getInitialOrientation(Level arg0_m9078684e08703276, @Nullable Orientation arg1_m9078684e08703276) {
      Orientation local2_1_m9078684e08703276;
      if (arg1_m9078684e08703276 != null) {
         local2_1_m9078684e08703276 = arg1_m9078684e08703276;
      } else {
         local2_1_m9078684e08703276 = Orientation.random(arg0_m9078684e08703276.random);
      }

      return local2_1_m9078684e08703276.withUp(Direction.UP).withSideBias(Orientation.SideBias.LEFT);
   }

   @Override
   protected int getWireSignal(BlockPos arg0_m8df5a4aa168beb0d, BlockState arg1_m8df5a4aa168beb0d) {
      int local3_1_m8df5a4aa168beb0d = this.updatedWires.getOrDefault(arg0_m8df5a4aa168beb0d, -1);
      return local3_1_m8df5a4aa168beb0d != -1 ? unpackPower(local3_1_m8df5a4aa168beb0d) : super.getWireSignal(arg0_m8df5a4aa168beb0d, arg1_m8df5a4aa168beb0d);
   }

   private void calculateCurrentChanges(Level arg0_mb736f06a31d99e01, BlockPos arg1_mb736f06a31d99e01, Orientation arg2_mb736f06a31d99e01) {
      BlockState local4_1_mb736f06a31d99e01 = arg0_mb736f06a31d99e01.getBlockState(arg1_mb736f06a31d99e01);
      if (local4_1_mb736f06a31d99e01.is(this.wireBlock)) {
         this.setPower(arg1_mb736f06a31d99e01, local4_1_mb736f06a31d99e01.getValue(RedStoneWireBlock.POWER), arg2_mb736f06a31d99e01);
         this.wiresToTurnOff.add(arg1_mb736f06a31d99e01);
      } else {
         this.propagateChangeToNeighbors(arg0_mb736f06a31d99e01, arg1_mb736f06a31d99e01, 0, arg2_mb736f06a31d99e01, true);
      }

      while (!this.wiresToTurnOff.isEmpty()) {
         BlockPos local5_4_mb736f06a31d99e01 = this.wiresToTurnOff.removeFirst();
         int local6_5_mb736f06a31d99e01 = this.updatedWires.getInt(local5_4_mb736f06a31d99e01);
         Orientation local7_6_mb736f06a31d99e01 = unpackOrientation(local6_5_mb736f06a31d99e01);
         int local8_7_mb736f06a31d99e01 = unpackPower(local6_5_mb736f06a31d99e01);
         int local9_8_mb736f06a31d99e01 = this.getBlockSignal(arg0_mb736f06a31d99e01, local5_4_mb736f06a31d99e01);
         int local10_9_mb736f06a31d99e01 = this.getIncomingWireSignal(arg0_mb736f06a31d99e01, local5_4_mb736f06a31d99e01);
         int local11_10_mb736f06a31d99e01 = Math.max(local9_8_mb736f06a31d99e01, local10_9_mb736f06a31d99e01);
         int local12_12_mb736f06a31d99e01;
         if (local11_10_mb736f06a31d99e01 < local8_7_mb736f06a31d99e01) {
            if (local9_8_mb736f06a31d99e01 > 0 && !this.wiresToTurnOn.contains(local5_4_mb736f06a31d99e01)) {
               this.wiresToTurnOn.add(local5_4_mb736f06a31d99e01);
            }

            local12_12_mb736f06a31d99e01 = 0;
         } else {
            local12_12_mb736f06a31d99e01 = local11_10_mb736f06a31d99e01;
         }

         if (local12_12_mb736f06a31d99e01 != local8_7_mb736f06a31d99e01) {
            this.setPower(local5_4_mb736f06a31d99e01, local12_12_mb736f06a31d99e01, local7_6_mb736f06a31d99e01);
         }

         this.propagateChangeToNeighbors(
            arg0_mb736f06a31d99e01,
            local5_4_mb736f06a31d99e01,
            local12_12_mb736f06a31d99e01,
            local7_6_mb736f06a31d99e01,
            local8_7_mb736f06a31d99e01 > local11_10_mb736f06a31d99e01
         );
      }

      while (!this.wiresToTurnOn.isEmpty()) {
         BlockPos local5_20_mb736f06a31d99e01 = this.wiresToTurnOn.removeFirst();
         int local6_21_mb736f06a31d99e01 = this.updatedWires.getInt(local5_20_mb736f06a31d99e01);
         int local7_22_mb736f06a31d99e01 = unpackPower(local6_21_mb736f06a31d99e01);
         int local8_23_mb736f06a31d99e01 = this.getBlockSignal(arg0_mb736f06a31d99e01, local5_20_mb736f06a31d99e01);
         int local9_24_mb736f06a31d99e01 = this.getIncomingWireSignal(arg0_mb736f06a31d99e01, local5_20_mb736f06a31d99e01);
         int local10_25_mb736f06a31d99e01 = Math.max(local8_23_mb736f06a31d99e01, local9_24_mb736f06a31d99e01);
         Orientation local11_26_mb736f06a31d99e01 = unpackOrientation(local6_21_mb736f06a31d99e01);
         if (local10_25_mb736f06a31d99e01 > local7_22_mb736f06a31d99e01) {
            this.setPower(local5_20_mb736f06a31d99e01, local10_25_mb736f06a31d99e01, local11_26_mb736f06a31d99e01);
         } else if (local10_25_mb736f06a31d99e01 < local7_22_mb736f06a31d99e01) {
            throw new IllegalStateException("Turning off wire while trying to turn it on. Should not happen.");
         }

         this.propagateChangeToNeighbors(arg0_mb736f06a31d99e01, local5_20_mb736f06a31d99e01, local10_25_mb736f06a31d99e01, local11_26_mb736f06a31d99e01, false);
      }
   }

   private static int unpackPower(int arg0_m48b1c1a0239df4ef) {
      return arg0_m48b1c1a0239df4ef & 15;
   }

   private void setPower(BlockPos arg0_m179c95b400e134a1, int arg1_m179c95b400e134a1, Orientation arg2_m179c95b400e134a1) {
      this.updatedWires
         .compute(
            arg0_m179c95b400e134a1,
            (arg2_m1266339a5819d511, arg3_m1266339a5819d511) -> arg3_m1266339a5819d511 == null
               ? packOrientationAndPower(arg2_m179c95b400e134a1, arg1_m179c95b400e134a1)
               : packOrientationAndPower(unpackOrientation(arg3_m1266339a5819d511), arg1_m179c95b400e134a1)
         );
   }

   private void enqueueNeighborWire(
      Level arg0_m5908907651291655,
      BlockPos arg1_m5908907651291655,
      int arg2_m5908907651291655,
      Orientation arg3_m5908907651291655,
      boolean arg4_m5908907651291655
   ) {
      BlockState local6_1_m5908907651291655 = arg0_m5908907651291655.getBlockState(arg1_m5908907651291655);
      if (local6_1_m5908907651291655.is(this.wireBlock)) {
         int local7_2_m5908907651291655 = this.getWireSignal(arg1_m5908907651291655, local6_1_m5908907651291655);
         if (local7_2_m5908907651291655 < arg2_m5908907651291655 - 1 && !this.wiresToTurnOn.contains(arg1_m5908907651291655)) {
            this.wiresToTurnOn.add(arg1_m5908907651291655);
            this.setPower(arg1_m5908907651291655, local7_2_m5908907651291655, arg3_m5908907651291655);
         }

         if (arg4_m5908907651291655 && local7_2_m5908907651291655 > arg2_m5908907651291655 && !this.wiresToTurnOff.contains(arg1_m5908907651291655)) {
            this.wiresToTurnOff.add(arg1_m5908907651291655);
            this.setPower(arg1_m5908907651291655, local7_2_m5908907651291655, arg3_m5908907651291655);
         }
      }
   }

   private static Orientation unpackOrientation(int arg0_mdb8df1978b6c8b4b) {
      return Orientation.fromIndex(arg0_mdb8df1978b6c8b4b >> 4);
   }
}
