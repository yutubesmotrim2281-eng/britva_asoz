package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundBlockEntityTagQueryPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundBlockEntityTagQueryPacket> STREAM_CODEC = Packet.codec(
      ServerboundBlockEntityTagQueryPacket::write, ServerboundBlockEntityTagQueryPacket::new
   );
   private final int transactionId;
   private final BlockPos pos;

   public int getTransactionId() {
      return this.transactionId;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public void handle(ServerGamePacketListener arg0_ma749da40d9e96d5a) {
      arg0_ma749da40d9e96d5a.handleBlockEntityTagQuery(this);
   }

   private void write(FriendlyByteBuf arg0_m01046b8f159134eb) {
      arg0_m01046b8f159134eb.writeVarInt(this.transactionId);
      arg0_m01046b8f159134eb.writeBlockPos(this.pos);
   }

   public ServerboundBlockEntityTagQueryPacket(int arg0_m8c548dbf00485cdb, BlockPos arg1_m8c548dbf00485cdb) {
      this.transactionId = arg0_m8c548dbf00485cdb;
      this.pos = arg1_m8c548dbf00485cdb;
   }

   private ServerboundBlockEntityTagQueryPacket(FriendlyByteBuf arg0_md60429107e167acd) {
      this.transactionId = arg0_md60429107e167acd.readVarInt();
      this.pos = arg0_md60429107e167acd.readBlockPos();
   }

   @Override
   public PacketType<ServerboundBlockEntityTagQueryPacket> type() {
      return GamePacketTypes.SERVERBOUND_BLOCK_ENTITY_TAG_QUERY;
   }
}
