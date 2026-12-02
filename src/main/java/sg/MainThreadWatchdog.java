package sg;

public final class MainThreadWatchdog {
   private static final long ЙЬ = 400L;
   private static final long ЙБ = 100L;
   private static final long Й2 = 2000L;
   private static volatile long lastHeartbeatMillis;
   private static volatile Thread mainThread;
   private static boolean started;
   private static final String THREAD_NAME = "britva-stall";
   private static final long POLL_INTERVAL_MS = 100L;
   private static final long STALL_THRESHOLD_MS = 400L;
   private static final long REPORT_COOLDOWN_MS = 2000L;
   private static final String STALL_PREFIX = "главный поток стоит ";
   private static final String STALL_SUFFIX = " мс:";
   private static final String STACK_FRAME_PREFIX = "\n      ";
   private static final String LOG_TAG = "stall";

   private static synchronized void startIfNeeded() {
      if (!started) {
         started = true;
         Thread watchdogThread = new Thread(
            () -> {
               long lastReportMillis = 0L;

               while (true) {
                  try {
                     Thread.sleep(POLL_INTERVAL_MS);
                  } catch (InterruptedException watchdogInterrupted) {
                     Thread.currentThread().interrupt();
                     return;
                  }

                  Thread watchedThread = mainThread;
                  long heartbeatMillis = lastHeartbeatMillis;
                  if (watchedThread != null && heartbeatMillis != 0L) {
                     long stallMillis = System.currentTimeMillis() - heartbeatMillis;
                     if (stallMillis >= STALL_THRESHOLD_MS && System.currentTimeMillis() - lastReportMillis >= REPORT_COOLDOWN_MS) {
                        lastReportMillis = System.currentTimeMillis();
                        StringBuilder message = new StringBuilder(STALL_PREFIX).append(stallMillis).append(STALL_SUFFIX);
                        StackTraceElement[] stack = watchedThread.getStackTrace();

                        for (int stackFrameIndex = 0;
                           stackFrameIndex < Math.min(stack.length, 12);
                           stackFrameIndex++
                        ) {
                           message.append(STACK_FRAME_PREFIX).append(stack[stackFrameIndex]);
                        }

                        sg.ClientTraceLog.log(LOG_TAG, message.toString());
                     }
                  }
               }
            },
            THREAD_NAME
         );
         watchdogThread.setDaemon(true);
         watchdogThread.start();
      }
   }

   private MainThreadWatchdog() {
   }

   public static void heartbeat() {
      lastHeartbeatMillis = System.currentTimeMillis();
      if (mainThread == null) {
         mainThread = Thread.currentThread();
      }

      startIfNeeded();
   }
}
