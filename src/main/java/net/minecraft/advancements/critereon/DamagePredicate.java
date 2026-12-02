package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public record DamagePredicate(
   MinMaxBounds.Doubles dealtDamage,
   MinMaxBounds.Doubles takenDamage,
   Optional<EntityPredicate> sourceEntity,
   Optional<Boolean> blocked,
   Optional<DamageSourcePredicate> type
) {
   public static final Codec<DamagePredicate> CODEC = RecordCodecBuilder.create(
      arg0_m9d117bfba3acf015 -> arg0_m9d117bfba3acf015.group(
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("dealt", MinMaxBounds.Doubles.ANY).forGetter(DamagePredicate::dealtDamage),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("taken", MinMaxBounds.Doubles.ANY).forGetter(DamagePredicate::takenDamage),
            EntityPredicate.CODEC.optionalFieldOf("source_entity").forGetter(DamagePredicate::sourceEntity),
            Codec.BOOL.optionalFieldOf("blocked").forGetter(DamagePredicate::blocked),
            DamageSourcePredicate.CODEC.optionalFieldOf("type").forGetter(DamagePredicate::type)
         )
         .apply(arg0_m9d117bfba3acf015, DamagePredicate::new)
   );

   public boolean matches(
      ServerPlayer arg0_m69faf0470280ec6d,
      DamageSource arg1_m69faf0470280ec6d,
      float arg2_m69faf0470280ec6d,
      float arg3_m69faf0470280ec6d,
      boolean arg4_m69faf0470280ec6d
   ) {
      if (!this.dealtDamage.matches(arg2_m69faf0470280ec6d)) {
         return false;
      } else if (!this.takenDamage.matches(arg3_m69faf0470280ec6d)) {
         return false;
      } else if (this.sourceEntity.isPresent() && !this.sourceEntity.get().matches(arg0_m69faf0470280ec6d, arg1_m69faf0470280ec6d.getEntity())) {
         return false;
      } else {
         return this.blocked.isPresent() && this.blocked.get() != arg4_m69faf0470280ec6d
            ? false
            : !this.type.isPresent() || this.type.get().matches(arg0_m69faf0470280ec6d, arg1_m69faf0470280ec6d);
      }
   }

   public static class Builder {
      private MinMaxBounds.Doubles dealtDamage = MinMaxBounds.Doubles.ANY;
      private MinMaxBounds.Doubles takenDamage = MinMaxBounds.Doubles.ANY;
      private Optional<EntityPredicate> sourceEntity = Optional.empty();
      private Optional<Boolean> blocked = Optional.empty();
      private Optional<DamageSourcePredicate> type = Optional.empty();

      public DamagePredicate build() {
         return new DamagePredicate(this.dealtDamage, this.takenDamage, this.sourceEntity, this.blocked, this.type);
      }

      public DamagePredicate.Builder type(DamageSourcePredicate var1) {
         this.type = Optional.of(var1);
         return this;
      }

      public DamagePredicate.Builder type(DamageSourcePredicate.Builder var1) {
         this.type = Optional.of(var1.build());
         return this;
      }

      public DamagePredicate.Builder blocked(Boolean var1) {
         this.blocked = Optional.of(var1);
         return this;
      }

      public DamagePredicate.Builder dealtDamage(MinMaxBounds.Doubles var1) {
         this.dealtDamage = var1;
         return this;
      }

      public DamagePredicate.Builder takenDamage(MinMaxBounds.Doubles var1) {
         this.takenDamage = var1;
         return this;
      }

      public static DamagePredicate.Builder damageInstance() {
         return new DamagePredicate.Builder();
      }

      public DamagePredicate.Builder sourceEntity(EntityPredicate var1) {
         this.sourceEntity = Optional.of(var1);
         return this;
      }
   }
}
