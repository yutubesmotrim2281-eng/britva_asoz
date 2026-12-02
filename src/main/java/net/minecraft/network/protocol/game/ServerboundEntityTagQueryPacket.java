package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundEntityTagQueryPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundEntityTagQueryPacket> STREAM_CODEC = Packet.codec(
      ServerboundEntityTagQueryPacket::write, ServerboundEntityTagQueryPacket::new
   );
   private final int transactionId;
   private final int entityId;

   @Override
   public PacketType<ServerboundEntityTagQueryPacket> type() {
      return GamePacketTypes.SERVERBOUND_ENTITY_TAG_QUERY;
   }

   private void write(FriendlyByteBuf arg0_m8d328ccda83efcec) {
      arg0_m8d328ccda83efcec.writeVarInt(this.transactionId);
      arg0_m8d328ccda83efcec.writeVarInt(this.entityId);
   }

   public void handle(ServerGamePacketListener arg0_m082b1bbe4dd68864) {
      arg0_m082b1bbe4dd68864.handleEntityTagQuery(this);
   }

   private ServerboundEntityTagQueryPacket(FriendlyByteBuf arg0_ma96fb9a79772eedd) {
      this.transactionId = arg0_ma96fb9a79772eedd.readVarInt();
      this.entityId = arg0_ma96fb9a79772eedd.readVarInt();
   }

   public int getTransactionId() {
      return this.transactionId;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public ServerboundEntityTagQueryPacket(int arg0_mc627d8176bf39c2e, int arg1_mc627d8176bf39c2e) {
      this.transactionId = arg0_mc627d8176bf39c2e;
      this.entityId = arg1_mc627d8176bf39c2e;
   }
}
