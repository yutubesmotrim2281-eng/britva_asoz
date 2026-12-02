package net.minecraft.world.entity.ai.behavior;

import java.util.Collections;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InsideBrownianWalk {
   public static BehaviorControl<PathfinderMob> create(float arg0_mb0d9849f8f5118c2) {
      return BehaviorBuilder.create(
         arg1_mb2b0781b1c1f476a -> arg1_mb2b0781b1c1f476a.group(arg1_mb2b0781b1c1f476a.absent(MemoryModuleType.WALK_TARGET))
            .apply(
               arg1_mb2b0781b1c1f476a,
               arg1_m6961c7b40a7441c1 -> (arg2_m8452e750025f1832, arg3_m8452e750025f1832, arg4_m8452e750025f1832) -> {
                  if (arg2_m8452e750025f1832.canSeeSky(arg3_m8452e750025f1832.blockPosition())) {
                     return false;
                  }

                  BlockPos local6_2_m8452e750025f1832 = arg3_m8452e750025f1832.blockPosition();
                  List<BlockPos> local7_3_m8452e750025f1832 = BlockPos.betweenClosedStream(
                        local6_2_m8452e750025f1832.offset(-1, -1, -1), local6_2_m8452e750025f1832.offset(1, 1, 1)
                     )
                     .map(BlockPos::immutable)
                     .collect(Util.toMutableList());
                  Collections.shuffle(local7_3_m8452e750025f1832);
                  local7_3_m8452e750025f1832.stream()
                     .filter(arg1_m7f2e1d34f88e5b45 -> !arg2_m8452e750025f1832.canSeeSky(arg1_m7f2e1d34f88e5b45))
                     .filter(arg2_m8c0613fb7ca1e27e -> arg2_m8452e750025f1832.loadedAndEntityCanStandOn(arg2_m8c0613fb7ca1e27e, arg3_m8452e750025f1832))
                     .filter(arg2_m2bdbf84a4cd631a7 -> arg2_m8452e750025f1832.noCollision(arg3_m8452e750025f1832))
                     .findFirst()
                     .ifPresent(arg2_m8c57da6af899ce01 -> arg1_m6961c7b40a7441c1.set(new WalkTarget(arg2_m8c57da6af899ce01, arg0_mb0d9849f8f5118c2, 0)));
                  return true;
               }
            )
      );
   }
}
