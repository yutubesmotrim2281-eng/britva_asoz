package baritone.api.pathing.movement;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.BlockPos;

public interface IMovement {
   void resetBlockCache();

   boolean calculatedWhileLoaded();

   void reset();

   BlockPos getDirection();

   BetterBlockPos getDest();

   double getCost();

   boolean safeToCancel();

   MovementStatus update();

   BetterBlockPos getSrc();
}
