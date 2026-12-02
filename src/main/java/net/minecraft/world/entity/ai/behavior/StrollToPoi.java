package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.apache.commons.lang3.mutable.MutableLong;

public class StrollToPoi {
   public static BehaviorControl<PathfinderMob> create(
      MemoryModuleType<GlobalPos> arg0_m410715a337c786d9, float arg1_m410715a337c786d9, int arg2_m410715a337c786d9, int arg3_m410715a337c786d9
   ) {
      MutableLong local4_1_m410715a337c786d9 = new MutableLong(0L);
      return BehaviorBuilder.create(
         arg5_m6667ce24f5dd2193 -> arg5_m6667ce24f5dd2193.group(
               arg5_m6667ce24f5dd2193.registered(MemoryModuleType.WALK_TARGET), arg5_m6667ce24f5dd2193.present(arg0_m410715a337c786d9)
            )
            .apply(
               arg5_m6667ce24f5dd2193,
               (arg5_mb5aafbcc3838c85f, arg6_mb5aafbcc3838c85f) -> (arg7_mb1d0ccb2f9bb51c0, arg8_mb1d0ccb2f9bb51c0, arg9_mb1d0ccb2f9bb51c0) -> {
                  GlobalPos local11_1_mb1d0ccb2f9bb51c0 = arg5_m6667ce24f5dd2193.get(arg6_mb5aafbcc3838c85f);
                  if (arg7_mb1d0ccb2f9bb51c0.dimension() != local11_1_mb1d0ccb2f9bb51c0.dimension()
                     || !local11_1_mb1d0ccb2f9bb51c0.pos().closerToCenterThan(arg8_mb1d0ccb2f9bb51c0.position(), arg3_m410715a337c786d9)) {
                     return false;
                  }

                  if (arg9_mb1d0ccb2f9bb51c0 <= local4_1_m410715a337c786d9.getValue()) {
                     return true;
                  }

                  arg5_mb5aafbcc3838c85f.set(new WalkTarget(local11_1_mb1d0ccb2f9bb51c0.pos(), arg1_m410715a337c786d9, arg2_m410715a337c786d9));
                  local4_1_m410715a337c786d9.setValue(arg9_mb1d0ccb2f9bb51c0 + 80L);
                  return true;
               }
            )
      );
   }
}
