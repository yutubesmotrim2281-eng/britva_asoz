package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class SetWalkTargetFromBlockMemory {
   public static OneShot<Villager> create(
      MemoryModuleType<GlobalPos> arg0_mff23fa6b8058df35,
      float arg1_mff23fa6b8058df35,
      int arg2_mff23fa6b8058df35,
      int arg3_mff23fa6b8058df35,
      int arg4_mff23fa6b8058df35
   ) {
      return BehaviorBuilder.create(
         arg5_maa90c404dc37befc -> arg5_maa90c404dc37befc.group(
               arg5_maa90c404dc37befc.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE),
               arg5_maa90c404dc37befc.absent(MemoryModuleType.WALK_TARGET),
               arg5_maa90c404dc37befc.present(arg0_mff23fa6b8058df35)
            )
            .apply(
               arg5_maa90c404dc37befc,
               (arg6_m9b1039d0462ea970, arg7_m9b1039d0462ea970, arg8_m9b1039d0462ea970) -> (arg9_m1116586621733e06, arg10_m1116586621733e06, arg11_m1116586621733e06) -> {
                  GlobalPos local13_1_m1116586621733e06 = arg5_maa90c404dc37befc.get(arg8_m9b1039d0462ea970);
                  Optional<Long> local14_2_m1116586621733e06 = arg5_maa90c404dc37befc.tryGet(arg6_m9b1039d0462ea970);
                  if (local13_1_m1116586621733e06.dimension() == arg9_m1116586621733e06.dimension()
                     && (
                        !local14_2_m1116586621733e06.isPresent()
                           || arg9_m1116586621733e06.getGameTime() - local14_2_m1116586621733e06.get() <= arg4_mff23fa6b8058df35
                     )) {
                     if (local13_1_m1116586621733e06.pos().distManhattan(arg10_m1116586621733e06.blockPosition()) > arg3_mff23fa6b8058df35) {
                        Vec3 local15_4_m1116586621733e06 = null;
                        int local16_5_m1116586621733e06 = 0;
                        int local17_6_m1116586621733e06 = 1000;

                        while (
                           local15_4_m1116586621733e06 == null
                              || BlockPos.containing(local15_4_m1116586621733e06).distManhattan(arg10_m1116586621733e06.blockPosition())
                                 > arg3_mff23fa6b8058df35
                        ) {
                           local15_4_m1116586621733e06 = DefaultRandomPos.getPosTowards(
                              arg10_m1116586621733e06, 15, 7, Vec3.atBottomCenterOf(local13_1_m1116586621733e06.pos()), (float) (Math.PI / 2)
                           );
                           if (++local16_5_m1116586621733e06 == 1000) {
                              arg10_m1116586621733e06.releasePoi(arg0_mff23fa6b8058df35);
                              arg8_m9b1039d0462ea970.erase();
                              arg6_m9b1039d0462ea970.set(arg11_m1116586621733e06);
                              return true;
                           }
                        }

                        arg7_m9b1039d0462ea970.set(new WalkTarget(local15_4_m1116586621733e06, arg1_mff23fa6b8058df35, arg2_mff23fa6b8058df35));
                     } else if (local13_1_m1116586621733e06.pos().distManhattan(arg10_m1116586621733e06.blockPosition()) > arg2_mff23fa6b8058df35) {
                        arg7_m9b1039d0462ea970.set(new WalkTarget(local13_1_m1116586621733e06.pos(), arg1_mff23fa6b8058df35, arg2_mff23fa6b8058df35));
                     }
                  } else {
                     arg10_m1116586621733e06.releasePoi(arg0_mff23fa6b8058df35);
                     arg8_m9b1039d0462ea970.erase();
                     arg6_m9b1039d0462ea970.set(arg11_m1116586621733e06);
                  }

                  return true;
               }
            )
      );
   }
}
