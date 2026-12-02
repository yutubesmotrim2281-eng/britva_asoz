package sg;

public record LootPlan(sg.LootPlan.Kind kind, sg.PlanningVector3 point, int targetId, int etaTicks, String why) {
   public boolean sameTarget(sg.LootPlan other) {
      return other != null && other.kind == this.kind && other.targetId == this.targetId;
   }

   public static sg.LootPlan idle(sg.PlanningVector3 position, String reason) {
      return new sg.LootPlan(sg.LootPlan.Kind.IDLE, position, -1, 0, reason);
   }

   public enum Kind {
      GOTO,
      WAIT,
      EVADE,
      IDLE;
   }
}
