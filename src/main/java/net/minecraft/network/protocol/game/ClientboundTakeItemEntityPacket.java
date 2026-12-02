package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundTakeItemEntityPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTakeItemEntityPacket> STREAM_CODEC = Packet.codec(
      ClientboundTakeItemEntityPacket::write, ClientboundTakeItemEntityPacket::new
   );
   private final int itemId;
   private final int playerId;
   private final int amount;

   public int getAmount() {
      return this.amount;
   }

   public void handle(ClientGamePacketListener arg0_m88e7cede735f0279) {
      arg0_m88e7cede735f0279.handleTakeItemEntity(this);
   }

   public int getItemId() {
      return this.itemId;
   }

   public int getPlayerId() {
      return this.playerId;
   }

   private ClientboundTakeItemEntityPacket(FriendlyByteBuf arg0_m5c30c854d287fd6b) {
      this.itemId = arg0_m5c30c854d287fd6b.readVarInt();
      this.playerId = arg0_m5c30c854d287fd6b.readVarInt();
      this.amount = arg0_m5c30c854d287fd6b.readVarInt();
   }

   private void write(FriendlyByteBuf arg0_mdf2dbd3ead8a55b8) {
      arg0_mdf2dbd3ead8a55b8.writeVarInt(this.itemId);
      arg0_mdf2dbd3ead8a55b8.writeVarInt(this.playerId);
      arg0_mdf2dbd3ead8a55b8.writeVarInt(this.amount);
   }

   @Override
   public PacketType<ClientboundTakeItemEntityPacket> type() {
      return GamePacketTypes.CLIENTBOUND_TAKE_ITEM_ENTITY;
   }

   public ClientboundTakeItemEntityPacket(int arg0_m308f1e37658b8741, int arg1_m308f1e37658b8741, int arg2_m308f1e37658b8741) {
      this.itemId = arg0_m308f1e37658b8741;
      this.playerId = arg1_m308f1e37658b8741;
      this.amount = arg2_m308f1e37658b8741;
   }
}
