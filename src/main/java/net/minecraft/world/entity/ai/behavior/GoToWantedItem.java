package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.kinds.K1;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.item.ItemEntity;

public class GoToWantedItem {
   public static <E extends LivingEntity> BehaviorControl<E> create(
      Predicate<E> arg0_m8dec7482a3e8d177, float arg1_m8dec7482a3e8d177, boolean arg2_m8dec7482a3e8d177, int arg3_m8dec7482a3e8d177
   ) {
      return BehaviorBuilder.create(
         arg4_mafd5e0b01914d606 -> {
            BehaviorBuilder<E, ? extends MemoryAccessor<? extends K1, WalkTarget>> local5_3_mafd5e0b01914d606 = arg2_m8dec7482a3e8d177
               ? arg4_mafd5e0b01914d606.registered(MemoryModuleType.WALK_TARGET)
               : arg4_mafd5e0b01914d606.absent(MemoryModuleType.WALK_TARGET);
            return arg4_mafd5e0b01914d606.group(
                  arg4_mafd5e0b01914d606.registered(MemoryModuleType.LOOK_TARGET),
                  local5_3_mafd5e0b01914d606,
                  arg4_mafd5e0b01914d606.present(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM),
                  arg4_mafd5e0b01914d606.registered(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS)
               )
               .apply(
                  arg4_mafd5e0b01914d606,
                  (arg4_mab289a031d4e3677, arg5_mab289a031d4e3677, arg6_mab289a031d4e3677, arg7_mab289a031d4e3677) -> (arg8_m9366e3399b025686, arg9_m9366e3399b025686, arg10_m9366e3399b025686) -> {
                     ItemEntity local12_1_m9366e3399b025686 = arg4_mafd5e0b01914d606.get(arg6_mab289a031d4e3677);
                     if (arg4_mafd5e0b01914d606.tryGet(arg7_mab289a031d4e3677).isEmpty()
                        && arg0_m8dec7482a3e8d177.test(arg9_m9366e3399b025686)
                        && local12_1_m9366e3399b025686.closerThan(arg9_m9366e3399b025686, arg3_m8dec7482a3e8d177)
                        && arg9_m9366e3399b025686.level().getWorldBorder().isWithinBounds(local12_1_m9366e3399b025686.blockPosition())
                        && arg9_m9366e3399b025686.canPickUpLoot()) {
                        WalkTarget local13_2_m9366e3399b025686 = new WalkTarget(
                           new EntityTracker(local12_1_m9366e3399b025686, false), arg1_m8dec7482a3e8d177, 0
                        );
                        arg4_mab289a031d4e3677.set(new EntityTracker(local12_1_m9366e3399b025686, true));
                        arg5_mab289a031d4e3677.set(local13_2_m9366e3399b025686);
                        return true;
                     } else {
                        return false;
                     }
                  }
               );
         }
      );
   }

   public static BehaviorControl<LivingEntity> create(float arg0_mce1affb29ba36071, boolean arg1_mce1affb29ba36071, int arg2_mce1affb29ba36071) {
      return create(arg0_m12a15d4080c07c88 -> true, arg0_mce1affb29ba36071, arg1_mce1affb29ba36071, arg2_mce1affb29ba36071);
   }
}
