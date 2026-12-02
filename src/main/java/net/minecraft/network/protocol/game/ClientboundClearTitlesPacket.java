package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundClearTitlesPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundClearTitlesPacket> STREAM_CODEC = Packet.codec(
      ClientboundClearTitlesPacket::write, ClientboundClearTitlesPacket::new
   );
   private final boolean resetTimes;

   @Override
   public PacketType<ClientboundClearTitlesPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CLEAR_TITLES;
   }

   public boolean shouldResetTimes() {
      return this.resetTimes;
   }

   private void write(FriendlyByteBuf arg0_me0554c590fa7e232) {
      arg0_me0554c590fa7e232.writeBoolean(this.resetTimes);
   }

   public ClientboundClearTitlesPacket(boolean arg0_ma1b06a325457e337) {
      this.resetTimes = arg0_ma1b06a325457e337;
   }

   public void handle(ClientGamePacketListener arg0_m568c256b4f87dfd4) {
      arg0_m568c256b4f87dfd4.handleTitlesClear(this);
   }

   private ClientboundClearTitlesPacket(FriendlyByteBuf arg0_m221de6bca9202fb7) {
      this.resetTimes = arg0_m221de6bca9202fb7.readBoolean();
   }
}
