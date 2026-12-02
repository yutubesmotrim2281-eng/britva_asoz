package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.phys.Vec3;

public record DamageSourcePredicate(
   List<TagPredicate<DamageType>> tags, Optional<EntityPredicate> directEntity, Optional<EntityPredicate> sourceEntity, Optional<Boolean> isDirect
) {
   public static final Codec<DamageSourcePredicate> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            TagPredicate.codec(Registries.DAMAGE_TYPE).listOf().optionalFieldOf("tags", List.of()).forGetter(DamageSourcePredicate::tags),
            EntityPredicate.CODEC.optionalFieldOf("direct_entity").forGetter(DamageSourcePredicate::directEntity),
            EntityPredicate.CODEC.optionalFieldOf("source_entity").forGetter(DamageSourcePredicate::sourceEntity),
            Codec.BOOL.optionalFieldOf("is_direct").forGetter(DamageSourcePredicate::isDirect)
         )
         .apply(var0, DamageSourcePredicate::new)
   );

   public boolean matches(ServerPlayer var1, DamageSource var2) {
      return this.matches(var1.serverLevel(), var1.position(), var2);
   }

   public boolean matches(ServerLevel var1, Vec3 var2, DamageSource var3) {
      for (net.minecraft.advancements.critereon.TagPredicate<net.minecraft.world.damagesource.DamageType> var5 : this.tags) {
         if (!var5.matches(var3.typeHolder())) {
            return false;
         }
      }

      if (this.directEntity.isPresent() && !this.directEntity.get().matches(var1, var2, var3.getDirectEntity())) {
         return false;
      } else {
         return this.sourceEntity.isPresent() && !this.sourceEntity.get().matches(var1, var2, var3.getEntity())
            ? false
            : !this.isDirect.isPresent() || this.isDirect.get() == var3.isDirect();
      }
   }

   public static class Builder {
      private final ImmutableList.Builder<TagPredicate<DamageType>> tags = ImmutableList.builder();
      private Optional<EntityPredicate> directEntity = Optional.empty();
      private Optional<EntityPredicate> sourceEntity = Optional.empty();
      private Optional<Boolean> isDirect = Optional.empty();

      public DamageSourcePredicate.Builder direct(EntityPredicate.Builder arg0_md736293e5e1c59d0) {
         this.directEntity = Optional.of(arg0_md736293e5e1c59d0.build());
         return this;
      }

      public DamageSourcePredicate.Builder tag(TagPredicate<DamageType> arg0_m17428d5d37cb543d) {
         this.tags.add(arg0_m17428d5d37cb543d);
         return this;
      }

      public DamageSourcePredicate.Builder source(EntityPredicate.Builder arg0_m392a9e5eeaf0f481) {
         this.sourceEntity = Optional.of(arg0_m392a9e5eeaf0f481.build());
         return this;
      }

      public DamageSourcePredicate build() {
         return new DamageSourcePredicate(this.tags.build(), this.directEntity, this.sourceEntity, this.isDirect);
      }

      public DamageSourcePredicate.Builder isDirect(boolean arg0_m0ad1b41b6a0a304f) {
         this.isDirect = Optional.of(arg0_m0ad1b41b6a0a304f);
         return this;
      }

      public static DamageSourcePredicate.Builder damageType() {
         return new DamageSourcePredicate.Builder();
      }
   }
}
