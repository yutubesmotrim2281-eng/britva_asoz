package baritone.utils.accessor;

import net.minecraft.core.BlockPos;

public interface IPlayerControllerMP {
   int getCarriedIndex();

   BlockPos getCurrentBlock();

   void setDestroyDelay(int var1);

   int getDestroyDelay();

   float getDestroyProgress();

   boolean isHittingBlock();

   void callSyncCurrentPlayItem();

   void setIsHittingBlock(boolean var1);
}
