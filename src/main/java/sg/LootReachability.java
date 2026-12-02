package sg;

public interface LootReachability {
   int MAX_EXIT_COST = 400;

   default boolean hasReachableLanding(
      sg.PlanningVector3 start, sg.PlanningVector3 end, double speed
   ) {
      return this.getWaterFraction(start, end) <= 0.0 && this.getExitCost(end) <= 0;
   }

   int getTravelCost(sg.PlanningVector3 var1, sg.PlanningVector3 var2, double var3);

   default boolean canSimulateKnockFlight(sg.PlanningVector3 start, sg.PlanningVector3 end) {
      return false;
   }

   default int getLandingArrivalCost(sg.PlanningVector3 start, sg.PlanningVector3 end, double speed) {
      return -1;
   }

   default int getExitCost(sg.PlanningVector3 point) {
      return 0;
   }

   default boolean hasNearbyReachableCell(sg.PlanningVector3 point) {
      return true;
   }

   default double getWaterFraction(sg.PlanningVector3 start, sg.PlanningVector3 end) {
      return 0.0;
   }
}
