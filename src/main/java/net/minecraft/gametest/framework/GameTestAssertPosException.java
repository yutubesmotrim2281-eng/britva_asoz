package net.minecraft.gametest.framework;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;

public class GameTestAssertPosException extends net.minecraft.gametest.framework.GameTestAssertException {
   private final BlockPos absolutePos;
   private final BlockPos relativePos;
   private final long tick;

   public GameTestAssertPosException(
      String arg0_mdcbc45664296ed18, BlockPos arg1_mdcbc45664296ed18, BlockPos arg2_mdcbc45664296ed18, long arg3_mdcbc45664296ed18
   ) {
      super(arg0_mdcbc45664296ed18);
      this.absolutePos = arg1_mdcbc45664296ed18;
      this.relativePos = arg2_mdcbc45664296ed18;
      this.tick = arg3_mdcbc45664296ed18;
   }

   @Override
   public String getMessage() {
      String local1_1_m697bed1bd6434534 = this.absolutePos.getX()
         + ","
         + this.absolutePos.getY()
         + ","
         + this.absolutePos.getZ()
         + " (relative: "
         + this.relativePos.getX()
         + ","
         + this.relativePos.getY()
         + ","
         + this.relativePos.getZ()
         + ")";
      return super.getMessage() + " at " + local1_1_m697bed1bd6434534 + " (t=" + this.tick + ")";
   }

   @Nullable
   public String getMessageToShowAtBlock() {
      return super.getMessage();
   }

   @Nullable
   public BlockPos getAbsolutePos() {
      return this.absolutePos;
   }

   @Nullable
   public BlockPos getRelativePos() {
      return this.relativePos;
   }
}
