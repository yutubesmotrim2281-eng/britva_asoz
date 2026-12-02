package net.minecraft.world.entity.ai.util;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class AirAndWaterRandomPos {
   @Nullable
   public static Vec3 getPos(
      PathfinderMob arg0_mf6c6e862f388efb7,
      int arg1_mf6c6e862f388efb7,
      int arg2_mf6c6e862f388efb7,
      int arg3_mf6c6e862f388efb7,
      double arg4_mf6c6e862f388efb7,
      double arg5_mf6c6e862f388efb7,
      double arg6_mf6c6e862f388efb7
   ) {
      boolean local10_1_mf6c6e862f388efb7 = GoalUtils.mobRestricted(arg0_mf6c6e862f388efb7, arg1_mf6c6e862f388efb7);
      return RandomPos.generateRandomPos(
         arg0_mf6c6e862f388efb7,
         () -> generateRandomPos(
            arg0_mf6c6e862f388efb7,
            arg1_mf6c6e862f388efb7,
            arg2_mf6c6e862f388efb7,
            arg3_mf6c6e862f388efb7,
            arg4_mf6c6e862f388efb7,
            arg5_mf6c6e862f388efb7,
            arg6_mf6c6e862f388efb7,
            local10_1_mf6c6e862f388efb7
         )
      );
   }

   @Nullable
   public static BlockPos generateRandomPos(
      PathfinderMob arg0_m90a879ff002412b7,
      int arg1_m90a879ff002412b7,
      int arg2_m90a879ff002412b7,
      int arg3_m90a879ff002412b7,
      double arg4_m90a879ff002412b7,
      double arg5_m90a879ff002412b7,
      double arg6_m90a879ff002412b7,
      boolean arg7_m90a879ff002412b7
   ) {
      BlockPos local11_1_m90a879ff002412b7 = RandomPos.generateRandomDirectionWithinRadians(
         arg0_m90a879ff002412b7.getRandom(),
         arg1_m90a879ff002412b7,
         arg2_m90a879ff002412b7,
         arg3_m90a879ff002412b7,
         arg4_m90a879ff002412b7,
         arg5_m90a879ff002412b7,
         arg6_m90a879ff002412b7
      );
      if (local11_1_m90a879ff002412b7 == null) {
         return null;
      } else {
         BlockPos local12_3_m90a879ff002412b7 = RandomPos.generateRandomPosTowardDirection(
            arg0_m90a879ff002412b7, arg1_m90a879ff002412b7, arg0_m90a879ff002412b7.getRandom(), local11_1_m90a879ff002412b7
         );
         if (!GoalUtils.isOutsideLimits(local12_3_m90a879ff002412b7, arg0_m90a879ff002412b7)
            && !GoalUtils.isRestricted(arg7_m90a879ff002412b7, arg0_m90a879ff002412b7, local12_3_m90a879ff002412b7)) {
            local12_3_m90a879ff002412b7 = RandomPos.moveUpOutOfSolid(
               local12_3_m90a879ff002412b7,
               arg0_m90a879ff002412b7.level().getMaxY(),
               arg1_mca4e8d579569991d -> GoalUtils.isSolid(arg0_m90a879ff002412b7, arg1_mca4e8d579569991d)
            );
            return GoalUtils.hasMalus(arg0_m90a879ff002412b7, local12_3_m90a879ff002412b7) ? null : local12_3_m90a879ff002412b7;
         } else {
            return null;
         }
      }
   }
}
