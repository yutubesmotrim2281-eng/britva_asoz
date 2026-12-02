package net.minecraft.util.profiling;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.profiling.metrics.MetricCategory;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;

public class ActiveProfiler implements ProfileCollector {
   private static final long WARNING_TIME_NANOS = Duration.ofMillis(100L).toNanos();
   private static final Logger LOGGER = LogUtils.getLogger();
   private final List<String> paths = Lists.newArrayList();
   private final LongList startTimes = new LongArrayList();
   private final Map<String, ActiveProfiler.PathEntry> entries = Maps.newHashMap();
   private final IntSupplier getTickTime;
   private final LongSupplier getRealTime;
   private final long startTimeNano;
   private final int startTimeTicks;
   private String path = "";
   private boolean started;
   @Nullable
   private ActiveProfiler.PathEntry currentEntry;
   private final boolean warn;
   private final Set<Pair<String, MetricCategory>> chartedPaths = new ObjectArraySet<>();

   @Override
   public void popPush(Supplier<String> arg0_m4f68ef6341c78384) {
      this.pop();
      this.push(arg0_m4f68ef6341c78384);
   }

   private ActiveProfiler.PathEntry getCurrentEntry() {
      if (this.currentEntry == null) {
         this.currentEntry = this.entries.computeIfAbsent(this.path, arg0_m6c6da61a3ffe44ca -> new ActiveProfiler.PathEntry());
      }

      return this.currentEntry;
   }

   @Override
   public void endTick() {
      if (!this.started) {
         LOGGER.error("Profiler tick already ended - missing startTick()?");
      } else {
         this.pop();
         this.started = false;
         if (!this.path.isEmpty()) {
            LOGGER.error(
               "Profiler tick ended before path was fully popped (remainder: '{}'). Mismatched push/pop?",
               LogUtils.defer(() -> ProfileResults.demanglePath(this.path))
            );
         }
      }
   }

   @Override
   public void popPush(String arg0_m677d7b3db17e86ca) {
      this.pop();
      this.push(arg0_m677d7b3db17e86ca);
   }

   @Override
   public ProfileResults getResults() {
      return new FilledProfileResults(this.entries, this.startTimeNano, this.startTimeTicks, this.getRealTime.getAsLong(), this.getTickTime.getAsInt());
   }

   @Override
   public void push(Supplier<String> arg0_mbb420f6982b49f25) {
      this.push(arg0_mbb420f6982b49f25.get());
   }

   @Nullable
   @Override
   public ActiveProfiler.PathEntry getEntry(String arg0_m779152375531c960) {
      return this.entries.get(arg0_m779152375531c960);
   }

   @Override
   public void incrementCounter(String arg0_m060f726a408750b1, int arg1_m060f726a408750b1) {
      this.getCurrentEntry().counters.addTo(arg0_m060f726a408750b1, arg1_m060f726a408750b1);
   }

   @Override
   public Set<Pair<String, MetricCategory>> getChartedPaths() {
      return this.chartedPaths;
   }

   @Override
   public void startTick() {
      if (this.started) {
         LOGGER.error("Profiler tick already started - missing endTick()?");
      } else {
         this.started = true;
         this.path = "";
         this.paths.clear();
         this.push("root");
      }
   }

   public ActiveProfiler(LongSupplier arg0_mf4f66737ccb66fee, IntSupplier arg1_mf4f66737ccb66fee, boolean arg2_mf4f66737ccb66fee) {
      this.startTimeNano = arg0_mf4f66737ccb66fee.getAsLong();
      this.getRealTime = arg0_mf4f66737ccb66fee;
      this.startTimeTicks = arg1_mf4f66737ccb66fee.getAsInt();
      this.getTickTime = arg1_mf4f66737ccb66fee;
      this.warn = arg2_mf4f66737ccb66fee;
   }

   @Override
   public void pop() {
      if (!this.started) {
         LOGGER.error("Cannot pop from profiler if profiler tick hasn't started - missing startTick()?");
      } else if (this.startTimes.isEmpty()) {
         LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
      } else {
         long local1_3_mfc5d04d6246fbde5 = Util.getNanos();
         long local3_4_mfc5d04d6246fbde5 = this.startTimes.removeLong(this.startTimes.size() - 1);
         this.paths.remove(this.paths.size() - 1);
         long local5_5_mfc5d04d6246fbde5 = local1_3_mfc5d04d6246fbde5 - local3_4_mfc5d04d6246fbde5;
         ActiveProfiler.PathEntry local7_6_mfc5d04d6246fbde5 = this.getCurrentEntry();
         local7_6_mfc5d04d6246fbde5.accumulatedDuration += local5_5_mfc5d04d6246fbde5;
         local7_6_mfc5d04d6246fbde5.count++;
         local7_6_mfc5d04d6246fbde5.maxDuration = Math.max(local7_6_mfc5d04d6246fbde5.maxDuration, local5_5_mfc5d04d6246fbde5);
         local7_6_mfc5d04d6246fbde5.minDuration = Math.min(local7_6_mfc5d04d6246fbde5.minDuration, local5_5_mfc5d04d6246fbde5);
         if (this.warn && local5_5_mfc5d04d6246fbde5 > WARNING_TIME_NANOS) {
            LOGGER.warn(
               "Something's taking too long! '{}' took aprox {} ms",
               LogUtils.defer(() -> ProfileResults.demanglePath(this.path)),
               LogUtils.defer(() -> local5_5_mfc5d04d6246fbde5 / 1000000.0)
            );
         }

         this.path = this.paths.isEmpty() ? "" : this.paths.get(this.paths.size() - 1);
         this.currentEntry = null;
      }
   }

   @Override
   public void push(String arg0_m602edb3ee3dd5bf9) {
      if (!this.started) {
         LOGGER.error("Cannot push '{}' to profiler if profiler tick hasn't started - missing startTick()?", arg0_m602edb3ee3dd5bf9);
      } else {
         if (!this.path.isEmpty()) {
            this.path = this.path + "\u001e";
         }

         this.path = this.path + arg0_m602edb3ee3dd5bf9;
         this.paths.add(this.path);
         this.startTimes.add(Util.getNanos());
         this.currentEntry = null;
      }
   }

   @Override
   public void markForCharting(MetricCategory arg0_mbc2ead59204489ab) {
      this.chartedPaths.add(Pair.of(this.path, arg0_mbc2ead59204489ab));
   }

   @Override
   public void incrementCounter(Supplier<String> arg0_m19897a02beecc89b, int arg1_m19897a02beecc89b) {
      this.getCurrentEntry().counters.addTo(arg0_m19897a02beecc89b.get(), arg1_m19897a02beecc89b);
   }

   public static class PathEntry implements ProfilerPathEntry {
      long maxDuration = Long.MIN_VALUE;
      long minDuration = Long.MAX_VALUE;
      long accumulatedDuration;
      long count;
      final Object2LongOpenHashMap<String> counters = new Object2LongOpenHashMap<>();

      @Override
      public long getMaxDuration() {
         return this.maxDuration;
      }

      @Override
      public long getCount() {
         return this.count;
      }

      @Override
      public Object2LongMap<String> getCounters() {
         return Object2LongMaps.unmodifiable(this.counters);
      }

      @Override
      public long getDuration() {
         return this.accumulatedDuration;
      }
   }
}
