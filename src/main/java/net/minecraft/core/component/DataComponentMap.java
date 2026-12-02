package net.minecraft.core.component;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterators;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;

public interface DataComponentMap extends Iterable<TypedDataComponent<?>> {
   DataComponentMap EMPTY = new DataComponentMap() {
      @Override
      public Iterator<TypedDataComponent<?>> iterator() {
         return Collections.emptyIterator();
      }

      @Override
      public Set<DataComponentType<?>> keySet() {
         return Set.of();
      }

      @Nullable
      @Override
      public <T> T get(DataComponentType<? extends T> var1) {
         return null;
      }
   };
   Codec<DataComponentMap> CODEC = makeCodecFromMap(DataComponentType.VALUE_MAP_CODEC);

   default DataComponentMap filter(final Predicate<DataComponentType<?>> arg0_mb261e8dc32b99a17) {
      return new DataComponentMap() {
         @Nullable
         @Override
         public <T> T get(DataComponentType<? extends T> var1) {
            return arg0_mb261e8dc32b99a17.test(var1) ? DataComponentMap.this.get(var1) : null;
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return Sets.filter(DataComponentMap.this.keySet(), arg0_mb261e8dc32b99a17::test);
         }
      };
   }

   default <T> T getOrDefault(DataComponentType<? extends T> arg0_m328ca0cc35158092, T arg1_m328ca0cc35158092) {
      T local3_1_m328ca0cc35158092 = this.get(arg0_m328ca0cc35158092);
      return local3_1_m328ca0cc35158092 != null ? local3_1_m328ca0cc35158092 : arg1_m328ca0cc35158092;
   }

   static DataComponentMap.Builder builder() {
      return new DataComponentMap.Builder();
   }

   default boolean isEmpty() {
      return this.size() == 0;
   }

   default boolean has(DataComponentType<?> arg0_mf179f1cf468f60f0) {
      return this.get(arg0_mf179f1cf468f60f0) != null;
   }

   Set<DataComponentType<?>> keySet();

   static DataComponentMap composite(final DataComponentMap arg0_m07f98f79b9c50a6b, final DataComponentMap arg1_m07f98f79b9c50a6b) {
      return new DataComponentMap() {
         @Nullable
         @Override
         public <T> T get(DataComponentType<? extends T> var1) {
            Object var2 = arg1_m07f98f79b9c50a6b.get(var1);
            return (T)(var2 != null ? var2 : arg0_m07f98f79b9c50a6b.get(var1));
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return Sets.union(arg0_m07f98f79b9c50a6b.keySet(), arg1_m07f98f79b9c50a6b.keySet());
         }
      };
   }

   static Codec<DataComponentMap> makeCodecFromMap(Codec<Map<DataComponentType<?>, Object>> arg0_m04b87b95a551ac5a) {
      return arg0_m04b87b95a551ac5a.flatComapMap(DataComponentMap.Builder::buildFromMapTrusted, arg0_m504727dad20ebe60 -> {
         int local1_1_m504727dad20ebe60 = arg0_m504727dad20ebe60.size();
         if (local1_1_m504727dad20ebe60 == 0) {
            return DataResult.success(Reference2ObjectMaps.emptyMap());
         }

         Reference2ObjectMap<DataComponentType<?>, Object> local2_3_m504727dad20ebe60 = new Reference2ObjectArrayMap<>(local1_1_m504727dad20ebe60);

         for (TypedDataComponent<?> local4_5_m504727dad20ebe60 : arg0_m504727dad20ebe60) {
            if (!local4_5_m504727dad20ebe60.type().isTransient()) {
               local2_3_m504727dad20ebe60.put(local4_5_m504727dad20ebe60.type(), local4_5_m504727dad20ebe60.value());
            }
         }

         return DataResult.success(local2_3_m504727dad20ebe60);
      });
   }

   static Codec<DataComponentMap> makeCodec(Codec<DataComponentType<?>> arg0_m1bc408f12b0caa9a) {
      return makeCodecFromMap(Codec.dispatchedMap(arg0_m1bc408f12b0caa9a, DataComponentType::codecOrThrow));
   }

   @Nullable
   default <T> TypedDataComponent<T> getTyped(DataComponentType<T> arg0_m5c3c392cd372637e) {
      T local2_1_m5c3c392cd372637e = this.get(arg0_m5c3c392cd372637e);
      return local2_1_m5c3c392cd372637e != null ? new TypedDataComponent<>(arg0_m5c3c392cd372637e, local2_1_m5c3c392cd372637e) : null;
   }

   @Override
   default Iterator<TypedDataComponent<?>> iterator() {
      return Iterators.transform(
         this.keySet().iterator(), arg0_m67a8fa5c88f2771b -> Objects.requireNonNull(this.getTyped((DataComponentType<?>)arg0_m67a8fa5c88f2771b))
      );
   }

   @Nullable
   <T> T get(DataComponentType<? extends T> var1);

   default Stream<TypedDataComponent<?>> stream() {
      return StreamSupport.stream(Spliterators.spliterator(this.iterator(), this.size(), 1345), false);
   }

   default int size() {
      return this.keySet().size();
   }

   class Builder {
      private final Reference2ObjectMap<DataComponentType<?>, Object> map = new Reference2ObjectArrayMap<>();

      private static DataComponentMap buildFromMapTrusted(Map<DataComponentType<?>, Object> var0) {
         if (var0.isEmpty()) {
            return DataComponentMap.EMPTY;
         } else {
            return var0.size() < 8
               ? new DataComponentMap.Builder.SimpleMap(new Reference2ObjectArrayMap<>(var0))
               : new DataComponentMap.Builder.SimpleMap(new Reference2ObjectOpenHashMap<>(var0));
         }
      }

      public DataComponentMap.Builder addAll(DataComponentMap var1) {
         for (net.minecraft.core.component.TypedDataComponent<?> var3 : var1) {
            this.map.put(var3.type(), var3.value());
         }

         return this;
      }

      public <T> DataComponentMap.Builder set(DataComponentType<T> var1, @Nullable T var2) {
         this.setUnchecked(var1, var2);
         return this;
      }

      Builder() {
      }

      <T> void setUnchecked(DataComponentType<T> var1, @Nullable Object var2) {
         if (var2 != null) {
            this.map.put(var1, var2);
         } else {
            this.map.remove(var1);
         }
      }

      public DataComponentMap build() {
         return buildFromMapTrusted(this.map);
      }

      record SimpleMap(Reference2ObjectMap<DataComponentType<?>, Object> map) implements DataComponentMap {
         @Override
         public boolean has(DataComponentType<?> var1) {
            return this.map.containsKey(var1);
         }

         @Override
         public int size() {
            return this.map.size();
         }

         @Override
         public String toString() {
            return this.map.toString();
         }

         @Nullable
         @Override
         public <T> T get(DataComponentType<? extends T> var1) {
            return (T)this.map.get(var1);
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return this.map.keySet();
         }

         @Override
         public Iterator<TypedDataComponent<?>> iterator() {
            return Iterators.transform(Reference2ObjectMaps.fastIterator(this.map), TypedDataComponent::fromEntryUnchecked);
         }
      }
   }
}
