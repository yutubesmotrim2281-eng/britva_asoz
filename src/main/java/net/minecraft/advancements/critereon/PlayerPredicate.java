package net.minecraft.advancements.critereon;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap.Entry;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record PlayerPredicate(
   MinMaxBounds.Ints level,
   GameTypePredicate gameType,
   List<PlayerPredicate.StatMatcher<?>> stats,
   Object2BooleanMap<ResourceKey<Recipe<?>>> recipes,
   Map<ResourceLocation, PlayerPredicate.AdvancementPredicate> advancements,
   Optional<EntityPredicate> lookingAt,
   Optional<InputPredicate> input
) implements EntitySubPredicate {
   public static final int LOOKING_AT_RANGE = 100;
   public static final MapCodec<PlayerPredicate> CODEC = RecordCodecBuilder.mapCodec(
      var0 -> var0.group(
            MinMaxBounds.Ints.CODEC.optionalFieldOf("level", MinMaxBounds.Ints.ANY).forGetter(PlayerPredicate::level),
            GameTypePredicate.CODEC.optionalFieldOf("gamemode", GameTypePredicate.ANY).forGetter(PlayerPredicate::gameType),
            PlayerPredicate.StatMatcher.CODEC.listOf().optionalFieldOf("stats", List.of()).forGetter(PlayerPredicate::stats),
            ExtraCodecs.object2BooleanMap(ResourceKey.codec(Registries.RECIPE))
               .optionalFieldOf("recipes", Object2BooleanMaps.emptyMap())
               .forGetter(PlayerPredicate::recipes),
            Codec.unboundedMap(ResourceLocation.CODEC, PlayerPredicate.AdvancementPredicate.CODEC)
               .optionalFieldOf("advancements", Map.of())
               .forGetter(PlayerPredicate::advancements),
            EntityPredicate.CODEC.optionalFieldOf("looking_at").forGetter(PlayerPredicate::lookingAt),
            InputPredicate.CODEC.optionalFieldOf("input").forGetter(PlayerPredicate::input)
         )
         .apply(var0, PlayerPredicate::new)
   );

   @Override
   public MapCodec<PlayerPredicate> codec() {
      return EntitySubPredicates.PLAYER;
   }

   @Override
   public boolean matches(Entity var1, ServerLevel var2, @Nullable Vec3 var3) {
      if (!(var1 instanceof ServerPlayer var4)) {
         return false;
      } else {
         if (!this.level.matches(var4.experienceLevel)) {
            return false;
         }

         if (!this.gameType.matches(var4.gameMode.getGameModeForPlayer())) {
            return false;
         }

         ServerStatsCounter var5 = var4.getStats();

         for (net.minecraft.advancements.critereon.PlayerPredicate.StatMatcher<?> var7 : this.stats) {
            if (!var7.matches(var5)) {
               return false;
            }
         }

         ServerRecipeBook var12 = var4.getRecipeBook();

         for (it.unimi.dsi.fastutil.objects.Object2BooleanMap.Entry<net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>>> var8 : this.recipes.object2BooleanEntrySet()) {
            if (var12.contains((ResourceKey<Recipe<?>>)var8.getKey()) != var8.getBooleanValue()) {
               return false;
            }
         }

         if (!this.advancements.isEmpty()) {
            PlayerAdvancements var14 = var4.getAdvancements();
            ServerAdvancementManager var16 = var4.getServer().getAdvancements();

            for (java.util.Map.Entry<net.minecraft.resources.ResourceLocation,net.minecraft.advancements.critereon.PlayerPredicate.AdvancementPredicate> var10 : this.advancements.entrySet()) {
               AdvancementHolder var11 = var16.get((ResourceLocation)var10.getKey());
               if (var11 == null || !((PlayerPredicate.AdvancementPredicate)var10.getValue()).test(var14.getOrStartProgress(var11))) {
                  return false;
               }
            }
         }

         if (this.lookingAt.isPresent()) {
            Vec3 var15 = var4.getEyePosition();
            Vec3 var17 = var4.getViewVector(1.0F);
            Vec3 var18 = var15.add(var17.x * 100.0, var17.y * 100.0, var17.z * 100.0);
            EntityHitResult var19 = ProjectileUtil.getEntityHitResult(
               var4.level(), var4, var15, var18, new AABB(var15, var18).inflate(1.0), var0 -> !var0.isSpectator(), 0.0F
            );
            if (var19 == null || var19.getType() != HitResult.Type.ENTITY) {
               return false;
            }

            Entity var20 = var19.getEntity();
            if (!this.lookingAt.get().matches(var4, var20) || !var4.hasLineOfSight(var20)) {
               return false;
            }
         }

         return !this.input.isPresent() || this.input.get().matches(var4.getLastClientInput());
      }
   }

   record AdvancementCriterionsPredicate(Object2BooleanMap<String> criterions) implements PlayerPredicate.AdvancementPredicate {
      public static final Codec<PlayerPredicate.AdvancementCriterionsPredicate> CODEC = ExtraCodecs.object2BooleanMap(Codec.STRING)
         .xmap(PlayerPredicate.AdvancementCriterionsPredicate::new, PlayerPredicate.AdvancementCriterionsPredicate::criterions);

      public boolean test(AdvancementProgress var1) {
         for (it.unimi.dsi.fastutil.objects.Object2BooleanMap.Entry<java.lang.String> var3 : this.criterions.object2BooleanEntrySet()) {
            CriterionProgress var4 = var1.getCriterion((String)var3.getKey());
            if (var4 == null || var4.isDone() != var3.getBooleanValue()) {
               return false;
            }
         }

         return true;
      }
   }

   record AdvancementDonePredicate(boolean state) implements PlayerPredicate.AdvancementPredicate {
      public static final Codec<PlayerPredicate.AdvancementDonePredicate> CODEC = Codec.BOOL
         .xmap(PlayerPredicate.AdvancementDonePredicate::new, PlayerPredicate.AdvancementDonePredicate::state);

      public boolean test(AdvancementProgress arg0_m3de21ac1d40e87b5) {
         return arg0_m3de21ac1d40e87b5.isDone() == this.state;
      }
   }

   interface AdvancementPredicate extends Predicate<AdvancementProgress> {
      Codec<PlayerPredicate.AdvancementPredicate> CODEC = Codec.either(
            PlayerPredicate.AdvancementDonePredicate.CODEC, PlayerPredicate.AdvancementCriterionsPredicate.CODEC
         )
         .xmap(Either::unwrap, var0 -> {
            if (var0 instanceof PlayerPredicate.AdvancementDonePredicate var1) {
               return Either.left(var1);
            } else if (var0 instanceof PlayerPredicate.AdvancementCriterionsPredicate var2) {
               return Either.right(var2);
            } else {
               throw new UnsupportedOperationException();
            }
         });
   }

   public static class Builder {
      private MinMaxBounds.Ints level = MinMaxBounds.Ints.ANY;
      private GameTypePredicate gameType = GameTypePredicate.ANY;
      private final ImmutableList.Builder<PlayerPredicate.StatMatcher<?>> stats = ImmutableList.builder();
      private final Object2BooleanMap<ResourceKey<Recipe<?>>> recipes = new Object2BooleanOpenHashMap<>();
      private final Map<ResourceLocation, PlayerPredicate.AdvancementPredicate> advancements = Maps.newHashMap();
      private Optional<EntityPredicate> lookingAt = Optional.empty();
      private Optional<InputPredicate> input = Optional.empty();

      public PlayerPredicate.Builder setGameType(GameTypePredicate arg0_m2267bf932ec3d974) {
         this.gameType = arg0_m2267bf932ec3d974;
         return this;
      }

      public PlayerPredicate.Builder setLevel(MinMaxBounds.Ints arg0_m6b007e617af9458c) {
         this.level = arg0_m6b007e617af9458c;
         return this;
      }

      public PlayerPredicate build() {
         return new PlayerPredicate(this.level, this.gameType, this.stats.build(), this.recipes, this.advancements, this.lookingAt, this.input);
      }

      public PlayerPredicate.Builder checkAdvancementDone(ResourceLocation arg0_me14d6d2bd1a8ca27, boolean arg1_me14d6d2bd1a8ca27) {
         this.advancements.put(arg0_me14d6d2bd1a8ca27, new PlayerPredicate.AdvancementDonePredicate(arg1_me14d6d2bd1a8ca27));
         return this;
      }

      public <T> PlayerPredicate.Builder addStat(
         StatType<T> arg0_m57ecc07970c03352, Holder.Reference<T> arg1_m57ecc07970c03352, MinMaxBounds.Ints arg2_m57ecc07970c03352
      ) {
         this.stats.add(new PlayerPredicate.StatMatcher<>(arg0_m57ecc07970c03352, arg1_m57ecc07970c03352, arg2_m57ecc07970c03352));
         return this;
      }

      public PlayerPredicate.Builder hasInput(InputPredicate arg0_m2a3b3cc388278406) {
         this.input = Optional.of(arg0_m2a3b3cc388278406);
         return this;
      }

      public PlayerPredicate.Builder checkAdvancementCriterions(ResourceLocation arg0_m61541eeab641a1cd, Map<String, Boolean> arg1_m61541eeab641a1cd) {
         this.advancements
            .put(arg0_m61541eeab641a1cd, new PlayerPredicate.AdvancementCriterionsPredicate(new Object2BooleanOpenHashMap<>(arg1_m61541eeab641a1cd)));
         return this;
      }

      public PlayerPredicate.Builder setLookingAt(EntityPredicate.Builder arg0_m62c34413a5e397a8) {
         this.lookingAt = Optional.of(arg0_m62c34413a5e397a8.build());
         return this;
      }

      public static PlayerPredicate.Builder player() {
         return new PlayerPredicate.Builder();
      }

      public PlayerPredicate.Builder addRecipe(ResourceKey<Recipe<?>> arg0_m14b5ef11dd9c3d70, boolean arg1_m14b5ef11dd9c3d70) {
         this.recipes.put(arg0_m14b5ef11dd9c3d70, arg1_m14b5ef11dd9c3d70);
         return this;
      }
   }

   record StatMatcher<T>(StatType<T> type, Holder<T> value, MinMaxBounds.Ints range, Supplier<Stat<T>> stat) {
      public static final Codec<PlayerPredicate.StatMatcher<?>> CODEC = BuiltInRegistries.STAT_TYPE
         .byNameCodec()
         .dispatch(PlayerPredicate.StatMatcher::type, PlayerPredicate.StatMatcher::createTypedCodec);

      private static <T> MapCodec<PlayerPredicate.StatMatcher<T>> createTypedCodec(StatType<T> var0) {
         return RecordCodecBuilder.<PlayerPredicate.StatMatcher<T>>mapCodec(
            var1 -> var1.group(
                  var0.getRegistry()
                     .holderByNameCodec()
                     .fieldOf("stat")
                     .forGetter(PlayerPredicate.StatMatcher<T>::value),
                  MinMaxBounds.Ints.CODEC
                     .optionalFieldOf("value", MinMaxBounds.Ints.ANY)
                     .forGetter(PlayerPredicate.StatMatcher<T>::range)
               )
               .apply(var1, (var1x, var2) -> new PlayerPredicate.StatMatcher<>(var0, var1x, var2))
         );
      }

      public boolean matches(StatsCounter var1) {
         return this.range.matches(var1.getValue(this.stat.get()));
      }

      public StatMatcher(StatType<T> var1, Holder<T> var2, MinMaxBounds.Ints var3) {
         this(var1, var2, var3, Suppliers.memoize(() -> (Stat<T>)var1.get(var2.value())));
      }
   }
}
