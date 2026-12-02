package net.minecraft.network.protocol;

import net.minecraft.network.PacketListener;

public abstract class BundlePacket<T extends PacketListener> implements Packet<T> {
   private final Iterable<Packet<? super T>> packets;

   @Override
   public abstract PacketType<? extends BundlePacket<T>> type();

   public final Iterable<Packet<? super T>> subPackets() {
      return this.packets;
   }

   protected BundlePacket(Iterable<Packet<? super T>> var1) {
      this.packets = var1;
   }
}
