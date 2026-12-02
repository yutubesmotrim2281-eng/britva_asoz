package net.minecraft.world.phys.shapes;

import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction;

public abstract class DiscreteVoxelShape {
   private static final Direction.Axis[] AXIS_VALUES = Direction.Axis.values();
   protected final int xSize;
   protected final int ySize;
   protected final int zSize;

   private void forAllAxisEdges(DiscreteVoxelShape.IntLineConsumer arg0_m4efcf8aff53dad2f, AxisCycle arg1_m4efcf8aff53dad2f, boolean arg2_m4efcf8aff53dad2f) {
      AxisCycle local4_1_m4efcf8aff53dad2f = arg1_m4efcf8aff53dad2f.inverse();
      int local5_2_m4efcf8aff53dad2f = this.getSize(local4_1_m4efcf8aff53dad2f.cycle(Direction.Axis.X));
      int local6_3_m4efcf8aff53dad2f = this.getSize(local4_1_m4efcf8aff53dad2f.cycle(Direction.Axis.Y));
      int local7_4_m4efcf8aff53dad2f = this.getSize(local4_1_m4efcf8aff53dad2f.cycle(Direction.Axis.Z));

      for (int local8_5_m4efcf8aff53dad2f = 0; local8_5_m4efcf8aff53dad2f <= local5_2_m4efcf8aff53dad2f; local8_5_m4efcf8aff53dad2f++) {
         for (int local9_6_m4efcf8aff53dad2f = 0; local9_6_m4efcf8aff53dad2f <= local6_3_m4efcf8aff53dad2f; local9_6_m4efcf8aff53dad2f++) {
            int local10_7_m4efcf8aff53dad2f = -1;

            for (int local11_8_m4efcf8aff53dad2f = 0; local11_8_m4efcf8aff53dad2f <= local7_4_m4efcf8aff53dad2f; local11_8_m4efcf8aff53dad2f++) {
               int local12_9_m4efcf8aff53dad2f = 0;
               int local13_10_m4efcf8aff53dad2f = 0;

               for (int local14_11_m4efcf8aff53dad2f = 0; local14_11_m4efcf8aff53dad2f <= 1; local14_11_m4efcf8aff53dad2f++) {
                  for (int local15_12_m4efcf8aff53dad2f = 0; local15_12_m4efcf8aff53dad2f <= 1; local15_12_m4efcf8aff53dad2f++) {
                     if (this.isFullWide(
                        local4_1_m4efcf8aff53dad2f,
                        local8_5_m4efcf8aff53dad2f + local14_11_m4efcf8aff53dad2f - 1,
                        local9_6_m4efcf8aff53dad2f + local15_12_m4efcf8aff53dad2f - 1,
                        local11_8_m4efcf8aff53dad2f
                     )) {
                        local12_9_m4efcf8aff53dad2f++;
                        local13_10_m4efcf8aff53dad2f ^= local14_11_m4efcf8aff53dad2f ^ local15_12_m4efcf8aff53dad2f;
                     }
                  }
               }

               if (local12_9_m4efcf8aff53dad2f == 1
                  || local12_9_m4efcf8aff53dad2f == 3
                  || local12_9_m4efcf8aff53dad2f == 2 && (local13_10_m4efcf8aff53dad2f & 1) == 0) {
                  if (arg2_m4efcf8aff53dad2f) {
                     if (local10_7_m4efcf8aff53dad2f == -1) {
                        local10_7_m4efcf8aff53dad2f = local11_8_m4efcf8aff53dad2f;
                     }
                  } else {
                     arg0_m4efcf8aff53dad2f.consume(
                        local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.X),
                        local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.Y),
                        local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.Z),
                        local4_1_m4efcf8aff53dad2f.cycle(
                           local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f + 1, Direction.Axis.X
                        ),
                        local4_1_m4efcf8aff53dad2f.cycle(
                           local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f + 1, Direction.Axis.Y
                        ),
                        local4_1_m4efcf8aff53dad2f.cycle(
                           local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f + 1, Direction.Axis.Z
                        )
                     );
                  }
               } else if (local10_7_m4efcf8aff53dad2f != -1) {
                  arg0_m4efcf8aff53dad2f.consume(
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local10_7_m4efcf8aff53dad2f, Direction.Axis.X),
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local10_7_m4efcf8aff53dad2f, Direction.Axis.Y),
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local10_7_m4efcf8aff53dad2f, Direction.Axis.Z),
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.X),
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.Y),
                     local4_1_m4efcf8aff53dad2f.cycle(local8_5_m4efcf8aff53dad2f, local9_6_m4efcf8aff53dad2f, local11_8_m4efcf8aff53dad2f, Direction.Axis.Z)
                  );
                  local10_7_m4efcf8aff53dad2f = -1;
               }
            }
         }
      }
   }

   public int getZSize() {
      return this.getSize(Direction.Axis.Z);
   }

   public abstract int firstFull(Direction.Axis var1);

   public void forAllBoxes(DiscreteVoxelShape.IntLineConsumer arg0_mab853a75a40c1691, boolean arg1_mab853a75a40c1691) {
      BitSetDiscreteVoxelShape.forAllBoxes(this, arg0_mab853a75a40c1691, arg1_mab853a75a40c1691);
   }

   public int getXSize() {
      return this.getSize(Direction.Axis.X);
   }

   public abstract int lastFull(Direction.Axis var1);

   public int firstFull(Direction.Axis arg0_me93cfcd86c081c37, int arg1_me93cfcd86c081c37, int arg2_me93cfcd86c081c37) {
      int local4_1_me93cfcd86c081c37 = this.getSize(arg0_me93cfcd86c081c37);
      if (arg1_me93cfcd86c081c37 >= 0 && arg2_me93cfcd86c081c37 >= 0) {
         Direction.Axis local5_2_me93cfcd86c081c37 = AxisCycle.FORWARD.cycle(arg0_me93cfcd86c081c37);
         Direction.Axis local6_3_me93cfcd86c081c37 = AxisCycle.BACKWARD.cycle(arg0_me93cfcd86c081c37);
         if (arg1_me93cfcd86c081c37 < this.getSize(local5_2_me93cfcd86c081c37) && arg2_me93cfcd86c081c37 < this.getSize(local6_3_me93cfcd86c081c37)) {
            AxisCycle local7_4_me93cfcd86c081c37 = AxisCycle.between(Direction.Axis.X, arg0_me93cfcd86c081c37);

            for (int local8_5_me93cfcd86c081c37 = 0; local8_5_me93cfcd86c081c37 < local4_1_me93cfcd86c081c37; local8_5_me93cfcd86c081c37++) {
               if (this.isFull(local7_4_me93cfcd86c081c37, local8_5_me93cfcd86c081c37, arg1_me93cfcd86c081c37, arg2_me93cfcd86c081c37)) {
                  return local8_5_me93cfcd86c081c37;
               }
            }

            return local4_1_me93cfcd86c081c37;
         } else {
            return local4_1_me93cfcd86c081c37;
         }
      } else {
         return local4_1_me93cfcd86c081c37;
      }
   }

   public boolean isFullWide(AxisCycle arg0_mf8dc287e3aaf332e, int arg1_mf8dc287e3aaf332e, int arg2_mf8dc287e3aaf332e, int arg3_mf8dc287e3aaf332e) {
      return this.isFullWide(
         arg0_mf8dc287e3aaf332e.cycle(arg1_mf8dc287e3aaf332e, arg2_mf8dc287e3aaf332e, arg3_mf8dc287e3aaf332e, Direction.Axis.X),
         arg0_mf8dc287e3aaf332e.cycle(arg1_mf8dc287e3aaf332e, arg2_mf8dc287e3aaf332e, arg3_mf8dc287e3aaf332e, Direction.Axis.Y),
         arg0_mf8dc287e3aaf332e.cycle(arg1_mf8dc287e3aaf332e, arg2_mf8dc287e3aaf332e, arg3_mf8dc287e3aaf332e, Direction.Axis.Z)
      );
   }

   private void forAllAxisFaces(DiscreteVoxelShape.IntFaceConsumer arg0_m52c372dc9b541f36, AxisCycle arg1_m52c372dc9b541f36) {
      AxisCycle local3_1_m52c372dc9b541f36 = arg1_m52c372dc9b541f36.inverse();
      Direction.Axis local4_2_m52c372dc9b541f36 = local3_1_m52c372dc9b541f36.cycle(Direction.Axis.Z);
      int local5_3_m52c372dc9b541f36 = this.getSize(local3_1_m52c372dc9b541f36.cycle(Direction.Axis.X));
      int local6_4_m52c372dc9b541f36 = this.getSize(local3_1_m52c372dc9b541f36.cycle(Direction.Axis.Y));
      int local7_5_m52c372dc9b541f36 = this.getSize(local4_2_m52c372dc9b541f36);
      Direction local8_6_m52c372dc9b541f36 = Direction.fromAxisAndDirection(local4_2_m52c372dc9b541f36, Direction.AxisDirection.NEGATIVE);
      Direction local9_7_m52c372dc9b541f36 = Direction.fromAxisAndDirection(local4_2_m52c372dc9b541f36, Direction.AxisDirection.POSITIVE);

      for (int local10_8_m52c372dc9b541f36 = 0; local10_8_m52c372dc9b541f36 < local5_3_m52c372dc9b541f36; local10_8_m52c372dc9b541f36++) {
         for (int local11_9_m52c372dc9b541f36 = 0; local11_9_m52c372dc9b541f36 < local6_4_m52c372dc9b541f36; local11_9_m52c372dc9b541f36++) {
            boolean local12_10_m52c372dc9b541f36 = false;

            for (int local13_11_m52c372dc9b541f36 = 0; local13_11_m52c372dc9b541f36 <= local7_5_m52c372dc9b541f36; local13_11_m52c372dc9b541f36++) {
               boolean local14_14_m52c372dc9b541f36 = local13_11_m52c372dc9b541f36 != local7_5_m52c372dc9b541f36
                  && this.isFull(local3_1_m52c372dc9b541f36, local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36);
               if (!local12_10_m52c372dc9b541f36 && local14_14_m52c372dc9b541f36) {
                  arg0_m52c372dc9b541f36.consume(
                     local8_6_m52c372dc9b541f36,
                     local3_1_m52c372dc9b541f36.cycle(local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36, Direction.Axis.X),
                     local3_1_m52c372dc9b541f36.cycle(local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36, Direction.Axis.Y),
                     local3_1_m52c372dc9b541f36.cycle(local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36, Direction.Axis.Z)
                  );
               }

               if (local12_10_m52c372dc9b541f36 && !local14_14_m52c372dc9b541f36) {
                  arg0_m52c372dc9b541f36.consume(
                     local9_7_m52c372dc9b541f36,
                     local3_1_m52c372dc9b541f36.cycle(
                        local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36 - 1, Direction.Axis.X
                     ),
                     local3_1_m52c372dc9b541f36.cycle(
                        local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36 - 1, Direction.Axis.Y
                     ),
                     local3_1_m52c372dc9b541f36.cycle(
                        local10_8_m52c372dc9b541f36, local11_9_m52c372dc9b541f36, local13_11_m52c372dc9b541f36 - 1, Direction.Axis.Z
                     )
                  );
               }

               local12_10_m52c372dc9b541f36 = local14_14_m52c372dc9b541f36;
            }
         }
      }
   }

   public int getSize(Direction.Axis arg0_m88b09f1796d29a8f) {
      return arg0_m88b09f1796d29a8f.choose(this.xSize, this.ySize, this.zSize);
   }

   public boolean isFullWide(int arg0_ma23ee9dfec30cdc7, int arg1_ma23ee9dfec30cdc7, int arg2_ma23ee9dfec30cdc7) {
      if (arg0_ma23ee9dfec30cdc7 >= 0 && arg1_ma23ee9dfec30cdc7 >= 0 && arg2_ma23ee9dfec30cdc7 >= 0) {
         return arg0_ma23ee9dfec30cdc7 < this.xSize && arg1_ma23ee9dfec30cdc7 < this.ySize && arg2_ma23ee9dfec30cdc7 < this.zSize
            ? this.isFull(arg0_ma23ee9dfec30cdc7, arg1_ma23ee9dfec30cdc7, arg2_ma23ee9dfec30cdc7)
            : false;
      } else {
         return false;
      }
   }

   public abstract boolean isFull(int var1, int var2, int var3);

   public int lastFull(Direction.Axis arg0_m0f40c0a1417d4c2e, int arg1_m0f40c0a1417d4c2e, int arg2_m0f40c0a1417d4c2e) {
      if (arg1_m0f40c0a1417d4c2e >= 0 && arg2_m0f40c0a1417d4c2e >= 0) {
         Direction.Axis local4_1_m0f40c0a1417d4c2e = AxisCycle.FORWARD.cycle(arg0_m0f40c0a1417d4c2e);
         Direction.Axis local5_2_m0f40c0a1417d4c2e = AxisCycle.BACKWARD.cycle(arg0_m0f40c0a1417d4c2e);
         if (arg1_m0f40c0a1417d4c2e < this.getSize(local4_1_m0f40c0a1417d4c2e) && arg2_m0f40c0a1417d4c2e < this.getSize(local5_2_m0f40c0a1417d4c2e)) {
            int local6_3_m0f40c0a1417d4c2e = this.getSize(arg0_m0f40c0a1417d4c2e);
            AxisCycle local7_4_m0f40c0a1417d4c2e = AxisCycle.between(Direction.Axis.X, arg0_m0f40c0a1417d4c2e);

            for (int local8_5_m0f40c0a1417d4c2e = local6_3_m0f40c0a1417d4c2e - 1; local8_5_m0f40c0a1417d4c2e >= 0; local8_5_m0f40c0a1417d4c2e--) {
               if (this.isFull(local7_4_m0f40c0a1417d4c2e, local8_5_m0f40c0a1417d4c2e, arg1_m0f40c0a1417d4c2e, arg2_m0f40c0a1417d4c2e)) {
                  return local8_5_m0f40c0a1417d4c2e + 1;
               }
            }

            return 0;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   protected DiscreteVoxelShape(int arg0_mefe53e66f96eb86c, int arg1_mefe53e66f96eb86c, int arg2_mefe53e66f96eb86c) {
      if (arg0_mefe53e66f96eb86c >= 0 && arg1_mefe53e66f96eb86c >= 0 && arg2_mefe53e66f96eb86c >= 0) {
         this.xSize = arg0_mefe53e66f96eb86c;
         this.ySize = arg1_mefe53e66f96eb86c;
         this.zSize = arg2_mefe53e66f96eb86c;
      } else {
         throw new IllegalArgumentException(
            "Need all positive sizes: x: " + arg0_mefe53e66f96eb86c + ", y: " + arg1_mefe53e66f96eb86c + ", z: " + arg2_mefe53e66f96eb86c
         );
      }
   }

   public int getYSize() {
      return this.getSize(Direction.Axis.Y);
   }

   public void forAllFaces(DiscreteVoxelShape.IntFaceConsumer arg0_m15bc80ee253d434c) {
      this.forAllAxisFaces(arg0_m15bc80ee253d434c, AxisCycle.NONE);
      this.forAllAxisFaces(arg0_m15bc80ee253d434c, AxisCycle.FORWARD);
      this.forAllAxisFaces(arg0_m15bc80ee253d434c, AxisCycle.BACKWARD);
   }

   public boolean isFull(AxisCycle arg0_m24c9992d3b684f3d, int arg1_m24c9992d3b684f3d, int arg2_m24c9992d3b684f3d, int arg3_m24c9992d3b684f3d) {
      return this.isFull(
         arg0_m24c9992d3b684f3d.cycle(arg1_m24c9992d3b684f3d, arg2_m24c9992d3b684f3d, arg3_m24c9992d3b684f3d, Direction.Axis.X),
         arg0_m24c9992d3b684f3d.cycle(arg1_m24c9992d3b684f3d, arg2_m24c9992d3b684f3d, arg3_m24c9992d3b684f3d, Direction.Axis.Y),
         arg0_m24c9992d3b684f3d.cycle(arg1_m24c9992d3b684f3d, arg2_m24c9992d3b684f3d, arg3_m24c9992d3b684f3d, Direction.Axis.Z)
      );
   }

   public void forAllEdges(DiscreteVoxelShape.IntLineConsumer arg0_mb660b43073f0f7e2, boolean arg1_mb660b43073f0f7e2) {
      this.forAllAxisEdges(arg0_mb660b43073f0f7e2, AxisCycle.NONE, arg1_mb660b43073f0f7e2);
      this.forAllAxisEdges(arg0_mb660b43073f0f7e2, AxisCycle.FORWARD, arg1_mb660b43073f0f7e2);
      this.forAllAxisEdges(arg0_mb660b43073f0f7e2, AxisCycle.BACKWARD, arg1_mb660b43073f0f7e2);
   }

   public boolean isEmpty() {
      for (Direction.Axis local4_2_md17844c72658e748 : AXIS_VALUES) {
         if (this.firstFull(local4_2_md17844c72658e748) >= this.lastFull(local4_2_md17844c72658e748)) {
            return true;
         }
      }

      return false;
   }

   public abstract void fill(int var1, int var2, int var3);

   public interface IntFaceConsumer {
      void consume(Direction var1, int var2, int var3, int var4);
   }

   public interface IntLineConsumer {
      void consume(int var1, int var2, int var3, int var4, int var5, int var6);
   }
}
