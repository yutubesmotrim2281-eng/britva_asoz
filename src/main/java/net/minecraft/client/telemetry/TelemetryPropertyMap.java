package net.minecraft.client.telemetry;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TelemetryPropertyMap {
   final Map<TelemetryProperty<?>, Object> entries;

   public Set<TelemetryProperty<?>> propertySet() {
      return this.entries.keySet();
   }

   TelemetryPropertyMap(Map<TelemetryProperty<?>, Object> var1) {
      this.entries = var1;
   }

   @Override
   public String toString() {
      return this.entries.toString();
   }

   @Nullable
   public <T> T get(TelemetryProperty<T> var1) {
      return (T)this.entries.get(var1);
   }

   public static MapCodec<TelemetryPropertyMap> createCodec(final List<TelemetryProperty<?>> var0) {
      return new MapCodec<TelemetryPropertyMap>() {
         public <T> RecordBuilder<T> encode(TelemetryPropertyMap var1, DynamicOps<T> var2, RecordBuilder<T> var3) {
            com.mojang.serialization.RecordBuilder<T> var4 = var3;

            for (net.minecraft.client.telemetry.TelemetryProperty<?> var6 : var0) {
               var4 = this.encodeProperty(var1, var4, var6);
            }

            return var4;
         }

         private <T, V> RecordBuilder<T> encodeProperty(TelemetryPropertyMap var1, RecordBuilder<T> var2, TelemetryProperty<V> var3) {
            V var4 = var1.get(var3);
            return var4 != null ? var2.add(var3.id(), var4, var3.codec()) : var2;
         }

         private <T, V> DataResult<TelemetryPropertyMap.Builder> decodeProperty(
            DataResult<TelemetryPropertyMap.Builder> var1, DynamicOps<T> var2, MapLike<T> var3, TelemetryProperty<V> var4
         ) {
            T var5 = var3.get(var4.id());
            if (var5 != null) {
               com.mojang.serialization.DataResult<V> var6 = var4.codec().parse(var2, var5);
               return var1.apply2stable((var1x, var2x) -> var1x.put(var4, var2x), var6);
            } else {
               return var1;
            }
         }

         @Override
         public <T> Stream<T> keys(DynamicOps<T> var1) {
            return var0.stream().map(TelemetryProperty::id).map(var1::createString);
         }

         @Override
         public <T> DataResult<TelemetryPropertyMap> decode(DynamicOps<T> var1, MapLike<T> var2) {
            com.mojang.serialization.DataResult<net.minecraft.client.telemetry.TelemetryPropertyMap.Builder> var3 = DataResult.success(new TelemetryPropertyMap.Builder());

            for (net.minecraft.client.telemetry.TelemetryProperty<?> var5 : var0) {
               var3 = this.decodeProperty(var3, var1, var2, var5);
            }

            return var3.map(TelemetryPropertyMap.Builder::build);
         }
      };
   }

   public static TelemetryPropertyMap.Builder builder() {
      return new TelemetryPropertyMap.Builder();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Map<TelemetryProperty<?>, Object> entries = new Reference2ObjectOpenHashMap<>();

      public <T> TelemetryPropertyMap.Builder putIfNotNull(TelemetryProperty<T> var1, @Nullable T var2) {
         if (var2 != null) {
            this.entries.put(var1, var2);
         }

         return this;
      }

      public TelemetryPropertyMap build() {
         return new TelemetryPropertyMap(this.entries);
      }

      public TelemetryPropertyMap.Builder putAll(TelemetryPropertyMap var1) {
         this.entries.putAll(var1.entries);
         return this;
      }

      public <T> TelemetryPropertyMap.Builder put(TelemetryProperty<T> var1, T var2) {
         this.entries.put(var1, var2);
         return this;
      }

      Builder() {
      }
   }
}
