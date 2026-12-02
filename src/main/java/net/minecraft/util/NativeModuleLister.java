package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Kernel32Util;
import com.sun.jna.platform.win32.Version;
import com.sun.jna.platform.win32.Win32Exception;
import com.sun.jna.platform.win32.Tlhelp32.MODULEENTRY32W;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import net.minecraft.CrashReportCategory;
import org.slf4j.Logger;

public class NativeModuleLister {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int LANG_MASK = 65535;
   private static final int DEFAULT_LANG = 1033;
   private static final int CODEPAGE_MASK = -65536;
   private static final int DEFAULT_CODEPAGE = 78643200;

   private static String queryVersionString(Pointer arg0_md646582413609750, String arg1_md646582413609750, IntByReference arg2_md646582413609750) {
      try {
         Pointer local3_1_md646582413609750 = queryVersionValue(arg0_md646582413609750, arg1_md646582413609750, arg2_md646582413609750);
         byte[] local4_2_md646582413609750 = local3_1_md646582413609750.getByteArray(0L, (arg2_md646582413609750.getValue() - 1) * 2);
         return new String(local4_2_md646582413609750, StandardCharsets.UTF_16LE);
      } catch (Exception local3_5_md646582413609750) {
         return "";
      }
   }

   private static Pointer queryVersionValue(Pointer arg0_mdd012fc5f76063de, String arg1_mdd012fc5f76063de, IntByReference arg2_mdd012fc5f76063de) {
      PointerByReference local3_1_mdd012fc5f76063de = new PointerByReference();
      if (!Version.INSTANCE.VerQueryValue(arg0_mdd012fc5f76063de, arg1_mdd012fc5f76063de, local3_1_mdd012fc5f76063de, arg2_mdd012fc5f76063de)) {
         throw new UnsupportedOperationException("Can't get version value " + arg1_mdd012fc5f76063de);
      } else {
         return local3_1_mdd012fc5f76063de.getValue();
      }
   }

   private static String langTableKey(String arg0_mb7e542426fbd8cce, int arg1_mb7e542426fbd8cce, int arg2_mb7e542426fbd8cce) {
      return String.format(Locale.ROOT, "\\StringFileInfo\\%04x%04x\\%s", arg1_mb7e542426fbd8cce, arg2_mb7e542426fbd8cce, arg0_mb7e542426fbd8cce);
   }

   public static List<NativeModuleLister.NativeModuleInfo> listModules() {
      if (!Platform.isWindows()) {
         return ImmutableList.of();
      }

      int local0_1_me930fa12f7dbf0e1 = Kernel32.INSTANCE.GetCurrentProcessId();
      Builder<NativeModuleLister.NativeModuleInfo> local1_2_me930fa12f7dbf0e1 = ImmutableList.builder();

      for (MODULEENTRY32W local3_4_me930fa12f7dbf0e1 : Kernel32Util.getModules(local0_1_me930fa12f7dbf0e1)) {
         String local4_5_me930fa12f7dbf0e1 = local3_4_me930fa12f7dbf0e1.szModule();
         Optional<NativeModuleLister.NativeModuleVersion> local5_6_me930fa12f7dbf0e1 = tryGetVersion(local3_4_me930fa12f7dbf0e1.szExePath());
         local1_2_me930fa12f7dbf0e1.add(new NativeModuleLister.NativeModuleInfo(local4_5_me930fa12f7dbf0e1, local5_6_me930fa12f7dbf0e1));
      }

      return local1_2_me930fa12f7dbf0e1.build();
   }

   public static void addCrashSection(CrashReportCategory arg0_m85e6bb5a3ba431ce) {
      arg0_m85e6bb5a3ba431ce.setDetail(
         "Modules",
         () -> listModules()
            .stream()
            .sorted(Comparator.comparing(arg0_mc96ddfad59a60b7c -> arg0_mc96ddfad59a60b7c.name))
            .map(arg0_m69e1cc8d4d80fbed -> "\n\t\t" + arg0_m69e1cc8d4d80fbed)
            .collect(Collectors.joining())
      );
   }

   private static Optional<NativeModuleLister.NativeModuleVersion> tryGetVersion(String arg0_m9c1d4be9546ebf9b) {
      try {
         IntByReference local1_1_m9c1d4be9546ebf9b = new IntByReference();
         int local2_2_m9c1d4be9546ebf9b = Version.INSTANCE.GetFileVersionInfoSize(arg0_m9c1d4be9546ebf9b, local1_1_m9c1d4be9546ebf9b);
         if (local2_2_m9c1d4be9546ebf9b == 0) {
            int local3_3_m9c1d4be9546ebf9b = Native.getLastError();
            if (local3_3_m9c1d4be9546ebf9b != 1813 && local3_3_m9c1d4be9546ebf9b != 1812) {
               throw new Win32Exception(local3_3_m9c1d4be9546ebf9b);
            } else {
               return Optional.empty();
            }
         } else {
            Pointer local3_7_m9c1d4be9546ebf9b = new Memory(local2_2_m9c1d4be9546ebf9b);
            if (!Version.INSTANCE.GetFileVersionInfo(arg0_m9c1d4be9546ebf9b, 0, local2_2_m9c1d4be9546ebf9b, local3_7_m9c1d4be9546ebf9b)) {
               throw new Win32Exception(Native.getLastError());
            }

            IntByReference local4_9_m9c1d4be9546ebf9b = new IntByReference();
            Pointer local5_10_m9c1d4be9546ebf9b = queryVersionValue(local3_7_m9c1d4be9546ebf9b, "\\VarFileInfo\\Translation", local4_9_m9c1d4be9546ebf9b);
            int[] local6_11_m9c1d4be9546ebf9b = local5_10_m9c1d4be9546ebf9b.getIntArray(0L, local4_9_m9c1d4be9546ebf9b.getValue() / 4);
            OptionalInt local7_12_m9c1d4be9546ebf9b = findLangAndCodepage(local6_11_m9c1d4be9546ebf9b);
            if (local7_12_m9c1d4be9546ebf9b.isEmpty()) {
               return Optional.empty();
            }

            int local8_15_m9c1d4be9546ebf9b = local7_12_m9c1d4be9546ebf9b.getAsInt();
            int local9_16_m9c1d4be9546ebf9b = local8_15_m9c1d4be9546ebf9b & 65535;
            int local10_17_m9c1d4be9546ebf9b = (local8_15_m9c1d4be9546ebf9b & -65536) >> 16;
            String local11_18_m9c1d4be9546ebf9b = queryVersionString(
               local3_7_m9c1d4be9546ebf9b,
               langTableKey("FileDescription", local9_16_m9c1d4be9546ebf9b, local10_17_m9c1d4be9546ebf9b),
               local4_9_m9c1d4be9546ebf9b
            );
            String local12_19_m9c1d4be9546ebf9b = queryVersionString(
               local3_7_m9c1d4be9546ebf9b, langTableKey("CompanyName", local9_16_m9c1d4be9546ebf9b, local10_17_m9c1d4be9546ebf9b), local4_9_m9c1d4be9546ebf9b
            );
            String local13_20_m9c1d4be9546ebf9b = queryVersionString(
               local3_7_m9c1d4be9546ebf9b, langTableKey("FileVersion", local9_16_m9c1d4be9546ebf9b, local10_17_m9c1d4be9546ebf9b), local4_9_m9c1d4be9546ebf9b
            );
            return Optional.of(
               new NativeModuleLister.NativeModuleVersion(local11_18_m9c1d4be9546ebf9b, local13_20_m9c1d4be9546ebf9b, local12_19_m9c1d4be9546ebf9b)
            );
         }
      } catch (Exception local1_23_m9c1d4be9546ebf9b) {
         LOGGER.info("Failed to find module info for {}", arg0_m9c1d4be9546ebf9b, local1_23_m9c1d4be9546ebf9b);
         return Optional.empty();
      }
   }

   private static OptionalInt findLangAndCodepage(int[] arg0_m2cf3f47c13f47d72) {
      OptionalInt local1_1_m2cf3f47c13f47d72 = OptionalInt.empty();

      for (int local5_3_m2cf3f47c13f47d72 : arg0_m2cf3f47c13f47d72) {
         if ((local5_3_m2cf3f47c13f47d72 & -65536) == 78643200 && (local5_3_m2cf3f47c13f47d72 & 65535) == 1033) {
            return OptionalInt.of(local5_3_m2cf3f47c13f47d72);
         }

         local1_1_m2cf3f47c13f47d72 = OptionalInt.of(local5_3_m2cf3f47c13f47d72);
      }

      return local1_1_m2cf3f47c13f47d72;
   }

   public static class NativeModuleInfo {
      public final String name;
      public final Optional<NativeModuleLister.NativeModuleVersion> version;

      @Override
      public String toString() {
         return this.version.<String>map(var1 -> this.name + ":" + var1).orElse(this.name);
      }

      public NativeModuleInfo(String var1, Optional<NativeModuleLister.NativeModuleVersion> var2) {
         this.name = var1;
         this.version = var2;
      }
   }

   public static class NativeModuleVersion {
      public final String description;
      public final String version;
      public final String company;

      public NativeModuleVersion(String var1, String var2, String var3) {
         this.description = var1;
         this.version = var2;
         this.company = var3;
      }

      @Override
      public String toString() {
         return this.description + ":" + this.version + ":" + this.company;
      }
   }
}
