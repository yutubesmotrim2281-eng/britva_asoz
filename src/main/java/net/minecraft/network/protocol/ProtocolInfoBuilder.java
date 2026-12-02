package net.minecraft.network.protocol;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.ClientboundPacketListener;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.codec.StreamCodec;

public class ProtocolInfoBuilder<T extends PacketListener, B extends ByteBuf> {
   final ConnectionProtocol protocol;
   final PacketFlow flow;
   private final List<ProtocolInfoBuilder.CodecEntry<T, ?, B>> codecs = new ArrayList<>();
   @Nullable
   private BundlerInfo bundlerInfo;

   public ProtocolInfo.Unbound<T, B> buildUnbound() {
      final java.util.List<net.minecraft.network.protocol.ProtocolInfoBuilder.CodecEntry<T,?,B>> var1 = List.copyOf(this.codecs);
      final BundlerInfo var2 = this.bundlerInfo;
      return new ProtocolInfo.Unbound<T, B>() {
         @Override
         public ConnectionProtocol id() {
            return ProtocolInfoBuilder.this.protocol;
         }

         @Override
         public void listPackets(ProtocolInfo.Unbound.PacketVisitor arg0_m3afb04ebc4cd44dd) {
            for (int local2_1_m3afb04ebc4cd44dd = 0; local2_1_m3afb04ebc4cd44dd < var1.size(); local2_1_m3afb04ebc4cd44dd++) {
               ProtocolInfoBuilder.CodecEntry<T, ?, B> local3_2_m3afb04ebc4cd44dd = (ProtocolInfoBuilder.CodecEntry<T, ?, B>)var1.get(
                  local2_1_m3afb04ebc4cd44dd
               );
               arg0_m3afb04ebc4cd44dd.accept(local3_2_m3afb04ebc4cd44dd.type, local2_1_m3afb04ebc4cd44dd);
            }
         }

         @Override
         public PacketFlow flow() {
            return ProtocolInfoBuilder.this.flow;
         }

         @Override
         public ProtocolInfo<T> bind(Function<ByteBuf, B> arg0_m8323b0579c17fcfc) {
            return new ProtocolInfoBuilder.Implementation<>(
               ProtocolInfoBuilder.this.protocol, ProtocolInfoBuilder.this.flow, ProtocolInfoBuilder.this.buildPacketCodec(arg0_m8323b0579c17fcfc, var1), var2
            );
         }
      };
   }

   private static <L extends PacketListener, B extends ByteBuf> ProtocolInfo.Unbound<L, B> protocol(
      ConnectionProtocol var0, PacketFlow var1, Consumer<ProtocolInfoBuilder<L, B>> var2
   ) {
      ProtocolInfoBuilder var3 = new ProtocolInfoBuilder(var0, var1);
      var2.accept(var3);
      return var3.buildUnbound();
   }

   public static <T extends ClientboundPacketListener, B extends ByteBuf> ProtocolInfo.Unbound<T, B> clientboundProtocol(
      ConnectionProtocol var0, Consumer<ProtocolInfoBuilder<T, B>> var1
   ) {
      return protocol(var0, PacketFlow.CLIENTBOUND, var1);
   }

   public <P extends BundlePacket<? super T>, D extends BundleDelimiterPacket<? super T>> ProtocolInfoBuilder<T, B> withBundlePacket(
      PacketType<P> var1, Function<Iterable<Packet<? super T>>, P> var2, D var3
   ) {
      StreamCodec var4 = StreamCodec.unit(var3);
      PacketType var5 = var3.type();
      this.codecs.add(new ProtocolInfoBuilder.CodecEntry<>(var5, var4));
      this.bundlerInfo = BundlerInfo.createForPacket(var1, var2, var3);
      return this;
   }

   StreamCodec<ByteBuf, Packet<? super T>> buildPacketCodec(Function<ByteBuf, B> var1, List<ProtocolInfoBuilder.CodecEntry<T, ?, B>> var2) {
      ProtocolCodecBuilder var3 = new ProtocolCodecBuilder(this.flow);

      for (net.minecraft.network.protocol.ProtocolInfoBuilder.CodecEntry<T,?,B> var5 : var2) {
         var5.addToBuilder(var3, var1);
      }

      return var3.build();
   }

   public static <T extends ServerboundPacketListener, B extends ByteBuf> ProtocolInfo.Unbound<T, B> serverboundProtocol(
      ConnectionProtocol var0, Consumer<ProtocolInfoBuilder<T, B>> var1
   ) {
      return protocol(var0, PacketFlow.SERVERBOUND, var1);
   }

   public <P extends Packet<? super T>> ProtocolInfoBuilder<T, B> addPacket(PacketType<P> var1, StreamCodec<? super B, P> var2) {
      this.codecs.add(new ProtocolInfoBuilder.CodecEntry<>(var1, var2));
      return this;
   }

   public ProtocolInfoBuilder(ConnectionProtocol var1, PacketFlow var2) {
      this.protocol = var1;
      this.flow = var2;
   }

   public ProtocolInfo<T> build(Function<ByteBuf, B> var1) {
      return new ProtocolInfoBuilder.Implementation<>(this.protocol, this.flow, this.buildPacketCodec(var1, this.codecs), this.bundlerInfo);
   }

   record CodecEntry<T extends PacketListener, P extends Packet<? super T>, B extends ByteBuf>(PacketType<P> type, StreamCodec<? super B, P> serializer) {
      public void addToBuilder(ProtocolCodecBuilder<ByteBuf, T> var1, Function<ByteBuf, B> var2) {
         net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf,P> var3 = this.serializer.mapStream(var2);
         var1.add(this.type, var3);
      }
   }

   record Implementation<L extends PacketListener>(
      ConnectionProtocol id, PacketFlow flow, StreamCodec<ByteBuf, Packet<? super L>> codec, @Nullable BundlerInfo bundlerInfo
   ) implements ProtocolInfo<L> {
   }
}
