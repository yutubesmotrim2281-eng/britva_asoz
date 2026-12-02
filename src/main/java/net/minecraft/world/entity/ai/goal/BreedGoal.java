package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;

public class BreedGoal extends Goal {
   private static final TargetingConditions PARTNER_TARGETING = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();
   protected final Animal animal;
   private final Class<? extends Animal> partnerClass;
   protected final ServerLevel level;
   @Nullable
   protected Animal partner;
   private int loveTime;
   private final double speedModifier;

   @Override
   public void tick() {
      this.animal.getLookControl().setLookAt(this.partner, 10.0F, this.animal.getMaxHeadXRot());
      this.animal.getNavigation().moveTo(this.partner, this.speedModifier);
      this.loveTime++;
      if (this.loveTime >= this.adjustedTickDelay(60) && this.animal.distanceToSqr(this.partner) < 9.0) {
         this.breed();
      }
   }

   @Override
   public boolean canContinueToUse() {
      return this.partner.isAlive() && this.partner.isInLove() && this.loveTime < 60 && !this.partner.isPanicking();
   }

   @Nullable
   private Animal getFreePartner() {
      List<? extends Animal> local1_1_mcb80b7bc9a5c62d7 = this.level
         .getNearbyEntities(this.partnerClass, PARTNER_TARGETING, this.animal, this.animal.getBoundingBox().inflate(8.0));
      double local2_2_mcb80b7bc9a5c62d7 = Double.MAX_VALUE;
      Animal local4_3_mcb80b7bc9a5c62d7 = null;

      for (Animal local6_5_mcb80b7bc9a5c62d7 : local1_1_mcb80b7bc9a5c62d7) {
         if (this.animal.canMate(local6_5_mcb80b7bc9a5c62d7)
            && !local6_5_mcb80b7bc9a5c62d7.isPanicking()
            && this.animal.distanceToSqr(local6_5_mcb80b7bc9a5c62d7) < local2_2_mcb80b7bc9a5c62d7) {
            local4_3_mcb80b7bc9a5c62d7 = local6_5_mcb80b7bc9a5c62d7;
            local2_2_mcb80b7bc9a5c62d7 = this.animal.distanceToSqr(local6_5_mcb80b7bc9a5c62d7);
         }
      }

      return local4_3_mcb80b7bc9a5c62d7;
   }

   @Override
   public boolean canUse() {
      if (!this.animal.isInLove()) {
         return false;
      }

      this.partner = this.getFreePartner();
      return this.partner != null;
   }

   public BreedGoal(Animal arg0_m4ea27bb077da30ec, double arg1_m4ea27bb077da30ec) {
      this(arg0_m4ea27bb077da30ec, arg1_m4ea27bb077da30ec, (Class<? extends Animal>)arg0_m4ea27bb077da30ec.getClass());
   }

   @Override
   public void stop() {
      this.partner = null;
      this.loveTime = 0;
   }

   public BreedGoal(Animal arg0_ma8e6cb9b01bb4feb, double arg1_ma8e6cb9b01bb4feb, Class<? extends Animal> arg2_ma8e6cb9b01bb4feb) {
      this.animal = arg0_ma8e6cb9b01bb4feb;
      this.level = getServerLevel(arg0_ma8e6cb9b01bb4feb);
      this.partnerClass = arg2_ma8e6cb9b01bb4feb;
      this.speedModifier = arg1_ma8e6cb9b01bb4feb;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   protected void breed() {
      this.animal.spawnChildFromBreeding(this.level, this.partner);
   }
}
