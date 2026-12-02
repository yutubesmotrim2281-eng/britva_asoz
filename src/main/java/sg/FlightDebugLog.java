package sg;

import britva.client.api.MinecraftAccess;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;

public final class FlightDebugLog {
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern(sg.FlightDebugLog.TIME_PATTERN);
   private static final BlockingQueue<String> lines = new ArrayBlockingQueue<>(8192);
   private static final Map<String, Long> lastLogMillisByKey = new ConcurrentHashMap<>();
   private static volatile boolean enabled;
   private static volatile boolean consoleEnabled;
   private static volatile boolean writerStarted;
   private static final String EMPTY_MODE_LABEL = "-";
   private static final String MODE_CATEGORY = "режим";
   private static final String FILE_NAME = "fly_debug.log";
   private static final String STACK_TRACE_PREFIX = "\n        at ";
   private static final String WORKER_NAME = "fly-debug";
   private static final String TIME_PATTERN = "HH:mm:ss.SSS";

   private static synchronized void startWriter() {
      if (!writerStarted) {
         writerStarted = true;
         Thread worker = new Thread(
            () -> {
               try {
                  File file = file();
                  File parentDirectory = file.getParentFile();
                  if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
                     return;
                  }

                  PrintWriter writer = new PrintWriter(
                     new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8)
                  );

                  try {
                     while (true) {
                        String line = lines.take();
                        writer.println(line);
                        writer.flush();
                     }
                  } catch (Throwable var6) {
                     try {
                        writer.close();
                     } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                     }

                     throw var6;
                  }
               } catch (InterruptedException interrupted) {
                  Thread.currentThread().interrupt();
               } catch (Throwable var8) {
               }
            },
            WORKER_NAME
         );
         worker.setDaemon(true);
         worker.start();
      }
   }

   public static void logRateLimited(
      String key, long intervalMillis, String mode, String category, String message
   ) {
      if (enabled) {
         long nowMillis = System.currentTimeMillis();
         Long lastLogMillis = lastLogMillisByKey.get(key);
         if (lastLogMillis == null || nowMillis - lastLogMillis >= intervalMillis) {
            lastLogMillisByKey.put(key, nowMillis);
            enqueue("[" + category + "] " + mode + ": " + message);
         }
      }
   }

   private FlightDebugLog() {
   }

   public static void setEnabled(boolean value) {
      if (enabled != value) {
         enabled = value;
         if (value) {
            log(EMPTY_MODE_LABEL, MODE_CATEGORY, "дебаг полёта включён, пишу в " + file().getAbsolutePath());
         }
      }
   }

   public static void clearRateLimits() {
      lastLogMillisByKey.clear();
   }

   public static File file() {
      return new File(MinecraftAccess.clientDirectory, FILE_NAME);
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void logError(String mode, String category, String message, Throwable error) {
      if (enabled) {
         StringBuilder formattedError = new StringBuilder(
            "[ошибка/" + category + "] " + mode + ": " + message + " -> " + error
         );
         StackTraceElement[] stackTrace = error.getStackTrace();

         for (int index = 0; index < Math.min(6, stackTrace.length); index++) {
            formattedError.append(STACK_TRACE_PREFIX).append(stackTrace[index]);
         }

         enqueue(formattedError.toString());
      }
   }

   private static void enqueue(String message) {
      String line = LocalTime.now().format(TIME_FORMAT) + "  " + message;
      if (consoleEnabled) {
         System.out.println("[fly] " + line);
      }

      lines.offer(line);
      startWriter();
   }

   public static void log(String mode, String category, String message) {
      if (enabled) {
         enqueue("[" + category + "] " + mode + ": " + message);
      }
   }

   public static void setConsoleEnabled(boolean value) {
      consoleEnabled = value;
   }
}
