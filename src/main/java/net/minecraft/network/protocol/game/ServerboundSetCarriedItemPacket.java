package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundSetCarriedItemPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSetCarriedItemPacket> STREAM_CODEC = Packet.codec(
      ServerboundSetCarriedItemPacket::write, ServerboundSetCarriedItemPacket::new
   );
   private final int slot;

   public int getSlot() {
      return this.slot;
   }

   private ServerboundSetCarriedItemPacket(FriendlyByteBuf arg0_md0c9c869b3a43695) {
      this.slot = arg0_md0c9c869b3a43695.readShort();
   }

   private void write(FriendlyByteBuf arg0_m236f6ccf82561a75) {
      arg0_m236f6ccf82561a75.writeShort(this.slot);
   }

   public void handle(ServerGamePacketListener arg0_m7749aefade7f5367) {
      arg0_m7749aefade7f5367.handleSetCarriedItem(this);
   }

   @Override
   public PacketType<ServerboundSetCarriedItemPacket> type() {
      return GamePacketTypes.SERVERBOUND_SET_CARRIED_ITEM;
   }

   public ServerboundSetCarriedItemPacket(int arg0_m0f06468c2b014004) {
      this.slot = arg0_m0f06468c2b014004;
   }
}
