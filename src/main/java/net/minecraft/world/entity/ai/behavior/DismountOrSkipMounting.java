package net.minecraft.world.entity.ai.behavior;

import java.util.function.BiPredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class DismountOrSkipMounting {
   public static <E extends LivingEntity> BehaviorControl<E> create(int arg0_m4e3a6c764149a3d3, BiPredicate<E, Entity> arg1_m4e3a6c764149a3d3) {
      return BehaviorBuilder.create(
         arg2_mddd01534b48d5f3f -> arg2_mddd01534b48d5f3f.group(arg2_mddd01534b48d5f3f.registered(MemoryModuleType.RIDE_TARGET))
            .apply(
               arg2_mddd01534b48d5f3f,
               arg3_maba8101b3b65b97e -> (arg4_mc0108cc419ebb344, arg5_mc0108cc419ebb344, arg6_mc0108cc419ebb344) -> {
                  Entity local8_1_mc0108cc419ebb344 = arg5_mc0108cc419ebb344.getVehicle();
                  Entity local9_2_mc0108cc419ebb344 = arg2_mddd01534b48d5f3f.<Entity>tryGet(arg3_maba8101b3b65b97e).orElse(null);
                  if (local8_1_mc0108cc419ebb344 == null && local9_2_mc0108cc419ebb344 == null) {
                     return false;
                  }

                  Entity local10_6_mc0108cc419ebb344 = local8_1_mc0108cc419ebb344 == null ? local9_2_mc0108cc419ebb344 : local8_1_mc0108cc419ebb344;
                  if (isVehicleValid(arg5_mc0108cc419ebb344, local10_6_mc0108cc419ebb344, arg0_m4e3a6c764149a3d3)
                     && !arg1_m4e3a6c764149a3d3.test(arg5_mc0108cc419ebb344, local10_6_mc0108cc419ebb344)) {
                     return false;
                  }

                  arg5_mc0108cc419ebb344.stopRiding();
                  arg3_maba8101b3b65b97e.erase();
                  return true;
               }
            )
      );
   }

   private static boolean isVehicleValid(LivingEntity arg0_m754e68776f552c17, Entity arg1_m754e68776f552c17, int arg2_m754e68776f552c17) {
      return arg1_m754e68776f552c17.isAlive()
         && arg1_m754e68776f552c17.closerThan(arg0_m754e68776f552c17, arg2_m754e68776f552c17)
         && arg1_m754e68776f552c17.level() == arg0_m754e68776f552c17.level();
   }
}
