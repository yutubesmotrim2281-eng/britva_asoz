package net.minecraft.client.telemetry.events;

import java.time.Duration;
import java.time.Instant;
import javax.annotation.Nullable;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AggregatedTelemetryEvent {
   private static final int SAMPLE_INTERVAL_MS = 60000;
   private static final int SAMPLES_PER_EVENT = 10;
   private int sampleCount;
   private boolean ticking = false;
   @Nullable
   private Instant lastSampleTime;
   private static final long SAMPLE_INTERVAL_MILLIS = 60000L;

   public void tick(TelemetryEventSender var1) {
      if (this.shouldTakeSample()) {
         this.takeSample();
         this.sampleCount++;
         this.lastSampleTime = Instant.now();
      }

      if (this.shouldSentEvent()) {
         this.sendEvent(var1);
         this.sampleCount = 0;
      }
   }

   protected int getSampleCount() {
      return this.sampleCount;
   }

   public void stop() {
      this.ticking = false;
   }

   public abstract void sendEvent(TelemetryEventSender var1);

   public abstract void takeSample();

   public boolean shouldTakeSample() {
      return this.ticking && this.lastSampleTime != null && Duration.between(this.lastSampleTime, Instant.now()).toMillis() > SAMPLE_INTERVAL_MILLIS;
   }

   public boolean shouldSentEvent() {
      return this.sampleCount >= 10;
   }

   public void start() {
      this.ticking = true;
      this.lastSampleTime = Instant.now();
      this.sampleCount = 0;
   }
}
