package net.minecraft.server.level;

import net.minecraft.core.BlockPos;

public class BlockDestructionProgress implements Comparable<BlockDestructionProgress> {
   private final int id;
   private final BlockPos pos;
   private int progress;
   private int updatedRenderTick;

   public BlockDestructionProgress(int arg0_mb9c1fb62110372bc, BlockPos arg1_mb9c1fb62110372bc) {
      this.id = arg0_mb9c1fb62110372bc;
      this.pos = arg1_mb9c1fb62110372bc;
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.id);
   }

   public int getId() {
      return this.id;
   }

   public void updateTick(int arg0_m167fe0fba1706a69) {
      this.updatedRenderTick = arg0_m167fe0fba1706a69;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   @Override
   public boolean equals(Object arg0_m19997ce1ce7d5328) {
      if (this == arg0_m19997ce1ce7d5328) {
         return true;
      } else if (arg0_m19997ce1ce7d5328 != null && this.getClass() == arg0_m19997ce1ce7d5328.getClass()) {
         BlockDestructionProgress local2_2_m19997ce1ce7d5328 = (BlockDestructionProgress)arg0_m19997ce1ce7d5328;
         return this.id == local2_2_m19997ce1ce7d5328.id;
      } else {
         return false;
      }
   }

   public int getProgress() {
      return this.progress;
   }

   public int compareTo(BlockDestructionProgress arg0_m271b158993722795) {
      return this.progress != arg0_m271b158993722795.progress
         ? Integer.compare(this.progress, arg0_m271b158993722795.progress)
         : Integer.compare(this.id, arg0_m271b158993722795.id);
   }

   public void setProgress(int arg0_mabbf1101f5fe3da4) {
      if (arg0_mabbf1101f5fe3da4 > 10) {
         arg0_mabbf1101f5fe3da4 = 10;
      }

      this.progress = arg0_mabbf1101f5fe3da4;
   }

   public int getUpdatedRenderTick() {
      return this.updatedRenderTick;
   }
}
