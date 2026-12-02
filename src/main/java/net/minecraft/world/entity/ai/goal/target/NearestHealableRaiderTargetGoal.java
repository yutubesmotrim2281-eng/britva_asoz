package net.minecraft.world.entity.ai.goal.target;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;

public class NearestHealableRaiderTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
   private static final int DEFAULT_COOLDOWN = 200;
   private int cooldown = 0;

   public int getCooldown() {
      return this.cooldown;
   }

   @Override
   public void start() {
      this.cooldown = reducedTickDelay(200);
      super.start();
   }

   public NearestHealableRaiderTargetGoal(
      Raider arg0_m9b4b99d9fdcaeb33,
      Class<T> arg1_m9b4b99d9fdcaeb33,
      boolean arg2_m9b4b99d9fdcaeb33,
      @Nullable TargetingConditions.Selector arg3_m9b4b99d9fdcaeb33
   ) {
      super(arg0_m9b4b99d9fdcaeb33, arg1_m9b4b99d9fdcaeb33, 500, arg2_m9b4b99d9fdcaeb33, false, arg3_m9b4b99d9fdcaeb33);
   }

   @Override
   public boolean canUse() {
      if (this.cooldown > 0 || !this.mob.getRandom().nextBoolean()) {
         return false;
      }

      if (!((Raider)this.mob).hasActiveRaid()) {
         return false;
      }

      this.findTarget();
      return this.target != null;
   }

   public void decrementCooldown() {
      this.cooldown--;
   }
}
