package net.minecraft.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.Tag;

public class EncoderCache {
   final LoadingCache<EncoderCache.Key<?, ?>, DataResult<?>> cache;

   public <A> Codec<A> wrap(final Codec<A> arg0_m94871deb1834c39e) {
      return new Codec<A>() {
         @Override
         public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> var1, T var2) {
            return arg0_m94871deb1834c39e.decode(var1, (T)var2);
         }

         @Override
         public <T> DataResult<T> encode(A var1, DynamicOps<T> var2, T var3) {
            return (DataResult<T>) EncoderCache.this.cache
               .getUnchecked(new EncoderCache.Key<>(arg0_m94871deb1834c39e, (A)var1, var2))
               .map(var0 -> var0 instanceof Tag var1x ? var1x.copy() : var0);
         }
      };
   }

   public EncoderCache(int arg0_m3134a777743b3d74) {
      this.cache = CacheBuilder.newBuilder()
         .maximumSize(arg0_m3134a777743b3d74)
         .concurrencyLevel(1)
         .softValues()
         .build(new CacheLoader<EncoderCache.Key<?, ?>, DataResult<?>>() {
            public DataResult<?> load(EncoderCache.Key<?, ?> var1) {
               return var1.resolve();
            }
         });
   }

   record Key<A, T>(Codec<A> codec, A value, DynamicOps<T> ops) {
      @Override
      public boolean equals(Object arg0_m82da4795e12e4db9) {
         if (this == arg0_m82da4795e12e4db9) {
            return true;
         } else {
            return arg0_m82da4795e12e4db9 instanceof EncoderCache.Key<?, ?> local2_2_m82da4795e12e4db9
               ? this.codec == local2_2_m82da4795e12e4db9.codec
                  && this.value.equals(local2_2_m82da4795e12e4db9.value)
                  && this.ops.equals(local2_2_m82da4795e12e4db9.ops)
               : false;
         }
      }

      @Override
      public int hashCode() {
         int local1_1_m60a6336ca566a26e = System.identityHashCode(this.codec);
         local1_1_m60a6336ca566a26e = 31 * local1_1_m60a6336ca566a26e + this.value.hashCode();
         return 31 * local1_1_m60a6336ca566a26e + this.ops.hashCode();
      }

      public DataResult<T> resolve() {
         return this.codec.encodeStart(this.ops, this.value);
      }
   }
}
