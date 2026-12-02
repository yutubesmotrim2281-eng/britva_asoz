package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

@Deprecated
public class SetEntityLookTargetSometimes {
   public static BehaviorControl<LivingEntity> create(float arg0_md4f4a38b882722a8, UniformInt arg1_md4f4a38b882722a8) {
      return create(arg0_md4f4a38b882722a8, arg1_md4f4a38b882722a8, arg0_m4630e119f4103722 -> true);
   }

   private static BehaviorControl<LivingEntity> create(
      float arg0_mebc8f412e229461e, UniformInt arg1_mebc8f412e229461e, Predicate<LivingEntity> arg2_mebc8f412e229461e
   ) {
      float local3_1_mebc8f412e229461e = arg0_mebc8f412e229461e * arg0_mebc8f412e229461e;
      SetEntityLookTargetSometimes.Ticker local4_2_mebc8f412e229461e = new SetEntityLookTargetSometimes.Ticker(arg1_mebc8f412e229461e);
      return BehaviorBuilder.create(
         arg3_m9dc3f44f8c6edf75 -> arg3_m9dc3f44f8c6edf75.group(
               arg3_m9dc3f44f8c6edf75.absent(MemoryModuleType.LOOK_TARGET), arg3_m9dc3f44f8c6edf75.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            )
            .apply(
               arg3_m9dc3f44f8c6edf75,
               (arg4_m4245c9778599a1fd, arg5_m4245c9778599a1fd) -> (arg6_mdab9be58561167b3, arg7_mdab9be58561167b3, arg8_mdab9be58561167b3) -> {
                  Optional<LivingEntity> local10_1_mdab9be58561167b3 = arg3_m9dc3f44f8c6edf75.<NearestVisibleLivingEntities>get(arg5_m4245c9778599a1fd)
                     .findClosest(
                        arg2_mebc8f412e229461e.and(
                           arg2_m0bf7aa45d32ceb56 -> arg2_m0bf7aa45d32ceb56.distanceToSqr(arg7_mdab9be58561167b3) <= local3_1_mebc8f412e229461e
                        )
                     );
                  if (local10_1_mdab9be58561167b3.isEmpty()) {
                     return false;
                  }

                  if (!local4_2_mebc8f412e229461e.tickDownAndCheck(arg6_mdab9be58561167b3.random)) {
                     return false;
                  }

                  arg4_m4245c9778599a1fd.set(new EntityTracker(local10_1_mdab9be58561167b3.get(), true));
                  return true;
               }
            )
      );
   }

   public static BehaviorControl<LivingEntity> create(EntityType<?> arg0_m9c31971dbe9fc620, float arg1_m9c31971dbe9fc620, UniformInt arg2_m9c31971dbe9fc620) {
      return create(arg1_m9c31971dbe9fc620, arg2_m9c31971dbe9fc620, arg1_m34ae1c19da839129 -> arg0_m9c31971dbe9fc620.equals(arg1_m34ae1c19da839129.getType()));
   }

   public static final class Ticker {
      private final UniformInt interval;
      private int ticksUntilNextStart;

      public Ticker(UniformInt var1) {
         if (var1.getMinValue() <= 1) {
            throw new IllegalArgumentException();
         }

         this.interval = var1;
      }

      public boolean tickDownAndCheck(RandomSource var1) {
         if (this.ticksUntilNextStart == 0) {
            this.ticksUntilNextStart = this.interval.sample(var1) - 1;
            return false;
         } else {
            return --this.ticksUntilNextStart == 0;
         }
      }
   }
}
