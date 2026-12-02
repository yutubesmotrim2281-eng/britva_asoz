package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableLong;

public class StrollAroundPoi {
   private static final int MIN_TIME_BETWEEN_STROLLS = 180;
   private static final int STROLL_MAX_XZ_DIST = 8;
   private static final int STROLL_MAX_Y_DIST = 6;

   public static OneShot<PathfinderMob> create(MemoryModuleType<GlobalPos> arg0_me8af11cc69281521, float arg1_me8af11cc69281521, int arg2_me8af11cc69281521) {
      MutableLong local3_1_me8af11cc69281521 = new MutableLong(0L);
      return BehaviorBuilder.create(
         arg4_m884570eb880a0970 -> arg4_m884570eb880a0970.group(
               arg4_m884570eb880a0970.registered(MemoryModuleType.WALK_TARGET), arg4_m884570eb880a0970.present(arg0_me8af11cc69281521)
            )
            .apply(
               arg4_m884570eb880a0970,
               (arg4_mb28cba4eaabe1db1, arg5_mb28cba4eaabe1db1) -> (arg6_m9dd6c439da76dd2e, arg7_m9dd6c439da76dd2e, arg8_m9dd6c439da76dd2e) -> {
                  GlobalPos local10_1_m9dd6c439da76dd2e = arg4_m884570eb880a0970.get(arg5_mb28cba4eaabe1db1);
                  if (arg6_m9dd6c439da76dd2e.dimension() != local10_1_m9dd6c439da76dd2e.dimension()
                     || !local10_1_m9dd6c439da76dd2e.pos().closerToCenterThan(arg7_m9dd6c439da76dd2e.position(), arg2_me8af11cc69281521)) {
                     return false;
                  }

                  if (arg8_m9dd6c439da76dd2e <= local3_1_me8af11cc69281521.getValue()) {
                     return true;
                  }

                  Optional<Vec3> local11_5_m9dd6c439da76dd2e = Optional.ofNullable(LandRandomPos.getPos(arg7_m9dd6c439da76dd2e, 8, 6));
                  arg4_mb28cba4eaabe1db1.setOrErase(
                     local11_5_m9dd6c439da76dd2e.map(arg1_m950da5e37463839a -> new WalkTarget(arg1_m950da5e37463839a, arg1_me8af11cc69281521, 1))
                  );
                  local3_1_me8af11cc69281521.setValue(arg8_m9dd6c439da76dd2e + 180L);
                  return true;
               }
            )
      );
   }
}
