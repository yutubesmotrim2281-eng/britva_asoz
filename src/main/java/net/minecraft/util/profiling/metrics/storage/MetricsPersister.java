package net.minecraft.util.profiling.metrics.storage;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class MetricsPersister {
   public static final Path PROFILING_RESULTS_DIR = Paths.get("debug/profiling");
   public static final String METRICS_DIR_NAME = "metrics";
   public static final String DEVIATIONS_DIR_NAME = "deviations";
   public static final String PROFILING_RESULT_FILENAME = "profiling.txt";
   private static final Logger LOGGER = LogUtils.getLogger();
   private final String rootFolderName;

   public MetricsPersister(String arg0_mb648509f036a8979) {
      this.rootFolderName = arg0_mb648509f036a8979;
   }

   private void saveDeviations(Map<MetricSampler, List<RecordedDeviation>> arg0_m9ad67d2f5fb1beff, Path arg1_m9ad67d2f5fb1beff) {
      DateTimeFormatter local3_1_m9ad67d2f5fb1beff = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS", Locale.UK).withZone(ZoneId.systemDefault());
      arg0_m9ad67d2f5fb1beff.forEach(
         (arg2_ma0271792d6b30715, arg3_ma0271792d6b30715) -> arg3_ma0271792d6b30715.forEach(
            arg3_mcee5fecac80ddf32 -> {
               String local4_1_mcee5fecac80ddf32 = local3_1_m9ad67d2f5fb1beff.format(arg3_mcee5fecac80ddf32.timestamp);
               Path local5_2_mcee5fecac80ddf32 = arg1_m9ad67d2f5fb1beff.resolve(
                     Util.sanitizeName(arg2_ma0271792d6b30715.getName(), ResourceLocation::validPathChar)
                  )
                  .resolve(String.format(Locale.ROOT, "%d@%s.txt", arg3_mcee5fecac80ddf32.tick, local4_1_mcee5fecac80ddf32));
               arg3_mcee5fecac80ddf32.profilerResultAtTick.saveResults(local5_2_mcee5fecac80ddf32);
            }
         )
      );
   }

   private void saveMetrics(Set<MetricSampler> arg0_mbed2a362ef0e9e46, Path arg1_mbed2a362ef0e9e46) {
      if (arg0_mbed2a362ef0e9e46.isEmpty()) {
         throw new IllegalArgumentException("Expected at least one sampler to persist");
      }

      Map<MetricCategory, List<MetricSampler>> local3_2_mbed2a362ef0e9e46 = arg0_mbed2a362ef0e9e46.stream()
         .collect(Collectors.groupingBy(MetricSampler::getCategory));
      local3_2_mbed2a362ef0e9e46.forEach(
         (arg1_me875418733a7f931, arg2_me875418733a7f931) -> this.saveCategory(
            arg1_me875418733a7f931, (List<MetricSampler>)arg2_me875418733a7f931, arg1_mbed2a362ef0e9e46
         )
      );
   }

   private void saveProfilingTaskExecutionResult(ProfileResults arg0_m809293fbd6b4c20c, Path arg1_m809293fbd6b4c20c) {
      arg0_m809293fbd6b4c20c.saveResults(arg1_m809293fbd6b4c20c.resolve("profiling.txt"));
   }

   public Path saveReports(
      Set<MetricSampler> arg0_m08d272d7bfe49993, Map<MetricSampler, List<RecordedDeviation>> arg1_m08d272d7bfe49993, ProfileResults arg2_m08d272d7bfe49993
   ) {
      try {
         Files.createDirectories(PROFILING_RESULTS_DIR);
      } catch (IOException local4_3_m08d272d7bfe49993) {
         throw new UncheckedIOException(local4_3_m08d272d7bfe49993);
      }

      try {
         Path local4_5_m08d272d7bfe49993 = Files.createTempDirectory("minecraft-profiling");
         local4_5_m08d272d7bfe49993.toFile().deleteOnExit();
         Files.createDirectories(PROFILING_RESULTS_DIR);
         Path local5_6_m08d272d7bfe49993 = local4_5_m08d272d7bfe49993.resolve(this.rootFolderName);
         Path local6_7_m08d272d7bfe49993 = local5_6_m08d272d7bfe49993.resolve("metrics");
         this.saveMetrics(arg0_m08d272d7bfe49993, local6_7_m08d272d7bfe49993);
         if (!arg1_m08d272d7bfe49993.isEmpty()) {
            this.saveDeviations(arg1_m08d272d7bfe49993, local5_6_m08d272d7bfe49993.resolve("deviations"));
         }

         this.saveProfilingTaskExecutionResult(arg2_m08d272d7bfe49993, local5_6_m08d272d7bfe49993);
         return local4_5_m08d272d7bfe49993;
      } catch (IOException local4_11_m08d272d7bfe49993) {
         throw new UncheckedIOException(local4_11_m08d272d7bfe49993);
      }
   }

   private void saveCategory(MetricCategory arg0_m84ad3538981bf039, List<MetricSampler> arg1_m84ad3538981bf039, Path arg2_m84ad3538981bf039) {
      Path local4_1_m84ad3538981bf039 = arg2_m84ad3538981bf039.resolve(
         Util.sanitizeName(arg0_m84ad3538981bf039.getDescription(), ResourceLocation::validPathChar) + ".csv"
      );
      Writer local5_2_m84ad3538981bf039 = null;

      try {
         Files.createDirectories(local4_1_m84ad3538981bf039.getParent());
         local5_2_m84ad3538981bf039 = Files.newBufferedWriter(local4_1_m84ad3538981bf039, StandardCharsets.UTF_8);
         CsvOutput.Builder local6_3_m84ad3538981bf039 = CsvOutput.builder();
         local6_3_m84ad3538981bf039.addColumn("@tick");

         for (MetricSampler local8_5_m84ad3538981bf039 : arg1_m84ad3538981bf039) {
            local6_3_m84ad3538981bf039.addColumn(local8_5_m84ad3538981bf039.getName());
         }

         CsvOutput local7_8_m84ad3538981bf039 = local6_3_m84ad3538981bf039.build(local5_2_m84ad3538981bf039);
         List<MetricSampler.SamplerResult> local8_9_m84ad3538981bf039 = arg1_m84ad3538981bf039.stream().map(MetricSampler::result).collect(Collectors.toList());
         int local9_10_m84ad3538981bf039 = local8_9_m84ad3538981bf039.stream().mapToInt(MetricSampler.SamplerResult::getFirstTick).summaryStatistics().getMin();
         int local10_11_m84ad3538981bf039 = local8_9_m84ad3538981bf039.stream().mapToInt(MetricSampler.SamplerResult::getLastTick).summaryStatistics().getMax();

         for (int local11_12_m84ad3538981bf039 = local9_10_m84ad3538981bf039;
            local11_12_m84ad3538981bf039 <= local10_11_m84ad3538981bf039;
            local11_12_m84ad3538981bf039++
         ) {
            int local12_13_m84ad3538981bf039 = local11_12_m84ad3538981bf039;
            Stream<String> local13_14_m84ad3538981bf039 = local8_9_m84ad3538981bf039.stream()
               .map(arg1_m5e791d47394f1f14 -> String.valueOf(arg1_m5e791d47394f1f14.valueAtTick(local12_13_m84ad3538981bf039)));
            Object[] local14_15_m84ad3538981bf039 = Stream.concat(Stream.of(String.valueOf(local11_12_m84ad3538981bf039)), local13_14_m84ad3538981bf039)
               .toArray(String[]::new);
            local7_8_m84ad3538981bf039.writeRow(local14_15_m84ad3538981bf039);
         }

         LOGGER.info("Flushed metrics to {}", local4_1_m84ad3538981bf039);
      } catch (Exception local6_20_m84ad3538981bf039) {
         LOGGER.error("Could not save profiler results to {}", local4_1_m84ad3538981bf039, local6_20_m84ad3538981bf039);
      } finally {
         IOUtils.closeQuietly(local5_2_m84ad3538981bf039);
      }
   }
}
