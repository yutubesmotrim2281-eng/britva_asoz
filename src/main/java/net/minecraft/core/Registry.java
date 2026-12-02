package net.minecraft.core;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public interface Registry<T> extends HolderLookup.RegistryLookup<T>, Keyable, IdMap<T> {
   static <T> T register(Registry<? super T> var0, String var1, T var2) {
      return register(var0, ResourceLocation.parse(var1), (T)var2);
   }

   @Nullable
   T getValue(@Nullable ResourceKey<T> var1);

   Optional<Holder.Reference<T>> getAny();

   Set<Entry<ResourceKey<T>, T>> entrySet();

   default Stream<T> stream() {
      return StreamSupport.stream(this.spliterator(), false);
   }

   @Override
   default <U> Stream<U> keys(DynamicOps<U> var1) {
      return this.keySet().stream().map(var1x -> (U)var1.createString(var1x.toString()));
   }

   Set<ResourceKey<T>> registryKeySet();

   @Nullable
   T getValue(@Nullable ResourceLocation var1);

   Set<ResourceLocation> keySet();

   default Codec<T> byNameCodec() {
      return this.referenceHolderWithLifecycle().flatComapMap(Holder.Reference::value, var1 -> this.safeCastToReference(this.wrapAsHolder((T)var1)));
   }

   Optional<Holder.Reference<T>> get(int var1);

   static <V, T extends V> T register(Registry<V> var0, ResourceLocation var1, T var2) {
      return register(var0, ResourceKey.create(var0.key(), var1), (T)var2);
   }

   private Codec<Holder.Reference<T>> referenceHolderWithLifecycle() {
      com.mojang.serialization.Codec<net.minecraft.core.Holder.Reference<T>> var1 = ResourceLocation.CODEC
         .comapFlatMap(
            var1x -> this.get(var1x).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown registry key in " + this.key() + ": " + var1x)),
            var0 -> var0.key().location()
         );
      return ExtraCodecs.overrideLifecycle(var1, var1x -> this.registrationInfo(var1x.key()).map(RegistrationInfo::lifecycle).orElse(Lifecycle.experimental()));
   }

   default Optional<T> getOptional(@Nullable ResourceKey<T> var1) {
      return Optional.ofNullable(this.getValue(var1));
   }

   default Codec<Holder<T>> holderByNameCodec() {
      return this.referenceHolderWithLifecycle().flatComapMap(var0 -> (Holder<T>)var0, this::safeCastToReference);
   }

   Registry.PendingTags<T> prepareTagReload(TagLoader.LoadResult<T> var1);

   default Optional<Holder<T>> getRandomElementOf(TagKey<T> var1, RandomSource var2) {
      return this.get(var1).flatMap(var1x -> var1x.getRandomElement(var2));
   }

   default T getValueOrThrow(ResourceKey<T> var1) {
      T var2 = this.getValue(var1);
      if (var2 == null) {
         throw new IllegalStateException("Missing key in " + this.key() + ": " + var1);
      } else {
         return (T)var2;
      }
   }

   boolean containsKey(ResourceKey<T> var1);

   default Optional<T> getOptional(@Nullable ResourceLocation var1) {
      return Optional.ofNullable(this.getValue(var1));
   }

   default IdMap<Holder<T>> asHolderIdMap() {
      return new IdMap<Holder<T>>() {
         @Override
         public int size() {
            return Registry.this.size();
         }

         @Override
         public Iterator<Holder<T>> iterator() {
            return Registry.this.listElements().map(arg0_m2da8617b1b5b93dd -> (Holder<T>)arg0_m2da8617b1b5b93dd).iterator();
         }

         public int getId(Holder<T> arg0_mfb2d6338dac32ad9) {
            return Registry.this.getId(arg0_mfb2d6338dac32ad9.value());
         }

         @Nullable
         public Holder<T> byId(int arg0_m81d81ea25ad41768) {
            return (Holder<T>)Registry.this.get(arg0_m81d81ea25ad41768).orElse(null);
         }
      };
   }

   boolean containsKey(ResourceLocation var1);

   Optional<ResourceKey<T>> getResourceKey(T var1);

   private DataResult<Holder.Reference<T>> safeCastToReference(Holder<T> var1) {
      return var1 instanceof Holder.Reference var2 ? DataResult.success(var2) : DataResult.error(() -> "Unregistered holder in " + this.key() + ": " + var1);
   }

   Optional<Holder.Reference<T>> get(ResourceLocation var1);

   static <T> Holder.Reference<T> registerForHolder(Registry<T> var0, ResourceLocation var1, T var2) {
      return registerForHolder(var0, ResourceKey.create(var0.key(), var1), (T)var2);
   }

   Holder.Reference<T> createIntrusiveHolder(T var1);

   @Nullable
   ResourceLocation getKey(T var1);

   static <T> Holder.Reference<T> registerForHolder(Registry<T> var0, ResourceKey<T> var1, T var2) {
      return (Holder.Reference<T>)((WritableRegistry)var0).register(var1, var2, RegistrationInfo.BUILT_IN);
   }

   Holder<T> wrapAsHolder(T var1);

   static <V, T extends V> T register(Registry<V> var0, ResourceKey<V> var1, T var2) {
      ((WritableRegistry)var0).register(var1, var2, RegistrationInfo.BUILT_IN);
      return (T)var2;
   }

   default Iterable<Holder<T>> getTagOrEmpty(TagKey<T> var1) {
      return DataFixUtils.orElse(this.get(var1), List.<Holder<T>>of());
   }

   Optional<Holder.Reference<T>> getRandom(RandomSource var1);

   Stream<HolderSet.Named<T>> getTags();

   Registry<T> freeze();

   Optional<RegistrationInfo> registrationInfo(ResourceKey<T> var1);

   @Override
   ResourceKey<? extends Registry<T>> key();

   @Override
   int getId(@Nullable T var1);

   interface PendingTags<T> {
      void apply();

      ResourceKey<? extends Registry<? extends T>> key();

      HolderLookup.RegistryLookup<T> lookup();

      int size();
   }
}
