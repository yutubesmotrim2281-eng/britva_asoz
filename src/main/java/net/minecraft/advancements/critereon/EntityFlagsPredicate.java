package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record EntityFlagsPredicate(
   Optional<Boolean> isOnGround,
   Optional<Boolean> isOnFire,
   Optional<Boolean> isCrouching,
   Optional<Boolean> isSprinting,
   Optional<Boolean> isSwimming,
   Optional<Boolean> isFlying,
   Optional<Boolean> isBaby
) {
   public static final Codec<EntityFlagsPredicate> CODEC = RecordCodecBuilder.create(
      arg0_m326536be7a3d9c5d -> arg0_m326536be7a3d9c5d.group(
            Codec.BOOL.optionalFieldOf("is_on_ground").forGetter(EntityFlagsPredicate::isOnGround),
            Codec.BOOL.optionalFieldOf("is_on_fire").forGetter(EntityFlagsPredicate::isOnFire),
            Codec.BOOL.optionalFieldOf("is_sneaking").forGetter(EntityFlagsPredicate::isCrouching),
            Codec.BOOL.optionalFieldOf("is_sprinting").forGetter(EntityFlagsPredicate::isSprinting),
            Codec.BOOL.optionalFieldOf("is_swimming").forGetter(EntityFlagsPredicate::isSwimming),
            Codec.BOOL.optionalFieldOf("is_flying").forGetter(EntityFlagsPredicate::isFlying),
            Codec.BOOL.optionalFieldOf("is_baby").forGetter(EntityFlagsPredicate::isBaby)
         )
         .apply(arg0_m326536be7a3d9c5d, EntityFlagsPredicate::new)
   );

   public boolean matches(Entity arg0_ma2728f9dbbedd794) {
      if (this.isOnGround.isPresent() && arg0_ma2728f9dbbedd794.onGround() != this.isOnGround.get()) {
         return false;
      }

      if (this.isOnFire.isPresent() && arg0_ma2728f9dbbedd794.isOnFire() != this.isOnFire.get()) {
         return false;
      }

      if (this.isCrouching.isPresent() && arg0_ma2728f9dbbedd794.isCrouching() != this.isCrouching.get()) {
         return false;
      }

      if (this.isSprinting.isPresent() && arg0_ma2728f9dbbedd794.isSprinting() != this.isSprinting.get()) {
         return false;
      }

      if (this.isSwimming.isPresent() && arg0_ma2728f9dbbedd794.isSwimming() != this.isSwimming.get()) {
         return false;
      }

      if (this.isFlying.isPresent()) {
         boolean local2_11_ma2728f9dbbedd794;
         if (!(
            arg0_ma2728f9dbbedd794 instanceof LivingEntity local3_6_ma2728f9dbbedd794
               && (
                  local3_6_ma2728f9dbbedd794.isFallFlying()
                     || local3_6_ma2728f9dbbedd794 instanceof Player local4_7_ma2728f9dbbedd794 && local4_7_ma2728f9dbbedd794.getAbilities().flying
               )
         )) {
            local2_11_ma2728f9dbbedd794 = false;
         } else {
            local2_11_ma2728f9dbbedd794 = true;
         }

         boolean local3_12_ma2728f9dbbedd794 = local2_11_ma2728f9dbbedd794;
         if (local3_12_ma2728f9dbbedd794 != this.isFlying.get()) {
            return false;
         }
      }

      return !(this.isBaby.isPresent() && arg0_ma2728f9dbbedd794 instanceof LivingEntity local2_14_ma2728f9dbbedd794)
         || local2_14_ma2728f9dbbedd794.isBaby() == this.isBaby.get();
   }

   public static class Builder {
      private Optional<Boolean> isOnGround = Optional.empty();
      private Optional<Boolean> isOnFire = Optional.empty();
      private Optional<Boolean> isCrouching = Optional.empty();
      private Optional<Boolean> isSprinting = Optional.empty();
      private Optional<Boolean> isSwimming = Optional.empty();
      private Optional<Boolean> isFlying = Optional.empty();
      private Optional<Boolean> isBaby = Optional.empty();

      public EntityFlagsPredicate.Builder setOnGround(Boolean var1) {
         this.isOnGround = Optional.of(var1);
         return this;
      }

      public EntityFlagsPredicate.Builder setOnFire(Boolean var1) {
         this.isOnFire = Optional.of(var1);
         return this;
      }

      public EntityFlagsPredicate.Builder setCrouching(Boolean var1) {
         this.isCrouching = Optional.of(var1);
         return this;
      }

      public EntityFlagsPredicate build() {
         return new EntityFlagsPredicate(this.isOnGround, this.isOnFire, this.isCrouching, this.isSprinting, this.isSwimming, this.isFlying, this.isBaby);
      }

      public EntityFlagsPredicate.Builder setIsFlying(Boolean var1) {
         this.isFlying = Optional.of(var1);
         return this;
      }

      public static EntityFlagsPredicate.Builder flags() {
         return new EntityFlagsPredicate.Builder();
      }

      public EntityFlagsPredicate.Builder setSprinting(Boolean var1) {
         this.isSprinting = Optional.of(var1);
         return this;
      }

      public EntityFlagsPredicate.Builder setIsBaby(Boolean var1) {
         this.isBaby = Optional.of(var1);
         return this;
      }

      public EntityFlagsPredicate.Builder setSwimming(Boolean var1) {
         this.isSwimming = Optional.of(var1);
         return this;
      }
   }
}
