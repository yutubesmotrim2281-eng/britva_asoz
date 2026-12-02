package net.minecraft.client.multiplayer;

import java.util.EnumMap;
import net.minecraft.Util;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.network.protocol.game.ServerboundDebugSampleSubscriptionPacket;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DebugSampleSubscriber {
   public static final int REQUEST_INTERVAL_MS = 5000;
   private final ClientPacketListener connection;
   private final DebugScreenOverlay debugScreenOverlay;
   private final EnumMap<RemoteDebugSampleType, Long> lastRequested;

   public void tick() {
      if (this.debugScreenOverlay.showFpsCharts()) {
         this.sendSubscriptionRequestIfNeeded(RemoteDebugSampleType.TICK_TIME);
      }
   }

   public DebugSampleSubscriber(ClientPacketListener arg0_m92bcfd43acf98fd7, DebugScreenOverlay arg1_m92bcfd43acf98fd7) {
      this.debugScreenOverlay = arg1_m92bcfd43acf98fd7;
      this.connection = arg0_m92bcfd43acf98fd7;
      this.lastRequested = new EnumMap<>(RemoteDebugSampleType.class);
   }

   private void sendSubscriptionRequestIfNeeded(RemoteDebugSampleType arg0_m6c6738b227b99a46) {
      long local2_1_m6c6738b227b99a46 = Util.getMillis();
      if (local2_1_m6c6738b227b99a46 > this.lastRequested.getOrDefault(arg0_m6c6738b227b99a46, 0L) + 5000L) {
         this.connection.send(new ServerboundDebugSampleSubscriptionPacket(arg0_m6c6738b227b99a46));
         this.lastRequested.put(arg0_m6c6738b227b99a46, local2_1_m6c6738b227b99a46);
      }
   }
}
