package net.minecraft.server.level;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

public abstract class ChunkTracker extends DynamicGraphMinFixedPoint {
   public void update(long arg0_m74fdc28d0af9df3c, int arg1_m74fdc28d0af9df3c, boolean arg2_m74fdc28d0af9df3c) {
      this.checkEdge(ChunkPos.INVALID_CHUNK_POS, arg0_m74fdc28d0af9df3c, arg1_m74fdc28d0af9df3c, arg2_m74fdc28d0af9df3c);
   }

   @Override
   protected int getComputedLevel(long arg0_mdee9bd2e53ea6f82, long arg1_mdee9bd2e53ea6f82, int arg2_mdee9bd2e53ea6f82) {
      int local6_1_mdee9bd2e53ea6f82 = arg2_mdee9bd2e53ea6f82;
      ChunkPos local7_2_mdee9bd2e53ea6f82 = new ChunkPos(arg0_mdee9bd2e53ea6f82);
      int local8_3_mdee9bd2e53ea6f82 = local7_2_mdee9bd2e53ea6f82.x;
      int local9_4_mdee9bd2e53ea6f82 = local7_2_mdee9bd2e53ea6f82.z;

      for (int local10_5_mdee9bd2e53ea6f82 = -1; local10_5_mdee9bd2e53ea6f82 <= 1; local10_5_mdee9bd2e53ea6f82++) {
         for (int local11_6_mdee9bd2e53ea6f82 = -1; local11_6_mdee9bd2e53ea6f82 <= 1; local11_6_mdee9bd2e53ea6f82++) {
            long local12_7_mdee9bd2e53ea6f82 = ChunkPos.asLong(
               local8_3_mdee9bd2e53ea6f82 + local10_5_mdee9bd2e53ea6f82, local9_4_mdee9bd2e53ea6f82 + local11_6_mdee9bd2e53ea6f82
            );
            if (local12_7_mdee9bd2e53ea6f82 == arg0_mdee9bd2e53ea6f82) {
               local12_7_mdee9bd2e53ea6f82 = ChunkPos.INVALID_CHUNK_POS;
            }

            if (local12_7_mdee9bd2e53ea6f82 != arg1_mdee9bd2e53ea6f82) {
               int local14_9_mdee9bd2e53ea6f82 = this.computeLevelFromNeighbor(
                  local12_7_mdee9bd2e53ea6f82, arg0_mdee9bd2e53ea6f82, this.getLevel(local12_7_mdee9bd2e53ea6f82)
               );
               if (local6_1_mdee9bd2e53ea6f82 > local14_9_mdee9bd2e53ea6f82) {
                  local6_1_mdee9bd2e53ea6f82 = local14_9_mdee9bd2e53ea6f82;
               }

               if (local6_1_mdee9bd2e53ea6f82 == 0) {
                  return local6_1_mdee9bd2e53ea6f82;
               }
            }
         }
      }

      return local6_1_mdee9bd2e53ea6f82;
   }

   protected abstract int getLevelFromSource(long var1);

   @Override
   protected void checkNeighborsAfterUpdate(long arg0_m81ec14fcf9723dd9, int arg1_m81ec14fcf9723dd9, boolean arg2_m81ec14fcf9723dd9) {
      if (!arg2_m81ec14fcf9723dd9 || arg1_m81ec14fcf9723dd9 < this.levelCount - 2) {
         ChunkPos local5_2_m81ec14fcf9723dd9 = new ChunkPos(arg0_m81ec14fcf9723dd9);
         int local6_3_m81ec14fcf9723dd9 = local5_2_m81ec14fcf9723dd9.x;
         int local7_4_m81ec14fcf9723dd9 = local5_2_m81ec14fcf9723dd9.z;

         for (int local8_5_m81ec14fcf9723dd9 = -1; local8_5_m81ec14fcf9723dd9 <= 1; local8_5_m81ec14fcf9723dd9++) {
            for (int local9_6_m81ec14fcf9723dd9 = -1; local9_6_m81ec14fcf9723dd9 <= 1; local9_6_m81ec14fcf9723dd9++) {
               long local10_7_m81ec14fcf9723dd9 = ChunkPos.asLong(
                  local6_3_m81ec14fcf9723dd9 + local8_5_m81ec14fcf9723dd9, local7_4_m81ec14fcf9723dd9 + local9_6_m81ec14fcf9723dd9
               );
               if (local10_7_m81ec14fcf9723dd9 != arg0_m81ec14fcf9723dd9) {
                  this.checkNeighbor(arg0_m81ec14fcf9723dd9, local10_7_m81ec14fcf9723dd9, arg1_m81ec14fcf9723dd9, arg2_m81ec14fcf9723dd9);
               }
            }
         }
      }
   }

   @Override
   protected boolean isSource(long arg0_mb31f4696e9d98d24) {
      return arg0_mb31f4696e9d98d24 == ChunkPos.INVALID_CHUNK_POS;
   }

   @Override
   protected int computeLevelFromNeighbor(long arg0_mdd0f3d44913ccb31, long arg1_mdd0f3d44913ccb31, int arg2_mdd0f3d44913ccb31) {
      return arg0_mdd0f3d44913ccb31 == ChunkPos.INVALID_CHUNK_POS ? this.getLevelFromSource(arg1_mdd0f3d44913ccb31) : arg2_mdd0f3d44913ccb31 + 1;
   }

   protected ChunkTracker(int arg0_m468109667af6e6cd, int arg1_m468109667af6e6cd, int arg2_m468109667af6e6cd) {
      super(arg0_m468109667af6e6cd, arg1_m468109667af6e6cd, arg2_m468109667af6e6cd);
   }
}
