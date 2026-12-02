package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;

public class TriggerGate {
   public static <E extends LivingEntity> OneShot<E> triggerOneShuffled(List<Pair<? extends Trigger<? super E>, Integer>> arg0_m744a182975913c67) {
      return triggerGate(arg0_m744a182975913c67, GateBehavior.OrderPolicy.SHUFFLED, GateBehavior.RunningPolicy.RUN_ONE);
   }

   public static <E extends LivingEntity> OneShot<E> triggerGate(
      List<Pair<? extends Trigger<? super E>, Integer>> arg0_mb60d47377207f9a0,
      GateBehavior.OrderPolicy arg1_mb60d47377207f9a0,
      GateBehavior.RunningPolicy arg2_mb60d47377207f9a0
   ) {
      ShufflingList<Trigger<? super E>> local3_1_mb60d47377207f9a0 = new ShufflingList<>();
      arg0_mb60d47377207f9a0.forEach(
         arg1_m9789eea43a5e1667 -> local3_1_mb60d47377207f9a0.add(arg1_m9789eea43a5e1667.getFirst(), arg1_m9789eea43a5e1667.getSecond())
      );
      return BehaviorBuilder.create(
         arg3_m7ecab65d4122f5b5 -> arg3_m7ecab65d4122f5b5.point(
            (arg3_m2d410c894d94648e, arg4_m2d410c894d94648e, arg5_m2d410c894d94648e) -> {
               if (arg1_mb60d47377207f9a0 == GateBehavior.OrderPolicy.SHUFFLED) {
                  local3_1_mb60d47377207f9a0.shuffle();
               }

               for (Trigger<? super E> local8_3_m2d410c894d94648e : local3_1_mb60d47377207f9a0) {
                  if (local8_3_m2d410c894d94648e.trigger(arg3_m2d410c894d94648e, arg4_m2d410c894d94648e, arg5_m2d410c894d94648e)
                     && arg2_mb60d47377207f9a0 == GateBehavior.RunningPolicy.RUN_ONE) {
                     break;
                  }
               }

               return true;
            }
         )
      );
   }
}
