package net.minecraft.world.entity.ai.util;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class HoverRandomPos {
   @Nullable
   public static Vec3 getPos(
      PathfinderMob arg0_mb1c916b7d5c7c126,
      int arg1_mb1c916b7d5c7c126,
      int arg2_mb1c916b7d5c7c126,
      double arg3_mb1c916b7d5c7c126,
      double arg4_mb1c916b7d5c7c126,
      float arg5_mb1c916b7d5c7c126,
      int arg6_mb1c916b7d5c7c126,
      int arg7_mb1c916b7d5c7c126
   ) {
      boolean local10_1_mb1c916b7d5c7c126 = GoalUtils.mobRestricted(arg0_mb1c916b7d5c7c126, arg1_mb1c916b7d5c7c126);
      return RandomPos.generateRandomPos(
         arg0_mb1c916b7d5c7c126,
         () -> {
            BlockPos local11_1_md37ba74376cf03a0 = RandomPos.generateRandomDirectionWithinRadians(
               arg0_mb1c916b7d5c7c126.getRandom(),
               arg1_mb1c916b7d5c7c126,
               arg2_mb1c916b7d5c7c126,
               0,
               arg3_mb1c916b7d5c7c126,
               arg4_mb1c916b7d5c7c126,
               arg5_mb1c916b7d5c7c126
            );
            if (local11_1_md37ba74376cf03a0 == null) {
               return null;
            }

            BlockPos local12_3_md37ba74376cf03a0 = LandRandomPos.generateRandomPosTowardDirection(
               arg0_mb1c916b7d5c7c126, arg1_mb1c916b7d5c7c126, local10_1_mb1c916b7d5c7c126, local11_1_md37ba74376cf03a0
            );
            if (local12_3_md37ba74376cf03a0 == null) {
               return null;
            }

            local12_3_md37ba74376cf03a0 = RandomPos.moveUpToAboveSolid(
               local12_3_md37ba74376cf03a0,
               arg0_mb1c916b7d5c7c126.getRandom().nextInt(arg6_mb1c916b7d5c7c126 - arg7_mb1c916b7d5c7c126 + 1) + arg7_mb1c916b7d5c7c126,
               arg0_mb1c916b7d5c7c126.level().getMaxY(),
               arg1_m4fbe1062cf679ea0 -> GoalUtils.isSolid(arg0_mb1c916b7d5c7c126, arg1_m4fbe1062cf679ea0)
            );
            return !GoalUtils.isWater(arg0_mb1c916b7d5c7c126, local12_3_md37ba74376cf03a0)
                  && !GoalUtils.hasMalus(arg0_mb1c916b7d5c7c126, local12_3_md37ba74376cf03a0)
               ? local12_3_md37ba74376cf03a0
               : null;
         }
      );
   }
}
