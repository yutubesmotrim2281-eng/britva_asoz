package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

public record EntityPredicate(
   Optional<EntityTypePredicate> entityType,
   Optional<DistancePredicate> distanceToPlayer,
   Optional<MovementPredicate> movement,
   EntityPredicate.LocationWrapper location,
   Optional<MobEffectsPredicate> effects,
   Optional<NbtPredicate> nbt,
   Optional<EntityFlagsPredicate> flags,
   Optional<EntityEquipmentPredicate> equipment,
   Optional<EntitySubPredicate> subPredicate,
   Optional<Integer> periodicTick,
   Optional<EntityPredicate> vehicle,
   Optional<EntityPredicate> passenger,
   Optional<EntityPredicate> targetedEntity,
   Optional<String> team,
   Optional<SlotsPredicate> slots
) {
   public static final Codec<EntityPredicate> CODEC = Codec.recursive(
      "EntityPredicate",
      var0 -> RecordCodecBuilder.create(
         var1 -> var1.group(
               EntityTypePredicate.CODEC.optionalFieldOf("type").forGetter(EntityPredicate::entityType),
               DistancePredicate.CODEC.optionalFieldOf("distance").forGetter(EntityPredicate::distanceToPlayer),
               MovementPredicate.CODEC.optionalFieldOf("movement").forGetter(EntityPredicate::movement),
               EntityPredicate.LocationWrapper.CODEC.forGetter(EntityPredicate::location),
               MobEffectsPredicate.CODEC.optionalFieldOf("effects").forGetter(EntityPredicate::effects),
               NbtPredicate.CODEC.optionalFieldOf("nbt").forGetter(EntityPredicate::nbt),
               EntityFlagsPredicate.CODEC.optionalFieldOf("flags").forGetter(EntityPredicate::flags),
               EntityEquipmentPredicate.CODEC.optionalFieldOf("equipment").forGetter(EntityPredicate::equipment),
               EntitySubPredicate.CODEC.optionalFieldOf("type_specific").forGetter(EntityPredicate::subPredicate),
               ExtraCodecs.POSITIVE_INT.optionalFieldOf("periodic_tick").forGetter(EntityPredicate::periodicTick),
               var0.optionalFieldOf("vehicle").forGetter(EntityPredicate::vehicle),
               var0.optionalFieldOf("passenger").forGetter(EntityPredicate::passenger),
               var0.optionalFieldOf("targeted_entity").forGetter(EntityPredicate::targetedEntity),
               Codec.STRING.optionalFieldOf("team").forGetter(EntityPredicate::team),
               SlotsPredicate.CODEC.optionalFieldOf("slots").forGetter(EntityPredicate::slots)
            )
            .apply(var1, EntityPredicate::new)
      )
   );
   public static final Codec<ContextAwarePredicate> ADVANCEMENT_CODEC = Codec.withAlternative(ContextAwarePredicate.CODEC, CODEC, EntityPredicate::wrap);

   public static ContextAwarePredicate wrap(EntityPredicate var0) {
      LootItemCondition var1 = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, var0).build();
      return new ContextAwarePredicate(List.of(var1));
   }

   public static List<ContextAwarePredicate> wrap(EntityPredicate.Builder... var0) {
      return Stream.of(var0).map(EntityPredicate::wrap).toList();
   }

   public static LootContext createContext(ServerPlayer var0, Entity var1) {
      LootParams var2 = new LootParams.Builder(var0.serverLevel())
         .withParameter(LootContextParams.THIS_ENTITY, var1)
         .withParameter(LootContextParams.ORIGIN, var0.position())
         .create(LootContextParamSets.ADVANCEMENT_ENTITY);
      return new LootContext.Builder(var2).create(Optional.empty());
   }

   public boolean matches(ServerPlayer var1, @Nullable Entity var2) {
      return this.matches(var1.serverLevel(), var1.position(), var2);
   }

   public boolean matches(ServerLevel var1, @Nullable Vec3 var2, @Nullable Entity var3) {
      if (var3 == null) {
         return false;
      }

      if (this.entityType.isPresent() && !this.entityType.get().matches(var3.getType())) {
         return false;
      }

      if (var2 == null) {
         if (this.distanceToPlayer.isPresent()) {
            return false;
         }
      } else if (this.distanceToPlayer.isPresent() && !this.distanceToPlayer.get().matches(var2.x, var2.y, var2.z, var3.getX(), var3.getY(), var3.getZ())) {
         return false;
      }

      if (this.movement.isPresent()) {
         Vec3 var4 = var3.getKnownMovement();
         Vec3 var5 = var4.scale(20.0);
         if (!this.movement.get().matches(var5.x, var5.y, var5.z, var3.fallDistance)) {
            return false;
         }
      }

      if (this.location.located.isPresent() && !this.location.located.get().matches(var1, var3.getX(), var3.getY(), var3.getZ())) {
         return false;
      }

      if (this.location.steppingOn.isPresent()) {
         Vec3 var6 = Vec3.atCenterOf(var3.getOnPos());
         if (!this.location.steppingOn.get().matches(var1, var6.x(), var6.y(), var6.z())) {
            return false;
         }
      }

      if (this.location.affectsMovement.isPresent()) {
         Vec3 var7 = Vec3.atCenterOf(var3.getBlockPosBelowThatAffectsMyMovement());
         if (!this.location.affectsMovement.get().matches(var1, var7.x(), var7.y(), var7.z())) {
            return false;
         }
      }

      if (this.effects.isPresent() && !this.effects.get().matches(var3)) {
         return false;
      }

      if (this.flags.isPresent() && !this.flags.get().matches(var3)) {
         return false;
      }

      if (this.equipment.isPresent() && !this.equipment.get().matches(var3)) {
         return false;
      }

      if (this.subPredicate.isPresent() && !this.subPredicate.get().matches(var3, var1, var2)) {
         return false;
      }

      if (this.vehicle.isPresent() && !this.vehicle.get().matches(var1, var2, var3.getVehicle())) {
         return false;
      }

      if (this.passenger.isPresent() && var3.getPassengers().stream().noneMatch(var3x -> this.passenger.get().matches(var1, var2, var3x))) {
         return false;
      }

      if (this.targetedEntity.isPresent() && !this.targetedEntity.get().matches(var1, var2, var3 instanceof Mob ? ((Mob)var3).getTarget() : null)) {
         return false;
      }

      if (this.periodicTick.isPresent() && var3.tickCount % this.periodicTick.get() != 0) {
         return false;
      }

      if (this.team.isPresent()) {
         PlayerTeam var8 = var3.getTeam();
         if (var8 == null || !this.team.get().equals(var8.getName())) {
            return false;
         }
      }

      return this.slots.isPresent() && !this.slots.get().matches(var3) ? false : !this.nbt.isPresent() || this.nbt.get().matches(var3);
   }

   public static ContextAwarePredicate wrap(EntityPredicate.Builder var0) {
      return wrap(var0.build());
   }

   public static Optional<ContextAwarePredicate> wrap(Optional<EntityPredicate> var0) {
      return var0.map(EntityPredicate::wrap);
   }

   public static class Builder {
      private Optional<EntityTypePredicate> entityType = Optional.empty();
      private Optional<DistancePredicate> distanceToPlayer = Optional.empty();
      private Optional<MovementPredicate> movement = Optional.empty();
      private Optional<LocationPredicate> located = Optional.empty();
      private Optional<LocationPredicate> steppingOnLocation = Optional.empty();
      private Optional<LocationPredicate> movementAffectedBy = Optional.empty();
      private Optional<MobEffectsPredicate> effects = Optional.empty();
      private Optional<NbtPredicate> nbt = Optional.empty();
      private Optional<EntityFlagsPredicate> flags = Optional.empty();
      private Optional<EntityEquipmentPredicate> equipment = Optional.empty();
      private Optional<EntitySubPredicate> subPredicate = Optional.empty();
      private Optional<Integer> periodicTick = Optional.empty();
      private Optional<EntityPredicate> vehicle = Optional.empty();
      private Optional<EntityPredicate> passenger = Optional.empty();
      private Optional<EntityPredicate> targetedEntity = Optional.empty();
      private Optional<String> team = Optional.empty();
      private Optional<SlotsPredicate> slots = Optional.empty();

      public EntityPredicate.Builder equipment(EntityEquipmentPredicate.Builder arg0_md3aa04a948b10409) {
         this.equipment = Optional.of(arg0_md3aa04a948b10409.build());
         return this;
      }

      public EntityPredicate.Builder periodicTick(int arg0_mbb69e635937b06d0) {
         this.periodicTick = Optional.of(arg0_mbb69e635937b06d0);
         return this;
      }

      public EntityPredicate.Builder effects(MobEffectsPredicate.Builder arg0_mc40e5f4aa743ac9d) {
         this.effects = arg0_mc40e5f4aa743ac9d.build();
         return this;
      }

      public EntityPredicate.Builder passenger(EntityPredicate.Builder arg0_m60301ab071efceca) {
         this.passenger = Optional.of(arg0_m60301ab071efceca.build());
         return this;
      }

      public static EntityPredicate.Builder entity() {
         return new EntityPredicate.Builder();
      }

      public EntityPredicate.Builder slots(SlotsPredicate arg0_m73c6461b9d2d43ff) {
         this.slots = Optional.of(arg0_m73c6461b9d2d43ff);
         return this;
      }

      public EntityPredicate.Builder subPredicate(EntitySubPredicate arg0_m86a8f161d1c75595) {
         this.subPredicate = Optional.of(arg0_m86a8f161d1c75595);
         return this;
      }

      public EntityPredicate.Builder team(String arg0_mf2f1b79224c365b6) {
         this.team = Optional.of(arg0_mf2f1b79224c365b6);
         return this;
      }

      public EntityPredicate.Builder targetedEntity(EntityPredicate.Builder arg0_m0bcafee7a03e141d) {
         this.targetedEntity = Optional.of(arg0_m0bcafee7a03e141d.build());
         return this;
      }

      public EntityPredicate build() {
         return new EntityPredicate(
            this.entityType,
            this.distanceToPlayer,
            this.movement,
            new EntityPredicate.LocationWrapper(this.located, this.steppingOnLocation, this.movementAffectedBy),
            this.effects,
            this.nbt,
            this.flags,
            this.equipment,
            this.subPredicate,
            this.periodicTick,
            this.vehicle,
            this.passenger,
            this.targetedEntity,
            this.team,
            this.slots
         );
      }

      public EntityPredicate.Builder located(LocationPredicate.Builder arg0_md5fcbcf16ce53715) {
         this.located = Optional.of(arg0_md5fcbcf16ce53715.build());
         return this;
      }

      public EntityPredicate.Builder flags(EntityFlagsPredicate.Builder arg0_mcb5f5391e4767bf1) {
         this.flags = Optional.of(arg0_mcb5f5391e4767bf1.build());
         return this;
      }

      public EntityPredicate.Builder equipment(EntityEquipmentPredicate arg0_m4e13278c8e6683c7) {
         this.equipment = Optional.of(arg0_m4e13278c8e6683c7);
         return this;
      }

      public EntityPredicate.Builder of(HolderGetter<EntityType<?>> arg0_m951db799e6ebf026, TagKey<EntityType<?>> arg1_m951db799e6ebf026) {
         this.entityType = Optional.of(EntityTypePredicate.of(arg0_m951db799e6ebf026, arg1_m951db799e6ebf026));
         return this;
      }

      public EntityPredicate.Builder distance(DistancePredicate arg0_m271fe1a853e1413c) {
         this.distanceToPlayer = Optional.of(arg0_m271fe1a853e1413c);
         return this;
      }

      public EntityPredicate.Builder movementAffectedBy(LocationPredicate.Builder arg0_m7ba163df021e7615) {
         this.movementAffectedBy = Optional.of(arg0_m7ba163df021e7615.build());
         return this;
      }

      public EntityPredicate.Builder steppingOn(LocationPredicate.Builder arg0_m2783cc49d1827dc9) {
         this.steppingOnLocation = Optional.of(arg0_m2783cc49d1827dc9.build());
         return this;
      }

      public EntityPredicate.Builder entityType(EntityTypePredicate arg0_m2b4882974f4beab1) {
         this.entityType = Optional.of(arg0_m2b4882974f4beab1);
         return this;
      }

      public EntityPredicate.Builder moving(MovementPredicate arg0_m8bbfcd1b55fb165e) {
         this.movement = Optional.of(arg0_m8bbfcd1b55fb165e);
         return this;
      }

      public EntityPredicate.Builder of(HolderGetter<EntityType<?>> arg0_m82fa143e0da1a874, EntityType<?> arg1_m82fa143e0da1a874) {
         this.entityType = Optional.of(EntityTypePredicate.of(arg0_m82fa143e0da1a874, arg1_m82fa143e0da1a874));
         return this;
      }

      public EntityPredicate.Builder vehicle(EntityPredicate.Builder arg0_m15cb2f8cd70aac16) {
         this.vehicle = Optional.of(arg0_m15cb2f8cd70aac16.build());
         return this;
      }

      public EntityPredicate.Builder nbt(NbtPredicate arg0_m80e294d11d2071c8) {
         this.nbt = Optional.of(arg0_m80e294d11d2071c8);
         return this;
      }
   }

   public record LocationWrapper(Optional<LocationPredicate> located, Optional<LocationPredicate> steppingOn, Optional<LocationPredicate> affectsMovement) {
      public static final MapCodec<EntityPredicate.LocationWrapper> CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               LocationPredicate.CODEC.optionalFieldOf("location").forGetter(EntityPredicate.LocationWrapper::located),
               LocationPredicate.CODEC.optionalFieldOf("stepping_on").forGetter(EntityPredicate.LocationWrapper::steppingOn),
               LocationPredicate.CODEC.optionalFieldOf("movement_affected_by").forGetter(EntityPredicate.LocationWrapper::affectsMovement)
            )
            .apply(var0, EntityPredicate.LocationWrapper::new)
      );
   }
}
