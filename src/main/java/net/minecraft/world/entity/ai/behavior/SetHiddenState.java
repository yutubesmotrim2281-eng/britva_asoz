package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableInt;

public class SetHiddenState {
   private static final int HIDE_TIMEOUT = 300;

   public static BehaviorControl<LivingEntity> create(int arg0_m72da95b0b8e5230d, int arg1_m72da95b0b8e5230d) {
      int local2_1_m72da95b0b8e5230d = arg0_m72da95b0b8e5230d * 20;
      MutableInt local3_2_m72da95b0b8e5230d = new MutableInt(0);
      return BehaviorBuilder.create(
         arg3_mbf278bf42f11e9a3 -> arg3_mbf278bf42f11e9a3.group(
               arg3_mbf278bf42f11e9a3.present(MemoryModuleType.HIDING_PLACE), arg3_mbf278bf42f11e9a3.present(MemoryModuleType.HEARD_BELL_TIME)
            )
            .apply(
               arg3_mbf278bf42f11e9a3,
               (arg4_mca60d5f3ccd5b2b0, arg5_mca60d5f3ccd5b2b0) -> (arg6_m01c8e15e081484ae, arg7_m01c8e15e081484ae, arg8_m01c8e15e081484ae) -> {
                  long local10_1_m01c8e15e081484ae = arg3_mbf278bf42f11e9a3.<Long>get(arg5_mca60d5f3ccd5b2b0);
                  boolean local12_4_m01c8e15e081484ae = local10_1_m01c8e15e081484ae + 300L <= arg8_m01c8e15e081484ae;
                  if (local3_2_m72da95b0b8e5230d.getValue() <= local2_1_m72da95b0b8e5230d && !local12_4_m01c8e15e081484ae) {
                     BlockPos local13_5_m01c8e15e081484ae = arg3_mbf278bf42f11e9a3.get(arg4_mca60d5f3ccd5b2b0).pos();
                     if (local13_5_m01c8e15e081484ae.closerThan(arg7_m01c8e15e081484ae.blockPosition(), arg1_m72da95b0b8e5230d)) {
                        local3_2_m72da95b0b8e5230d.increment();
                     }

                     return true;
                  } else {
                     arg5_mca60d5f3ccd5b2b0.erase();
                     arg4_mca60d5f3ccd5b2b0.erase();
                     arg7_m01c8e15e081484ae.getBrain().updateActivityFromSchedule(arg6_m01c8e15e081484ae.getDayTime(), arg6_m01c8e15e081484ae.getGameTime());
                     local3_2_m72da95b0b8e5230d.setValue(0);
                     return true;
                  }
               }
            )
      );
   }
}
