package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;

public class TargetBlockTrigger extends SimpleCriterionTrigger<TargetBlockTrigger.TriggerInstance> {
   @Override
   public Codec<TargetBlockTrigger.TriggerInstance> codec() {
      return TargetBlockTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer arg0_me40bcb861691cdb3, Entity arg1_me40bcb861691cdb3, Vec3 arg2_me40bcb861691cdb3, int arg3_me40bcb861691cdb3) {
      LootContext local5_1_me40bcb861691cdb3 = EntityPredicate.createContext(arg0_me40bcb861691cdb3, arg1_me40bcb861691cdb3);
      this.trigger(
         arg0_me40bcb861691cdb3,
         arg3_m9a1e66ad2008c003 -> arg3_m9a1e66ad2008c003.matches(local5_1_me40bcb861691cdb3, arg2_me40bcb861691cdb3, arg3_me40bcb861691cdb3)
      );
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Ints signalStrength, Optional<ContextAwarePredicate> projectile)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<TargetBlockTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m0f68504107c5da6a -> arg0_m0f68504107c5da6a.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TargetBlockTrigger.TriggerInstance::player),
               MinMaxBounds.Ints.CODEC.optionalFieldOf("signal_strength", MinMaxBounds.Ints.ANY).forGetter(TargetBlockTrigger.TriggerInstance::signalStrength),
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("projectile").forGetter(TargetBlockTrigger.TriggerInstance::projectile)
            )
            .apply(arg0_m0f68504107c5da6a, TargetBlockTrigger.TriggerInstance::new)
      );

      @Override
      public void validate(CriterionValidator arg0_mba0f734a39b53eb4) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_mba0f734a39b53eb4);
         arg0_mba0f734a39b53eb4.validateEntity(this.projectile, ".projectile");
      }

      public boolean matches(LootContext arg0_m4bcb84ae0b5e74c4, Vec3 arg1_m4bcb84ae0b5e74c4, int arg2_m4bcb84ae0b5e74c4) {
         return !this.signalStrength.matches(arg2_m4bcb84ae0b5e74c4)
            ? false
            : !this.projectile.isPresent() || this.projectile.get().matches(arg0_m4bcb84ae0b5e74c4);
      }

      public static Criterion<TargetBlockTrigger.TriggerInstance> targetHit(
         MinMaxBounds.Ints arg0_m828f896efc14e8a2, Optional<ContextAwarePredicate> arg1_m828f896efc14e8a2
      ) {
         return CriteriaTriggers.TARGET_BLOCK_HIT
            .createCriterion(new TargetBlockTrigger.TriggerInstance(Optional.empty(), arg0_m828f896efc14e8a2, arg1_m828f896efc14e8a2));
      }
   }
}
