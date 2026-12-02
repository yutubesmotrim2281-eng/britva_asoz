package sg;

public record LootOpponentState(int id, sg.PlanningVector3 pos, sg.PlanningVector3 vel, boolean hostile, double speed) {
   public double closingSpeed(sg.PlanningVector3 targetPosition) {
      sg.PlanningVector3 direction = this.pos.flatDirTo(targetPosition);
      return this.vel.x() * direction.x() + this.vel.z() * direction.z();
   }

   public LootOpponentState(
      int id, sg.PlanningVector3 pos, sg.PlanningVector3 vel, boolean hostile
   ) {
      this(id, pos, vel, hostile, 0.0);
   }
}
