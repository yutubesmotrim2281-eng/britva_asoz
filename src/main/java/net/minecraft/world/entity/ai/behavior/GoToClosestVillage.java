package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class GoToClosestVillage {
   public static BehaviorControl<Villager> create(float arg0_m5ea2758e115bc3e5, int arg1_m5ea2758e115bc3e5) {
      return BehaviorBuilder.create(
         arg2_m32febed4e7cf8d26 -> arg2_m32febed4e7cf8d26.group(arg2_m32febed4e7cf8d26.absent(MemoryModuleType.WALK_TARGET))
            .apply(
               arg2_m32febed4e7cf8d26,
               arg2_me27ce0bafc9e2517 -> (arg3_m376ee1752bbc1b6c, arg4_m376ee1752bbc1b6c, arg5_m376ee1752bbc1b6c) -> {
                  if (arg3_m376ee1752bbc1b6c.isVillage(arg4_m376ee1752bbc1b6c.blockPosition())) {
                     return false;
                  }

                  PoiManager local7_2_m376ee1752bbc1b6c = arg3_m376ee1752bbc1b6c.getPoiManager();
                  int local8_3_m376ee1752bbc1b6c = local7_2_m376ee1752bbc1b6c.sectionsToVillage(SectionPos.of(arg4_m376ee1752bbc1b6c.blockPosition()));
                  Vec3 local9_4_m376ee1752bbc1b6c = null;

                  for (int local10_5_m376ee1752bbc1b6c = 0; local10_5_m376ee1752bbc1b6c < 5; local10_5_m376ee1752bbc1b6c++) {
                     Vec3 local11_6_m376ee1752bbc1b6c = LandRandomPos.getPos(
                        arg4_m376ee1752bbc1b6c,
                        15,
                        7,
                        arg1_m87257aca50cf6ab1 -> -local7_2_m376ee1752bbc1b6c.sectionsToVillage(SectionPos.of(arg1_m87257aca50cf6ab1))
                     );
                     if (local11_6_m376ee1752bbc1b6c != null) {
                        int local12_7_m376ee1752bbc1b6c = local7_2_m376ee1752bbc1b6c.sectionsToVillage(
                           SectionPos.of(BlockPos.containing(local11_6_m376ee1752bbc1b6c))
                        );
                        if (local12_7_m376ee1752bbc1b6c < local8_3_m376ee1752bbc1b6c) {
                           local9_4_m376ee1752bbc1b6c = local11_6_m376ee1752bbc1b6c;
                           break;
                        }

                        if (local12_7_m376ee1752bbc1b6c == local8_3_m376ee1752bbc1b6c) {
                           local9_4_m376ee1752bbc1b6c = local11_6_m376ee1752bbc1b6c;
                        }
                     }
                  }

                  if (local9_4_m376ee1752bbc1b6c != null) {
                     arg2_me27ce0bafc9e2517.set(new WalkTarget(local9_4_m376ee1752bbc1b6c, arg0_m5ea2758e115bc3e5, arg1_m5ea2758e115bc3e5));
                  }

                  return true;
               }
            )
      );
   }
}
