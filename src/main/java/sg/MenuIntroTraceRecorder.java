package sg;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import org.slf4j.Logger;

public final class MenuIntroTraceRecorder {
   private static final Logger logger = LogUtils.getLogger();
   private static final String TRACE_OUTPUT_PATH = System.getProperty(sg.MenuIntroTraceRecorder.TRACE_PATH_PROPERTY, "");
   private static final int н1 = 20000;
   private static final StringBuilder TRACE_BUFFER = new StringBuilder();
   private static long previousFrameNanos;
   private static int recordedFrames;
   private static int passIndex;
   private static boolean passStarted;
   private static float previousProgress;
   private static boolean shutdownHookRegistered;
   private static int submittedSections;
   private static int sectionRebuilds;
   private static boolean headerWritten;
   private static final long NEW_PASS_GAP_NANOS = 500000000L;
   private static final double NANOS_PER_MILLISECOND = 1000000.0;
   private static final String CSV_HEADER = "pass,kind,dt_ms,progress,v1,v2,v3,dissolve,v5,sections,rebuilds\n";
   private static final String CSV_ROW_FORMAT = "%d,%s,%.3f,%.5f,%.5f,%.5f,%.5f,%.5f,%.5f,%d,%d%n";
   private static final String SHUTDOWN_THREAD_NAME = "britva-intro-trace";
   private static final String WRITE_FAILURE_LOG = "стенд входа: не записался след {}";
   private static final String TRACE_PATH_PROPERTY = "britva.intro.trace";

   private MenuIntroTraceRecorder() {
   }

   private static void registerShutdownHook() {
      if (!shutdownHookRegistered) {
         shutdownHookRegistered = true;
         Runtime.getRuntime().addShutdownHook(new Thread(sg.MenuIntroTraceRecorder::flushToFile, SHUTDOWN_THREAD_NAME));
      }
   }

   public static void recordSubmittedSections(int sectionCount) {
      if (isEnabled()) {
         submittedSections += sectionCount;
      }
   }

   public static void recordFrame(
      String kind,
      float progress,
      float alphaOrCardForm,
      float edgeOrSheenPosition,
      float bendOrZoom,
      float dissolve,
      float inkOpacity
   ) {
      if (isEnabled() && recordedFrames < 20000) {
         long nowNanos = System.nanoTime();
         if (!passStarted || progress < previousProgress || nowNanos - previousFrameNanos > NEW_PASS_GAP_NANOS) {
            passStarted = true;
            passIndex++;
            previousFrameNanos = nowNanos;
            registerShutdownHook();
         }

         previousProgress = progress;
         float frameMillis = (float)((nowNanos - previousFrameNanos) / NANOS_PER_MILLISECOND);
         previousFrameNanos = nowNanos;
         if (!headerWritten) {
            headerWritten = true;
            TRACE_BUFFER.append(CSV_HEADER);
         }

         TRACE_BUFFER.append(
            String.format(
               Locale.ROOT,
               CSV_ROW_FORMAT,
               passIndex,
               kind,
               frameMillis,
               progress,
               alphaOrCardForm,
               edgeOrSheenPosition,
               bendOrZoom,
               dissolve,
               inkOpacity,
               submittedSections,
               sectionRebuilds
            )
         );
         recordedFrames++;
         submittedSections = 0;
         sectionRebuilds = 0;
      }
   }

   public static void recordSectionRebuild() {
      if (isEnabled()) {
         sectionRebuilds++;
      }
   }

   public static boolean isEnabled() {
      return !TRACE_OUTPUT_PATH.isEmpty();
   }

   private static void flushToFile() {
      if (TRACE_BUFFER.length() != 0) {
         try {
            Path tracePath = Path.of(TRACE_OUTPUT_PATH);
            if (tracePath.getParent() != null) {
               Files.createDirectories(tracePath.getParent());
            }

            Files.writeString(tracePath, TRACE_BUFFER.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
         } catch (IOException writeFailure) {
            logger.warn(WRITE_FAILURE_LOG, TRACE_OUTPUT_PATH, writeFailure);
         }
      }
   }
}
