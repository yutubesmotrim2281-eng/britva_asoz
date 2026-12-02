package baritone.api.process;

import baritone.api.pathing.goals.Goal;
import net.minecraft.core.BlockPos;

public interface IElytraProcess extends IBaritoneProcess {
   void repackChunks();

   void pathTo(Goal var1);

   void resetState();

   boolean isSafeToCancel();

   BlockPos currentDestination();

   boolean isLoaded();

   void pathTo(BlockPos var1);
}
