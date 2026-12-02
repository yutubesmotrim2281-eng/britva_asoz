package net.minecraft.world.entity.ai.goal.target;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;

public class NearestAttackableWitchTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
   private boolean canAttack = true;

   public void setCanAttack(boolean arg0_m5d3435de72ef4920) {
      this.canAttack = arg0_m5d3435de72ef4920;
   }

   @Override
   public boolean canUse() {
      return this.canAttack && super.canUse();
   }

   public NearestAttackableWitchTargetGoal(
      Raider arg0_m6cf3491f5560f77d,
      Class<T> arg1_m6cf3491f5560f77d,
      int arg2_m6cf3491f5560f77d,
      boolean arg3_m6cf3491f5560f77d,
      boolean arg4_m6cf3491f5560f77d,
      @Nullable TargetingConditions.Selector arg5_m6cf3491f5560f77d
   ) {
      super(arg0_m6cf3491f5560f77d, arg1_m6cf3491f5560f77d, arg2_m6cf3491f5560f77d, arg3_m6cf3491f5560f77d, arg4_m6cf3491f5560f77d, arg5_m6cf3491f5560f77d);
   }
}
