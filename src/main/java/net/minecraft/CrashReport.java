package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.util.MemoryReserve;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

public class CrashReport {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
   private final String title;
   private final Throwable exception;
   private final List<CrashReportCategory> details = Lists.newArrayList();
   @Nullable
   private Path saveFile;
   private boolean trackingStackTrace = true;
   private StackTraceElement[] uncategorizedStackTrace = new StackTraceElement[0];
   private final SystemReport systemReport = new SystemReport();

   public String getFriendlyReport(ReportType arg0_m8ac70d1dcbc9bef3) {
      return this.getFriendlyReport(arg0_m8ac70d1dcbc9bef3, List.of());
   }

   public String getExceptionMessage() {
      StringWriter local1_1_mfaafd7a699a73dbb = null;
      PrintWriter local2_2_mfaafd7a699a73dbb = null;
      Throwable local3_3_mfaafd7a699a73dbb = this.exception;
      if (local3_3_mfaafd7a699a73dbb.getMessage() == null) {
         if (local3_3_mfaafd7a699a73dbb instanceof NullPointerException) {
            local3_3_mfaafd7a699a73dbb = new NullPointerException(this.title);
         } else if (local3_3_mfaafd7a699a73dbb instanceof StackOverflowError) {
            local3_3_mfaafd7a699a73dbb = new StackOverflowError(this.title);
         } else if (local3_3_mfaafd7a699a73dbb instanceof OutOfMemoryError) {
            local3_3_mfaafd7a699a73dbb = new OutOfMemoryError(this.title);
         }

         local3_3_mfaafd7a699a73dbb.setStackTrace(this.exception.getStackTrace());
      }

      String local4_8_mfaafd7a699a73dbb;
      try {
         local1_1_mfaafd7a699a73dbb = new StringWriter();
         local2_2_mfaafd7a699a73dbb = new PrintWriter(local1_1_mfaafd7a699a73dbb);
         local3_3_mfaafd7a699a73dbb.printStackTrace(local2_2_mfaafd7a699a73dbb);
         local4_8_mfaafd7a699a73dbb = local1_1_mfaafd7a699a73dbb.toString();
      } finally {
         IOUtils.closeQuietly(local1_1_mfaafd7a699a73dbb);
         IOUtils.closeQuietly(local2_2_mfaafd7a699a73dbb);
      }

      return local4_8_mfaafd7a699a73dbb;
   }

   public CrashReportCategory addCategory(String arg0_m385c9324efee3489) {
      return this.addCategory(arg0_m385c9324efee3489, 1);
   }

   public static CrashReport forThrowable(Throwable arg0_m7bd4e4a227936d96, String arg1_m7bd4e4a227936d96) {
      while (arg0_m7bd4e4a227936d96 instanceof CompletionException && arg0_m7bd4e4a227936d96.getCause() != null) {
         arg0_m7bd4e4a227936d96 = arg0_m7bd4e4a227936d96.getCause();
      }

      CrashReport local2_3_m7bd4e4a227936d96;
      if (arg0_m7bd4e4a227936d96 instanceof ReportedException local3_2_m7bd4e4a227936d96) {
         local2_3_m7bd4e4a227936d96 = local3_2_m7bd4e4a227936d96.getReport();
      } else {
         local2_3_m7bd4e4a227936d96 = new CrashReport(arg1_m7bd4e4a227936d96, arg0_m7bd4e4a227936d96);
      }

      return local2_3_m7bd4e4a227936d96;
   }

   public String getFriendlyReport(ReportType arg0_m2d2c4664ed0edc59, List<String> arg1_m2d2c4664ed0edc59) {
      StringBuilder local3_1_m2d2c4664ed0edc59 = new StringBuilder();
      arg0_m2d2c4664ed0edc59.appendHeader(local3_1_m2d2c4664ed0edc59, arg1_m2d2c4664ed0edc59);
      local3_1_m2d2c4664ed0edc59.append("Time: ");
      local3_1_m2d2c4664ed0edc59.append(DATE_TIME_FORMATTER.format(ZonedDateTime.now()));
      local3_1_m2d2c4664ed0edc59.append("\n");
      local3_1_m2d2c4664ed0edc59.append("Description: ");
      local3_1_m2d2c4664ed0edc59.append(this.title);
      local3_1_m2d2c4664ed0edc59.append("\n\n");
      local3_1_m2d2c4664ed0edc59.append(this.getExceptionMessage());
      local3_1_m2d2c4664ed0edc59.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

      for (int local4_2_m2d2c4664ed0edc59 = 0; local4_2_m2d2c4664ed0edc59 < 87; local4_2_m2d2c4664ed0edc59++) {
         local3_1_m2d2c4664ed0edc59.append("-");
      }

      local3_1_m2d2c4664ed0edc59.append("\n\n");
      this.getDetails(local3_1_m2d2c4664ed0edc59);
      return local3_1_m2d2c4664ed0edc59.toString();
   }

   public static void preload() {
      MemoryReserve.allocate();
      new CrashReport("Don't panic!", new Throwable()).getFriendlyReport(ReportType.CRASH);
   }

   public boolean saveToFile(Path arg0_m3b9928c32416ef70, ReportType arg1_m3b9928c32416ef70) {
      return this.saveToFile(arg0_m3b9928c32416ef70, arg1_m3b9928c32416ef70, List.of());
   }

   public boolean saveToFile(Path arg0_m4dc83b650cc888f5, ReportType arg1_m4dc83b650cc888f5, List<String> arg2_m4dc83b650cc888f5) {
      if (this.saveFile != null) {
         return false;
      }

      try {
         if (arg0_m4dc83b650cc888f5.getParent() != null) {
            FileUtil.createDirectoriesSafe(arg0_m4dc83b650cc888f5.getParent());
         }

         try (Writer local4_3_m4dc83b650cc888f5 = Files.newBufferedWriter(arg0_m4dc83b650cc888f5, StandardCharsets.UTF_8)) {
            local4_3_m4dc83b650cc888f5.write(this.getFriendlyReport(arg1_m4dc83b650cc888f5, arg2_m4dc83b650cc888f5));
         }

         this.saveFile = arg0_m4dc83b650cc888f5;
         return true;
      } catch (Throwable local4_13_m4dc83b650cc888f5) {
         LOGGER.error("Could not save crash report to {}", arg0_m4dc83b650cc888f5, local4_13_m4dc83b650cc888f5);
         return false;
      }
   }

   @Nullable
   public Path getSaveFile() {
      return this.saveFile;
   }

   public String getTitle() {
      return this.title;
   }

   public CrashReportCategory addCategory(String arg0_m0f3722512c417e07, int arg1_m0f3722512c417e07) {
      CrashReportCategory local3_1_m0f3722512c417e07 = new CrashReportCategory(arg0_m0f3722512c417e07);
      if (this.trackingStackTrace) {
         int local4_2_m0f3722512c417e07 = local3_1_m0f3722512c417e07.fillInStackTrace(arg1_m0f3722512c417e07);
         StackTraceElement[] local5_3_m0f3722512c417e07 = this.exception.getStackTrace();
         StackTraceElement local6_4_m0f3722512c417e07 = null;
         StackTraceElement local7_5_m0f3722512c417e07 = null;
         int local8_6_m0f3722512c417e07 = local5_3_m0f3722512c417e07.length - local4_2_m0f3722512c417e07;
         if (local8_6_m0f3722512c417e07 < 0) {
            LOGGER.error("Negative index in crash report handler ({}/{})", local5_3_m0f3722512c417e07.length, local4_2_m0f3722512c417e07);
         }

         if (local5_3_m0f3722512c417e07 != null && 0 <= local8_6_m0f3722512c417e07 && local8_6_m0f3722512c417e07 < local5_3_m0f3722512c417e07.length) {
            local6_4_m0f3722512c417e07 = local5_3_m0f3722512c417e07[local8_6_m0f3722512c417e07];
            if (local5_3_m0f3722512c417e07.length + 1 - local4_2_m0f3722512c417e07 < local5_3_m0f3722512c417e07.length) {
               local7_5_m0f3722512c417e07 = local5_3_m0f3722512c417e07[local5_3_m0f3722512c417e07.length + 1 - local4_2_m0f3722512c417e07];
            }
         }

         this.trackingStackTrace = local3_1_m0f3722512c417e07.validateStackTrace(local6_4_m0f3722512c417e07, local7_5_m0f3722512c417e07);
         if (local5_3_m0f3722512c417e07 != null
            && local5_3_m0f3722512c417e07.length >= local4_2_m0f3722512c417e07
            && 0 <= local8_6_m0f3722512c417e07
            && local8_6_m0f3722512c417e07 < local5_3_m0f3722512c417e07.length) {
            this.uncategorizedStackTrace = new StackTraceElement[local8_6_m0f3722512c417e07];
            System.arraycopy(local5_3_m0f3722512c417e07, 0, this.uncategorizedStackTrace, 0, this.uncategorizedStackTrace.length);
         } else {
            this.trackingStackTrace = false;
         }
      }

      this.details.add(local3_1_m0f3722512c417e07);
      return local3_1_m0f3722512c417e07;
   }

   public String getDetails() {
      StringBuilder local1_1_m6e9b403c2e1afce1 = new StringBuilder();
      this.getDetails(local1_1_m6e9b403c2e1afce1);
      return local1_1_m6e9b403c2e1afce1.toString();
   }

   public Throwable getException() {
      return this.exception;
   }

   public SystemReport getSystemReport() {
      return this.systemReport;
   }

   public void getDetails(StringBuilder arg0_m657dfaa5c26bee24) {
      if ((this.uncategorizedStackTrace == null || this.uncategorizedStackTrace.length <= 0) && !this.details.isEmpty()) {
         this.uncategorizedStackTrace = ArrayUtils.subarray(this.details.get(0).getStacktrace(), 0, 1);
      }

      if (this.uncategorizedStackTrace != null && this.uncategorizedStackTrace.length > 0) {
         arg0_m657dfaa5c26bee24.append("-- Head --\n");
         arg0_m657dfaa5c26bee24.append("Thread: ").append(Thread.currentThread().getName()).append("\n");
         arg0_m657dfaa5c26bee24.append("Stacktrace:\n");

         for (StackTraceElement local5_4_m657dfaa5c26bee24 : this.uncategorizedStackTrace) {
            arg0_m657dfaa5c26bee24.append("\t").append("at ").append(local5_4_m657dfaa5c26bee24);
            arg0_m657dfaa5c26bee24.append("\n");
         }

         arg0_m657dfaa5c26bee24.append("\n");
      }

      for (CrashReportCategory local3_9_m657dfaa5c26bee24 : this.details) {
         local3_9_m657dfaa5c26bee24.getDetails(arg0_m657dfaa5c26bee24);
         arg0_m657dfaa5c26bee24.append("\n\n");
      }

      this.systemReport.appendToCrashReportString(arg0_m657dfaa5c26bee24);
   }

   public CrashReport(String arg0_medd1e0693378aaee, Throwable arg1_medd1e0693378aaee) {
      this.title = arg0_medd1e0693378aaee;
      this.exception = arg1_medd1e0693378aaee;
   }
}
