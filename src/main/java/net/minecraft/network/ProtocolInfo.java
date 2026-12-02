package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.VisibleForDebug;

public interface ProtocolInfo<T extends PacketListener> {
   @Nullable
   BundlerInfo bundlerInfo();

   StreamCodec<ByteBuf, Packet<? super T>> codec();

   PacketFlow flow();

   ConnectionProtocol id();

   interface Unbound<T extends PacketListener, B extends ByteBuf> {
      PacketFlow flow();

      ProtocolInfo<T> bind(Function<ByteBuf, B> var1);

      @net.minecraft.util.VisibleForDebug
      void listPackets(ProtocolInfo.Unbound.PacketVisitor var1);

      ConnectionProtocol id();

      @FunctionalInterface
      interface PacketVisitor {
         void accept(PacketType<?> var1, int var2);
      }
   }
}
