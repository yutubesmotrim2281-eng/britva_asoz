package net.minecraft.network.codec;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.network.VarInt;

public class IdDispatchCodec<B extends ByteBuf, V, T> implements StreamCodec<B, V> {
   private static final int UNKNOWN_TYPE = -1;
   private final Function<V, ? extends T> typeGetter;
   private final List<IdDispatchCodec.Entry<B, V, T>> byId;
   private final Object2IntMap<T> toId;

   public static <B extends ByteBuf, V, T> IdDispatchCodec.Builder<B, V, T> builder(Function<V, ? extends T> arg0_m24ba0a90ac415ca0) {
      return new IdDispatchCodec.Builder<>(arg0_m24ba0a90ac415ca0);
   }

   IdDispatchCodec(
      Function<V, ? extends T> arg0_m9f4a5c8d40ecbc42, List<IdDispatchCodec.Entry<B, V, T>> arg1_m9f4a5c8d40ecbc42, Object2IntMap<T> arg2_m9f4a5c8d40ecbc42
   ) {
      this.typeGetter = arg0_m9f4a5c8d40ecbc42;
      this.byId = arg1_m9f4a5c8d40ecbc42;
      this.toId = arg2_m9f4a5c8d40ecbc42;
   }

   public void encode(B arg0_mbed6c05a5522d5b8, V arg1_mbed6c05a5522d5b8) {
      T local3_1_mbed6c05a5522d5b8 = (T)this.typeGetter.apply(arg1_mbed6c05a5522d5b8);
      int local4_2_mbed6c05a5522d5b8 = this.toId.getOrDefault(local3_1_mbed6c05a5522d5b8, -1);
      if (local4_2_mbed6c05a5522d5b8 == -1) {
         throw new EncoderException("Sending unknown packet '" + local3_1_mbed6c05a5522d5b8 + "'");
      }

      VarInt.write(arg0_mbed6c05a5522d5b8, local4_2_mbed6c05a5522d5b8);
      IdDispatchCodec.Entry<B, V, T> local5_4_mbed6c05a5522d5b8 = this.byId.get(local4_2_mbed6c05a5522d5b8);

      try {
         StreamCodec<? super B, V> local6_5_mbed6c05a5522d5b8 = (StreamCodec<? super B, V>)local5_4_mbed6c05a5522d5b8.serializer;
         local6_5_mbed6c05a5522d5b8.encode(arg0_mbed6c05a5522d5b8, arg1_mbed6c05a5522d5b8);
      } catch (Exception local6_8_mbed6c05a5522d5b8) {
         throw new EncoderException("Failed to encode packet '" + local3_1_mbed6c05a5522d5b8 + "'", local6_8_mbed6c05a5522d5b8);
      }
   }

   public V decode(B arg0_ma3b555bf80328d3f) {
      int local2_1_ma3b555bf80328d3f = VarInt.read(arg0_ma3b555bf80328d3f);
      if (local2_1_ma3b555bf80328d3f >= 0 && local2_1_ma3b555bf80328d3f < this.byId.size()) {
         IdDispatchCodec.Entry<B, V, T> local3_2_ma3b555bf80328d3f = this.byId.get(local2_1_ma3b555bf80328d3f);

         try {
            return (V)local3_2_ma3b555bf80328d3f.serializer.decode(arg0_ma3b555bf80328d3f);
         } catch (Exception local4_5_ma3b555bf80328d3f) {
            throw new DecoderException("Failed to decode packet '" + local3_2_ma3b555bf80328d3f.type + "'", local4_5_ma3b555bf80328d3f);
         }
      } else {
         throw new DecoderException("Received unknown packet id " + local2_1_ma3b555bf80328d3f);
      }
   }

   public static class Builder<B extends ByteBuf, V, T> {
      private final List<IdDispatchCodec.Entry<B, V, T>> entries = new ArrayList<>();
      private final Function<V, ? extends T> typeGetter;

      public IdDispatchCodec.Builder<B, V, T> add(T arg0_m532fe62ccb952d3b, StreamCodec<? super B, ? extends V> arg1_m532fe62ccb952d3b) {
         this.entries.add(new IdDispatchCodec.Entry<>(arg1_m532fe62ccb952d3b, arg0_m532fe62ccb952d3b));
         return this;
      }

      Builder(Function<V, ? extends T> arg0_m77058432e45d74cf) {
         this.typeGetter = arg0_m77058432e45d74cf;
      }

      public IdDispatchCodec<B, V, T> build() {
         Object2IntOpenHashMap<T> local1_1_m04016ca12204c1ca = new Object2IntOpenHashMap<>();
         local1_1_m04016ca12204c1ca.defaultReturnValue(-2);

         for (IdDispatchCodec.Entry<B, V, T> local3_3_m04016ca12204c1ca : this.entries) {
            int local4_4_m04016ca12204c1ca = local1_1_m04016ca12204c1ca.size();
            int local5_5_m04016ca12204c1ca = local1_1_m04016ca12204c1ca.putIfAbsent(local3_3_m04016ca12204c1ca.type, local4_4_m04016ca12204c1ca);
            if (local5_5_m04016ca12204c1ca != -2) {
               throw new IllegalStateException("Duplicate registration for type " + local3_3_m04016ca12204c1ca.type);
            }
         }

         return new IdDispatchCodec<>(this.typeGetter, List.copyOf(this.entries), local1_1_m04016ca12204c1ca);
      }
   }

   record Entry<B, V, T>(StreamCodec<? super B, ? extends V> serializer, T type) {
   }
}
