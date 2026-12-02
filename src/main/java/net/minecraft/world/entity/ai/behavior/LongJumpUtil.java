package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

public final class LongJumpUtil {
   public static Optional<Vec3> calculateJumpVectorForAngle(
      Mob arg0_m23441040f1164ad4, Vec3 arg1_m23441040f1164ad4, float arg2_m23441040f1164ad4, int arg3_m23441040f1164ad4, boolean arg4_m23441040f1164ad4
   ) {
      Vec3 local5_1_m23441040f1164ad4 = arg0_m23441040f1164ad4.position();
      Vec3 local6_2_m23441040f1164ad4 = new Vec3(
            arg1_m23441040f1164ad4.x - local5_1_m23441040f1164ad4.x, 0.0, arg1_m23441040f1164ad4.z - local5_1_m23441040f1164ad4.z
         )
         .normalize()
         .scale(0.5);
      Vec3 local7_3_m23441040f1164ad4 = arg1_m23441040f1164ad4.subtract(local6_2_m23441040f1164ad4);
      Vec3 local8_4_m23441040f1164ad4 = local7_3_m23441040f1164ad4.subtract(local5_1_m23441040f1164ad4);
      float local9_5_m23441040f1164ad4 = arg3_m23441040f1164ad4 * (float) Math.PI / 180.0F;
      double local10_6_m23441040f1164ad4 = Math.atan2(local8_4_m23441040f1164ad4.z, local8_4_m23441040f1164ad4.x);
      double local12_7_m23441040f1164ad4 = local8_4_m23441040f1164ad4.subtract(0.0, local8_4_m23441040f1164ad4.y, 0.0).lengthSqr();
      double local14_8_m23441040f1164ad4 = Math.sqrt(local12_7_m23441040f1164ad4);
      double local16_9_m23441040f1164ad4 = local8_4_m23441040f1164ad4.y;
      double local18_10_m23441040f1164ad4 = arg0_m23441040f1164ad4.getGravity();
      double local20_11_m23441040f1164ad4 = Math.sin(2.0F * local9_5_m23441040f1164ad4);
      double local22_12_m23441040f1164ad4 = Math.pow(Math.cos(local9_5_m23441040f1164ad4), 2.0);
      double local24_13_m23441040f1164ad4 = Math.sin(local9_5_m23441040f1164ad4);
      double local26_14_m23441040f1164ad4 = Math.cos(local9_5_m23441040f1164ad4);
      double local28_15_m23441040f1164ad4 = Math.sin(local10_6_m23441040f1164ad4);
      double local30_16_m23441040f1164ad4 = Math.cos(local10_6_m23441040f1164ad4);
      double local32_17_m23441040f1164ad4 = local12_7_m23441040f1164ad4
         * local18_10_m23441040f1164ad4
         / (local14_8_m23441040f1164ad4 * local20_11_m23441040f1164ad4 - 2.0 * local16_9_m23441040f1164ad4 * local22_12_m23441040f1164ad4);
      if (local32_17_m23441040f1164ad4 < 0.0) {
         return Optional.empty();
      }

      double local34_19_m23441040f1164ad4 = Math.sqrt(local32_17_m23441040f1164ad4);
      if (local34_19_m23441040f1164ad4 > arg2_m23441040f1164ad4) {
         return Optional.empty();
      }

      double local36_21_m23441040f1164ad4 = local34_19_m23441040f1164ad4 * local26_14_m23441040f1164ad4;
      double local38_22_m23441040f1164ad4 = local34_19_m23441040f1164ad4 * local24_13_m23441040f1164ad4;
      if (arg4_m23441040f1164ad4) {
         int local40_23_m23441040f1164ad4 = Mth.ceil(local14_8_m23441040f1164ad4 / local36_21_m23441040f1164ad4) * 2;
         double local41_24_m23441040f1164ad4 = 0.0;
         Vec3 local43_25_m23441040f1164ad4 = null;
         EntityDimensions local44_26_m23441040f1164ad4 = arg0_m23441040f1164ad4.getDimensions(Pose.LONG_JUMPING);

         for (int local45_27_m23441040f1164ad4 = 0; local45_27_m23441040f1164ad4 < local40_23_m23441040f1164ad4 - 1; local45_27_m23441040f1164ad4++) {
            local41_24_m23441040f1164ad4 += local14_8_m23441040f1164ad4 / local40_23_m23441040f1164ad4;
            double local46_28_m23441040f1164ad4 = local24_13_m23441040f1164ad4 / local26_14_m23441040f1164ad4 * local41_24_m23441040f1164ad4
               - Math.pow(local41_24_m23441040f1164ad4, 2.0)
                  * local18_10_m23441040f1164ad4
                  / (2.0 * local32_17_m23441040f1164ad4 * Math.pow(local26_14_m23441040f1164ad4, 2.0));
            double local48_29_m23441040f1164ad4 = local41_24_m23441040f1164ad4 * local30_16_m23441040f1164ad4;
            double local50_30_m23441040f1164ad4 = local41_24_m23441040f1164ad4 * local28_15_m23441040f1164ad4;
            Vec3 local52_31_m23441040f1164ad4 = new Vec3(
               local5_1_m23441040f1164ad4.x + local48_29_m23441040f1164ad4,
               local5_1_m23441040f1164ad4.y + local46_28_m23441040f1164ad4,
               local5_1_m23441040f1164ad4.z + local50_30_m23441040f1164ad4
            );
            if (local43_25_m23441040f1164ad4 != null
               && !isClearTransition(arg0_m23441040f1164ad4, local44_26_m23441040f1164ad4, local43_25_m23441040f1164ad4, local52_31_m23441040f1164ad4)) {
               return Optional.empty();
            }

            local43_25_m23441040f1164ad4 = local52_31_m23441040f1164ad4;
         }
      }

      return Optional.of(
         new Vec3(
               local36_21_m23441040f1164ad4 * local30_16_m23441040f1164ad4,
               local38_22_m23441040f1164ad4,
               local36_21_m23441040f1164ad4 * local28_15_m23441040f1164ad4
            )
            .scale(0.95F)
      );
   }

   private static boolean isClearTransition(
      Mob arg0_m9023e9c3e3d6bd64, EntityDimensions arg1_m9023e9c3e3d6bd64, Vec3 arg2_m9023e9c3e3d6bd64, Vec3 arg3_m9023e9c3e3d6bd64
   ) {
      Vec3 local4_1_m9023e9c3e3d6bd64 = arg3_m9023e9c3e3d6bd64.subtract(arg2_m9023e9c3e3d6bd64);
      double local5_2_m9023e9c3e3d6bd64 = Math.min(arg1_m9023e9c3e3d6bd64.width(), arg1_m9023e9c3e3d6bd64.height());
      int local7_3_m9023e9c3e3d6bd64 = Mth.ceil(local4_1_m9023e9c3e3d6bd64.length() / local5_2_m9023e9c3e3d6bd64);
      Vec3 local8_4_m9023e9c3e3d6bd64 = local4_1_m9023e9c3e3d6bd64.normalize();
      Vec3 local9_5_m9023e9c3e3d6bd64 = arg2_m9023e9c3e3d6bd64;

      for (int local10_6_m9023e9c3e3d6bd64 = 0; local10_6_m9023e9c3e3d6bd64 < local7_3_m9023e9c3e3d6bd64; local10_6_m9023e9c3e3d6bd64++) {
         local9_5_m9023e9c3e3d6bd64 = local10_6_m9023e9c3e3d6bd64 == local7_3_m9023e9c3e3d6bd64 - 1
            ? arg3_m9023e9c3e3d6bd64
            : local9_5_m9023e9c3e3d6bd64.add(local8_4_m9023e9c3e3d6bd64.scale(local5_2_m9023e9c3e3d6bd64 * 0.9F));
         if (!arg0_m9023e9c3e3d6bd64.level().noCollision(arg0_m9023e9c3e3d6bd64, arg1_m9023e9c3e3d6bd64.makeBoundingBox(local9_5_m9023e9c3e3d6bd64))) {
            return false;
         }
      }

      return true;
   }
}
