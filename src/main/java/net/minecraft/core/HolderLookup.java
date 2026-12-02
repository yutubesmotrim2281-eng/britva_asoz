package net.minecraft.core;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;

public interface HolderLookup<T> extends HolderGetter<T> {
   default Stream<ResourceKey<T>> listElementIds() {
      return this.listElements().map(Holder.Reference::key);
   }

   Stream<Holder.Reference<T>> listElements();

   default Stream<TagKey<T>> listTagIds() {
      return this.listTags().map(HolderSet.Named::key);
   }

   Stream<HolderSet.Named<T>> listTags();

   interface Provider extends HolderGetter.Provider {
      default <V> RegistryOps<V> createSerializationContext(DynamicOps<V> var1) {
         return RegistryOps.create(var1, this);
      }

      default Stream<HolderLookup.RegistryLookup<?>> listRegistries() {
         return this.listRegistryKeys().map(this::lookupOrThrow);
      }

      static HolderLookup.Provider create(Stream<HolderLookup.RegistryLookup<?>> var0) {
         final Map var1 = var0.collect(Collectors.toUnmodifiableMap(HolderLookup.RegistryLookup::key, var0x -> (HolderLookup.RegistryLookup)var0x));
         return new HolderLookup.Provider() {
            @Override
            public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1x) {
               return Optional.ofNullable((HolderLookup.RegistryLookup<T>)var1.get(var1x));
            }

            @Override
            public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
               return var1.keySet().stream();
            }
         };
      }

      default <T> HolderLookup.RegistryLookup<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> var1) {
         return this.<T>lookup(var1)
            .orElseThrow(() -> new IllegalStateException("Registry " + var1.location() + " not found"));
      }

      @Override
      <T> Optional<? extends HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1);

      Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys();

      default Lifecycle allRegistriesLifecycle() {
         return this.listRegistries().map(HolderLookup.RegistryLookup::registryLifecycle).reduce(Lifecycle.stable(), Lifecycle::add);
      }
   }

   interface RegistryLookup<T> extends HolderLookup<T>, HolderOwner<T> {
      default HolderLookup.RegistryLookup<T> filterFeatures(FeatureFlagSet var1) {
         return FeatureElement.FILTERED_REGISTRIES.contains(this.key()) ? this.filterElements(var1x -> ((FeatureElement)var1x).isEnabled(var1)) : this;
      }

      ResourceKey<? extends Registry<? extends T>> key();

      Lifecycle registryLifecycle();

      default HolderLookup.RegistryLookup<T> filterElements(final Predicate<T> var1) {
         return new HolderLookup.RegistryLookup.Delegate<T>() {
            @Override
            public Stream<Holder.Reference<T>> listElements() {
               return this.parent().listElements().filter(var1xx -> var1.test(var1xx.value()));
            }

            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> var1x) {
               return this.parent().get(var1x).filter(var1xxx -> var1.test(var1xxx.value()));
            }

            @Override
            public HolderLookup.RegistryLookup<T> parent() {
               return RegistryLookup.this;
            }
         };
      }

      interface Delegate<T> extends HolderLookup.RegistryLookup<T> {
         @Override
         default ResourceKey<? extends Registry<? extends T>> key() {
            return this.parent().key();
         }

         @Override
         default Optional<Holder.Reference<T>> get(ResourceKey<T> var1) {
            return this.parent().get(var1);
         }

         @Override
         default Optional<HolderSet.Named<T>> get(TagKey<T> var1) {
            return this.parent().get(var1);
         }

         @Override
         default Stream<HolderSet.Named<T>> listTags() {
            return this.parent().listTags();
         }

         @Override
         default Lifecycle registryLifecycle() {
            return this.parent().registryLifecycle();
         }

         HolderLookup.RegistryLookup<T> parent();

         @Override
         default Stream<Holder.Reference<T>> listElements() {
            return this.parent().listElements();
         }
      }
   }
}
