package baritone.api.pathing.goals;

import net.minecraft.core.BlockPos;

public interface Goal {
   default double heuristic(BlockPos arg0_m5b236da67e900cc7) {
      return this.heuristic(arg0_m5b236da67e900cc7.getX(), arg0_m5b236da67e900cc7.getY(), arg0_m5b236da67e900cc7.getZ());
   }

   default boolean isInGoal(BlockPos arg0_m162103927665ea0f) {
      return this.isInGoal(arg0_m162103927665ea0f.getX(), arg0_m162103927665ea0f.getY(), arg0_m162103927665ea0f.getZ());
   }

   default double heuristic() {
      return 0.0;
   }

   boolean isInGoal(int var1, int var2, int var3);

   double heuristic(int var1, int var2, int var3);
}
