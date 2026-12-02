package net.minecraft.world.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class CopyMemoryWithExpiry {
   public static <E extends LivingEntity, T> BehaviorControl<E> create(
      Predicate<E> arg0_mc962e0d45cb3879c,
      MemoryModuleType<? extends T> arg1_mc962e0d45cb3879c,
      MemoryModuleType<T> arg2_mc962e0d45cb3879c,
      UniformInt arg3_mc962e0d45cb3879c
   ) {
      return BehaviorBuilder.create(
         arg4_me49b7b1ea66b937b -> arg4_me49b7b1ea66b937b.group(
               arg4_me49b7b1ea66b937b.present(arg1_mc962e0d45cb3879c), arg4_me49b7b1ea66b937b.absent(arg2_mc962e0d45cb3879c)
            )
            .apply(
               arg4_me49b7b1ea66b937b,
               (arg3_m5ddb31d18b380e86, arg4_m5ddb31d18b380e86) -> (arg5_mc52a678a61e50520, arg6_mc52a678a61e50520, arg7_mc52a678a61e50520) -> {
                  if (!arg0_mc962e0d45cb3879c.test(arg6_mc52a678a61e50520)) {
                     return false;
                  }

                  arg4_m5ddb31d18b380e86.setWithExpiry(
                     arg4_me49b7b1ea66b937b.get(arg3_m5ddb31d18b380e86), arg3_mc962e0d45cb3879c.sample(arg5_mc52a678a61e50520.random)
                  );
                  return true;
               }
            )
      );
   }
}
