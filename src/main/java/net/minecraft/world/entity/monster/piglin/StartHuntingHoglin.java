package net.minecraft.world.entity.monster.piglin;

import java.util.List;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

public class StartHuntingHoglin {
   private static boolean hasHuntedRecently(AbstractPiglin arg0_m974ecdaab0fadda4) {
      return arg0_m974ecdaab0fadda4.getBrain().hasMemoryValue(MemoryModuleType.HUNTED_RECENTLY);
   }

   public static OneShot<Piglin> create() {
      return BehaviorBuilder.create(
         arg0_m4160b7018cc318ba -> arg0_m4160b7018cc318ba.group(
               arg0_m4160b7018cc318ba.present(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN),
               arg0_m4160b7018cc318ba.absent(MemoryModuleType.ANGRY_AT),
               arg0_m4160b7018cc318ba.absent(MemoryModuleType.HUNTED_RECENTLY),
               arg0_m4160b7018cc318ba.registered(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS)
            )
            .apply(
               arg0_m4160b7018cc318ba,
               (arg1_mf6bc93b4aa790b4f, arg2_mf6bc93b4aa790b4f, arg3_mf6bc93b4aa790b4f, arg4_mf6bc93b4aa790b4f) -> (arg3_mb8cc5a9da94c3051, arg4_mb8cc5a9da94c3051, arg5_mb8cc5a9da94c3051) -> {
                  if (!arg4_mb8cc5a9da94c3051.isBaby()
                     && !arg0_m4160b7018cc318ba.<List<AbstractPiglin>>tryGet(arg4_mf6bc93b4aa790b4f)
                        .map(arg0_m673b03c99e0baab6 -> arg0_m673b03c99e0baab6.stream().anyMatch(StartHuntingHoglin::hasHuntedRecently))
                        .isPresent()) {
                     Hoglin local7_1_mb8cc5a9da94c3051 = arg0_m4160b7018cc318ba.get(arg1_mf6bc93b4aa790b4f);
                     PiglinAi.setAngerTarget(arg3_mb8cc5a9da94c3051, arg4_mb8cc5a9da94c3051, local7_1_mb8cc5a9da94c3051);
                     PiglinAi.dontKillAnyMoreHoglinsForAWhile(arg4_mb8cc5a9da94c3051);
                     PiglinAi.broadcastAngerTarget(arg3_mb8cc5a9da94c3051, arg4_mb8cc5a9da94c3051, local7_1_mb8cc5a9da94c3051);
                     arg0_m4160b7018cc318ba.<List<AbstractPiglin>>tryGet(arg4_mf6bc93b4aa790b4f)
                        .ifPresent(arg0_mb6a8aef35eac01e0 -> arg0_mb6a8aef35eac01e0.forEach(PiglinAi::dontKillAnyMoreHoglinsForAWhile));
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
