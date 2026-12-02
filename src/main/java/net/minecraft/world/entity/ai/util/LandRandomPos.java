package net.minecraft.world.entity.ai.util;

import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class LandRandomPos {
   @Nullable
   public static Vec3 getPos(PathfinderMob arg0_m9d2a6bb972cbba64, int arg1_m9d2a6bb972cbba64, int arg2_m9d2a6bb972cbba64) {
      return getPos(arg0_m9d2a6bb972cbba64, arg1_m9d2a6bb972cbba64, arg2_m9d2a6bb972cbba64, arg0_m9d2a6bb972cbba64::getWalkTargetValue);
   }

   @Nullable
   public static BlockPos movePosUpOutOfSolid(PathfinderMob arg0_m73c6b694cd9eaac2, BlockPos arg1_m73c6b694cd9eaac2) {
      arg1_m73c6b694cd9eaac2 = RandomPos.moveUpOutOfSolid(
         arg1_m73c6b694cd9eaac2,
         arg0_m73c6b694cd9eaac2.level().getMaxY(),
         arg1_mbc1aec887e7ed0ef -> GoalUtils.isSolid(arg0_m73c6b694cd9eaac2, arg1_mbc1aec887e7ed0ef)
      );
      return !GoalUtils.isWater(arg0_m73c6b694cd9eaac2, arg1_m73c6b694cd9eaac2) && !GoalUtils.hasMalus(arg0_m73c6b694cd9eaac2, arg1_m73c6b694cd9eaac2)
         ? arg1_m73c6b694cd9eaac2
         : null;
   }

   @Nullable
   public static Vec3 getPosAway(PathfinderMob arg0_m719e4cfa1539d86d, int arg1_m719e4cfa1539d86d, int arg2_m719e4cfa1539d86d, Vec3 arg3_m719e4cfa1539d86d) {
      Vec3 local4_1_m719e4cfa1539d86d = arg0_m719e4cfa1539d86d.position().subtract(arg3_m719e4cfa1539d86d);
      boolean local5_2_m719e4cfa1539d86d = GoalUtils.mobRestricted(arg0_m719e4cfa1539d86d, arg1_m719e4cfa1539d86d);
      return getPosInDirection(arg0_m719e4cfa1539d86d, arg1_m719e4cfa1539d86d, arg2_m719e4cfa1539d86d, local4_1_m719e4cfa1539d86d, local5_2_m719e4cfa1539d86d);
   }

   @Nullable
   public static Vec3 getPos(
      PathfinderMob arg0_meca89c5c61ee7071, int arg1_meca89c5c61ee7071, int arg2_meca89c5c61ee7071, ToDoubleFunction<BlockPos> arg3_meca89c5c61ee7071
   ) {
      boolean local4_1_meca89c5c61ee7071 = GoalUtils.mobRestricted(arg0_meca89c5c61ee7071, arg1_meca89c5c61ee7071);
      return RandomPos.generateRandomPos(
         () -> {
            BlockPos local4_1_m0cf7bf9072985fa5 = RandomPos.generateRandomDirection(
               arg0_meca89c5c61ee7071.getRandom(), arg1_meca89c5c61ee7071, arg2_meca89c5c61ee7071
            );
            BlockPos local5_2_m0cf7bf9072985fa5 = generateRandomPosTowardDirection(
               arg0_meca89c5c61ee7071, arg1_meca89c5c61ee7071, local4_1_meca89c5c61ee7071, local4_1_m0cf7bf9072985fa5
            );
            return local5_2_m0cf7bf9072985fa5 == null ? null : movePosUpOutOfSolid(arg0_meca89c5c61ee7071, local5_2_m0cf7bf9072985fa5);
         },
         arg3_meca89c5c61ee7071
      );
   }

   @Nullable
   public static BlockPos generateRandomPosTowardDirection(
      PathfinderMob arg0_m02deaf4e2fdae067, int arg1_m02deaf4e2fdae067, boolean arg2_m02deaf4e2fdae067, BlockPos arg3_m02deaf4e2fdae067
   ) {
      BlockPos local4_1_m02deaf4e2fdae067 = RandomPos.generateRandomPosTowardDirection(
         arg0_m02deaf4e2fdae067, arg1_m02deaf4e2fdae067, arg0_m02deaf4e2fdae067.getRandom(), arg3_m02deaf4e2fdae067
      );
      return !GoalUtils.isOutsideLimits(local4_1_m02deaf4e2fdae067, arg0_m02deaf4e2fdae067)
            && !GoalUtils.isRestricted(arg2_m02deaf4e2fdae067, arg0_m02deaf4e2fdae067, local4_1_m02deaf4e2fdae067)
            && !GoalUtils.isNotStable(arg0_m02deaf4e2fdae067.getNavigation(), local4_1_m02deaf4e2fdae067)
         ? local4_1_m02deaf4e2fdae067
         : null;
   }

   @Nullable
   public static Vec3 getPosTowards(PathfinderMob arg0_mc333981bc2ed97f4, int arg1_mc333981bc2ed97f4, int arg2_mc333981bc2ed97f4, Vec3 arg3_mc333981bc2ed97f4) {
      Vec3 local4_1_mc333981bc2ed97f4 = arg3_mc333981bc2ed97f4.subtract(
         arg0_mc333981bc2ed97f4.getX(), arg0_mc333981bc2ed97f4.getY(), arg0_mc333981bc2ed97f4.getZ()
      );
      boolean local5_2_mc333981bc2ed97f4 = GoalUtils.mobRestricted(arg0_mc333981bc2ed97f4, arg1_mc333981bc2ed97f4);
      return getPosInDirection(arg0_mc333981bc2ed97f4, arg1_mc333981bc2ed97f4, arg2_mc333981bc2ed97f4, local4_1_mc333981bc2ed97f4, local5_2_mc333981bc2ed97f4);
   }

   @Nullable
   private static Vec3 getPosInDirection(
      PathfinderMob arg0_m9db61996af94087e, int arg1_m9db61996af94087e, int arg2_m9db61996af94087e, Vec3 arg3_m9db61996af94087e, boolean arg4_m9db61996af94087e
   ) {
      return RandomPos.generateRandomPos(
         arg0_m9db61996af94087e,
         () -> {
            BlockPos local5_1_m113bea758d656aa1 = RandomPos.generateRandomDirectionWithinRadians(
               arg0_m9db61996af94087e.getRandom(),
               arg1_m9db61996af94087e,
               arg2_m9db61996af94087e,
               0,
               arg3_m9db61996af94087e.x,
               arg3_m9db61996af94087e.z,
               (float) (Math.PI / 2)
            );
            if (local5_1_m113bea758d656aa1 == null) {
               return null;
            }

            BlockPos local6_3_m113bea758d656aa1 = generateRandomPosTowardDirection(
               arg0_m9db61996af94087e, arg1_m9db61996af94087e, arg4_m9db61996af94087e, local5_1_m113bea758d656aa1
            );
            return local6_3_m113bea758d656aa1 == null ? null : movePosUpOutOfSolid(arg0_m9db61996af94087e, local6_3_m113bea758d656aa1);
         }
      );
   }
}
