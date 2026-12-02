package britva.client.module.impl.player;

import britva.client.api.MinecraftAccess;
import com.sun.management.ThreadMXBean;
import java.io.File;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;

public final class VBSuckerPerformanceProfiler {
   private static final VBSuckerPerformanceProfiler.Stage[] STAGES = VBSuckerPerformanceProfiler.Stage.values();
   private static final long[] totalStageNanos = new long[STAGES.length];
   private static final long[] worstStageNanos = new long[STAGES.length];
   private static final long[] totalStageAllocationBytes = new long[STAGES.length];
   private static final long[] stageStartAllocationBytes = new long[STAGES.length];
   private static final int[] stageCallCounts = new int[STAGES.length];
   private static final long шю = 5000000000L;
   private static final ThreadMXBean threadAllocationBean = findThreadAllocationBean();
   private static boolean enabled;
   private static boolean headerWritten;
   private static long windowStartedAtNanos;
   private static long windowStartGcMillis;
   private static long windowStartGcCount;
   private static int snapshotCount;
   private static long totalSnapshotNanos;
   private static long worstSnapshotNanos;
   private static long totalCellQueries;
   private static long totalCellRecomputations;
   private static long totalSnapshotCells;
   private static final long LOG_WINDOW_NANOS = 5000000000L;
   private static final double MIN_WINDOW_SECONDS = 0.001;
   private static final double NANOS_PER_SECOND = 1.0E9;
   private static final String LOG_HEADER_UNITS = "# окно ~5 с; стадия: мс в секунду / худший вызов, мс / МБ аллокаций в секунду. Вложены: снимок, кандидаты, ";
   private static final String LOG_HEADER_NESTING = "патруль — в «цели»; мозг — в «навигатор». Снимки: сколько собрано, среднее и худшее время, вопросов к ";
   private static final String LOG_HEADER_SNAPSHOTS = "клеткам и пересчитано заново (промахи памяти клеток), клеток в снимке — всё на одну сборку.\n";
   private static final String TIME_FORMAT = "HH:mm:ss";
   private static final String SUMMARY_FORMAT = " fps %d, тиков %d, кадров %d, gc %d мс/%d |";
   private static final String STAGE_FORMAT = " %s %.2f/%.2f/%.1f";
   private static final double TOTAL_NANOS_PER_MILLISECOND = 1000000.0;
   private static final double WORST_NANOS_PER_MILLISECOND = 1000000.0;
   private static final double BYTES_PER_MEBIBYTE = 1048576.0;
   private static final String SNAPSHOT_FORMAT = " | снимков %d, ср %.2f мс, худш %.2f мс, вопросов %d, пересчёт %d, клеток %d";
   private static final double SNAPSHOT_NANOS_PER_MILLISECOND = 1000000.0;
   private static final double SNAPSHOT_WORST_NANOS_PER_MILLISECOND = 1000000.0;
   private static final String LOG_PATH = "britva/vbsucker_perf.log";

   private static long getCurrentThreadAllocatedBytes() {
      try {
         return threadAllocationBean == null ? 0L : threadAllocationBean.getCurrentThreadAllocatedBytes();
      } catch (Throwable allocationUnavailable) {
         return 0L;
      }
   }

   static void setEnabled(boolean newEnabled) {
      if (enabled && !newEnabled) {
         writeWindow(System.nanoTime());
      }

      enabled = newEnabled;
      resetWindow(System.nanoTime());
   }

   private static void writeWindow(long nowNanos) {
      double windowSeconds = Math.max(MIN_WINDOW_SECONDS, (nowNanos - windowStartedAtNanos) / NANOS_PER_SECOND);
      StringBuilder logLine = new StringBuilder(400);
      if (!headerWritten) {
         logLine.append(LOG_HEADER_UNITS).append(LOG_HEADER_NESTING).append(LOG_HEADER_SNAPSHOTS);
         headerWritten = true;
      }

      long[] gcTotals = getGcTotals();
      logLine.append(LocalTime.now().format(DateTimeFormatter.ofPattern(TIME_FORMAT)))
         .append(
            String.format(
               Locale.ROOT,
               SUMMARY_FORMAT,
               MinecraftAccess.mc.getFps(),
               stageCallCounts[VBSuckerPerformanceProfiler.Stage.TARGETS.ordinal()],
               stageCallCounts[VBSuckerPerformanceProfiler.Stage.FRAME3D.ordinal()],
               gcTotals[0] - windowStartGcMillis,
               gcTotals[1] - windowStartGcCount
            )
         );

      for (VBSuckerPerformanceProfiler.Stage stage : STAGES) {
         int stageIndex = stage.ordinal();
         if (stageCallCounts[stageIndex] != 0) {
            logLine.append(
               String.format(
                  Locale.ROOT,
                  STAGE_FORMAT,
                  stage.label,
                  totalStageNanos[stageIndex] / TOTAL_NANOS_PER_MILLISECOND / windowSeconds,
                  worstStageNanos[stageIndex] / WORST_NANOS_PER_MILLISECOND,
                  totalStageAllocationBytes[stageIndex] / BYTES_PER_MEBIBYTE / windowSeconds
               )
            );
         }
      }

      if (snapshotCount > 0) {
         logLine.append(String.format(Locale.ROOT, SNAPSHOT_FORMAT, snapshotCount, totalSnapshotNanos / SNAPSHOT_NANOS_PER_MILLISECOND / snapshotCount, worstSnapshotNanos / SNAPSHOT_WORST_NANOS_PER_MILLISECOND, totalCellQueries / snapshotCount, totalCellRecomputations / snapshotCount, totalSnapshotCells / snapshotCount));
      }

      logLine.append('\n');

      try {
         File logFile = new File(MinecraftAccess.mc.gameDirectory, LOG_PATH);
         File logDirectory = logFile.getParentFile();
         if (logDirectory != null && !logDirectory.isDirectory()) {
            logDirectory.mkdirs();
         }

         Files.write(
            logFile.toPath(),
            logLine.toString().getBytes(StandardCharsets.UTF_8),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
         );
      } catch (Throwable logWriteFailure) {
      }
   }

   private static void resetWindow(long nowNanos) {
      Arrays.fill(totalStageNanos, 0L);
      Arrays.fill(worstStageNanos, 0L);
      Arrays.fill(totalStageAllocationBytes, 0L);
      Arrays.fill(stageCallCounts, 0);
      snapshotCount = 0;
      totalSnapshotCells = 0L;
      totalCellRecomputations = 0L;
      totalCellQueries = 0L;
      worstSnapshotNanos = 0L;
      totalSnapshotNanos = 0L;
      windowStartedAtNanos = nowNanos;
      long[] gcTotals = getGcTotals();
      windowStartGcMillis = gcTotals[0];
      windowStartGcCount = gcTotals[1];
   }

   static void flushIfDue() {
      if (enabled) {
         long nowNanos = System.nanoTime();
         if (nowNanos - windowStartedAtNanos >= LOG_WINDOW_NANOS) {
            writeWindow(nowNanos);
            resetWindow(nowNanos);
         }
      }
   }

   private VBSuckerPerformanceProfiler() {
   }

   private static ThreadMXBean findThreadAllocationBean() {
      try {
         return ManagementFactory.getThreadMXBean() instanceof ThreadMXBean bean
               && bean.isThreadAllocatedMemorySupported()
            ? bean
            : null;
      } catch (Throwable allocationUnsupported) {
         return null;
      }
   }

   public static long beginStage(VBSuckerPerformanceProfiler.Stage stage) {
      if (enabled && MinecraftAccess.mc.isSameThread()) {
         stageStartAllocationBytes[stage.ordinal()] = getCurrentThreadAllocatedBytes();
         return System.nanoTime();
      } else {
         return 0L;
      }
   }

   private static long[] getGcTotals() {
      long collectionMillis = 0L;
      long collectionCount = 0L;

      for (GarbageCollectorMXBean collector : ManagementFactory.getGarbageCollectorMXBeans()) {
         collectionMillis += Math.max(0L, collector.getCollectionTime());
         collectionCount += Math.max(0L, collector.getCollectionCount());
      }

      return new long[]{collectionMillis, collectionCount};
   }

   public static void endStage(VBSuckerPerformanceProfiler.Stage stage, long startedAtNanos) {
      if (startedAtNanos != 0L && enabled) {
         long elapsedNanos = System.nanoTime() - startedAtNanos;
         int stageIndex = stage.ordinal();
         totalStageNanos[stageIndex] = totalStageNanos[stageIndex] + elapsedNanos;
         if (elapsedNanos > worstStageNanos[stageIndex]) {
            worstStageNanos[stageIndex] = elapsedNanos;
         }

         stageCallCounts[stageIndex]++;
         totalStageAllocationBytes[stageIndex] = totalStageAllocationBytes[stageIndex] + Math.max(0L, getCurrentThreadAllocatedBytes() - stageStartAllocationBytes[stageIndex]);
      }
   }

   static void recordSnapshot(long elapsedNanos, long cellQueries, long cellRecomputations, int snapshotCells) {
      if (enabled) {
         snapshotCount++;
         totalSnapshotNanos += elapsedNanos;
         if (elapsedNanos > worstSnapshotNanos) {
            worstSnapshotNanos = elapsedNanos;
         }

         totalCellQueries += cellQueries;
         totalCellRecomputations += cellRecomputations;
         totalSnapshotCells += snapshotCells;
      }
   }

   public enum Stage {
      TARGETS("цели"),
      SNAP("снимок"),
      CANDIDATES("кандидаты"),
      PATROL("патруль"),
      NAV("навигатор"),
      BRAIN("мозг"),
      INV("инвентарь"),
      PATH("путь"),
      RECORDER("запись"),
      FRAME3D("кадр3D"),
      FRAME2D("кадр2D"),
      BARITONE("baritone"),
      BARITONE3D("baritone3D");

      final String label;

      Stage(String label) {
         this.label = label;
      }
   }
}
