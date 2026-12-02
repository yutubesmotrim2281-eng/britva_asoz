package net.minecraft.util.debugchart;

import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;

public class RemoteSampleLogger extends AbstractSampleLogger {
   private final DebugSampleSubscriptionTracker subscriptionTracker;
   private final RemoteDebugSampleType sampleType;

   public RemoteSampleLogger(
      int arg0_m4fedf6a3005faa09,
      DebugSampleSubscriptionTracker arg1_m4fedf6a3005faa09,
      RemoteDebugSampleType arg2_m4fedf6a3005faa09,
      long[] arg3_m4fedf6a3005faa09
   ) {
      super(arg0_m4fedf6a3005faa09, arg3_m4fedf6a3005faa09);
      this.subscriptionTracker = arg1_m4fedf6a3005faa09;
      this.sampleType = arg2_m4fedf6a3005faa09;
   }

   public RemoteSampleLogger(int arg0_mb440a24e04667c5e, DebugSampleSubscriptionTracker arg1_mb440a24e04667c5e, RemoteDebugSampleType arg2_mb440a24e04667c5e) {
      this(arg0_mb440a24e04667c5e, arg1_mb440a24e04667c5e, arg2_mb440a24e04667c5e, new long[arg0_mb440a24e04667c5e]);
   }

   @Override
   protected void useSample() {
      this.subscriptionTracker.broadcast(new ClientboundDebugSamplePacket((long[])this.sample.clone(), this.sampleType));
   }
}
