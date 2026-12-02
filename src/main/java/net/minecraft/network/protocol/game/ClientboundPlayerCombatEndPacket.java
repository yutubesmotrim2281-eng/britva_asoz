package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.damagesource.CombatTracker;

public class ClientboundPlayerCombatEndPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerCombatEndPacket> STREAM_CODEC = Packet.codec(
      ClientboundPlayerCombatEndPacket::write, ClientboundPlayerCombatEndPacket::new
   );
   private final int duration;

   public void handle(ClientGamePacketListener arg0_m0fcd63d408010546) {
      arg0_m0fcd63d408010546.handlePlayerCombatEnd(this);
   }

   @Override
   public PacketType<ClientboundPlayerCombatEndPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_COMBAT_END;
   }

   private ClientboundPlayerCombatEndPacket(FriendlyByteBuf arg0_m4e7eb0b381ffb0e2) {
      this.duration = arg0_m4e7eb0b381ffb0e2.readVarInt();
   }

   public ClientboundPlayerCombatEndPacket(int arg0_m7be7a53f2c8926a6) {
      this.duration = arg0_m7be7a53f2c8926a6;
   }

   private void write(FriendlyByteBuf arg0_m2a3f54ee073a5d9e) {
      arg0_m2a3f54ee073a5d9e.writeVarInt(this.duration);
   }

   public ClientboundPlayerCombatEndPacket(CombatTracker arg0_m3b2cf94093e337ed) {
      this(arg0_m3b2cf94093e337ed.getCombatDuration());
   }
}
