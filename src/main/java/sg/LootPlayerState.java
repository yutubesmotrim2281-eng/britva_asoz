package sg;

public record LootPlayerState(sg.PlanningVector3 pos, sg.PlanningVector3 vel, float hp, float maxHp, boolean onGround, double speed) {
   public LootPlayerState(
      sg.PlanningVector3 pos,
      sg.PlanningVector3 vel,
      float hp,
      float maxHp,
      boolean onGround
   ) {
      this(pos, vel, hp, maxHp, onGround, 0.0);
   }
}
