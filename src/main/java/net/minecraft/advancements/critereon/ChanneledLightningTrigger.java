package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class ChanneledLightningTrigger extends SimpleCriterionTrigger<ChanneledLightningTrigger.TriggerInstance> {
   public void trigger(ServerPlayer var1, Collection<? extends Entity> var2) {
      java.util.List<LootContext> var3 = var2.stream()
         .map(var1x -> EntityPredicate.createContext(var1, var1x))
         .collect(java.util.stream.Collectors.toList());
      this.trigger(var1, var1x -> var1x.matches(var3));
   }

   @Override
   public Codec<ChanneledLightningTrigger.TriggerInstance> codec() {
      return ChanneledLightningTrigger.TriggerInstance.CODEC;
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, List<ContextAwarePredicate> victims) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<ChanneledLightningTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m6542fdd0e3f928a5 -> arg0_m6542fdd0e3f928a5.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(ChanneledLightningTrigger.TriggerInstance::player),
               EntityPredicate.ADVANCEMENT_CODEC.listOf().optionalFieldOf("victims", List.of()).forGetter(ChanneledLightningTrigger.TriggerInstance::victims)
            )
            .apply(arg0_m6542fdd0e3f928a5, ChanneledLightningTrigger.TriggerInstance::new)
      );

      public static Criterion<ChanneledLightningTrigger.TriggerInstance> channeledLightning(EntityPredicate.Builder... arg0_m686e23b179d69c5a) {
         return CriteriaTriggers.CHANNELED_LIGHTNING
            .createCriterion(new ChanneledLightningTrigger.TriggerInstance(Optional.empty(), EntityPredicate.wrap(arg0_m686e23b179d69c5a)));
      }

      @Override
      public void validate(CriterionValidator arg0_ma1ee17bce52e8c88) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_ma1ee17bce52e8c88);
         arg0_ma1ee17bce52e8c88.validateEntities(this.victims, ".victims");
      }

      public boolean matches(Collection<? extends LootContext> arg0_ma9b619288e0a1678) {
         for (ContextAwarePredicate local3_2_ma9b619288e0a1678 : this.victims) {
            boolean local4_3_ma9b619288e0a1678 = false;

            for (LootContext local6_5_ma9b619288e0a1678 : arg0_ma9b619288e0a1678) {
               if (local3_2_ma9b619288e0a1678.matches(local6_5_ma9b619288e0a1678)) {
                  local4_3_ma9b619288e0a1678 = true;
                  break;
               }
            }

            if (!local4_3_ma9b619288e0a1678) {
               return false;
            }
         }

         return true;
      }
   }
}
