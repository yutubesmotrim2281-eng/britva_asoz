package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;

public class ServerboundPlayerCommandPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerCommandPacket> STREAM_CODEC = Packet.codec(
      ServerboundPlayerCommandPacket::write, ServerboundPlayerCommandPacket::new
   );
   private final int id;
   private final ServerboundPlayerCommandPacket.Action action;
   private final int data;

   public ServerboundPlayerCommandPacket(Entity arg0_mc9bc0da8b1d2ba95, ServerboundPlayerCommandPacket.Action arg1_mc9bc0da8b1d2ba95) {
      this(arg0_mc9bc0da8b1d2ba95, arg1_mc9bc0da8b1d2ba95, 0);
   }

   private ServerboundPlayerCommandPacket(FriendlyByteBuf arg0_m5789ab26b1b71891) {
      this.id = arg0_m5789ab26b1b71891.readVarInt();
      this.action = arg0_m5789ab26b1b71891.readEnum(ServerboundPlayerCommandPacket.Action.class);
      this.data = arg0_m5789ab26b1b71891.readVarInt();
   }

   public void handle(ServerGamePacketListener arg0_m54b56d178cad64a9) {
      arg0_m54b56d178cad64a9.handlePlayerCommand(this);
   }

   public ServerboundPlayerCommandPacket(
      Entity arg0_m67c4db42b663adc2, ServerboundPlayerCommandPacket.Action arg1_m67c4db42b663adc2, int arg2_m67c4db42b663adc2
   ) {
      this.id = arg0_m67c4db42b663adc2.getId();
      this.action = arg1_m67c4db42b663adc2;
      this.data = arg2_m67c4db42b663adc2;
   }

   public int getId() {
      return this.id;
   }

   @Override
   public PacketType<ServerboundPlayerCommandPacket> type() {
      return GamePacketTypes.SERVERBOUND_PLAYER_COMMAND;
   }

   public ServerboundPlayerCommandPacket.Action getAction() {
      return this.action;
   }

   private void write(FriendlyByteBuf arg0_m31b15b5bd674e0b8) {
      arg0_m31b15b5bd674e0b8.writeVarInt(this.id);
      arg0_m31b15b5bd674e0b8.writeEnum(this.action);
      arg0_m31b15b5bd674e0b8.writeVarInt(this.data);
   }

   public int getData() {
      return this.data;
   }

   public enum Action {
      PRESS_SHIFT_KEY,
      RELEASE_SHIFT_KEY,
      STOP_SLEEPING,
      START_SPRINTING,
      STOP_SPRINTING,
      START_RIDING_JUMP,
      STOP_RIDING_JUMP,
      OPEN_INVENTORY,
      START_FALL_FLYING;
   }
}
