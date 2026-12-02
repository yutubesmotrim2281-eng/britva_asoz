package net.minecraft.world.entity.ai.targeting;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class TargetingConditions {
   public static final TargetingConditions DEFAULT = forCombat();
   private static final double MIN_VISIBILITY_DISTANCE_FOR_INVISIBLE_TARGET = 2.0;
   private final boolean isCombat;
   private double range = -1.0;
   private boolean checkLineOfSight = true;
   private boolean testInvisible = true;
   @Nullable
   private TargetingConditions.Selector selector;

   public static TargetingConditions forCombat() {
      return new TargetingConditions(true);
   }

   public static TargetingConditions forNonCombat() {
      return new TargetingConditions(false);
   }

   public boolean test(ServerLevel arg0_m02b7db85b83aa326, @Nullable LivingEntity arg1_m02b7db85b83aa326, LivingEntity arg2_m02b7db85b83aa326) {
      if (arg1_m02b7db85b83aa326 == arg2_m02b7db85b83aa326) {
         return false;
      }

      if (!arg2_m02b7db85b83aa326.canBeSeenByAnyone()) {
         return false;
      }

      if (this.selector != null && !this.selector.test(arg2_m02b7db85b83aa326, arg0_m02b7db85b83aa326)) {
         return false;
      }

      if (arg1_m02b7db85b83aa326 == null) {
         if (this.isCombat && (!arg2_m02b7db85b83aa326.canBeSeenAsEnemy() || arg0_m02b7db85b83aa326.getDifficulty() == Difficulty.PEACEFUL)) {
            return false;
         }
      } else {
         if (this.isCombat
            && (
               !arg1_m02b7db85b83aa326.canAttack(arg2_m02b7db85b83aa326)
                  || !arg1_m02b7db85b83aa326.canAttackType(arg2_m02b7db85b83aa326.getType())
                  || arg1_m02b7db85b83aa326.isAlliedTo(arg2_m02b7db85b83aa326)
            )) {
            return false;
         }

         if (this.range > 0.0) {
            double local4_10_m02b7db85b83aa326 = this.testInvisible ? arg2_m02b7db85b83aa326.getVisibilityPercent(arg1_m02b7db85b83aa326) : 1.0;
            double local6_11_m02b7db85b83aa326 = Math.max(this.range * local4_10_m02b7db85b83aa326, 2.0);
            double local8_12_m02b7db85b83aa326 = arg1_m02b7db85b83aa326.distanceToSqr(
               arg2_m02b7db85b83aa326.getX(), arg2_m02b7db85b83aa326.getY(), arg2_m02b7db85b83aa326.getZ()
            );
            if (local8_12_m02b7db85b83aa326 > local6_11_m02b7db85b83aa326 * local6_11_m02b7db85b83aa326) {
               return false;
            }
         }

         if (this.checkLineOfSight
            && arg1_m02b7db85b83aa326 instanceof Mob local4_14_m02b7db85b83aa326
            && !local4_14_m02b7db85b83aa326.getSensing().hasLineOfSight(arg2_m02b7db85b83aa326)) {
            return false;
         }
      }

      return true;
   }

   private TargetingConditions(boolean arg0_ma34a49125802a68b) {
      this.isCombat = arg0_ma34a49125802a68b;
   }

   public TargetingConditions ignoreLineOfSight() {
      this.checkLineOfSight = false;
      return this;
   }

   public TargetingConditions range(double arg0_m6e5cde52e45dde8b) {
      this.range = arg0_m6e5cde52e45dde8b;
      return this;
   }

   public TargetingConditions selector(@Nullable TargetingConditions.Selector arg0_mdf2afb4679832961) {
      this.selector = arg0_mdf2afb4679832961;
      return this;
   }

   public TargetingConditions ignoreInvisibilityTesting() {
      this.testInvisible = false;
      return this;
   }

   public TargetingConditions copy() {
      TargetingConditions local1_3_m2bdc6af094515eac = this.isCombat ? forCombat() : forNonCombat();
      local1_3_m2bdc6af094515eac.range = this.range;
      local1_3_m2bdc6af094515eac.checkLineOfSight = this.checkLineOfSight;
      local1_3_m2bdc6af094515eac.testInvisible = this.testInvisible;
      local1_3_m2bdc6af094515eac.selector = this.selector;
      return local1_3_m2bdc6af094515eac;
   }

   @FunctionalInterface
   public interface Selector {
      boolean test(LivingEntity var1, ServerLevel var2);
   }
}
