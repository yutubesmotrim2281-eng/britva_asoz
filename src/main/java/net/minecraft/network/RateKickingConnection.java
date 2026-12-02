package net.minecraft.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import org.slf4j.Logger;

public class RateKickingConnection extends Connection {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component EXCEED_REASON = Component.translatable("disconnect.exceeded_packet_rate");
   private final int rateLimitPacketsPerSecond;

   @Override
   protected void tickSecond() {
      super.tickSecond();
      float local1_1_mb2d4ff35d43f4905 = this.getAverageReceivedPackets();
      if (local1_1_mb2d4ff35d43f4905 > this.rateLimitPacketsPerSecond) {
         LOGGER.warn("Player exceeded rate-limit (sent {} packets per second)", local1_1_mb2d4ff35d43f4905);
         this.send(new ClientboundDisconnectPacket(EXCEED_REASON), PacketSendListener.thenRun(() -> this.disconnect(EXCEED_REASON)));
         this.setReadOnly();
      }
   }

   public RateKickingConnection(int arg0_m49e73b57017815ef) {
      super(PacketFlow.SERVERBOUND);
      this.rateLimitPacketsPerSecond = arg0_m49e73b57017815ef;
   }
}
