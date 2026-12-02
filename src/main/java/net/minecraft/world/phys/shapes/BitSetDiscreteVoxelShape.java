package net.minecraft.world.phys.shapes;

import java.util.BitSet;
import net.minecraft.core.Direction;

public final class BitSetDiscreteVoxelShape extends DiscreteVoxelShape {
   private final BitSet storage;
   private int xMin;
   private int yMin;
   private int zMin;
   private int xMax;
   private int yMax;
   private int zMax;

   private boolean isXZRectangleFull(
      int arg0_ma13e8be29a86967c, int arg1_ma13e8be29a86967c, int arg2_ma13e8be29a86967c, int arg3_ma13e8be29a86967c, int arg4_ma13e8be29a86967c
   ) {
      for (int local6_1_ma13e8be29a86967c = arg0_ma13e8be29a86967c; local6_1_ma13e8be29a86967c < arg1_ma13e8be29a86967c; local6_1_ma13e8be29a86967c++) {
         if (!this.isZStripFull(arg2_ma13e8be29a86967c, arg3_ma13e8be29a86967c, local6_1_ma13e8be29a86967c, arg4_ma13e8be29a86967c)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public int lastFull(Direction.Axis arg0_m2771b62e45c649e2) {
      return arg0_m2771b62e45c649e2.choose(this.xMax, this.yMax, this.zMax);
   }

   public BitSetDiscreteVoxelShape(DiscreteVoxelShape arg0_m5e513b2e6e253a8e) {
      super(arg0_m5e513b2e6e253a8e.xSize, arg0_m5e513b2e6e253a8e.ySize, arg0_m5e513b2e6e253a8e.zSize);
      if (arg0_m5e513b2e6e253a8e instanceof BitSetDiscreteVoxelShape) {
         this.storage = (BitSet)((BitSetDiscreteVoxelShape)arg0_m5e513b2e6e253a8e).storage.clone();
      } else {
         this.storage = new BitSet(this.xSize * this.ySize * this.zSize);

         for (int local2_2_m5e513b2e6e253a8e = 0; local2_2_m5e513b2e6e253a8e < this.xSize; local2_2_m5e513b2e6e253a8e++) {
            for (int local3_3_m5e513b2e6e253a8e = 0; local3_3_m5e513b2e6e253a8e < this.ySize; local3_3_m5e513b2e6e253a8e++) {
               for (int local4_4_m5e513b2e6e253a8e = 0; local4_4_m5e513b2e6e253a8e < this.zSize; local4_4_m5e513b2e6e253a8e++) {
                  if (arg0_m5e513b2e6e253a8e.isFull(local2_2_m5e513b2e6e253a8e, local3_3_m5e513b2e6e253a8e, local4_4_m5e513b2e6e253a8e)) {
                     this.storage.set(this.getIndex(local2_2_m5e513b2e6e253a8e, local3_3_m5e513b2e6e253a8e, local4_4_m5e513b2e6e253a8e));
                  }
               }
            }
         }
      }

      this.xMin = arg0_m5e513b2e6e253a8e.firstFull(Direction.Axis.X);
      this.yMin = arg0_m5e513b2e6e253a8e.firstFull(Direction.Axis.Y);
      this.zMin = arg0_m5e513b2e6e253a8e.firstFull(Direction.Axis.Z);
      this.xMax = arg0_m5e513b2e6e253a8e.lastFull(Direction.Axis.X);
      this.yMax = arg0_m5e513b2e6e253a8e.lastFull(Direction.Axis.Y);
      this.zMax = arg0_m5e513b2e6e253a8e.lastFull(Direction.Axis.Z);
   }

   public boolean isInterior(int arg0_mb560e899b6697367, int arg1_mb560e899b6697367, int arg2_mb560e899b6697367) {
      boolean local4_3_mb560e899b6697367 = arg0_mb560e899b6697367 > 0
         && arg0_mb560e899b6697367 < this.xSize - 1
         && arg1_mb560e899b6697367 > 0
         && arg1_mb560e899b6697367 < this.ySize - 1
         && arg2_mb560e899b6697367 > 0
         && arg2_mb560e899b6697367 < this.zSize - 1;
      return local4_3_mb560e899b6697367
         && this.isFull(arg0_mb560e899b6697367, arg1_mb560e899b6697367, arg2_mb560e899b6697367)
         && this.isFull(arg0_mb560e899b6697367 - 1, arg1_mb560e899b6697367, arg2_mb560e899b6697367)
         && this.isFull(arg0_mb560e899b6697367 + 1, arg1_mb560e899b6697367, arg2_mb560e899b6697367)
         && this.isFull(arg0_mb560e899b6697367, arg1_mb560e899b6697367 - 1, arg2_mb560e899b6697367)
         && this.isFull(arg0_mb560e899b6697367, arg1_mb560e899b6697367 + 1, arg2_mb560e899b6697367)
         && this.isFull(arg0_mb560e899b6697367, arg1_mb560e899b6697367, arg2_mb560e899b6697367 - 1)
         && this.isFull(arg0_mb560e899b6697367, arg1_mb560e899b6697367, arg2_mb560e899b6697367 + 1);
   }

   public BitSetDiscreteVoxelShape(int arg0_m1326decbf0e1b59d, int arg1_m1326decbf0e1b59d, int arg2_m1326decbf0e1b59d) {
      super(arg0_m1326decbf0e1b59d, arg1_m1326decbf0e1b59d, arg2_m1326decbf0e1b59d);
      this.storage = new BitSet(arg0_m1326decbf0e1b59d * arg1_m1326decbf0e1b59d * arg2_m1326decbf0e1b59d);
      this.xMin = arg0_m1326decbf0e1b59d;
      this.yMin = arg1_m1326decbf0e1b59d;
      this.zMin = arg2_m1326decbf0e1b59d;
   }

   protected static void forAllBoxes(
      DiscreteVoxelShape arg0_me3ff9028ae7f0fda, DiscreteVoxelShape.IntLineConsumer arg1_me3ff9028ae7f0fda, boolean arg2_me3ff9028ae7f0fda
   ) {
      BitSetDiscreteVoxelShape local3_1_me3ff9028ae7f0fda = new BitSetDiscreteVoxelShape(arg0_me3ff9028ae7f0fda);

      for (int local4_2_me3ff9028ae7f0fda = 0; local4_2_me3ff9028ae7f0fda < local3_1_me3ff9028ae7f0fda.ySize; local4_2_me3ff9028ae7f0fda++) {
         for (int local5_3_me3ff9028ae7f0fda = 0; local5_3_me3ff9028ae7f0fda < local3_1_me3ff9028ae7f0fda.xSize; local5_3_me3ff9028ae7f0fda++) {
            int local6_4_me3ff9028ae7f0fda = -1;

            for (int local7_5_me3ff9028ae7f0fda = 0; local7_5_me3ff9028ae7f0fda <= local3_1_me3ff9028ae7f0fda.zSize; local7_5_me3ff9028ae7f0fda++) {
               if (local3_1_me3ff9028ae7f0fda.isFullWide(local5_3_me3ff9028ae7f0fda, local4_2_me3ff9028ae7f0fda, local7_5_me3ff9028ae7f0fda)) {
                  if (arg2_me3ff9028ae7f0fda) {
                     if (local6_4_me3ff9028ae7f0fda == -1) {
                        local6_4_me3ff9028ae7f0fda = local7_5_me3ff9028ae7f0fda;
                     }
                  } else {
                     arg1_me3ff9028ae7f0fda.consume(
                        local5_3_me3ff9028ae7f0fda,
                        local4_2_me3ff9028ae7f0fda,
                        local7_5_me3ff9028ae7f0fda,
                        local5_3_me3ff9028ae7f0fda + 1,
                        local4_2_me3ff9028ae7f0fda + 1,
                        local7_5_me3ff9028ae7f0fda + 1
                     );
                  }
               } else if (local6_4_me3ff9028ae7f0fda != -1) {
                  int local8_8_me3ff9028ae7f0fda = local5_3_me3ff9028ae7f0fda;
                  int local9_9_me3ff9028ae7f0fda = local4_2_me3ff9028ae7f0fda;
                  local3_1_me3ff9028ae7f0fda.clearZStrip(
                     local6_4_me3ff9028ae7f0fda, local7_5_me3ff9028ae7f0fda, local5_3_me3ff9028ae7f0fda, local4_2_me3ff9028ae7f0fda
                  );

                  while (
                     local3_1_me3ff9028ae7f0fda.isZStripFull(
                        local6_4_me3ff9028ae7f0fda, local7_5_me3ff9028ae7f0fda, local8_8_me3ff9028ae7f0fda + 1, local4_2_me3ff9028ae7f0fda
                     )
                  ) {
                     local3_1_me3ff9028ae7f0fda.clearZStrip(
                        local6_4_me3ff9028ae7f0fda, local7_5_me3ff9028ae7f0fda, local8_8_me3ff9028ae7f0fda + 1, local4_2_me3ff9028ae7f0fda
                     );
                     local8_8_me3ff9028ae7f0fda++;
                  }

                  while (
                     local3_1_me3ff9028ae7f0fda.isXZRectangleFull(
                        local5_3_me3ff9028ae7f0fda,
                        local8_8_me3ff9028ae7f0fda + 1,
                        local6_4_me3ff9028ae7f0fda,
                        local7_5_me3ff9028ae7f0fda,
                        local9_9_me3ff9028ae7f0fda + 1
                     )
                  ) {
                     for (int local10_12_me3ff9028ae7f0fda = local5_3_me3ff9028ae7f0fda;
                        local10_12_me3ff9028ae7f0fda <= local8_8_me3ff9028ae7f0fda;
                        local10_12_me3ff9028ae7f0fda++
                     ) {
                        local3_1_me3ff9028ae7f0fda.clearZStrip(
                           local6_4_me3ff9028ae7f0fda, local7_5_me3ff9028ae7f0fda, local10_12_me3ff9028ae7f0fda, local9_9_me3ff9028ae7f0fda + 1
                        );
                     }

                     local9_9_me3ff9028ae7f0fda++;
                  }

                  arg1_me3ff9028ae7f0fda.consume(
                     local5_3_me3ff9028ae7f0fda,
                     local4_2_me3ff9028ae7f0fda,
                     local6_4_me3ff9028ae7f0fda,
                     local8_8_me3ff9028ae7f0fda + 1,
                     local9_9_me3ff9028ae7f0fda + 1,
                     local7_5_me3ff9028ae7f0fda
                  );
                  local6_4_me3ff9028ae7f0fda = -1;
               }
            }
         }
      }
   }

   @Override
   public int firstFull(Direction.Axis arg0_m289c4411af4df39c) {
      return arg0_m289c4411af4df39c.choose(this.xMin, this.yMin, this.zMin);
   }

   public static BitSetDiscreteVoxelShape withFilledBounds(
      int arg0_m83549a1a55d107bf,
      int arg1_m83549a1a55d107bf,
      int arg2_m83549a1a55d107bf,
      int arg3_m83549a1a55d107bf,
      int arg4_m83549a1a55d107bf,
      int arg5_m83549a1a55d107bf,
      int arg6_m83549a1a55d107bf,
      int arg7_m83549a1a55d107bf,
      int arg8_m83549a1a55d107bf
   ) {
      BitSetDiscreteVoxelShape local9_1_m83549a1a55d107bf = new BitSetDiscreteVoxelShape(arg0_m83549a1a55d107bf, arg1_m83549a1a55d107bf, arg2_m83549a1a55d107bf);
      local9_1_m83549a1a55d107bf.xMin = arg3_m83549a1a55d107bf;
      local9_1_m83549a1a55d107bf.yMin = arg4_m83549a1a55d107bf;
      local9_1_m83549a1a55d107bf.zMin = arg5_m83549a1a55d107bf;
      local9_1_m83549a1a55d107bf.xMax = arg6_m83549a1a55d107bf;
      local9_1_m83549a1a55d107bf.yMax = arg7_m83549a1a55d107bf;
      local9_1_m83549a1a55d107bf.zMax = arg8_m83549a1a55d107bf;

      for (int local10_2_m83549a1a55d107bf = arg3_m83549a1a55d107bf; local10_2_m83549a1a55d107bf < arg6_m83549a1a55d107bf; local10_2_m83549a1a55d107bf++) {
         for (int local11_3_m83549a1a55d107bf = arg4_m83549a1a55d107bf; local11_3_m83549a1a55d107bf < arg7_m83549a1a55d107bf; local11_3_m83549a1a55d107bf++) {
            for (int local12_4_m83549a1a55d107bf = arg5_m83549a1a55d107bf; local12_4_m83549a1a55d107bf < arg8_m83549a1a55d107bf; local12_4_m83549a1a55d107bf++) {
               local9_1_m83549a1a55d107bf.fillUpdateBounds(local10_2_m83549a1a55d107bf, local11_3_m83549a1a55d107bf, local12_4_m83549a1a55d107bf, false);
            }
         }
      }

      return local9_1_m83549a1a55d107bf;
   }

   static BitSetDiscreteVoxelShape join(
      DiscreteVoxelShape arg0_m1678be28d19a7dea,
      DiscreteVoxelShape arg1_m1678be28d19a7dea,
      IndexMerger arg2_m1678be28d19a7dea,
      IndexMerger arg3_m1678be28d19a7dea,
      IndexMerger arg4_m1678be28d19a7dea,
      BooleanOp arg5_m1678be28d19a7dea
   ) {
      BitSetDiscreteVoxelShape local6_1_m1678be28d19a7dea = new BitSetDiscreteVoxelShape(
         arg2_m1678be28d19a7dea.size() - 1, arg3_m1678be28d19a7dea.size() - 1, arg4_m1678be28d19a7dea.size() - 1
      );
      int[] local7_2_m1678be28d19a7dea = new int[]{
         Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE
      };
      arg2_m1678be28d19a7dea.forMergedIndexes(
         (arg7_m54e7d69cea76fbdb, arg8_m54e7d69cea76fbdb, arg9_m54e7d69cea76fbdb) -> {
            boolean[] local10_1_m54e7d69cea76fbdb = new boolean[]{false};
            arg3_m1678be28d19a7dea.forMergedIndexes(
               (arg10_m174523f73d138879, arg11_m174523f73d138879, arg12_m174523f73d138879) -> {
                  boolean[] local13_1_m174523f73d138879 = new boolean[]{false};
                  arg4_m1678be28d19a7dea.forMergedIndexes(
                     (arg12_m5ad5ce8ad0f9d321, arg13_m5ad5ce8ad0f9d321, arg14_m5ad5ce8ad0f9d321) -> {
                        if (arg5_m1678be28d19a7dea.apply(
                           arg0_m1678be28d19a7dea.isFullWide(arg7_m54e7d69cea76fbdb, arg10_m174523f73d138879, arg12_m5ad5ce8ad0f9d321),
                           arg1_m1678be28d19a7dea.isFullWide(arg8_m54e7d69cea76fbdb, arg11_m174523f73d138879, arg13_m5ad5ce8ad0f9d321)
                        )) {
                           local6_1_m1678be28d19a7dea.storage
                              .set(local6_1_m1678be28d19a7dea.getIndex(arg9_m54e7d69cea76fbdb, arg12_m174523f73d138879, arg14_m5ad5ce8ad0f9d321));
                           local7_2_m1678be28d19a7dea[2] = Math.min(local7_2_m1678be28d19a7dea[2], arg14_m5ad5ce8ad0f9d321);
                           local7_2_m1678be28d19a7dea[5] = Math.max(local7_2_m1678be28d19a7dea[5], arg14_m5ad5ce8ad0f9d321);
                           local13_1_m174523f73d138879[0] = true;
                        }

                        return true;
                     }
                  );
                  if (local13_1_m174523f73d138879[0]) {
                     local7_2_m1678be28d19a7dea[1] = Math.min(local7_2_m1678be28d19a7dea[1], arg12_m174523f73d138879);
                     local7_2_m1678be28d19a7dea[4] = Math.max(local7_2_m1678be28d19a7dea[4], arg12_m174523f73d138879);
                     local10_1_m54e7d69cea76fbdb[0] = true;
                  }

                  return true;
               }
            );
            if (local10_1_m54e7d69cea76fbdb[0]) {
               local7_2_m1678be28d19a7dea[0] = Math.min(local7_2_m1678be28d19a7dea[0], arg9_m54e7d69cea76fbdb);
               local7_2_m1678be28d19a7dea[3] = Math.max(local7_2_m1678be28d19a7dea[3], arg9_m54e7d69cea76fbdb);
            }

            return true;
         }
      );
      local6_1_m1678be28d19a7dea.xMin = local7_2_m1678be28d19a7dea[0];
      local6_1_m1678be28d19a7dea.yMin = local7_2_m1678be28d19a7dea[1];
      local6_1_m1678be28d19a7dea.zMin = local7_2_m1678be28d19a7dea[2];
      local6_1_m1678be28d19a7dea.xMax = local7_2_m1678be28d19a7dea[3] + 1;
      local6_1_m1678be28d19a7dea.yMax = local7_2_m1678be28d19a7dea[4] + 1;
      local6_1_m1678be28d19a7dea.zMax = local7_2_m1678be28d19a7dea[5] + 1;
      return local6_1_m1678be28d19a7dea;
   }

   private boolean isZStripFull(int arg0_m7d76ee6ed1e86e31, int arg1_m7d76ee6ed1e86e31, int arg2_m7d76ee6ed1e86e31, int arg3_m7d76ee6ed1e86e31) {
      return arg2_m7d76ee6ed1e86e31 < this.xSize && arg3_m7d76ee6ed1e86e31 < this.ySize
         ? this.storage.nextClearBit(this.getIndex(arg2_m7d76ee6ed1e86e31, arg3_m7d76ee6ed1e86e31, arg0_m7d76ee6ed1e86e31))
            >= this.getIndex(arg2_m7d76ee6ed1e86e31, arg3_m7d76ee6ed1e86e31, arg1_m7d76ee6ed1e86e31)
         : false;
   }

   @Override
   public void fill(int arg0_me58bb27b95ed0400, int arg1_me58bb27b95ed0400, int arg2_me58bb27b95ed0400) {
      this.fillUpdateBounds(arg0_me58bb27b95ed0400, arg1_me58bb27b95ed0400, arg2_me58bb27b95ed0400, true);
   }

   protected int getIndex(int arg0_mc7662c22401ede45, int arg1_mc7662c22401ede45, int arg2_mc7662c22401ede45) {
      return (arg0_mc7662c22401ede45 * this.ySize + arg1_mc7662c22401ede45) * this.zSize + arg2_mc7662c22401ede45;
   }

   private void fillUpdateBounds(int arg0_mfabf66f21cbd93e0, int arg1_mfabf66f21cbd93e0, int arg2_mfabf66f21cbd93e0, boolean arg3_mfabf66f21cbd93e0) {
      this.storage.set(this.getIndex(arg0_mfabf66f21cbd93e0, arg1_mfabf66f21cbd93e0, arg2_mfabf66f21cbd93e0));
      if (arg3_mfabf66f21cbd93e0) {
         this.xMin = Math.min(this.xMin, arg0_mfabf66f21cbd93e0);
         this.yMin = Math.min(this.yMin, arg1_mfabf66f21cbd93e0);
         this.zMin = Math.min(this.zMin, arg2_mfabf66f21cbd93e0);
         this.xMax = Math.max(this.xMax, arg0_mfabf66f21cbd93e0 + 1);
         this.yMax = Math.max(this.yMax, arg1_mfabf66f21cbd93e0 + 1);
         this.zMax = Math.max(this.zMax, arg2_mfabf66f21cbd93e0 + 1);
      }
   }

   @Override
   public boolean isEmpty() {
      return this.storage.isEmpty();
   }

   @Override
   public boolean isFull(int arg0_mba4db791352761b1, int arg1_mba4db791352761b1, int arg2_mba4db791352761b1) {
      return this.storage.get(this.getIndex(arg0_mba4db791352761b1, arg1_mba4db791352761b1, arg2_mba4db791352761b1));
   }

   private void clearZStrip(int arg0_md439ee2619596f70, int arg1_md439ee2619596f70, int arg2_md439ee2619596f70, int arg3_md439ee2619596f70) {
      this.storage
         .clear(
            this.getIndex(arg2_md439ee2619596f70, arg3_md439ee2619596f70, arg0_md439ee2619596f70),
            this.getIndex(arg2_md439ee2619596f70, arg3_md439ee2619596f70, arg1_md439ee2619596f70)
         );
   }
}
