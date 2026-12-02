package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

public class ServerboundSetCommandBlockPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSetCommandBlockPacket> STREAM_CODEC = Packet.codec(
      ServerboundSetCommandBlockPacket::write, ServerboundSetCommandBlockPacket::new
   );
   private static final int FLAG_TRACK_OUTPUT = 1;
   private static final int FLAG_CONDITIONAL = 2;
   private static final int FLAG_AUTOMATIC = 4;
   private final BlockPos pos;
   private final String command;
   private final boolean trackOutput;
   private final boolean conditional;
   private final boolean automatic;
   private final CommandBlockEntity.Mode mode;

   public boolean isAutomatic() {
      return this.automatic;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean isTrackOutput() {
      return this.trackOutput;
   }

   public CommandBlockEntity.Mode getMode() {
      return this.mode;
   }

   public void handle(ServerGamePacketListener arg0_m9fd10887e8ec2092) {
      arg0_m9fd10887e8ec2092.handleSetCommandBlock(this);
   }

   public boolean isConditional() {
      return this.conditional;
   }

   private void write(FriendlyByteBuf arg0_mad46e1cd0899bfb4) {
      arg0_mad46e1cd0899bfb4.writeBlockPos(this.pos);
      arg0_mad46e1cd0899bfb4.writeUtf(this.command);
      arg0_mad46e1cd0899bfb4.writeEnum(this.mode);
      int local2_1_mad46e1cd0899bfb4 = 0;
      if (this.trackOutput) {
         local2_1_mad46e1cd0899bfb4 |= 1;
      }

      if (this.conditional) {
         local2_1_mad46e1cd0899bfb4 |= 2;
      }

      if (this.automatic) {
         local2_1_mad46e1cd0899bfb4 |= 4;
      }

      arg0_mad46e1cd0899bfb4.writeByte(local2_1_mad46e1cd0899bfb4);
   }

   private ServerboundSetCommandBlockPacket(FriendlyByteBuf arg0_m70f09b1db066556b) {
      this.pos = arg0_m70f09b1db066556b.readBlockPos();
      this.command = arg0_m70f09b1db066556b.readUtf();
      this.mode = arg0_m70f09b1db066556b.readEnum(CommandBlockEntity.Mode.class);
      int local2_1_m70f09b1db066556b = arg0_m70f09b1db066556b.readByte();
      this.trackOutput = (local2_1_m70f09b1db066556b & 1) != 0;
      this.conditional = (local2_1_m70f09b1db066556b & 2) != 0;
      this.automatic = (local2_1_m70f09b1db066556b & 4) != 0;
   }

   public String getCommand() {
      return this.command;
   }

   @Override
   public PacketType<ServerboundSetCommandBlockPacket> type() {
      return GamePacketTypes.SERVERBOUND_SET_COMMAND_BLOCK;
   }

   public ServerboundSetCommandBlockPacket(
      BlockPos arg0_m5a303ec66e684e21,
      String arg1_m5a303ec66e684e21,
      CommandBlockEntity.Mode arg2_m5a303ec66e684e21,
      boolean arg3_m5a303ec66e684e21,
      boolean arg4_m5a303ec66e684e21,
      boolean arg5_m5a303ec66e684e21
   ) {
      this.pos = arg0_m5a303ec66e684e21;
      this.command = arg1_m5a303ec66e684e21;
      this.trackOutput = arg3_m5a303ec66e684e21;
      this.conditional = arg4_m5a303ec66e684e21;
      this.automatic = arg5_m5a303ec66e684e21;
      this.mode = arg2_m5a303ec66e684e21;
   }
}
