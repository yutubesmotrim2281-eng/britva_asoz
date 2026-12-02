package net.minecraft.server.dedicated;

import com.google.common.collect.Streams;
import com.mojang.logging.LogUtils;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.Util;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.TimeUtil;
import net.minecraft.world.level.GameRules;
import org.slf4j.Logger;

public class ServerWatchdog implements Runnable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final long MAX_SHUTDOWN_TIME = 10000L;
   private static final int SHUTDOWN_STATUS = 1;
   private final DedicatedServer server;
   private final long maxTickTimeNanos;

   public ServerWatchdog(DedicatedServer arg0_mdc5dd4bc940fb14f) {
      this.server = arg0_mdc5dd4bc940fb14f;
      this.maxTickTimeNanos = arg0_mdc5dd4bc940fb14f.getMaxTickLength() * TimeUtil.NANOSECONDS_PER_MILLISECOND;
   }

   private void exit() {
      try {
         Timer local1_1_m4b11d85bcc266656 = new Timer();
         local1_1_m4b11d85bcc266656.schedule(new TimerTask() {
            @Override
            public void run() {
               Runtime.getRuntime().halt(1);
            }
         }, 10000L);
         System.exit(1);
      } catch (Throwable local1_4_m4b11d85bcc266656) {
         Runtime.getRuntime().halt(1);
      }
   }

   @Override
   public void run() {
      while (this.server.isRunning()) {
         long local1_1_mbed2d822daa31374 = this.server.getNextTickTime();
         long local3_2_mbed2d822daa31374 = Util.getNanos();
         long local5_3_mbed2d822daa31374 = local3_2_mbed2d822daa31374 - local1_1_mbed2d822daa31374;
         if (local5_3_mbed2d822daa31374 > this.maxTickTimeNanos) {
            LOGGER.error(
               LogUtils.FATAL_MARKER,
               "A single server tick took {} seconds (should be max {})",
               String.format(Locale.ROOT, "%.2f", (float)local5_3_mbed2d822daa31374 / (float)TimeUtil.NANOSECONDS_PER_SECOND),
               String.format(Locale.ROOT, "%.2f", this.server.tickRateManager().millisecondsPerTick() / (float)TimeUtil.MILLISECONDS_PER_SECOND)
            );
            LOGGER.error(LogUtils.FATAL_MARKER, "Considering it to be crashed, server will forcibly shutdown.");
            CrashReport local7_4_mbed2d822daa31374 = createWatchdogCrashReport("Watching Server", this.server.getRunningThread().threadId());
            this.server.fillSystemReport(local7_4_mbed2d822daa31374.getSystemReport());
            CrashReportCategory local8_5_mbed2d822daa31374 = local7_4_mbed2d822daa31374.addCategory("Performance stats");
            local8_5_mbed2d822daa31374.setDetail(
               "Random tick rate", () -> this.server.getWorldData().getGameRules().getRule(GameRules.RULE_RANDOMTICKING).toString()
            );
            local8_5_mbed2d822daa31374.setDetail(
               "Level stats",
               () -> Streams.stream(this.server.getAllLevels())
                  .map(arg0_me983e5925446c9db -> arg0_me983e5925446c9db.dimension().location() + ": " + arg0_me983e5925446c9db.getWatchdogStats())
                  .collect(Collectors.joining(",\n"))
            );
            Bootstrap.realStdoutPrintln("Crash report:\n" + local7_4_mbed2d822daa31374.getFriendlyReport(ReportType.CRASH));
            Path local9_6_mbed2d822daa31374 = this.server
               .getServerDirectory()
               .resolve("crash-reports")
               .resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
            if (local7_4_mbed2d822daa31374.saveToFile(local9_6_mbed2d822daa31374, ReportType.CRASH)) {
               LOGGER.error("This crash report has been saved to: {}", local9_6_mbed2d822daa31374.toAbsolutePath());
            } else {
               LOGGER.error("We were unable to save this crash report to disk.");
            }

            this.exit();
         }

         try {
            Thread.sleep((local1_1_mbed2d822daa31374 + this.maxTickTimeNanos - local3_2_mbed2d822daa31374) / TimeUtil.NANOSECONDS_PER_MILLISECOND);
         } catch (InterruptedException var10) {
         }
      }
   }

   public static CrashReport createWatchdogCrashReport(String arg0_m5ec90ee309fa27e5, long arg1_m5ec90ee309fa27e5) {
      ThreadMXBean local3_1_m5ec90ee309fa27e5 = ManagementFactory.getThreadMXBean();
      ThreadInfo[] local4_2_m5ec90ee309fa27e5 = local3_1_m5ec90ee309fa27e5.dumpAllThreads(true, true);
      StringBuilder local5_3_m5ec90ee309fa27e5 = new StringBuilder();
      Error local6_4_m5ec90ee309fa27e5 = new Error("Watchdog");

      for (ThreadInfo local10_6_m5ec90ee309fa27e5 : local4_2_m5ec90ee309fa27e5) {
         if (local10_6_m5ec90ee309fa27e5.getThreadId() == arg1_m5ec90ee309fa27e5) {
            local6_4_m5ec90ee309fa27e5.setStackTrace(local10_6_m5ec90ee309fa27e5.getStackTrace());
         }

         local5_3_m5ec90ee309fa27e5.append(local10_6_m5ec90ee309fa27e5);
         local5_3_m5ec90ee309fa27e5.append("\n");
      }

      CrashReport local7_10_m5ec90ee309fa27e5 = new CrashReport(arg0_m5ec90ee309fa27e5, local6_4_m5ec90ee309fa27e5);
      CrashReportCategory local8_11_m5ec90ee309fa27e5 = local7_10_m5ec90ee309fa27e5.addCategory("Thread Dump");
      local8_11_m5ec90ee309fa27e5.setDetail("Threads", local5_3_m5ec90ee309fa27e5);
      return local7_10_m5ec90ee309fa27e5;
   }
}
