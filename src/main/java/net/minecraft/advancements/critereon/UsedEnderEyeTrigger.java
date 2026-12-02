package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public class UsedEnderEyeTrigger extends SimpleCriterionTrigger<UsedEnderEyeTrigger.TriggerInstance> {
   public void trigger(ServerPlayer arg0_m74bb74110021a49b, BlockPos arg1_m74bb74110021a49b) {
      double local3_1_m74bb74110021a49b = arg0_m74bb74110021a49b.getX() - arg1_m74bb74110021a49b.getX();
      double local5_2_m74bb74110021a49b = arg0_m74bb74110021a49b.getZ() - arg1_m74bb74110021a49b.getZ();
      double local7_3_m74bb74110021a49b = local3_1_m74bb74110021a49b * local3_1_m74bb74110021a49b + local5_2_m74bb74110021a49b * local5_2_m74bb74110021a49b;
      this.trigger(arg0_m74bb74110021a49b, arg1_m8d85f88acab74db6 -> arg1_m8d85f88acab74db6.matches(local7_3_m74bb74110021a49b));
   }

   @Override
   public Codec<UsedEnderEyeTrigger.TriggerInstance> codec() {
      return UsedEnderEyeTrigger.TriggerInstance.CODEC;
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles distance) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<UsedEnderEyeTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m7c842b1cd52d00e1 -> arg0_m7c842b1cd52d00e1.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(UsedEnderEyeTrigger.TriggerInstance::player),
               MinMaxBounds.Doubles.CODEC.optionalFieldOf("distance", MinMaxBounds.Doubles.ANY).forGetter(UsedEnderEyeTrigger.TriggerInstance::distance)
            )
            .apply(arg0_m7c842b1cd52d00e1, UsedEnderEyeTrigger.TriggerInstance::new)
      );

      public boolean matches(double arg0_me73e6bb34b269ffe) {
         return this.distance.matchesSqr(arg0_me73e6bb34b269ffe);
      }
   }
}
