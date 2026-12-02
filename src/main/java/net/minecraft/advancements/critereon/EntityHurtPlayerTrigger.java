package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public class EntityHurtPlayerTrigger extends SimpleCriterionTrigger<EntityHurtPlayerTrigger.TriggerInstance> {
   @Override
   public Codec<EntityHurtPlayerTrigger.TriggerInstance> codec() {
      return EntityHurtPlayerTrigger.TriggerInstance.CODEC;
   }

   public void trigger(
      ServerPlayer arg0_m0687ab67fded1356,
      DamageSource arg1_m0687ab67fded1356,
      float arg2_m0687ab67fded1356,
      float arg3_m0687ab67fded1356,
      boolean arg4_m0687ab67fded1356
   ) {
      this.trigger(
         arg0_m0687ab67fded1356,
         arg5_m35abbeccae7b0fa6 -> arg5_m35abbeccae7b0fa6.matches(
            arg0_m0687ab67fded1356, arg1_m0687ab67fded1356, arg2_m0687ab67fded1356, arg3_m0687ab67fded1356, arg4_m0687ab67fded1356
         )
      );
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<DamagePredicate> damage) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<EntityHurtPlayerTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_me4b170fa639880d1 -> arg0_me4b170fa639880d1.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(EntityHurtPlayerTrigger.TriggerInstance::player),
               DamagePredicate.CODEC.optionalFieldOf("damage").forGetter(EntityHurtPlayerTrigger.TriggerInstance::damage)
            )
            .apply(arg0_me4b170fa639880d1, EntityHurtPlayerTrigger.TriggerInstance::new)
      );

      public static Criterion<EntityHurtPlayerTrigger.TriggerInstance> entityHurtPlayer(DamagePredicate arg0_m5665d588c32b628d) {
         return CriteriaTriggers.ENTITY_HURT_PLAYER
            .createCriterion(new EntityHurtPlayerTrigger.TriggerInstance(Optional.empty(), Optional.of(arg0_m5665d588c32b628d)));
      }

      public boolean matches(
         ServerPlayer arg0_m79111502d6c9c4b6,
         DamageSource arg1_m79111502d6c9c4b6,
         float arg2_m79111502d6c9c4b6,
         float arg3_m79111502d6c9c4b6,
         boolean arg4_m79111502d6c9c4b6
      ) {
         return !this.damage.isPresent()
            || this.damage
               .get()
               .matches(arg0_m79111502d6c9c4b6, arg1_m79111502d6c9c4b6, arg2_m79111502d6c9c4b6, arg3_m79111502d6c9c4b6, arg4_m79111502d6c9c4b6);
      }

      public static Criterion<EntityHurtPlayerTrigger.TriggerInstance> entityHurtPlayer(DamagePredicate.Builder arg0_mad1620511620ac1a) {
         return CriteriaTriggers.ENTITY_HURT_PLAYER
            .createCriterion(new EntityHurtPlayerTrigger.TriggerInstance(Optional.empty(), Optional.of(arg0_mad1620511620ac1a.build())));
      }

      public static Criterion<EntityHurtPlayerTrigger.TriggerInstance> entityHurtPlayer() {
         return CriteriaTriggers.ENTITY_HURT_PLAYER.createCriterion(new EntityHurtPlayerTrigger.TriggerInstance(Optional.empty(), Optional.empty()));
      }
   }
}
