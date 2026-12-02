package net.minecraft.world.entity.ai.goal.target;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class NonTameRandomTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
   private final TamableAnimal tamableMob;

   @Override
   public boolean canContinueToUse() {
      return this.targetConditions != null ? this.targetConditions.test(getServerLevel(this.mob), this.mob, this.target) : super.canContinueToUse();
   }

   @Override
   public boolean canUse() {
      return !this.tamableMob.isTame() && super.canUse();
   }

   public NonTameRandomTargetGoal(
      TamableAnimal arg0_m27e61a599e6b1b7c,
      Class<T> arg1_m27e61a599e6b1b7c,
      boolean arg2_m27e61a599e6b1b7c,
      @Nullable TargetingConditions.Selector arg3_m27e61a599e6b1b7c
   ) {
      super(arg0_m27e61a599e6b1b7c, arg1_m27e61a599e6b1b7c, 10, arg2_m27e61a599e6b1b7c, false, arg3_m27e61a599e6b1b7c);
      this.tamableMob = arg0_m27e61a599e6b1b7c;
   }
}
