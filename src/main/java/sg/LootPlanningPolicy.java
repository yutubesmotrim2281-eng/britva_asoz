package sg;

import java.util.List;

public interface LootPlanningPolicy {
   sg.LootPlan choosePlan(long nowTick, sg.LootPlayerState player, List<sg.LootCandidate> items, List<sg.LootOpponentState> opponents, sg.PlanningVector3 standbyCenter);

   default void onItemPicked(int itemId) {
   }

   String getName();

   default void onItemLost(int itemId) {
   }

   default void onAttacked(long nowTick, int attackerId) {
   }
}
