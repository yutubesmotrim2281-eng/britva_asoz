package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundPlayerActionPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerActionPacket> STREAM_CODEC = Packet.codec(
      ServerboundPlayerActionPacket::write, ServerboundPlayerActionPacket::new
   );
   private final BlockPos pos;
   private final Direction direction;
   private final ServerboundPlayerActionPacket.Action action;
   private final int sequence;

   public BlockPos getPos() {
      return this.pos;
   }

   private ServerboundPlayerActionPacket(FriendlyByteBuf arg0_m6177074b46dd0cc9) {
      this.action = arg0_m6177074b46dd0cc9.readEnum(ServerboundPlayerActionPacket.Action.class);
      this.pos = arg0_m6177074b46dd0cc9.readBlockPos();
      this.direction = Direction.from3DDataValue(arg0_m6177074b46dd0cc9.readUnsignedByte());
      this.sequence = arg0_m6177074b46dd0cc9.readVarInt();
   }

   public int getSequence() {
      return this.sequence;
   }

   @Override
   public PacketType<ServerboundPlayerActionPacket> type() {
      return GamePacketTypes.SERVERBOUND_PLAYER_ACTION;
   }

   public ServerboundPlayerActionPacket(
      ServerboundPlayerActionPacket.Action arg0_m2aa4b105ce3707d4, BlockPos arg1_m2aa4b105ce3707d4, Direction arg2_m2aa4b105ce3707d4
   ) {
      this(arg0_m2aa4b105ce3707d4, arg1_m2aa4b105ce3707d4, arg2_m2aa4b105ce3707d4, 0);
   }

   public Direction getDirection() {
      return this.direction;
   }

   public void handle(ServerGamePacketListener arg0_m01c23d826a3cf828) {
      arg0_m01c23d826a3cf828.handlePlayerAction(this);
   }

   public ServerboundPlayerActionPacket.Action getAction() {
      return this.action;
   }

   private void write(FriendlyByteBuf arg0_m5b5b8d73f6d1e528) {
      arg0_m5b5b8d73f6d1e528.writeEnum(this.action);
      arg0_m5b5b8d73f6d1e528.writeBlockPos(this.pos);
      arg0_m5b5b8d73f6d1e528.writeByte(this.direction.get3DDataValue());
      arg0_m5b5b8d73f6d1e528.writeVarInt(this.sequence);
   }

   public ServerboundPlayerActionPacket(
      ServerboundPlayerActionPacket.Action arg0_m3e845f8b410bcd18,
      BlockPos arg1_m3e845f8b410bcd18,
      Direction arg2_m3e845f8b410bcd18,
      int arg3_m3e845f8b410bcd18
   ) {
      this.action = arg0_m3e845f8b410bcd18;
      this.pos = arg1_m3e845f8b410bcd18.immutable();
      this.direction = arg2_m3e845f8b410bcd18;
      this.sequence = arg3_m3e845f8b410bcd18;
   }

   public enum Action {
      START_DESTROY_BLOCK,
      ABORT_DESTROY_BLOCK,
      STOP_DESTROY_BLOCK,
      DROP_ALL_ITEMS,
      DROP_ITEM,
      RELEASE_USE_ITEM,
      SWAP_ITEM_WITH_OFFHAND;
   }
}
