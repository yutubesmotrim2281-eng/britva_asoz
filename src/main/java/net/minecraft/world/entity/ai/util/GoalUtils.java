package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class GoalUtils {
   public static boolean isSolid(PathfinderMob arg0_m9938b92255e9bb54, BlockPos arg1_m9938b92255e9bb54) {
      return arg0_m9938b92255e9bb54.level().getBlockState(arg1_m9938b92255e9bb54).isSolid();
   }

   public static boolean hasGroundPathNavigation(Mob arg0_m03009076988c1ca0) {
      return arg0_m03009076988c1ca0.getNavigation() instanceof GroundPathNavigation;
   }

   public static boolean isRestricted(boolean arg0_m8d39a2499cde6ab1, PathfinderMob arg1_m8d39a2499cde6ab1, BlockPos arg2_m8d39a2499cde6ab1) {
      return arg0_m8d39a2499cde6ab1 && !arg1_m8d39a2499cde6ab1.isWithinRestriction(arg2_m8d39a2499cde6ab1);
   }

   public static boolean isNotStable(PathNavigation arg0_me9c3f808601ab5fc, BlockPos arg1_me9c3f808601ab5fc) {
      return !arg0_me9c3f808601ab5fc.isStableDestination(arg1_me9c3f808601ab5fc);
   }

   public static boolean mobRestricted(PathfinderMob arg0_m0337014bec2bc287, int arg1_m0337014bec2bc287) {
      return arg0_m0337014bec2bc287.hasRestriction()
         && arg0_m0337014bec2bc287.getRestrictCenter()
            .closerToCenterThan(arg0_m0337014bec2bc287.position(), arg0_m0337014bec2bc287.getRestrictRadius() + arg1_m0337014bec2bc287 + 1.0);
   }

   public static boolean isOutsideLimits(BlockPos arg0_mfcc50c3a6ee7dc68, PathfinderMob arg1_mfcc50c3a6ee7dc68) {
      return arg1_mfcc50c3a6ee7dc68.level().isOutsideBuildHeight(arg0_mfcc50c3a6ee7dc68.getY());
   }

   public static boolean isWater(PathfinderMob arg0_m739f1e6d53b4650d, BlockPos arg1_m739f1e6d53b4650d) {
      return arg0_m739f1e6d53b4650d.level().getFluidState(arg1_m739f1e6d53b4650d).is(FluidTags.WATER);
   }

   public static boolean hasMalus(PathfinderMob arg0_mfac1dd7d66f2ab56, BlockPos arg1_mfac1dd7d66f2ab56) {
      return arg0_mfac1dd7d66f2ab56.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(arg0_mfac1dd7d66f2ab56, arg1_mfac1dd7d66f2ab56)) != 0.0F;
   }
}
