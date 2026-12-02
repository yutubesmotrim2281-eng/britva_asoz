package net.minecraft.world.entity.ai.util;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class AirRandomPos {
   @Nullable
   public static Vec3 getPosTowards(
      PathfinderMob arg0_maa3466a751682e35,
      int arg1_maa3466a751682e35,
      int arg2_maa3466a751682e35,
      int arg3_maa3466a751682e35,
      Vec3 arg4_maa3466a751682e35,
      double arg5_maa3466a751682e35
   ) {
      Vec3 local7_1_maa3466a751682e35 = arg4_maa3466a751682e35.subtract(
         arg0_maa3466a751682e35.getX(), arg0_maa3466a751682e35.getY(), arg0_maa3466a751682e35.getZ()
      );
      boolean local8_2_maa3466a751682e35 = GoalUtils.mobRestricted(arg0_maa3466a751682e35, arg1_maa3466a751682e35);
      return RandomPos.generateRandomPos(
         arg0_maa3466a751682e35,
         () -> {
            BlockPos local8_1_mf86a61eddd439314 = AirAndWaterRandomPos.generateRandomPos(
               arg0_maa3466a751682e35,
               arg1_maa3466a751682e35,
               arg2_maa3466a751682e35,
               arg3_maa3466a751682e35,
               local7_1_maa3466a751682e35.x,
               local7_1_maa3466a751682e35.z,
               arg5_maa3466a751682e35,
               local8_2_maa3466a751682e35
            );
            return local8_1_mf86a61eddd439314 != null && !GoalUtils.isWater(arg0_maa3466a751682e35, local8_1_mf86a61eddd439314)
               ? local8_1_mf86a61eddd439314
               : null;
         }
      );
   }
}
