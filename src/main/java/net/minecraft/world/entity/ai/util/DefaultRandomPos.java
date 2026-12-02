package net.minecraft.world.entity.ai.util;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class DefaultRandomPos {
   @Nullable
   public static Vec3 getPosAway(PathfinderMob arg0_m0d2a35e9978e68e8, int arg1_m0d2a35e9978e68e8, int arg2_m0d2a35e9978e68e8, Vec3 arg3_m0d2a35e9978e68e8) {
      Vec3 local4_1_m0d2a35e9978e68e8 = arg0_m0d2a35e9978e68e8.position().subtract(arg3_m0d2a35e9978e68e8);
      boolean local5_2_m0d2a35e9978e68e8 = GoalUtils.mobRestricted(arg0_m0d2a35e9978e68e8, arg1_m0d2a35e9978e68e8);
      return RandomPos.generateRandomPos(
         arg0_m0d2a35e9978e68e8,
         () -> {
            BlockPos local5_1_md038d8a434a32f63 = RandomPos.generateRandomDirectionWithinRadians(
               arg0_m0d2a35e9978e68e8.getRandom(),
               arg1_m0d2a35e9978e68e8,
               arg2_m0d2a35e9978e68e8,
               0,
               local4_1_m0d2a35e9978e68e8.x,
               local4_1_m0d2a35e9978e68e8.z,
               (float) (Math.PI / 2)
            );
            return local5_1_md038d8a434a32f63 == null
               ? null
               : generateRandomPosTowardDirection(arg0_m0d2a35e9978e68e8, arg1_m0d2a35e9978e68e8, local5_2_m0d2a35e9978e68e8, local5_1_md038d8a434a32f63);
         }
      );
   }

   @Nullable
   private static BlockPos generateRandomPosTowardDirection(
      PathfinderMob arg0_m77d8badf96f053a9, int arg1_m77d8badf96f053a9, boolean arg2_m77d8badf96f053a9, BlockPos arg3_m77d8badf96f053a9
   ) {
      BlockPos local4_1_m77d8badf96f053a9 = RandomPos.generateRandomPosTowardDirection(
         arg0_m77d8badf96f053a9, arg1_m77d8badf96f053a9, arg0_m77d8badf96f053a9.getRandom(), arg3_m77d8badf96f053a9
      );
      return !GoalUtils.isOutsideLimits(local4_1_m77d8badf96f053a9, arg0_m77d8badf96f053a9)
            && !GoalUtils.isRestricted(arg2_m77d8badf96f053a9, arg0_m77d8badf96f053a9, local4_1_m77d8badf96f053a9)
            && !GoalUtils.isNotStable(arg0_m77d8badf96f053a9.getNavigation(), local4_1_m77d8badf96f053a9)
            && !GoalUtils.hasMalus(arg0_m77d8badf96f053a9, local4_1_m77d8badf96f053a9)
         ? local4_1_m77d8badf96f053a9
         : null;
   }

   @Nullable
   public static Vec3 getPos(PathfinderMob arg0_m20eec52a9fa73823, int arg1_m20eec52a9fa73823, int arg2_m20eec52a9fa73823) {
      boolean local3_1_m20eec52a9fa73823 = GoalUtils.mobRestricted(arg0_m20eec52a9fa73823, arg1_m20eec52a9fa73823);
      return RandomPos.generateRandomPos(
         arg0_m20eec52a9fa73823,
         () -> {
            BlockPos local4_1_mf8e2e31ef3d5ff6a = RandomPos.generateRandomDirection(
               arg0_m20eec52a9fa73823.getRandom(), arg1_m20eec52a9fa73823, arg2_m20eec52a9fa73823
            );
            return generateRandomPosTowardDirection(arg0_m20eec52a9fa73823, arg1_m20eec52a9fa73823, local3_1_m20eec52a9fa73823, local4_1_mf8e2e31ef3d5ff6a);
         }
      );
   }

   @Nullable
   public static Vec3 getPosTowards(
      PathfinderMob arg0_mb1f96d0d7c017d64, int arg1_mb1f96d0d7c017d64, int arg2_mb1f96d0d7c017d64, Vec3 arg3_mb1f96d0d7c017d64, double arg4_mb1f96d0d7c017d64
   ) {
      Vec3 local6_1_mb1f96d0d7c017d64 = arg3_mb1f96d0d7c017d64.subtract(
         arg0_mb1f96d0d7c017d64.getX(), arg0_mb1f96d0d7c017d64.getY(), arg0_mb1f96d0d7c017d64.getZ()
      );
      boolean local7_2_mb1f96d0d7c017d64 = GoalUtils.mobRestricted(arg0_mb1f96d0d7c017d64, arg1_mb1f96d0d7c017d64);
      return RandomPos.generateRandomPos(
         arg0_mb1f96d0d7c017d64,
         () -> {
            BlockPos local7_1_m632b2304c26c1208 = RandomPos.generateRandomDirectionWithinRadians(
               arg0_mb1f96d0d7c017d64.getRandom(),
               arg1_mb1f96d0d7c017d64,
               arg2_mb1f96d0d7c017d64,
               0,
               local6_1_mb1f96d0d7c017d64.x,
               local6_1_mb1f96d0d7c017d64.z,
               arg4_mb1f96d0d7c017d64
            );
            return local7_1_m632b2304c26c1208 == null
               ? null
               : generateRandomPosTowardDirection(arg0_mb1f96d0d7c017d64, arg1_mb1f96d0d7c017d64, local7_2_mb1f96d0d7c017d64, local7_1_m632b2304c26c1208);
         }
      );
   }
}
