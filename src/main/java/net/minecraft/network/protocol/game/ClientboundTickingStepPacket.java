package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.TickRateManager;

public record ClientboundTickingStepPacket(int tickSteps) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTickingStepPacket> STREAM_CODEC = Packet.codec(
      ClientboundTickingStepPacket::write, ClientboundTickingStepPacket::new
   );

   private void write(FriendlyByteBuf arg0_m9f060de48582c998) {
      arg0_m9f060de48582c998.writeVarInt(this.tickSteps);
   }

   private ClientboundTickingStepPacket(FriendlyByteBuf arg0_md9f7f54499f48853) {
      this(arg0_md9f7f54499f48853.readVarInt());
   }

   public void handle(ClientGamePacketListener arg0_m5079c3031dfe43b5) {
      arg0_m5079c3031dfe43b5.handleTickingStep(this);
   }

   public static ClientboundTickingStepPacket from(TickRateManager arg0_m910bcad9c960e50c) {
      return new ClientboundTickingStepPacket(arg0_m910bcad9c960e50c.frozenTicksToRun());
   }

   @Override
   public PacketType<ClientboundTickingStepPacket> type() {
      return GamePacketTypes.CLIENTBOUND_TICKING_STEP;
   }
}
