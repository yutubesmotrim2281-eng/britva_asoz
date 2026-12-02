package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class LevitationTrigger extends SimpleCriterionTrigger<LevitationTrigger.TriggerInstance> {
   @Override
   public Codec<LevitationTrigger.TriggerInstance> codec() {
      return LevitationTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer arg0_m284c390073fe8588, Vec3 arg1_m284c390073fe8588, int arg2_m284c390073fe8588) {
      this.trigger(
         arg0_m284c390073fe8588,
         arg3_me3550bc24bbc2fef -> arg3_me3550bc24bbc2fef.matches(arg0_m284c390073fe8588, arg1_m284c390073fe8588, arg2_m284c390073fe8588)
      );
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<DistancePredicate> distance, MinMaxBounds.Ints duration)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<LevitationTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m4457b7b073d4a1c7 -> arg0_m4457b7b073d4a1c7.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(LevitationTrigger.TriggerInstance::player),
               DistancePredicate.CODEC.optionalFieldOf("distance").forGetter(LevitationTrigger.TriggerInstance::distance),
               MinMaxBounds.Ints.CODEC.optionalFieldOf("duration", MinMaxBounds.Ints.ANY).forGetter(LevitationTrigger.TriggerInstance::duration)
            )
            .apply(arg0_m4457b7b073d4a1c7, LevitationTrigger.TriggerInstance::new)
      );

      public static Criterion<LevitationTrigger.TriggerInstance> levitated(DistancePredicate arg0_mf6a1fec29b39ea8b) {
         return CriteriaTriggers.LEVITATION
            .createCriterion(new LevitationTrigger.TriggerInstance(Optional.empty(), Optional.of(arg0_mf6a1fec29b39ea8b), MinMaxBounds.Ints.ANY));
      }

      public boolean matches(ServerPlayer arg0_m25e69861588b1d60, Vec3 arg1_m25e69861588b1d60, int arg2_m25e69861588b1d60) {
         return this.distance.isPresent()
               && !this.distance
                  .get()
                  .matches(
                     arg1_m25e69861588b1d60.x,
                     arg1_m25e69861588b1d60.y,
                     arg1_m25e69861588b1d60.z,
                     arg0_m25e69861588b1d60.getX(),
                     arg0_m25e69861588b1d60.getY(),
                     arg0_m25e69861588b1d60.getZ()
                  )
            ? false
            : this.duration.matches(arg2_m25e69861588b1d60);
      }
   }
}
