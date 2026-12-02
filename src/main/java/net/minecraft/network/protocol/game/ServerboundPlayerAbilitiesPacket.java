package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.player.Abilities;

public class ServerboundPlayerAbilitiesPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerAbilitiesPacket> STREAM_CODEC = Packet.codec(
      ServerboundPlayerAbilitiesPacket::write, ServerboundPlayerAbilitiesPacket::new
   );
   private static final int FLAG_FLYING = 2;
   private final boolean isFlying;

   @Override
   public PacketType<ServerboundPlayerAbilitiesPacket> type() {
      return GamePacketTypes.SERVERBOUND_PLAYER_ABILITIES;
   }

   private ServerboundPlayerAbilitiesPacket(FriendlyByteBuf arg0_mb4cc72a94e9c2826) {
      byte local2_1_mb4cc72a94e9c2826 = arg0_mb4cc72a94e9c2826.readByte();
      this.isFlying = (local2_1_mb4cc72a94e9c2826 & 2) != 0;
   }

   public ServerboundPlayerAbilitiesPacket(Abilities arg0_m49b4278e2a341425) {
      this.isFlying = arg0_m49b4278e2a341425.flying;
   }

   public void handle(ServerGamePacketListener arg0_mcea81d8fb83de4aa) {
      arg0_mcea81d8fb83de4aa.handlePlayerAbilities(this);
   }

   public boolean isFlying() {
      return this.isFlying;
   }

   private void write(FriendlyByteBuf arg0_m0e1878f6b4746d7a) {
      byte local2_1_m0e1878f6b4746d7a = 0;
      if (this.isFlying) {
         local2_1_m0e1878f6b4746d7a = (byte)(local2_1_m0e1878f6b4746d7a | 2);
      }

      arg0_m0e1878f6b4746d7a.writeByte(local2_1_m0e1878f6b4746d7a);
   }
}
