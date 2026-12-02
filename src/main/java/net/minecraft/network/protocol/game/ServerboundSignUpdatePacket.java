package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundSignUpdatePacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSignUpdatePacket> STREAM_CODEC = Packet.codec(
      ServerboundSignUpdatePacket::write, ServerboundSignUpdatePacket::new
   );
   private static final int MAX_STRING_LENGTH = 384;
   private final BlockPos pos;
   private final String[] lines;
   private final boolean isFrontText;

   public String[] getLines() {
      return this.lines;
   }

   @Override
   public PacketType<ServerboundSignUpdatePacket> type() {
      return GamePacketTypes.SERVERBOUND_SIGN_UPDATE;
   }

   public ServerboundSignUpdatePacket(
      BlockPos arg0_m4783cebf8c7a010c,
      boolean arg1_m4783cebf8c7a010c,
      String arg2_m4783cebf8c7a010c,
      String arg3_m4783cebf8c7a010c,
      String arg4_m4783cebf8c7a010c,
      String arg5_m4783cebf8c7a010c
   ) {
      this.pos = arg0_m4783cebf8c7a010c;
      this.isFrontText = arg1_m4783cebf8c7a010c;
      this.lines = new String[]{arg2_m4783cebf8c7a010c, arg3_m4783cebf8c7a010c, arg4_m4783cebf8c7a010c, arg5_m4783cebf8c7a010c};
   }

   private void write(FriendlyByteBuf arg0_m205f3b4ce7eb8469) {
      arg0_m205f3b4ce7eb8469.writeBlockPos(this.pos);
      arg0_m205f3b4ce7eb8469.writeBoolean(this.isFrontText);

      for (int local2_1_m205f3b4ce7eb8469 = 0; local2_1_m205f3b4ce7eb8469 < 4; local2_1_m205f3b4ce7eb8469++) {
         arg0_m205f3b4ce7eb8469.writeUtf(this.lines[local2_1_m205f3b4ce7eb8469]);
      }
   }

   public boolean isFrontText() {
      return this.isFrontText;
   }

   private ServerboundSignUpdatePacket(FriendlyByteBuf arg0_m07ed24e809818d75) {
      this.pos = arg0_m07ed24e809818d75.readBlockPos();
      this.isFrontText = arg0_m07ed24e809818d75.readBoolean();
      this.lines = new String[4];

      for (int local2_1_m07ed24e809818d75 = 0; local2_1_m07ed24e809818d75 < 4; local2_1_m07ed24e809818d75++) {
         this.lines[local2_1_m07ed24e809818d75] = arg0_m07ed24e809818d75.readUtf(384);
      }
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public void handle(ServerGamePacketListener arg0_m6a5d6e4d372e1d33) {
      arg0_m6a5d6e4d372e1d33.handleSignUpdate(this);
   }
}
