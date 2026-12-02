package sg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

public final class GpuPassProfiler {
   public static boolean enabled;
   public static boolean finishBeforeMark;
   private static final int йе = 256;
   private static final int йи = 4;
   private static int[] queries;
   private static final String[][] labelsByFrame = new String[4][256];
   private static final int[] queryCounts = new int[4];
   private static int frameIndex;
   private static final Map<String, double[]> accumulatedMillis = new LinkedHashMap<>();
   private static long sampledFrames;
   private static final int TIMESTAMP = 36392;
   private static final int INITIAL_QUERY_RESULT = 34918;
   private static final int NEXT_QUERY_RESULT = 34918;
   private static final double NANOS_PER_MILLISECOND = 1000000.0;
   private static final String TOTAL_SKIP_IDLE_LABEL = "простой";
   private static final String ROW_SKIP_IDLE_LABEL = "простой";
   private static final String PASS_ROW_FORMAT = "  %-26s %.4f мс  (%4.1f%%)%n";
   private static final double PERCENT_SCALE = 100.0;
   private static final double MIN_TOTAL_FOR_PERCENT = 1.0E-9;
   private static final String TOTAL_FORMAT = "  %-26s %.4f мс%n";
   private static final String TOTAL_LABEL = "проходы всего";
   private static final String IDLE_LOOKUP_LABEL = "простой";
   private static final String IDLE_FORMAT = "  %-26s %.4f мс (ждёт процессор, не цена)%n";
   private static final String IDLE_DISPLAY_LABEL = "простой";
   private static final String FRAME_COUNT_FORMAT = "  кадров: %d%n";

   public static String report() {
      StringBuilder report = new StringBuilder();
      double totalMillis = 0.0;
      List<Entry<String, double[]>> sortedPasses = new ArrayList<>(accumulatedMillis.entrySet());
      sortedPasses.sort(
         (first, second) -> Double.compare(second.getValue()[0], first.getValue()[0])
      );

      for (Entry<String, double[]> pass : sortedPasses) {
         if (!pass.getKey().equals(TOTAL_SKIP_IDLE_LABEL)) {
            totalMillis += ((double[])pass.getValue())[0];
         }
      }

      for (Entry<String, double[]> pass : sortedPasses) {
         double averageMillis = pass.getValue()[0] / Math.max(1L, sampledFrames);
         if (!pass.getKey().equals(ROW_SKIP_IDLE_LABEL)) {
            report.append(
               String.format(
                  Locale.ROOT,
                  PASS_ROW_FORMAT,
                  pass.getKey(),
                  averageMillis,
                  PERCENT_SCALE * pass.getValue()[0] / Math.max(MIN_TOTAL_FOR_PERCENT, totalMillis)
               )
            );
         }
      }

      report.append(String.format(Locale.ROOT, TOTAL_FORMAT, TOTAL_LABEL, totalMillis / Math.max(1L, sampledFrames)));
      double[] idleMillis = accumulatedMillis.get(IDLE_LOOKUP_LABEL);
      report.append(
         String.format(Locale.ROOT, IDLE_FORMAT, IDLE_DISPLAY_LABEL, idleMillis == null ? 0.0 : idleMillis[0] / Math.max(1L, sampledFrames))
      );
      report.append(String.format(Locale.ROOT, FRAME_COUNT_FORMAT, sampledFrames));
      return report.toString();
   }

   public static void advanceFrame() {
      if (enabled && queries != null) {
         int resolvedFrame = (frameIndex + 1) % 4;
         int queryCount = queryCounts[resolvedFrame];
         if (queryCount > 1) {
            long previousTimestamp = GL33.glGetQueryObjecti64(queries[resolvedFrame * 256], INITIAL_QUERY_RESULT);

            for (int queryIndex = 1; queryIndex < queryCount; queryIndex++) {
               long timestamp = GL33.glGetQueryObjecti64(queries[resolvedFrame * 256 + queryIndex], NEXT_QUERY_RESULT);
               String label = labelsByFrame[resolvedFrame][queryIndex - 1];
               accumulatedMillis.computeIfAbsent(label, missingLabel -> new double[1])[0] += (
                     timestamp - previousTimestamp
                  )
                  / NANOS_PER_MILLISECOND;
               previousTimestamp = timestamp;
            }

            sampledFrames++;
         }

         queryCounts[resolvedFrame] = 0;
         frameIndex = resolvedFrame;
      }
   }

   public static void mark(String label) {
      if (enabled) {
         if (queries == null) {
            queries = new int[1024];
            GL15.glGenQueries(queries);
         }

         int queryIndex = queryCounts[frameIndex];
         if (finishBeforeMark) {
            GL11.glFinish();
         }

         if (queryIndex < 256) {
            GL33.glQueryCounter(queries[frameIndex * 256 + queryIndex], TIMESTAMP);
            labelsByFrame[frameIndex][queryIndex] = label;
            queryCounts[frameIndex] = queryIndex + 1;
         }
      }
   }

   private GpuPassProfiler() {
   }

   public static void reset() {
      accumulatedMillis.clear();
      sampledFrames = 0L;
   }
}
