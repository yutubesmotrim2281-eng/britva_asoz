package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.TickRateManager;

public record ClientboundTickingStatePacket(float tickRate, boolean isFrozen) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTickingStatePacket> STREAM_CODEC = Packet.codec(
      ClientboundTickingStatePacket::write, ClientboundTickingStatePacket::new
   );

   private ClientboundTickingStatePacket(FriendlyByteBuf arg0_m49d024bc613f2a41) {
      this(arg0_m49d024bc613f2a41.readFloat(), arg0_m49d024bc613f2a41.readBoolean());
   }

   @Override
   public PacketType<ClientboundTickingStatePacket> type() {
      return GamePacketTypes.CLIENTBOUND_TICKING_STATE;
   }

   public void handle(ClientGamePacketListener arg0_mcfb039d012c3674a) {
      arg0_mcfb039d012c3674a.handleTickingState(this);
   }

   public static ClientboundTickingStatePacket from(TickRateManager arg0_m5ded55ba969eb578) {
      return new ClientboundTickingStatePacket(arg0_m5ded55ba969eb578.tickrate(), arg0_m5ded55ba969eb578.isFrozen());
   }

   private void write(FriendlyByteBuf arg0_mb67d93920b962a8a) {
      arg0_mb67d93920b962a8a.writeFloat(this.tickRate);
      arg0_mb67d93920b962a8a.writeBoolean(this.isFrozen);
   }
}
