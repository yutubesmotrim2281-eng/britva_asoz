package net.minecraft.core.component;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;

public final class DataComponentPatch {
   public static final DataComponentPatch EMPTY = new DataComponentPatch(Reference2ObjectMaps.emptyMap());
   public static final Codec<DataComponentPatch> CODEC = Codec.<DataComponentPatch.PatchKey, Object>dispatchedMap(DataComponentPatch.PatchKey.CODEC, key -> (Codec<Object>)key.valueCodec())
      .xmap(arg0_m5a3b9ee90f666be6 -> {
         if (arg0_m5a3b9ee90f666be6.isEmpty()) {
            return EMPTY;
         }

         Reference2ObjectMap<DataComponentType<?>, Optional<?>> local1_2_m5a3b9ee90f666be6 = new Reference2ObjectArrayMap<>(arg0_m5a3b9ee90f666be6.size());

         for (Entry<DataComponentPatch.PatchKey, ?> local3_4_m5a3b9ee90f666be6 : arg0_m5a3b9ee90f666be6.entrySet()) {
            DataComponentPatch.PatchKey local4_5_m5a3b9ee90f666be6 = local3_4_m5a3b9ee90f666be6.getKey();
            if (local4_5_m5a3b9ee90f666be6.removed()) {
               local1_2_m5a3b9ee90f666be6.put(local4_5_m5a3b9ee90f666be6.type(), Optional.empty());
            } else {
               local1_2_m5a3b9ee90f666be6.put(local4_5_m5a3b9ee90f666be6.type(), Optional.of(local3_4_m5a3b9ee90f666be6.getValue()));
            }
         }

         return new DataComponentPatch(local1_2_m5a3b9ee90f666be6);
      }, arg0_m916fa76ebde56d3c -> {
         Reference2ObjectMap<DataComponentPatch.PatchKey, Object> local1_1_m916fa76ebde56d3c = new Reference2ObjectArrayMap<>(arg0_m916fa76ebde56d3c.map.size());

         for (Entry<DataComponentType<?>, Optional<?>> local3_3_m916fa76ebde56d3c : Reference2ObjectMaps.fastIterable(arg0_m916fa76ebde56d3c.map)) {
            DataComponentType<?> local4_4_m916fa76ebde56d3c = local3_3_m916fa76ebde56d3c.getKey();
            if (!local4_4_m916fa76ebde56d3c.isTransient()) {
               Optional<?> local5_5_m916fa76ebde56d3c = local3_3_m916fa76ebde56d3c.getValue();
               if (local5_5_m916fa76ebde56d3c.isPresent()) {
                  local1_1_m916fa76ebde56d3c.put(new DataComponentPatch.PatchKey(local4_4_m916fa76ebde56d3c, false), local5_5_m916fa76ebde56d3c.get());
               } else {
                  local1_1_m916fa76ebde56d3c.put(new DataComponentPatch.PatchKey(local4_4_m916fa76ebde56d3c, true), Unit.INSTANCE);
               }
            }
         }

         return local1_1_m916fa76ebde56d3c;
      });
   public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>() {
      public DataComponentPatch decode(RegistryFriendlyByteBuf arg0_m807962d637b3cff7) {
         int local2_1_m807962d637b3cff7 = arg0_m807962d637b3cff7.readVarInt();
         int local3_2_m807962d637b3cff7 = arg0_m807962d637b3cff7.readVarInt();
         if (local2_1_m807962d637b3cff7 == 0 && local3_2_m807962d637b3cff7 == 0) {
            return DataComponentPatch.EMPTY;
         }

         int local4_4_m807962d637b3cff7 = local2_1_m807962d637b3cff7 + local3_2_m807962d637b3cff7;
         Reference2ObjectMap<DataComponentType<?>, Optional<?>> local5_5_m807962d637b3cff7 = new Reference2ObjectArrayMap<>(
            Math.min(local4_4_m807962d637b3cff7, 65536)
         );

         for (int local6_6_m807962d637b3cff7 = 0; local6_6_m807962d637b3cff7 < local2_1_m807962d637b3cff7; local6_6_m807962d637b3cff7++) {
            DataComponentType<?> local7_7_m807962d637b3cff7 = DataComponentType.STREAM_CODEC.decode(arg0_m807962d637b3cff7);
            Object local8_8_m807962d637b3cff7 = local7_7_m807962d637b3cff7.streamCodec().decode(arg0_m807962d637b3cff7);
            local5_5_m807962d637b3cff7.put(local7_7_m807962d637b3cff7, Optional.of(local8_8_m807962d637b3cff7));
         }

         for (int local6_11_m807962d637b3cff7 = 0; local6_11_m807962d637b3cff7 < local3_2_m807962d637b3cff7; local6_11_m807962d637b3cff7++) {
            DataComponentType<?> local7_12_m807962d637b3cff7 = DataComponentType.STREAM_CODEC.decode(arg0_m807962d637b3cff7);
            local5_5_m807962d637b3cff7.put(local7_12_m807962d637b3cff7, Optional.empty());
         }

         return new DataComponentPatch(local5_5_m807962d637b3cff7);
      }

      public void encode(RegistryFriendlyByteBuf arg0_mf004b3f808080e1d, DataComponentPatch arg1_mf004b3f808080e1d) {
         if (arg1_mf004b3f808080e1d.isEmpty()) {
            arg0_mf004b3f808080e1d.writeVarInt(0);
            arg0_mf004b3f808080e1d.writeVarInt(0);
         } else {
            int local3_2_mf004b3f808080e1d = 0;
            int local4_3_mf004b3f808080e1d = 0;

            for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local6_5_mf004b3f808080e1d : Reference2ObjectMaps.fastIterable(
               arg1_mf004b3f808080e1d.map
            )) {
               if (local6_5_mf004b3f808080e1d.getValue().isPresent()) {
                  local3_2_mf004b3f808080e1d++;
               } else {
                  local4_3_mf004b3f808080e1d++;
               }
            }

            arg0_mf004b3f808080e1d.writeVarInt(local3_2_mf004b3f808080e1d);
            arg0_mf004b3f808080e1d.writeVarInt(local4_3_mf004b3f808080e1d);

            for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local6_10_mf004b3f808080e1d : Reference2ObjectMaps.fastIterable(
               arg1_mf004b3f808080e1d.map
            )) {
               Optional<?> local7_11_mf004b3f808080e1d = local6_10_mf004b3f808080e1d.getValue();
               if (local7_11_mf004b3f808080e1d.isPresent()) {
                  DataComponentType<?> local8_12_mf004b3f808080e1d = local6_10_mf004b3f808080e1d.getKey();
                  DataComponentType.STREAM_CODEC.encode(arg0_mf004b3f808080e1d, local8_12_mf004b3f808080e1d);
                  encodeComponent(arg0_mf004b3f808080e1d, local8_12_mf004b3f808080e1d, local7_11_mf004b3f808080e1d.get());
               }
            }

            for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local6_16_mf004b3f808080e1d : Reference2ObjectMaps.fastIterable(
               arg1_mf004b3f808080e1d.map
            )) {
               if (local6_16_mf004b3f808080e1d.getValue().isEmpty()) {
                  DataComponentType<?> local7_17_mf004b3f808080e1d = local6_16_mf004b3f808080e1d.getKey();
                  DataComponentType.STREAM_CODEC.encode(arg0_mf004b3f808080e1d, local7_17_mf004b3f808080e1d);
               }
            }
         }
      }

      private static <T> void encodeComponent(
         RegistryFriendlyByteBuf arg0_m0715e2006e7a98b3, DataComponentType<T> arg1_m0715e2006e7a98b3, Object arg2_m0715e2006e7a98b3
      ) {
         arg1_m0715e2006e7a98b3.streamCodec().encode(arg0_m0715e2006e7a98b3, (T)arg2_m0715e2006e7a98b3);
      }
   };
   private static final String REMOVED_PREFIX = "!";
   final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map;

   @Override
   public String toString() {
      return toString(this.map);
   }

   public DataComponentPatch forget(Predicate<DataComponentType<?>> arg0_m2e4b0418931421fb) {
      if (this.isEmpty()) {
         return EMPTY;
      }

      Reference2ObjectMap<DataComponentType<?>, Optional<?>> local2_2_m2e4b0418931421fb = new Reference2ObjectArrayMap<>(this.map);
      local2_2_m2e4b0418931421fb.keySet().removeIf(arg0_m2e4b0418931421fb);
      return local2_2_m2e4b0418931421fb.isEmpty() ? EMPTY : new DataComponentPatch(local2_2_m2e4b0418931421fb);
   }

   public DataComponentPatch.SplitResult split() {
      if (this.isEmpty()) {
         return DataComponentPatch.SplitResult.EMPTY;
      }

      DataComponentMap.Builder local1_2_m8655827a7ea53587 = DataComponentMap.builder();
      Set<DataComponentType<?>> local2_3_m8655827a7ea53587 = Sets.newIdentityHashSet();
      this.map.forEach((arg2_ma0077e5835074f45, arg3_ma0077e5835074f45) -> {
         if (arg3_ma0077e5835074f45.isPresent()) {
            local1_2_m8655827a7ea53587.setUnchecked((DataComponentType<?>)arg2_ma0077e5835074f45, arg3_ma0077e5835074f45.get());
         } else {
            local2_3_m8655827a7ea53587.add((DataComponentType<?>)arg2_ma0077e5835074f45);
         }
      });
      return new DataComponentPatch.SplitResult(local1_2_m8655827a7ea53587.build(), local2_3_m8655827a7ea53587);
   }

   public Set<Entry<DataComponentType<?>, Optional<?>>> entrySet() {
      return this.map.entrySet();
   }

   @Nullable
   public <T> Optional<? extends T> get(DataComponentType<? extends T> arg0_m5c965e16621e8017) {
      return (Optional<? extends T>)this.map.get(arg0_m5c965e16621e8017);
   }

   public int size() {
      return this.map.size();
   }

   @Override
   public boolean equals(Object arg0_m5f342fb83bc14ac6) {
      return this == arg0_m5f342fb83bc14ac6
         ? true
         : arg0_m5f342fb83bc14ac6 instanceof DataComponentPatch local2_2_m5f342fb83bc14ac6 && this.map.equals(local2_2_m5f342fb83bc14ac6.map);
   }

   static String toString(Reference2ObjectMap<DataComponentType<?>, Optional<?>> arg0_mfd7123e246659c8d) {
      StringBuilder local1_1_mfd7123e246659c8d = new StringBuilder();
      local1_1_mfd7123e246659c8d.append('{');
      boolean local2_2_mfd7123e246659c8d = true;

      for (Entry<DataComponentType<?>, Optional<?>> local4_4_mfd7123e246659c8d : Reference2ObjectMaps.fastIterable(arg0_mfd7123e246659c8d)) {
         if (local2_2_mfd7123e246659c8d) {
            local2_2_mfd7123e246659c8d = false;
         } else {
            local1_1_mfd7123e246659c8d.append(", ");
         }

         Optional<?> local5_7_mfd7123e246659c8d = local4_4_mfd7123e246659c8d.getValue();
         if (local5_7_mfd7123e246659c8d.isPresent()) {
            local1_1_mfd7123e246659c8d.append(local4_4_mfd7123e246659c8d.getKey());
            local1_1_mfd7123e246659c8d.append("=>");
            local1_1_mfd7123e246659c8d.append(local5_7_mfd7123e246659c8d.get());
         } else {
            local1_1_mfd7123e246659c8d.append("!");
            local1_1_mfd7123e246659c8d.append(local4_4_mfd7123e246659c8d.getKey());
         }
      }

      local1_1_mfd7123e246659c8d.append('}');
      return local1_1_mfd7123e246659c8d.toString();
   }

   @Override
   public int hashCode() {
      return this.map.hashCode();
   }

   DataComponentPatch(Reference2ObjectMap<DataComponentType<?>, Optional<?>> arg0_mca901095c93bad3d) {
      this.map = arg0_mca901095c93bad3d;
   }

   public static DataComponentPatch.Builder builder() {
      return new DataComponentPatch.Builder();
   }

   public boolean isEmpty() {
      return this.map.isEmpty();
   }

   public static class Builder {
      private final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<>();

      public <T> DataComponentPatch.Builder set(TypedDataComponent<T> var1) {
         return this.set(var1.type(), var1.value());
      }

      Builder() {
      }

      public <T> DataComponentPatch.Builder set(DataComponentType<T> var1, T var2) {
         this.map.put(var1, Optional.of(var2));
         return this;
      }

      public <T> DataComponentPatch.Builder remove(DataComponentType<T> var1) {
         this.map.put(var1, Optional.empty());
         return this;
      }

      public DataComponentPatch build() {
         return this.map.isEmpty() ? DataComponentPatch.EMPTY : new DataComponentPatch(this.map);
      }
   }

   record PatchKey(DataComponentType<?> type, boolean removed) {
      public static final Codec<DataComponentPatch.PatchKey> CODEC = Codec.STRING
         .flatXmap(
            arg0_m3f47cca6227f272a -> {
               boolean local1_1_m3f47cca6227f272a = arg0_m3f47cca6227f272a.startsWith("!");
               if (local1_1_m3f47cca6227f272a) {
                  arg0_m3f47cca6227f272a = arg0_m3f47cca6227f272a.substring("!".length());
               }

               ResourceLocation local2_3_m3f47cca6227f272a = ResourceLocation.tryParse(arg0_m3f47cca6227f272a);
               DataComponentType<?> local3_4_m3f47cca6227f272a = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(local2_3_m3f47cca6227f272a);
               if (local3_4_m3f47cca6227f272a == null) {
                  return DataResult.error(() -> "No component with type: '" + local2_3_m3f47cca6227f272a + "'");
               } else {
                  return local3_4_m3f47cca6227f272a.isTransient()
                     ? DataResult.error(() -> "'" + local2_3_m3f47cca6227f272a + "' is not a persistent component")
                     : DataResult.success(new DataComponentPatch.PatchKey(local3_4_m3f47cca6227f272a, local1_1_m3f47cca6227f272a));
               }
            },
            arg0_m579ad7a3babcbb4b -> {
               DataComponentType<?> local1_1_m579ad7a3babcbb4b = arg0_m579ad7a3babcbb4b.type();
               ResourceLocation local2_2_m579ad7a3babcbb4b = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(local1_1_m579ad7a3babcbb4b);
               return local2_2_m579ad7a3babcbb4b == null
                  ? DataResult.error(() -> "Unregistered component: " + local1_1_m579ad7a3babcbb4b)
                  : DataResult.success(arg0_m579ad7a3babcbb4b.removed() ? "!" + local2_2_m579ad7a3babcbb4b : local2_2_m579ad7a3babcbb4b.toString());
            }
         );

      public Codec<?> valueCodec() {
         return this.removed ? Codec.EMPTY.codec() : this.type.codecOrThrow();
      }
   }

   public record SplitResult(DataComponentMap added, Set<DataComponentType<?>> removed) {
      public static final DataComponentPatch.SplitResult EMPTY = new DataComponentPatch.SplitResult(DataComponentMap.EMPTY, Set.of());
   }
}
