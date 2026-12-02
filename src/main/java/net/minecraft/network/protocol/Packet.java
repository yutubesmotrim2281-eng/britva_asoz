package net.minecraft.network.protocol;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketListener;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamMemberEncoder;

public interface Packet<T extends PacketListener> {
   default boolean isSkippable() {
      return false;
   }

   PacketType<? extends Packet<T>> type();

   default boolean isTerminal() {
      return false;
   }

   static <B extends ByteBuf, T extends Packet<?>> StreamCodec<B, T> codec(StreamMemberEncoder<B, T> var0, StreamDecoder<B, T> var1) {
      return StreamCodec.ofMember(var0, var1);
   }

   default boolean sendSilent() {
      if (this != null) {
         Minecraft.getInstance().getConnection().sendPacketWithoutEvent(this);
         return true;
      } else {
         return false;
      }
   }

   void handle(T var1);
}
