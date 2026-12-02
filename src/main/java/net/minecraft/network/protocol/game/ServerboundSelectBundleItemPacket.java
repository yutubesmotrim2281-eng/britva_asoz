package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ServerboundSelectBundleItemPacket(int slotId, int selectedItemIndex) implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSelectBundleItemPacket> STREAM_CODEC = Packet.codec(
      ServerboundSelectBundleItemPacket::write, ServerboundSelectBundleItemPacket::new
   );

   @Override
   public PacketType<ServerboundSelectBundleItemPacket> type() {
      return GamePacketTypes.SERVERBOUND_BUNDLE_ITEM_SELECTED;
   }

   private ServerboundSelectBundleItemPacket(FriendlyByteBuf arg0_m2d09053492242dcd) {
      this(arg0_m2d09053492242dcd.readVarInt(), arg0_m2d09053492242dcd.readVarInt());
   }

   public void handle(ServerGamePacketListener arg0_m151b734bd77b3aef) {
      arg0_m151b734bd77b3aef.handleBundleItemSelectedPacket(this);
   }

   private void write(FriendlyByteBuf arg0_m2be4a0cca28e2373) {
      arg0_m2be4a0cca28e2373.writeVarInt(this.slotId);
      arg0_m2be4a0cca28e2373.writeVarInt(this.selectedItemIndex);
   }
}
