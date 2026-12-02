package net.minecraft.util.profiling.metrics.profiling;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;
import net.minecraft.SystemReport;
import net.minecraft.util.profiling.ProfileCollector;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import net.minecraft.util.profiling.metrics.MetricsRegistry;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;
import org.slf4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

public class ServerMetricsSamplersProvider implements MetricsSamplerProvider {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Set<MetricSampler> samplers = new ObjectOpenHashSet<>();
   private final ProfilerSamplerAdapter samplerFactory = new ProfilerSamplerAdapter();

   public ServerMetricsSamplersProvider(LongSupplier arg0_mefe779590a73a6c4, boolean arg1_mefe779590a73a6c4) {
      this.samplers.add(tickTimeSampler(arg0_mefe779590a73a6c4));
      if (arg1_mefe779590a73a6c4) {
         this.samplers.addAll(runtimeIndependentSamplers());
      }
   }

   public static Set<MetricSampler> runtimeIndependentSamplers() {
      Builder<MetricSampler> local0_0_md4b0bae950d0b375 = ImmutableSet.builder();

      try {
         ServerMetricsSamplersProvider.CpuStats local1_1_md4b0bae950d0b375 = new ServerMetricsSamplersProvider.CpuStats();
         IntStream.range(0, local1_1_md4b0bae950d0b375.nrOfCpus)
            .mapToObj(
               arg1_m137a34e6cede7ef1 -> MetricSampler.create(
                  "cpu#" + arg1_m137a34e6cede7ef1, MetricCategory.CPU, () -> local1_1_md4b0bae950d0b375.loadForCpu(arg1_m137a34e6cede7ef1)
               )
            )
            .forEach(local0_0_md4b0bae950d0b375::add);
      } catch (Throwable local1_4_md4b0bae950d0b375) {
         LOGGER.warn("Failed to query cpu, no cpu stats will be recorded", local1_4_md4b0bae950d0b375);
      }

      local0_0_md4b0bae950d0b375.add(
         MetricSampler.create(
            "heap MiB", MetricCategory.JVM, () -> SystemReport.sizeInMiB(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory())
         )
      );
      local0_0_md4b0bae950d0b375.addAll(MetricsRegistry.INSTANCE.getRegisteredSamplers());
      return local0_0_md4b0bae950d0b375.build();
   }

   @Override
   public Set<MetricSampler> samplers(Supplier<ProfileCollector> arg0_m47c3864280469cf0) {
      this.samplers.addAll(this.samplerFactory.newSamplersFoundInProfiler(arg0_m47c3864280469cf0));
      return this.samplers;
   }

   public static MetricSampler tickTimeSampler(final LongSupplier arg0_mcd6294704c2c3344) {
      Stopwatch local1_1_mcd6294704c2c3344 = Stopwatch.createUnstarted(new Ticker() {
         @Override
         public long read() {
            return arg0_mcd6294704c2c3344.getAsLong();
         }
      });
      ToDoubleFunction<Stopwatch> local2_2_mcd6294704c2c3344 = arg0_maf9fb5d1e21d3719 -> {
         if (arg0_maf9fb5d1e21d3719.isRunning()) {
            arg0_maf9fb5d1e21d3719.stop();
         }

         long local1_2_maf9fb5d1e21d3719 = arg0_maf9fb5d1e21d3719.elapsed(TimeUnit.NANOSECONDS);
         arg0_maf9fb5d1e21d3719.reset();
         return local1_2_maf9fb5d1e21d3719;
      };
      MetricSampler.ValueIncreasedByPercentage local3_3_mcd6294704c2c3344 = new MetricSampler.ValueIncreasedByPercentage(2.0F);
      return MetricSampler.builder("ticktime", MetricCategory.TICK_LOOP, local2_2_mcd6294704c2c3344, local1_1_mcd6294704c2c3344)
         .withBeforeTick(Stopwatch::start)
         .withThresholdAlert(local3_3_mcd6294704c2c3344)
         .build();
   }

   static class CpuStats {
      private final SystemInfo systemInfo = new SystemInfo();
      private final CentralProcessor processor = this.systemInfo.getHardware().getProcessor();
      public final int nrOfCpus = this.processor.getLogicalProcessorCount();
      private long[][] previousCpuLoadTick = this.processor.getProcessorCpuLoadTicks();
      private double[] currentLoad = this.processor.getProcessorCpuLoadBetweenTicks(this.previousCpuLoadTick);
      private long lastPollMs;

      public double loadForCpu(int arg0_m009c46f9bacfa974) {
         long local2_1_m009c46f9bacfa974 = System.currentTimeMillis();
         if (this.lastPollMs == 0L || this.lastPollMs + 501L < local2_1_m009c46f9bacfa974) {
            this.currentLoad = this.processor.getProcessorCpuLoadBetweenTicks(this.previousCpuLoadTick);
            this.previousCpuLoadTick = this.processor.getProcessorCpuLoadTicks();
            this.lastPollMs = local2_1_m009c46f9bacfa974;
         }

         return this.currentLoad[arg0_m009c46f9bacfa974] * 100.0;
      }
   }
}
