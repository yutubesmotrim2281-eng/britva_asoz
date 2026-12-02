package net.minecraft;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.CrashReportDetail;

public class CrashReportCategory {
   private final String title;
   private final List<CrashReportCategory.Entry> entries = Lists.newArrayList();
   private StackTraceElement[] stackTrace = new StackTraceElement[0];

   public int fillInStackTrace(int arg0_m0f7ee91871e112e7) {
      StackTraceElement[] local2_1_m0f7ee91871e112e7 = Thread.currentThread().getStackTrace();
      if (local2_1_m0f7ee91871e112e7.length <= 0) {
         return 0;
      }

      this.stackTrace = new StackTraceElement[local2_1_m0f7ee91871e112e7.length - 3 - arg0_m0f7ee91871e112e7];
      System.arraycopy(local2_1_m0f7ee91871e112e7, 3 + arg0_m0f7ee91871e112e7, this.stackTrace, 0, this.stackTrace.length);
      return this.stackTrace.length;
   }

   public CrashReportCategory setDetail(String arg0_mf6725cec20788476, net.minecraft.CrashReportDetail<String> arg1_mf6725cec20788476) {
      try {
         this.setDetail(arg0_mf6725cec20788476, arg1_mf6725cec20788476.call());
      } catch (Throwable local3_3_mf6725cec20788476) {
         this.setDetailError(arg0_mf6725cec20788476, local3_3_mf6725cec20788476);
      }

      return this;
   }

   public static String formatLocation(
      LevelHeightAccessor arg0_m72db41e4d1c9badb, double arg1_m72db41e4d1c9badb, double arg2_m72db41e4d1c9badb, double arg3_m72db41e4d1c9badb
   ) {
      return String.format(
         Locale.ROOT,
         "%.2f,%.2f,%.2f - %s",
         arg1_m72db41e4d1c9badb,
         arg2_m72db41e4d1c9badb,
         arg3_m72db41e4d1c9badb,
         formatLocation(arg0_m72db41e4d1c9badb, BlockPos.containing(arg1_m72db41e4d1c9badb, arg2_m72db41e4d1c9badb, arg3_m72db41e4d1c9badb))
      );
   }

   public void trimStacktrace(int arg0_m6f8d8cc0eecb1b54) {
      StackTraceElement[] local2_1_m6f8d8cc0eecb1b54 = new StackTraceElement[this.stackTrace.length - arg0_m6f8d8cc0eecb1b54];
      System.arraycopy(this.stackTrace, 0, local2_1_m6f8d8cc0eecb1b54, 0, local2_1_m6f8d8cc0eecb1b54.length);
      this.stackTrace = local2_1_m6f8d8cc0eecb1b54;
   }

   public static String formatLocation(
      LevelHeightAccessor arg0_m9c5513f6d1baa49c, int arg1_m9c5513f6d1baa49c, int arg2_m9c5513f6d1baa49c, int arg3_m9c5513f6d1baa49c
   ) {
      StringBuilder local4_1_m9c5513f6d1baa49c = new StringBuilder();

      try {
         local4_1_m9c5513f6d1baa49c.append(
            String.format(Locale.ROOT, "World: (%d,%d,%d)", arg1_m9c5513f6d1baa49c, arg2_m9c5513f6d1baa49c, arg3_m9c5513f6d1baa49c)
         );
      } catch (Throwable local5_4_m9c5513f6d1baa49c) {
         local4_1_m9c5513f6d1baa49c.append("(Error finding world loc)");
      }

      local4_1_m9c5513f6d1baa49c.append(", ");

      try {
         int local5_7_m9c5513f6d1baa49c = SectionPos.blockToSectionCoord(arg1_m9c5513f6d1baa49c);
         int local6_8_m9c5513f6d1baa49c = SectionPos.blockToSectionCoord(arg2_m9c5513f6d1baa49c);
         int local7_9_m9c5513f6d1baa49c = SectionPos.blockToSectionCoord(arg3_m9c5513f6d1baa49c);
         int local8_10_m9c5513f6d1baa49c = arg1_m9c5513f6d1baa49c & 15;
         int local9_11_m9c5513f6d1baa49c = arg2_m9c5513f6d1baa49c & 15;
         int local10_12_m9c5513f6d1baa49c = arg3_m9c5513f6d1baa49c & 15;
         int local11_13_m9c5513f6d1baa49c = SectionPos.sectionToBlockCoord(local5_7_m9c5513f6d1baa49c);
         int local12_14_m9c5513f6d1baa49c = arg0_m9c5513f6d1baa49c.getMinY();
         int local13_15_m9c5513f6d1baa49c = SectionPos.sectionToBlockCoord(local7_9_m9c5513f6d1baa49c);
         int local14_16_m9c5513f6d1baa49c = SectionPos.sectionToBlockCoord(local5_7_m9c5513f6d1baa49c + 1) - 1;
         int local15_17_m9c5513f6d1baa49c = arg0_m9c5513f6d1baa49c.getMaxY();
         int local16_18_m9c5513f6d1baa49c = SectionPos.sectionToBlockCoord(local7_9_m9c5513f6d1baa49c + 1) - 1;
         local4_1_m9c5513f6d1baa49c.append(
            String.format(
               Locale.ROOT,
               "Section: (at %d,%d,%d in %d,%d,%d; chunk contains blocks %d,%d,%d to %d,%d,%d)",
               local8_10_m9c5513f6d1baa49c,
               local9_11_m9c5513f6d1baa49c,
               local10_12_m9c5513f6d1baa49c,
               local5_7_m9c5513f6d1baa49c,
               local6_8_m9c5513f6d1baa49c,
               local7_9_m9c5513f6d1baa49c,
               local11_13_m9c5513f6d1baa49c,
               local12_14_m9c5513f6d1baa49c,
               local13_15_m9c5513f6d1baa49c,
               local14_16_m9c5513f6d1baa49c,
               local15_17_m9c5513f6d1baa49c,
               local16_18_m9c5513f6d1baa49c
            )
         );
      } catch (Throwable local5_21_m9c5513f6d1baa49c) {
         local4_1_m9c5513f6d1baa49c.append("(Error finding chunk loc)");
      }

      local4_1_m9c5513f6d1baa49c.append(", ");

      try {
         int local5_24_m9c5513f6d1baa49c = arg1_m9c5513f6d1baa49c >> 9;
         int local6_25_m9c5513f6d1baa49c = arg3_m9c5513f6d1baa49c >> 9;
         int local7_26_m9c5513f6d1baa49c = local5_24_m9c5513f6d1baa49c << 5;
         int local8_27_m9c5513f6d1baa49c = local6_25_m9c5513f6d1baa49c << 5;
         int local9_28_m9c5513f6d1baa49c = (local5_24_m9c5513f6d1baa49c + 1 << 5) - 1;
         int local10_29_m9c5513f6d1baa49c = (local6_25_m9c5513f6d1baa49c + 1 << 5) - 1;
         int local11_30_m9c5513f6d1baa49c = local5_24_m9c5513f6d1baa49c << 9;
         int local12_31_m9c5513f6d1baa49c = arg0_m9c5513f6d1baa49c.getMinY();
         int local13_32_m9c5513f6d1baa49c = local6_25_m9c5513f6d1baa49c << 9;
         int local14_33_m9c5513f6d1baa49c = (local5_24_m9c5513f6d1baa49c + 1 << 9) - 1;
         int local15_34_m9c5513f6d1baa49c = arg0_m9c5513f6d1baa49c.getMaxY();
         int local16_35_m9c5513f6d1baa49c = (local6_25_m9c5513f6d1baa49c + 1 << 9) - 1;
         local4_1_m9c5513f6d1baa49c.append(
            String.format(
               Locale.ROOT,
               "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,%d,%d to %d,%d,%d)",
               local5_24_m9c5513f6d1baa49c,
               local6_25_m9c5513f6d1baa49c,
               local7_26_m9c5513f6d1baa49c,
               local8_27_m9c5513f6d1baa49c,
               local9_28_m9c5513f6d1baa49c,
               local10_29_m9c5513f6d1baa49c,
               local11_30_m9c5513f6d1baa49c,
               local12_31_m9c5513f6d1baa49c,
               local13_32_m9c5513f6d1baa49c,
               local14_33_m9c5513f6d1baa49c,
               local15_34_m9c5513f6d1baa49c,
               local16_35_m9c5513f6d1baa49c
            )
         );
      } catch (Throwable local5_38_m9c5513f6d1baa49c) {
         local4_1_m9c5513f6d1baa49c.append("(Error finding world loc)");
      }

      return local4_1_m9c5513f6d1baa49c.toString();
   }

   public boolean validateStackTrace(StackTraceElement arg0_m94a5fc2dcd057e3c, StackTraceElement arg1_m94a5fc2dcd057e3c) {
      if (this.stackTrace.length != 0 && arg0_m94a5fc2dcd057e3c != null) {
         StackTraceElement local3_1_m94a5fc2dcd057e3c = this.stackTrace[0];
         if (local3_1_m94a5fc2dcd057e3c.isNativeMethod() == arg0_m94a5fc2dcd057e3c.isNativeMethod()
            && local3_1_m94a5fc2dcd057e3c.getClassName().equals(arg0_m94a5fc2dcd057e3c.getClassName())
            && local3_1_m94a5fc2dcd057e3c.getFileName().equals(arg0_m94a5fc2dcd057e3c.getFileName())
            && local3_1_m94a5fc2dcd057e3c.getMethodName().equals(arg0_m94a5fc2dcd057e3c.getMethodName())) {
            if (arg1_m94a5fc2dcd057e3c != null != this.stackTrace.length > 1) {
               return false;
            }

            if (arg1_m94a5fc2dcd057e3c != null && !this.stackTrace[1].equals(arg1_m94a5fc2dcd057e3c)) {
               return false;
            }

            this.stackTrace[0] = arg0_m94a5fc2dcd057e3c;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void populateBlockDetails(
      CrashReportCategory arg0_mbcc08b2ec24dba6f,
      LevelHeightAccessor arg1_mbcc08b2ec24dba6f,
      BlockPos arg2_mbcc08b2ec24dba6f,
      @Nullable BlockState arg3_mbcc08b2ec24dba6f
   ) {
      if (arg3_mbcc08b2ec24dba6f != null) {
         arg0_mbcc08b2ec24dba6f.setDetail("Block", arg3_mbcc08b2ec24dba6f::toString);
      }

      arg0_mbcc08b2ec24dba6f.setDetail("Block location", () -> formatLocation(arg1_mbcc08b2ec24dba6f, arg2_mbcc08b2ec24dba6f));
   }

   public CrashReportCategory setDetail(String arg0_ma8783e7013d1a817, Object arg1_ma8783e7013d1a817) {
      this.entries.add(new CrashReportCategory.Entry(arg0_ma8783e7013d1a817, arg1_ma8783e7013d1a817));
      return this;
   }

   public void setDetailError(String arg0_m8a43f802f43ce676, Throwable arg1_m8a43f802f43ce676) {
      this.setDetail(arg0_m8a43f802f43ce676, arg1_m8a43f802f43ce676);
   }

   public CrashReportCategory(String arg0_mc8a9c2d8ab53f5a8) {
      this.title = arg0_mc8a9c2d8ab53f5a8;
   }

   public void getDetails(StringBuilder arg0_m8f8ae504fa3a2f5a) {
      arg0_m8f8ae504fa3a2f5a.append("-- ").append(this.title).append(" --\n");
      arg0_m8f8ae504fa3a2f5a.append("Details:");

      for (CrashReportCategory.Entry local3_2_m8f8ae504fa3a2f5a : this.entries) {
         arg0_m8f8ae504fa3a2f5a.append("\n\t");
         arg0_m8f8ae504fa3a2f5a.append(local3_2_m8f8ae504fa3a2f5a.getKey());
         arg0_m8f8ae504fa3a2f5a.append(": ");
         arg0_m8f8ae504fa3a2f5a.append(local3_2_m8f8ae504fa3a2f5a.getValue());
      }

      if (this.stackTrace != null && this.stackTrace.length > 0) {
         arg0_m8f8ae504fa3a2f5a.append("\nStacktrace:");

         for (StackTraceElement local5_6_m8f8ae504fa3a2f5a : this.stackTrace) {
            arg0_m8f8ae504fa3a2f5a.append("\n\tat ");
            arg0_m8f8ae504fa3a2f5a.append(local5_6_m8f8ae504fa3a2f5a);
         }
      }
   }

   public StackTraceElement[] getStacktrace() {
      return this.stackTrace;
   }

   public static String formatLocation(LevelHeightAccessor arg0_m725ea70d2835aac0, BlockPos arg1_m725ea70d2835aac0) {
      return formatLocation(arg0_m725ea70d2835aac0, arg1_m725ea70d2835aac0.getX(), arg1_m725ea70d2835aac0.getY(), arg1_m725ea70d2835aac0.getZ());
   }

   static class Entry {
      private final String key;
      private final String value;

      public Entry(String var1, @Nullable Object var2) {
         this.key = var1;
         if (var2 == null) {
            this.value = "~~NULL~~";
         } else if (var2 instanceof Throwable var3) {
            this.value = "~~ERROR~~ " + var3.getClass().getSimpleName() + ": " + var3.getMessage();
         } else {
            this.value = var2.toString();
         }
      }

      public String getValue() {
         return this.value;
      }

      public String getKey() {
         return this.key;
      }
   }
}
