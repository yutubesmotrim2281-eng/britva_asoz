package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundJigsawGeneratePacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundJigsawGeneratePacket> STREAM_CODEC = Packet.codec(
      ServerboundJigsawGeneratePacket::write, ServerboundJigsawGeneratePacket::new
   );
   private final BlockPos pos;
   private final int levels;
   private final boolean keepJigsaws;

   public void handle(ServerGamePacketListener arg0_m1633bd68f5ffc173) {
      arg0_m1633bd68f5ffc173.handleJigsawGenerate(this);
   }

   public ServerboundJigsawGeneratePacket(BlockPos arg0_m42d8da6d91d3ed3c, int arg1_m42d8da6d91d3ed3c, boolean arg2_m42d8da6d91d3ed3c) {
      this.pos = arg0_m42d8da6d91d3ed3c;
      this.levels = arg1_m42d8da6d91d3ed3c;
      this.keepJigsaws = arg2_m42d8da6d91d3ed3c;
   }

   private ServerboundJigsawGeneratePacket(FriendlyByteBuf arg0_mca28c24dd4de1418) {
      this.pos = arg0_mca28c24dd4de1418.readBlockPos();
      this.levels = arg0_mca28c24dd4de1418.readVarInt();
      this.keepJigsaws = arg0_mca28c24dd4de1418.readBoolean();
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean keepJigsaws() {
      return this.keepJigsaws;
   }

   public int levels() {
      return this.levels;
   }

   private void write(FriendlyByteBuf arg0_m099a4ab12cf4c22c) {
      arg0_m099a4ab12cf4c22c.writeBlockPos(this.pos);
      arg0_m099a4ab12cf4c22c.writeVarInt(this.levels);
      arg0_m099a4ab12cf4c22c.writeBoolean(this.keepJigsaws);
   }

   @Override
   public PacketType<ServerboundJigsawGeneratePacket> type() {
      return GamePacketTypes.SERVERBOUND_JIGSAW_GENERATE;
   }
}
