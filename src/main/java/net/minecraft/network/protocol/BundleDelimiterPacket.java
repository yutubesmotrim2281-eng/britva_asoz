package net.minecraft.network.protocol;

import net.minecraft.network.PacketListener;

public abstract class BundleDelimiterPacket<T extends PacketListener> implements Packet<T> {
   @Override
   public abstract PacketType<? extends BundleDelimiterPacket<T>> type();

   @Override
   public final void handle(T var1) {
      throw new AssertionError("This packet should be handled by pipeline");
   }
}
