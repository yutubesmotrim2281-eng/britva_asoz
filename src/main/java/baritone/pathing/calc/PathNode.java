package baritone.pathing.calc;

import baritone.api.pathing.goals.Goal;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.SettingsUtil;

public final class PathNode {
   public final int x;
   public final int y;
   public final int z;
   public final double estimatedCostToGoal;
   public double cost;
   public double combinedCost;
   public PathNode previous = null;
   public int heapPosition;

   public boolean isOpen() {
      return this.heapPosition != -1;
   }

   @Override
   public boolean equals(Object arg0_m9753932ba1c0eb46) {
      PathNode local2_1_m9753932ba1c0eb46 = (PathNode)arg0_m9753932ba1c0eb46;
      return this.x == local2_1_m9753932ba1c0eb46.x && this.y == local2_1_m9753932ba1c0eb46.y && this.z == local2_1_m9753932ba1c0eb46.z;
   }

   public PathNode(int arg0_mf67a73fec6f29dc2, int arg1_mf67a73fec6f29dc2, int arg2_mf67a73fec6f29dc2, Goal arg3_mf67a73fec6f29dc2) {
      this.cost = 1000000.0;
      this.estimatedCostToGoal = arg3_mf67a73fec6f29dc2.heuristic(arg0_mf67a73fec6f29dc2, arg1_mf67a73fec6f29dc2, arg2_mf67a73fec6f29dc2);
      if (Double.isNaN(this.estimatedCostToGoal)) {
         throw new IllegalStateException(
            String.format(
               "%s calculated implausible heuristic NaN at %s %s %s",
               arg3_mf67a73fec6f29dc2,
               SettingsUtil.maybeCensor(arg0_mf67a73fec6f29dc2),
               SettingsUtil.maybeCensor(arg1_mf67a73fec6f29dc2),
               SettingsUtil.maybeCensor(arg2_mf67a73fec6f29dc2)
            )
         );
      }

      this.heapPosition = -1;
      this.x = arg0_mf67a73fec6f29dc2;
      this.y = arg1_mf67a73fec6f29dc2;
      this.z = arg2_mf67a73fec6f29dc2;
   }

   @Override
   public int hashCode() {
      return (int)BetterBlockPos.longHash(this.x, this.y, this.z);
   }
}
