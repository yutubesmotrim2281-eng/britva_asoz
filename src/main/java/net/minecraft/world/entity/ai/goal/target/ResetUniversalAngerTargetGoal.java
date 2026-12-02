package net.minecraft.world.entity.ai.goal.target;

import java.util.List;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

public class ResetUniversalAngerTargetGoal<T extends Mob & NeutralMob> extends Goal {
   private static final int ALERT_RANGE_Y = 10;
   private final T mob;
   private final boolean alertOthersOfSameType;
   private int lastHurtByPlayerTimestamp;

   @Override
   public void start() {
      this.lastHurtByPlayerTimestamp = this.mob.getLastHurtByMobTimestamp();
      this.mob.forgetCurrentTargetAndRefreshUniversalAnger();
      if (this.alertOthersOfSameType) {
         this.getNearbyMobsOfSameType()
            .stream()
            .filter(arg0_mb68f8fc82f3a9b0a -> arg0_mb68f8fc82f3a9b0a != this.mob)
            .map(arg0_m7ef97d9ff3fb6e9f -> (NeutralMob)arg0_m7ef97d9ff3fb6e9f)
            .forEach(NeutralMob::forgetCurrentTargetAndRefreshUniversalAnger);
      }

      super.start();
   }

   private List<? extends Mob> getNearbyMobsOfSameType() {
      double local1_1_m914ae554485e7c21 = this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
      AABB local3_2_m914ae554485e7c21 = AABB.unitCubeFromLowerCorner(this.mob.position()).inflate(local1_1_m914ae554485e7c21, 10.0, local1_1_m914ae554485e7c21);
      return this.mob.level().getEntitiesOfClass((Class<? extends Mob>)this.mob.getClass(), local3_2_m914ae554485e7c21, EntitySelector.NO_SPECTATORS);
   }

   private boolean wasHurtByPlayer() {
      return this.mob.getLastHurtByMob() != null
         && this.mob.getLastHurtByMob().getType() == EntityType.PLAYER
         && this.mob.getLastHurtByMobTimestamp() > this.lastHurtByPlayerTimestamp;
   }

   public ResetUniversalAngerTargetGoal(T arg0_m15aeffbee381e3a3, boolean arg1_m15aeffbee381e3a3) {
      this.mob = arg0_m15aeffbee381e3a3;
      this.alertOthersOfSameType = arg1_m15aeffbee381e3a3;
   }

   @Override
   public boolean canUse() {
      return getServerLevel(this.mob).getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER) && this.wasHurtByPlayer();
   }
}
