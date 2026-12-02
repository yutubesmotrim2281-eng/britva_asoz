package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundBlockDestructionPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundBlockDestructionPacket> STREAM_CODEC = Packet.codec(
      ClientboundBlockDestructionPacket::write, ClientboundBlockDestructionPacket::new
   );
   private final int id;
   private final BlockPos pos;
   private final int progress;

   public void handle(ClientGamePacketListener arg0_m66379d6e2d07e23a) {
      arg0_m66379d6e2d07e23a.handleBlockDestruction(this);
   }

   private void write(FriendlyByteBuf arg0_mf2356e6663791420) {
      arg0_mf2356e6663791420.writeVarInt(this.id);
      arg0_mf2356e6663791420.writeBlockPos(this.pos);
      arg0_mf2356e6663791420.writeByte(this.progress);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public int getId() {
      return this.id;
   }

   public int getProgress() {
      return this.progress;
   }

   public ClientboundBlockDestructionPacket(int arg0_m0b9b552ece4a503d, BlockPos arg1_m0b9b552ece4a503d, int arg2_m0b9b552ece4a503d) {
      this.id = arg0_m0b9b552ece4a503d;
      this.pos = arg1_m0b9b552ece4a503d;
      this.progress = arg2_m0b9b552ece4a503d;
   }

   @Override
   public PacketType<ClientboundBlockDestructionPacket> type() {
      return GamePacketTypes.CLIENTBOUND_BLOCK_DESTRUCTION;
   }

   private ClientboundBlockDestructionPacket(FriendlyByteBuf arg0_m8e60296553a80589) {
      this.id = arg0_m8e60296553a80589.readVarInt();
      this.pos = arg0_m8e60296553a80589.readBlockPos();
      this.progress = arg0_m8e60296553a80589.readUnsignedByte();
   }
}
