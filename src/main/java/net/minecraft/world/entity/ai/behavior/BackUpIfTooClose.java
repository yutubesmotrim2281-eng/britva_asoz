package net.minecraft.world.entity.ai.behavior;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class BackUpIfTooClose {
   public static OneShot<Mob> create(int arg0_mae2068f61310ee23, float arg1_mae2068f61310ee23) {
      return BehaviorBuilder.create(
         arg2_mea7b8206e588fbfc -> arg2_mea7b8206e588fbfc.group(
               arg2_mea7b8206e588fbfc.absent(MemoryModuleType.WALK_TARGET),
               arg2_mea7b8206e588fbfc.registered(MemoryModuleType.LOOK_TARGET),
               arg2_mea7b8206e588fbfc.present(MemoryModuleType.ATTACK_TARGET),
               arg2_mea7b8206e588fbfc.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg2_mea7b8206e588fbfc,
               (arg3_ma8a946aa9b1e16fb, arg4_ma8a946aa9b1e16fb, arg5_ma8a946aa9b1e16fb, arg6_ma8a946aa9b1e16fb) -> (arg6_mb88b1eff14c774d8, arg7_mb88b1eff14c774d8, arg8_mb88b1eff14c774d8) -> {
                  LivingEntity local10_1_mb88b1eff14c774d8 = arg2_mea7b8206e588fbfc.get(arg5_ma8a946aa9b1e16fb);
                  if (local10_1_mb88b1eff14c774d8.closerThan(arg7_mb88b1eff14c774d8, arg0_mae2068f61310ee23)
                     && arg2_mea7b8206e588fbfc.<NearestVisibleLivingEntities>get(arg6_ma8a946aa9b1e16fb).contains(local10_1_mb88b1eff14c774d8)) {
                     arg4_ma8a946aa9b1e16fb.set(new EntityTracker(local10_1_mb88b1eff14c774d8, true));
                     arg7_mb88b1eff14c774d8.getMoveControl().strafe(-arg1_mae2068f61310ee23, 0.0F);
                     arg7_mb88b1eff14c774d8.setYRot(Mth.rotateIfNecessary(arg7_mb88b1eff14c774d8.getYRot(), arg7_mb88b1eff14c774d8.yHeadRot, 0.0F));
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
