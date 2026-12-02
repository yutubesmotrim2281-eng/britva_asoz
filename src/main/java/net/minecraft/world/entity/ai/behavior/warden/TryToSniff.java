package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.util.Unit;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class TryToSniff {
   private static final IntProvider SNIFF_COOLDOWN = UniformInt.of(100, 200);

   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_ma9232a23d5f063ab -> arg0_ma9232a23d5f063ab.group(
               arg0_ma9232a23d5f063ab.registered(MemoryModuleType.IS_SNIFFING),
               arg0_ma9232a23d5f063ab.registered(MemoryModuleType.WALK_TARGET),
               arg0_ma9232a23d5f063ab.absent(MemoryModuleType.SNIFF_COOLDOWN),
               arg0_ma9232a23d5f063ab.present(MemoryModuleType.NEAREST_ATTACKABLE),
               arg0_ma9232a23d5f063ab.absent(MemoryModuleType.DISTURBANCE_LOCATION)
            )
            .apply(
               arg0_ma9232a23d5f063ab,
               (arg0_md77fce1ae598596c, arg1_md77fce1ae598596c, arg2_md77fce1ae598596c, arg3_md77fce1ae598596c, arg4_md77fce1ae598596c) -> (arg3_mce8ab26adc278038, arg4_mce8ab26adc278038, arg5_mce8ab26adc278038) -> {
                  arg0_md77fce1ae598596c.set(Unit.INSTANCE);
                  arg2_md77fce1ae598596c.setWithExpiry(Unit.INSTANCE, SNIFF_COOLDOWN.sample(arg3_mce8ab26adc278038.getRandom()));
                  arg1_md77fce1ae598596c.erase();
                  arg4_mce8ab26adc278038.setPose(Pose.SNIFFING);
                  return true;
               }
            )
      );
   }
}
