package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class VillageBoundRandomStroll {
   private static final int MAX_XZ_DIST = 10;
   private static final int MAX_Y_DIST = 7;

   public static OneShot<PathfinderMob> create(float arg0_m1f254d7f6dfaff3f) {
      return create(arg0_m1f254d7f6dfaff3f, 10, 7);
   }

   public static OneShot<PathfinderMob> create(float arg0_m693c5d413c35c8a8, int arg1_m693c5d413c35c8a8, int arg2_m693c5d413c35c8a8) {
      return BehaviorBuilder.create(
         arg3_m420a9323475d1d0e -> arg3_m420a9323475d1d0e.group(arg3_m420a9323475d1d0e.absent(MemoryModuleType.WALK_TARGET))
            .apply(
               arg3_m420a9323475d1d0e,
               arg3_m420e221a5a79e58e -> (arg4_mb682b86f71e7f3cd, arg5_mb682b86f71e7f3cd, arg6_mb682b86f71e7f3cd) -> {
                  BlockPos local8_1_mb682b86f71e7f3cd = arg5_mb682b86f71e7f3cd.blockPosition();
                  Vec3 local9_2_mb682b86f71e7f3cd;
                  if (arg4_mb682b86f71e7f3cd.isVillage(local8_1_mb682b86f71e7f3cd)) {
                     local9_2_mb682b86f71e7f3cd = LandRandomPos.getPos(arg5_mb682b86f71e7f3cd, arg1_m693c5d413c35c8a8, arg2_m693c5d413c35c8a8);
                  } else {
                     SectionPos local10_4_mb682b86f71e7f3cd = SectionPos.of(local8_1_mb682b86f71e7f3cd);
                     SectionPos local11_5_mb682b86f71e7f3cd = BehaviorUtils.findSectionClosestToVillage(arg4_mb682b86f71e7f3cd, local10_4_mb682b86f71e7f3cd, 2);
                     if (local11_5_mb682b86f71e7f3cd != local10_4_mb682b86f71e7f3cd) {
                        local9_2_mb682b86f71e7f3cd = DefaultRandomPos.getPosTowards(
                           arg5_mb682b86f71e7f3cd,
                           arg1_m693c5d413c35c8a8,
                           arg2_m693c5d413c35c8a8,
                           Vec3.atBottomCenterOf(local11_5_mb682b86f71e7f3cd.center()),
                           (float) (Math.PI / 2)
                        );
                     } else {
                        local9_2_mb682b86f71e7f3cd = LandRandomPos.getPos(arg5_mb682b86f71e7f3cd, arg1_m693c5d413c35c8a8, arg2_m693c5d413c35c8a8);
                     }
                  }

                  arg3_m420e221a5a79e58e.setOrErase(
                     Optional.ofNullable(local9_2_mb682b86f71e7f3cd)
                        .map(arg1_mbb7572f766e66e26 -> new WalkTarget(arg1_mbb7572f766e66e26, arg0_m693c5d413c35c8a8, 0))
                  );
                  return true;
               }
            )
      );
   }
}
