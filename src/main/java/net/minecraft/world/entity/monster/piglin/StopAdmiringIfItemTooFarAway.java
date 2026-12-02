package net.minecraft.world.entity.monster.piglin;

import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;

public class StopAdmiringIfItemTooFarAway<E extends Piglin> {
   public static BehaviorControl<LivingEntity> create(int arg0_ma7f35991dc4f1518) {
      return BehaviorBuilder.create(
         arg1_me82d74170572a300 -> arg1_me82d74170572a300.group(
               arg1_me82d74170572a300.present(MemoryModuleType.ADMIRING_ITEM), arg1_me82d74170572a300.registered(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM)
            )
            .apply(
               arg1_me82d74170572a300,
               (arg2_ma716a05b35b434bf, arg3_ma716a05b35b434bf) -> (arg4_m01efed9463beed2d, arg5_m01efed9463beed2d, arg6_m01efed9463beed2d) -> {
                  if (!arg5_m01efed9463beed2d.getOffhandItem().isEmpty()) {
                     return false;
                  }

                  Optional<ItemEntity> local8_2_m01efed9463beed2d = arg1_me82d74170572a300.tryGet(arg3_ma716a05b35b434bf);
                  if (local8_2_m01efed9463beed2d.isPresent() && local8_2_m01efed9463beed2d.get().closerThan(arg5_m01efed9463beed2d, arg0_ma7f35991dc4f1518)) {
                     return false;
                  }

                  arg2_ma716a05b35b434bf.erase();
                  return true;
               }
            )
      );
   }
}
