package net.minecraft.client.telemetry.events;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class PerformanceMetricsEvent extends AggregatedTelemetryEvent {
   private static final long DEDICATED_MEMORY_KB = toKilobytes(Runtime.getRuntime().maxMemory());
   private final LongList fpsSamples = new LongArrayList();
   private final LongList frameTimeSamples = new LongArrayList();
   private final LongList usedMemorySamples = new LongArrayList();
   private static final long BYTES_PER_KILOBYTE = 1000L;

   private void resetValues() {
      this.fpsSamples.clear();
      this.frameTimeSamples.clear();
      this.usedMemorySamples.clear();
   }

   private static long toKilobytes(long arg0_maf2fce36a529fc15) {
      return arg0_maf2fce36a529fc15 / BYTES_PER_KILOBYTE;
   }

   @Override
   public void tick(TelemetryEventSender arg0_m0623d5730a67ccc5) {
      if (Minecraft.getInstance().telemetryOptInExtra()) {
         super.tick(arg0_m0623d5730a67ccc5);
      }
   }

   @Override
   public void sendEvent(TelemetryEventSender arg0_mde2d92c706fd56c8) {
      arg0_mde2d92c706fd56c8.send(TelemetryEventType.PERFORMANCE_METRICS, arg0_m12b5eedd021945f6 -> {
         arg0_m12b5eedd021945f6.put(TelemetryProperty.FRAME_RATE_SAMPLES, new LongArrayList(this.fpsSamples));
         arg0_m12b5eedd021945f6.put(TelemetryProperty.RENDER_TIME_SAMPLES, new LongArrayList(this.frameTimeSamples));
         arg0_m12b5eedd021945f6.put(TelemetryProperty.USED_MEMORY_SAMPLES, new LongArrayList(this.usedMemorySamples));
         arg0_m12b5eedd021945f6.put(TelemetryProperty.NUMBER_OF_SAMPLES, this.getSampleCount());
         arg0_m12b5eedd021945f6.put(TelemetryProperty.RENDER_DISTANCE, Minecraft.getInstance().options.getEffectiveRenderDistance());
         arg0_m12b5eedd021945f6.put(TelemetryProperty.DEDICATED_MEMORY_KB, (int)DEDICATED_MEMORY_KB);
      });
      this.resetValues();
   }

   private void takeUsedMemorySample() {
      long local1_1_mf567918b6e74f905 = Runtime.getRuntime().totalMemory();
      long local3_2_mf567918b6e74f905 = Runtime.getRuntime().freeMemory();
      long local5_3_mf567918b6e74f905 = local1_1_mf567918b6e74f905 - local3_2_mf567918b6e74f905;
      this.usedMemorySamples.add(toKilobytes(local5_3_mf567918b6e74f905));
   }

   @Override
   public void takeSample() {
      this.fpsSamples.add(Minecraft.getInstance().getFps());
      this.takeUsedMemorySample();
      this.frameTimeSamples.add(Minecraft.getInstance().getFrameTimeNs());
   }
}
