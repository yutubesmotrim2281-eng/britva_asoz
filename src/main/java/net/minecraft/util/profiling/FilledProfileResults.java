package net.minecraft.util.profiling;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.ReportType;
import net.minecraft.SharedConstants;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;

public class FilledProfileResults implements ProfileResults {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ProfilerPathEntry EMPTY = new ProfilerPathEntry() {
      @Override
      public long getCount() {
         return 0L;
      }

      @Override
      public long getDuration() {
         return 0L;
      }

      @Override
      public long getMaxDuration() {
         return 0L;
      }

      @Override
      public Object2LongMap<String> getCounters() {
         return Object2LongMaps.emptyMap();
      }
   };
   private static final Splitter SPLITTER = Splitter.on('\u001e');
   private static final Comparator<Entry<String, FilledProfileResults.CounterCollector>> COUNTER_ENTRY_COMPARATOR = Entry.<String, FilledProfileResults.CounterCollector>comparingByValue(
         Comparator.comparingLong(arg0_med8a65159cd11f56 -> arg0_med8a65159cd11f56.totalValue)
      )
      .reversed();
   private final Map<String, ? extends ProfilerPathEntry> entries;
   private final long startTimeNano;
   private final int startTimeTicks;
   private final long endTimeNano;
   private final int endTimeTicks;
   private final int tickDuration;

   private void appendProfilerResults(int arg0_m717bcdd4a1280d78, String arg1_m717bcdd4a1280d78, StringBuilder arg2_m717bcdd4a1280d78) {
      List<ResultField> local4_1_m717bcdd4a1280d78 = this.getTimes(arg1_m717bcdd4a1280d78);
      Object2LongMap<String> local5_2_m717bcdd4a1280d78 = ObjectUtils.firstNonNull(this.entries.get(arg1_m717bcdd4a1280d78), EMPTY).getCounters();
      local5_2_m717bcdd4a1280d78.forEach(
         (arg2_m992fcc9482ab27eb, arg3_m992fcc9482ab27eb) -> indentLine(arg2_m717bcdd4a1280d78, arg0_m717bcdd4a1280d78)
            .append('#')
            .append(arg2_m992fcc9482ab27eb)
            .append(' ')
            .append(arg3_m992fcc9482ab27eb)
            .append('/')
            .append(arg3_m992fcc9482ab27eb / this.tickDuration)
            .append('\n')
      );
      if (local4_1_m717bcdd4a1280d78.size() >= 3) {
         for (int local6_3_m717bcdd4a1280d78 = 1; local6_3_m717bcdd4a1280d78 < local4_1_m717bcdd4a1280d78.size(); local6_3_m717bcdd4a1280d78++) {
            ResultField local7_4_m717bcdd4a1280d78 = local4_1_m717bcdd4a1280d78.get(local6_3_m717bcdd4a1280d78);
            indentLine(arg2_m717bcdd4a1280d78, arg0_m717bcdd4a1280d78)
               .append(local7_4_m717bcdd4a1280d78.name)
               .append('(')
               .append(local7_4_m717bcdd4a1280d78.count)
               .append('/')
               .append(String.format(Locale.ROOT, "%.0f", (float)local7_4_m717bcdd4a1280d78.count / this.tickDuration))
               .append(')')
               .append(" - ")
               .append(String.format(Locale.ROOT, "%.2f", local7_4_m717bcdd4a1280d78.percentage))
               .append("%/")
               .append(String.format(Locale.ROOT, "%.2f", local7_4_m717bcdd4a1280d78.globalPercentage))
               .append("%\n");
            if (!"unspecified".equals(local7_4_m717bcdd4a1280d78.name)) {
               try {
                  this.appendProfilerResults(
                     arg0_m717bcdd4a1280d78 + 1, arg1_m717bcdd4a1280d78 + "\u001e" + local7_4_m717bcdd4a1280d78.name, arg2_m717bcdd4a1280d78
                  );
               } catch (Exception local8_8_m717bcdd4a1280d78) {
                  arg2_m717bcdd4a1280d78.append("[[ EXCEPTION ").append(local8_8_m717bcdd4a1280d78).append(" ]]");
               }
            }
         }
      }
   }

   @Override
   public int getEndTimeTicks() {
      return this.endTimeTicks;
   }

   private ProfilerPathEntry getEntry(String arg0_m5ae0d57b8767d542) {
      ProfilerPathEntry local2_1_m5ae0d57b8767d542 = this.entries.get(arg0_m5ae0d57b8767d542);
      return local2_1_m5ae0d57b8767d542 != null ? local2_1_m5ae0d57b8767d542 : EMPTY;
   }

   @Override
   public long getStartTimeNano() {
      return this.startTimeNano;
   }

   @Override
   public long getEndTimeNano() {
      return this.endTimeNano;
   }

   @Override
   public String getProfilerResults() {
      StringBuilder local1_1_m5ab2a34265e9e402 = new StringBuilder();
      this.appendProfilerResults(0, "root", local1_1_m5ab2a34265e9e402);
      return local1_1_m5ab2a34265e9e402.toString();
   }

   @Override
   public int getStartTimeTicks() {
      return this.startTimeTicks;
   }

   private void appendCounters(
      Map<String, FilledProfileResults.CounterCollector> arg0_md8b8557ec07862a8, StringBuilder arg1_md8b8557ec07862a8, int arg2_md8b8557ec07862a8
   ) {
      arg0_md8b8557ec07862a8.forEach((arg2_mea7e76cedac218a6, arg3_mea7e76cedac218a6) -> {
         arg1_md8b8557ec07862a8.append("-- Counter: ").append(arg2_mea7e76cedac218a6).append(" --\n");
         this.appendCounterResults(0, "root", arg3_mea7e76cedac218a6.children.get("root"), arg2_md8b8557ec07862a8, arg1_md8b8557ec07862a8);
         arg1_md8b8557ec07862a8.append("\n\n");
      });
   }

   private static StringBuilder indentLine(StringBuilder arg0_m9a3f50e10fd78066, int arg1_m9a3f50e10fd78066) {
      arg0_m9a3f50e10fd78066.append(String.format(Locale.ROOT, "[%02d] ", arg1_m9a3f50e10fd78066));

      for (int local2_1_m9a3f50e10fd78066 = 0; local2_1_m9a3f50e10fd78066 < arg1_m9a3f50e10fd78066; local2_1_m9a3f50e10fd78066++) {
         arg0_m9a3f50e10fd78066.append("|   ");
      }

      return arg0_m9a3f50e10fd78066;
   }

   private void appendCounterResults(
      int arg0_mbc2a7ccbec2e643e,
      String arg1_mbc2a7ccbec2e643e,
      FilledProfileResults.CounterCollector arg2_mbc2a7ccbec2e643e,
      int arg3_mbc2a7ccbec2e643e,
      StringBuilder arg4_mbc2a7ccbec2e643e
   ) {
      indentLine(arg4_mbc2a7ccbec2e643e, arg0_mbc2a7ccbec2e643e)
         .append(arg1_mbc2a7ccbec2e643e)
         .append(" total:")
         .append(arg2_mbc2a7ccbec2e643e.selfValue)
         .append('/')
         .append(arg2_mbc2a7ccbec2e643e.totalValue)
         .append(" average: ")
         .append(arg2_mbc2a7ccbec2e643e.selfValue / arg3_mbc2a7ccbec2e643e)
         .append('/')
         .append(arg2_mbc2a7ccbec2e643e.totalValue / arg3_mbc2a7ccbec2e643e)
         .append('\n');
      arg2_mbc2a7ccbec2e643e.children
         .entrySet()
         .stream()
         .sorted(COUNTER_ENTRY_COMPARATOR)
         .forEach(
            arg3_m4e99e2f28e0ba5d2 -> this.appendCounterResults(
               arg0_mbc2a7ccbec2e643e + 1, arg3_m4e99e2f28e0ba5d2.getKey(), arg3_m4e99e2f28e0ba5d2.getValue(), arg3_mbc2a7ccbec2e643e, arg4_mbc2a7ccbec2e643e
            )
         );
   }

   private static boolean isDirectChild(String arg0_m23f2c84216b12cf9, String arg1_m23f2c84216b12cf9) {
      return arg1_m23f2c84216b12cf9.length() > arg0_m23f2c84216b12cf9.length()
         && arg1_m23f2c84216b12cf9.startsWith(arg0_m23f2c84216b12cf9)
         && arg1_m23f2c84216b12cf9.indexOf(30, arg0_m23f2c84216b12cf9.length() + 1) < 0;
   }

   protected String getProfilerResults(long arg0_m01efe56d9693aff2, int arg1_m01efe56d9693aff2) {
      StringBuilder local4_1_m01efe56d9693aff2 = new StringBuilder();
      ReportType.PROFILE.appendHeader(local4_1_m01efe56d9693aff2, List.of());
      local4_1_m01efe56d9693aff2.append("Version: ").append(SharedConstants.getCurrentVersion().getId()).append('\n');
      local4_1_m01efe56d9693aff2.append("Time span: ").append(arg0_m01efe56d9693aff2 / 1000000L).append(" ms\n");
      local4_1_m01efe56d9693aff2.append("Tick span: ").append(arg1_m01efe56d9693aff2).append(" ticks\n");
      local4_1_m01efe56d9693aff2.append("// This is approximately ")
         .append(String.format(Locale.ROOT, "%.2f", arg1_m01efe56d9693aff2 / ((float)arg0_m01efe56d9693aff2 / 1.0E9F)))
         .append(" ticks per second. It should be ")
         .append(20)
         .append(" ticks per second\n\n");
      local4_1_m01efe56d9693aff2.append("--- BEGIN PROFILE DUMP ---\n\n");
      this.appendProfilerResults(0, "root", local4_1_m01efe56d9693aff2);
      local4_1_m01efe56d9693aff2.append("--- END PROFILE DUMP ---\n\n");
      Map<String, FilledProfileResults.CounterCollector> local5_2_m01efe56d9693aff2 = this.getCounterValues();
      if (!local5_2_m01efe56d9693aff2.isEmpty()) {
         local4_1_m01efe56d9693aff2.append("--- BEGIN COUNTER DUMP ---\n\n");
         this.appendCounters(local5_2_m01efe56d9693aff2, local4_1_m01efe56d9693aff2, arg1_m01efe56d9693aff2);
         local4_1_m01efe56d9693aff2.append("--- END COUNTER DUMP ---\n\n");
      }

      return local4_1_m01efe56d9693aff2.toString();
   }

   public FilledProfileResults(
      Map<String, ? extends ProfilerPathEntry> arg0_m9a1dd15d6b43818c,
      long arg1_m9a1dd15d6b43818c,
      int arg2_m9a1dd15d6b43818c,
      long arg3_m9a1dd15d6b43818c,
      int arg4_m9a1dd15d6b43818c
   ) {
      this.entries = arg0_m9a1dd15d6b43818c;
      this.startTimeNano = arg1_m9a1dd15d6b43818c;
      this.startTimeTicks = arg2_m9a1dd15d6b43818c;
      this.endTimeNano = arg3_m9a1dd15d6b43818c;
      this.endTimeTicks = arg4_m9a1dd15d6b43818c;
      this.tickDuration = arg4_m9a1dd15d6b43818c - arg2_m9a1dd15d6b43818c;
   }

   @Override
   public List<ResultField> getTimes(String arg0_m2c151105678666dc) {
      String local2_1_m2c151105678666dc = arg0_m2c151105678666dc;
      ProfilerPathEntry local3_2_m2c151105678666dc = this.getEntry("root");
      long local4_3_m2c151105678666dc = local3_2_m2c151105678666dc.getDuration();
      ProfilerPathEntry local6_4_m2c151105678666dc = this.getEntry(arg0_m2c151105678666dc);
      long local7_5_m2c151105678666dc = local6_4_m2c151105678666dc.getDuration();
      long local9_6_m2c151105678666dc = local6_4_m2c151105678666dc.getCount();
      List<ResultField> local11_7_m2c151105678666dc = Lists.newArrayList();
      if (!arg0_m2c151105678666dc.isEmpty()) {
         arg0_m2c151105678666dc = arg0_m2c151105678666dc + "\u001e";
      }

      long local12_9_m2c151105678666dc = 0L;

      for (String local15_11_m2c151105678666dc : this.entries.keySet()) {
         if (isDirectChild(arg0_m2c151105678666dc, local15_11_m2c151105678666dc)) {
            local12_9_m2c151105678666dc += this.getEntry(local15_11_m2c151105678666dc).getDuration();
         }
      }

      float local14_14_m2c151105678666dc = (float)local12_9_m2c151105678666dc;
      if (local12_9_m2c151105678666dc < local7_5_m2c151105678666dc) {
         local12_9_m2c151105678666dc = local7_5_m2c151105678666dc;
      }

      if (local4_3_m2c151105678666dc < local12_9_m2c151105678666dc) {
         local4_3_m2c151105678666dc = local12_9_m2c151105678666dc;
      }

      for (String local16_18_m2c151105678666dc : this.entries.keySet()) {
         if (isDirectChild(arg0_m2c151105678666dc, local16_18_m2c151105678666dc)) {
            ProfilerPathEntry local17_19_m2c151105678666dc = this.getEntry(local16_18_m2c151105678666dc);
            long local18_20_m2c151105678666dc = local17_19_m2c151105678666dc.getDuration();
            double local20_21_m2c151105678666dc = local18_20_m2c151105678666dc * 100.0 / local12_9_m2c151105678666dc;
            double local22_22_m2c151105678666dc = local18_20_m2c151105678666dc * 100.0 / local4_3_m2c151105678666dc;
            String local24_23_m2c151105678666dc = local16_18_m2c151105678666dc.substring(arg0_m2c151105678666dc.length());
            local11_7_m2c151105678666dc.add(
               new ResultField(
                  local24_23_m2c151105678666dc, local20_21_m2c151105678666dc, local22_22_m2c151105678666dc, local17_19_m2c151105678666dc.getCount()
               )
            );
         }
      }

      if ((float)local12_9_m2c151105678666dc > local14_14_m2c151105678666dc) {
         local11_7_m2c151105678666dc.add(
            new ResultField(
               "unspecified",
               ((float)local12_9_m2c151105678666dc - local14_14_m2c151105678666dc) * 100.0 / local12_9_m2c151105678666dc,
               ((float)local12_9_m2c151105678666dc - local14_14_m2c151105678666dc) * 100.0 / local4_3_m2c151105678666dc,
               local9_6_m2c151105678666dc
            )
         );
      }

      Collections.sort(local11_7_m2c151105678666dc);
      local11_7_m2c151105678666dc.add(
         0, new ResultField(local2_1_m2c151105678666dc, 100.0, local12_9_m2c151105678666dc * 100.0 / local4_3_m2c151105678666dc, local9_6_m2c151105678666dc)
      );
      return local11_7_m2c151105678666dc;
   }

   @Override
   public int getTickDuration() {
      return this.tickDuration;
   }

   @Override
   public boolean saveResults(Path arg0_m90d1b2b9d31041c1) {
      Writer local2_1_m90d1b2b9d31041c1 = null;

      boolean local3_5_m90d1b2b9d31041c1;
      try {
         Files.createDirectories(arg0_m90d1b2b9d31041c1.getParent());
         local2_1_m90d1b2b9d31041c1 = Files.newBufferedWriter(arg0_m90d1b2b9d31041c1, StandardCharsets.UTF_8);
         local2_1_m90d1b2b9d31041c1.write(this.getProfilerResults(this.getNanoDuration(), this.getTickDuration()));
         return true;
      } catch (Throwable local4_4_m90d1b2b9d31041c1) {
         LOGGER.error("Could not save profiler results to {}", arg0_m90d1b2b9d31041c1, local4_4_m90d1b2b9d31041c1);
         local3_5_m90d1b2b9d31041c1 = false;
      } finally {
         IOUtils.closeQuietly(local2_1_m90d1b2b9d31041c1);
      }

      return local3_5_m90d1b2b9d31041c1;
   }

   private Map<String, FilledProfileResults.CounterCollector> getCounterValues() {
      Map<String, FilledProfileResults.CounterCollector> local1_1_m593cebf1e5b1d6a6 = Maps.newTreeMap();
      this.entries
         .forEach(
            (arg1_me618d7e7c67c9d9b, arg2_me618d7e7c67c9d9b) -> {
               Object2LongMap<String> local3_1_me618d7e7c67c9d9b = arg2_me618d7e7c67c9d9b.getCounters();
               if (!local3_1_me618d7e7c67c9d9b.isEmpty()) {
                  List<String> local4_2_me618d7e7c67c9d9b = SPLITTER.splitToList(arg1_me618d7e7c67c9d9b);
                  local3_1_me618d7e7c67c9d9b.forEach(
                     (arg2_mcb1be56b48833047, arg3_mcb1be56b48833047) -> local1_1_m593cebf1e5b1d6a6.computeIfAbsent(
                           arg2_mcb1be56b48833047, arg0_ma9f3c8a68777b100 -> new FilledProfileResults.CounterCollector()
                        )
                        .addValue(local4_2_me618d7e7c67c9d9b.iterator(), arg3_mcb1be56b48833047)
                  );
               }
            }
         );
      return local1_1_m593cebf1e5b1d6a6;
   }

   static class CounterCollector {
      long selfValue;
      long totalValue;
      final Map<String, FilledProfileResults.CounterCollector> children = Maps.newHashMap();

      public void addValue(Iterator<String> arg0_mfbd7bec3c1670e0f, long arg1_mfbd7bec3c1670e0f) {
         this.totalValue += arg1_mfbd7bec3c1670e0f;
         if (!arg0_mfbd7bec3c1670e0f.hasNext()) {
            this.selfValue += arg1_mfbd7bec3c1670e0f;
         } else {
            this.children
               .computeIfAbsent(arg0_mfbd7bec3c1670e0f.next(), arg0_m17d0b2258c496b51 -> new FilledProfileResults.CounterCollector())
               .addValue(arg0_mfbd7bec3c1670e0f, arg1_mfbd7bec3c1670e0f);
         }
      }
   }
}
