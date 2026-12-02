package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundLockDifficultyPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundLockDifficultyPacket> STREAM_CODEC = Packet.codec(
      ServerboundLockDifficultyPacket::write, ServerboundLockDifficultyPacket::new
   );
   private final boolean locked;

   public boolean isLocked() {
      return this.locked;
   }

   public ServerboundLockDifficultyPacket(boolean arg0_m293607562a83d3d3) {
      this.locked = arg0_m293607562a83d3d3;
   }

   private void write(FriendlyByteBuf arg0_ma31feaf53e998484) {
      arg0_ma31feaf53e998484.writeBoolean(this.locked);
   }

   private ServerboundLockDifficultyPacket(FriendlyByteBuf arg0_m8426191a41d5cd39) {
      this.locked = arg0_m8426191a41d5cd39.readBoolean();
   }

   public void handle(ServerGamePacketListener arg0_m417020883b6829ba) {
      arg0_m417020883b6829ba.handleLockDifficulty(this);
   }

   @Override
   public PacketType<ServerboundLockDifficultyPacket> type() {
      return GamePacketTypes.SERVERBOUND_LOCK_DIFFICULTY;
   }
}
