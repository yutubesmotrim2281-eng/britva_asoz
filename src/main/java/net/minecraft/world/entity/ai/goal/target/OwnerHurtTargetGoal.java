package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class OwnerHurtTargetGoal extends TargetGoal {
   private final TamableAnimal tameAnimal;
   private LivingEntity ownerLastHurt;
   private int timestamp;

   @Override
   public boolean canUse() {
      if (this.tameAnimal.isTame() && !this.tameAnimal.isOrderedToSit()) {
         LivingEntity local1_1_ma5dcb843d725dec3 = this.tameAnimal.getOwner();
         if (local1_1_ma5dcb843d725dec3 == null) {
            return false;
         }

         this.ownerLastHurt = local1_1_ma5dcb843d725dec3.getLastHurtMob();
         int local2_3_ma5dcb843d725dec3 = local1_1_ma5dcb843d725dec3.getLastHurtMobTimestamp();
         return local2_3_ma5dcb843d725dec3 != this.timestamp
            && this.canAttack(this.ownerLastHurt, TargetingConditions.DEFAULT)
            && this.tameAnimal.wantsToAttack(this.ownerLastHurt, local1_1_ma5dcb843d725dec3);
      } else {
         return false;
      }
   }

   public OwnerHurtTargetGoal(TamableAnimal arg0_m217613f2d3153224) {
      super(arg0_m217613f2d3153224, false);
      this.tameAnimal = arg0_m217613f2d3153224;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }

   @Override
   public void start() {
      this.mob.setTarget(this.ownerLastHurt);
      LivingEntity local1_1_me56fa5e34535629e = this.tameAnimal.getOwner();
      if (local1_1_me56fa5e34535629e != null) {
         this.timestamp = local1_1_me56fa5e34535629e.getLastHurtMobTimestamp();
      }

      super.start();
   }
}
