package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InteractWith {
   public static <T extends LivingEntity> BehaviorControl<LivingEntity> of(
      EntityType<? extends T> arg0_m6b470b078bbe4d47,
      int arg1_m6b470b078bbe4d47,
      MemoryModuleType<T> arg2_m6b470b078bbe4d47,
      float arg3_m6b470b078bbe4d47,
      int arg4_m6b470b078bbe4d47
   ) {
      return of(
         arg0_m6b470b078bbe4d47,
         arg1_m6b470b078bbe4d47,
         arg0_m38f9f60ba80cadba -> true,
         arg0_me7d1d772720c6fc6 -> true,
         arg2_m6b470b078bbe4d47,
         arg3_m6b470b078bbe4d47,
         arg4_m6b470b078bbe4d47
      );
   }

   public static <E extends LivingEntity, T extends LivingEntity> BehaviorControl<E> of(
      EntityType<? extends T> arg0_m8ba54edc77a74c7c,
      int arg1_m8ba54edc77a74c7c,
      Predicate<E> arg2_m8ba54edc77a74c7c,
      Predicate<T> arg3_m8ba54edc77a74c7c,
      MemoryModuleType<T> arg4_m8ba54edc77a74c7c,
      float arg5_m8ba54edc77a74c7c,
      int arg6_m8ba54edc77a74c7c
   ) {
      int local7_1_m8ba54edc77a74c7c = arg1_m8ba54edc77a74c7c * arg1_m8ba54edc77a74c7c;
      Predicate<LivingEntity> local8_2_m8ba54edc77a74c7c = arg2_m3400dbe9f9adb4b7 -> arg0_m8ba54edc77a74c7c.equals(arg2_m3400dbe9f9adb4b7.getType())
         && arg3_m8ba54edc77a74c7c.test((T)arg2_m3400dbe9f9adb4b7);
      return BehaviorBuilder.create(
         arg6_m4f5d74852548fb27 -> arg6_m4f5d74852548fb27.group(
               arg6_m4f5d74852548fb27.registered(arg4_m8ba54edc77a74c7c),
               arg6_m4f5d74852548fb27.registered(MemoryModuleType.LOOK_TARGET),
               arg6_m4f5d74852548fb27.absent(MemoryModuleType.WALK_TARGET),
               arg6_m4f5d74852548fb27.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg6_m4f5d74852548fb27,
               (arg6_mc585d57446534e06, arg7_mc585d57446534e06, arg8_mc585d57446534e06, arg9_mc585d57446534e06) -> (arg10_m086b4a155393ae7f, arg11_m086b4a155393ae7f, arg12_m086b4a155393ae7f) -> {
                  NearestVisibleLivingEntities local14_1_m086b4a155393ae7f = arg6_m4f5d74852548fb27.get(arg9_mc585d57446534e06);
                  if (arg2_m8ba54edc77a74c7c.test(arg11_m086b4a155393ae7f) && local14_1_m086b4a155393ae7f.contains(local8_2_m8ba54edc77a74c7c)) {
                     Optional<LivingEntity> local15_2_m086b4a155393ae7f = local14_1_m086b4a155393ae7f.findClosest(
                        arg3_m62b24d163f40e88d -> arg3_m62b24d163f40e88d.distanceToSqr(arg11_m086b4a155393ae7f) <= local7_1_m8ba54edc77a74c7c
                           && local8_2_m8ba54edc77a74c7c.test(arg3_m62b24d163f40e88d)
                     );
                     local15_2_m086b4a155393ae7f.ifPresent(arg5_md85a95899cefc42f -> {
                        arg6_mc585d57446534e06.set((T)arg5_md85a95899cefc42f);
                        arg7_mc585d57446534e06.set(new EntityTracker(arg5_md85a95899cefc42f, true));
                        arg8_mc585d57446534e06.set(
                           new WalkTarget(new EntityTracker(arg5_md85a95899cefc42f, false), arg5_m8ba54edc77a74c7c, arg6_m8ba54edc77a74c7c)
                        );
                     });
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
