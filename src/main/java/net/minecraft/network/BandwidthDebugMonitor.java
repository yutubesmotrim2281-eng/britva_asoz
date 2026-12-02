package net.minecraft.network;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.debugchart.LocalSampleLogger;

public class BandwidthDebugMonitor {
   private final AtomicInteger bytesReceived = new AtomicInteger();
   private final LocalSampleLogger bandwidthLogger;

   public BandwidthDebugMonitor(LocalSampleLogger arg0_m12f846ba3d1a075b) {
      this.bandwidthLogger = arg0_m12f846ba3d1a075b;
   }

   public void tick() {
      this.bandwidthLogger.logSample(this.bytesReceived.getAndSet(0));
   }

   public void onReceive(int arg0_m5e06f969269efc0b) {
      this.bytesReceived.getAndAdd(arg0_m5e06f969269efc0b);
   }
}
