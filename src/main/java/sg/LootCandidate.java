package sg;

public record LootCandidate(
   int id, double value, sg.PlanningVector3 pos, boolean onGround, sg.PlanningVector3 landing, int landTicks, int pickupIn, sg.PlanningVector3[] path
) {
   public int readyIn() {
      return Math.max(this.landTicks, this.pickupIn);
   }

   public LootCandidate(
      int id,
      double value,
      sg.PlanningVector3 pos,
      boolean onGround,
      sg.PlanningVector3 landing,
      int landTicks,
      int pickupIn
   ) {
      this(
         id,
         value,
         pos,
         onGround,
         landing,
         landTicks,
         pickupIn,
         null
      );
   }

   public sg.PlanningVector3 point() {
      return this.landing != null ? this.landing : this.pos;
   }

   public boolean moving() {
      return this.path != null && this.path.length > 0;
   }

   public sg.PlanningVector3 at(int ticksAhead) {
      if (ticksAhead > 0 && this.path != null && this.path.length != 0) {
         return ticksAhead <= this.path.length ? this.path[ticksAhead - 1] : this.point();
      } else {
         return ticksAhead <= 0 ? this.pos : this.point();
      }
   }

   public sg.LootCandidate withPoint(sg.PlanningVector3 landingPoint, int landingTicks) {
      return new sg.LootCandidate(this.id, this.value, this.pos, this.onGround, landingPoint, landingTicks, this.pickupIn, this.path);
   }
}
