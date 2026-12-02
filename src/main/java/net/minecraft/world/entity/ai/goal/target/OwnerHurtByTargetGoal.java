package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class OwnerHurtByTargetGoal extends TargetGoal {
   private final TamableAnimal tameAnimal;
   private LivingEntity ownerLastHurtBy;
   private int timestamp;

   public OwnerHurtByTargetGoal(TamableAnimal arg0_m3b7a5f6c61d58921) {
      super(arg0_m3b7a5f6c61d58921, false);
      this.tameAnimal = arg0_m3b7a5f6c61d58921;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }

   @Override
   public void start() {
      this.mob.setTarget(this.ownerLastHurtBy);
      LivingEntity local1_1_m815e88f9e79b984d = this.tameAnimal.getOwner();
      if (local1_1_m815e88f9e79b984d != null) {
         this.timestamp = local1_1_m815e88f9e79b984d.getLastHurtByMobTimestamp();
      }

      super.start();
   }

   @Override
   public boolean canUse() {
      if (this.tameAnimal.isTame() && !this.tameAnimal.isOrderedToSit()) {
         LivingEntity local1_1_md86d22fa341d42e7 = this.tameAnimal.getOwner();
         if (local1_1_md86d22fa341d42e7 == null) {
            return false;
         }

         this.ownerLastHurtBy = local1_1_md86d22fa341d42e7.getLastHurtByMob();
         int local2_3_md86d22fa341d42e7 = local1_1_md86d22fa341d42e7.getLastHurtByMobTimestamp();
         return local2_3_md86d22fa341d42e7 != this.timestamp
            && this.canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT)
            && this.tameAnimal.wantsToAttack(this.ownerLastHurtBy, local1_1_md86d22fa341d42e7);
      } else {
         return false;
      }
   }
}
