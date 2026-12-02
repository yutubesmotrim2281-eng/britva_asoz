package net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundBundlePacket extends BundlePacket<ClientGamePacketListener> {
   public void handle(ClientGamePacketListener var1) {
      var1.handleBundlePacket(this);
   }

   @Override
   public PacketType<ClientboundBundlePacket> type() {
      return GamePacketTypes.CLIENTBOUND_BUNDLE;
   }

   public ClientboundBundlePacket(Iterable<Packet<? super ClientGamePacketListener>> var1) {
      super(var1);
   }
}
