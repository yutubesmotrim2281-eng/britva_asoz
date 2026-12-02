package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class PlayerHurtEntityTrigger extends SimpleCriterionTrigger<PlayerHurtEntityTrigger.TriggerInstance> {
   @Override
   public Codec<PlayerHurtEntityTrigger.TriggerInstance> codec() {
      return PlayerHurtEntityTrigger.TriggerInstance.CODEC;
   }

   public void trigger(
      ServerPlayer arg0_m8f70ec425d744ed9,
      Entity arg1_m8f70ec425d744ed9,
      DamageSource arg2_m8f70ec425d744ed9,
      float arg3_m8f70ec425d744ed9,
      float arg4_m8f70ec425d744ed9,
      boolean arg5_m8f70ec425d744ed9
   ) {
      LootContext local7_1_m8f70ec425d744ed9 = EntityPredicate.createContext(arg0_m8f70ec425d744ed9, arg1_m8f70ec425d744ed9);
      this.trigger(
         arg0_m8f70ec425d744ed9,
         arg6_m868742b7b01b0319 -> arg6_m868742b7b01b0319.matches(
            arg0_m8f70ec425d744ed9, local7_1_m8f70ec425d744ed9, arg2_m8f70ec425d744ed9, arg3_m8f70ec425d744ed9, arg4_m8f70ec425d744ed9, arg5_m8f70ec425d744ed9
         )
      );
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<DamagePredicate> damage, Optional<ContextAwarePredicate> entity)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<PlayerHurtEntityTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m9607f0110fda612f -> arg0_m9607f0110fda612f.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(PlayerHurtEntityTrigger.TriggerInstance::player),
               DamagePredicate.CODEC.optionalFieldOf("damage").forGetter(PlayerHurtEntityTrigger.TriggerInstance::damage),
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("entity").forGetter(PlayerHurtEntityTrigger.TriggerInstance::entity)
            )
            .apply(arg0_m9607f0110fda612f, PlayerHurtEntityTrigger.TriggerInstance::new)
      );

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntity(
         Optional<DamagePredicate> arg0_m6e325642db609d8e, Optional<EntityPredicate> arg1_m6e325642db609d8e
      ) {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(
               new PlayerHurtEntityTrigger.TriggerInstance(Optional.empty(), arg0_m6e325642db609d8e, EntityPredicate.wrap(arg1_m6e325642db609d8e))
            );
      }

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntity(Optional<EntityPredicate> arg0_m09932e7eb8dde0ac) {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(new PlayerHurtEntityTrigger.TriggerInstance(Optional.empty(), Optional.empty(), EntityPredicate.wrap(arg0_m09932e7eb8dde0ac)));
      }

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntity(
         DamagePredicate.Builder arg0_mfd5f74b78cf70a6b, Optional<EntityPredicate> arg1_mfd5f74b78cf70a6b
      ) {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(
               new PlayerHurtEntityTrigger.TriggerInstance(
                  Optional.empty(), Optional.of(arg0_mfd5f74b78cf70a6b.build()), EntityPredicate.wrap(arg1_mfd5f74b78cf70a6b)
               )
            );
      }

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntityWithDamage(Optional<DamagePredicate> arg0_m1d8c0dae9d631339) {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(new PlayerHurtEntityTrigger.TriggerInstance(Optional.empty(), arg0_m1d8c0dae9d631339, Optional.empty()));
      }

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntity() {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(new PlayerHurtEntityTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
      }

      @Override
      public void validate(CriterionValidator arg0_m98c71f5cf9ee6188) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_m98c71f5cf9ee6188);
         arg0_m98c71f5cf9ee6188.validateEntity(this.entity, ".entity");
      }

      public boolean matches(
         ServerPlayer arg0_mca1db873e6d03adf,
         LootContext arg1_mca1db873e6d03adf,
         DamageSource arg2_mca1db873e6d03adf,
         float arg3_mca1db873e6d03adf,
         float arg4_mca1db873e6d03adf,
         boolean arg5_mca1db873e6d03adf
      ) {
         return this.damage.isPresent()
               && !this.damage
                  .get()
                  .matches(arg0_mca1db873e6d03adf, arg2_mca1db873e6d03adf, arg3_mca1db873e6d03adf, arg4_mca1db873e6d03adf, arg5_mca1db873e6d03adf)
            ? false
            : !this.entity.isPresent() || this.entity.get().matches(arg1_mca1db873e6d03adf);
      }

      public static Criterion<PlayerHurtEntityTrigger.TriggerInstance> playerHurtEntityWithDamage(DamagePredicate.Builder arg0_mcfcb21d6557e81eb) {
         return CriteriaTriggers.PLAYER_HURT_ENTITY
            .createCriterion(new PlayerHurtEntityTrigger.TriggerInstance(Optional.empty(), Optional.of(arg0_mcfcb21d6557e81eb.build()), Optional.empty()));
      }
   }
}
