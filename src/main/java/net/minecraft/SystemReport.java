package net.minecraft;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.PhysicalMemory;
import oshi.hardware.VirtualMemory;
import oshi.hardware.CentralProcessor.ProcessorIdentifier;

public class SystemReport {
   public static final long BYTES_PER_MEBIBYTE = 1048576L;
   private static final long ONE_GIGA = 1000000000L;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String OPERATING_SYSTEM = System.getProperty("os.name")
      + " ("
      + System.getProperty("os.arch")
      + ") version "
      + System.getProperty("os.version");
   private static final String JAVA_VERSION = System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
   private static final String JAVA_VM_VERSION = System.getProperty("java.vm.name")
      + " ("
      + System.getProperty("java.vm.info")
      + "), "
      + System.getProperty("java.vm.vendor");
   private final Map<String, String> entries = Maps.newLinkedHashMap();

   public SystemReport() {
      this.setDetail("Minecraft Version", SharedConstants.getCurrentVersion().getName());
      this.setDetail("Minecraft Version ID", SharedConstants.getCurrentVersion().getId());
      this.setDetail("Operating System", OPERATING_SYSTEM);
      this.setDetail("Java Version", JAVA_VERSION);
      this.setDetail("Java VM Version", JAVA_VM_VERSION);
      this.setDetail(
         "Memory",
         () -> {
            Runtime local0_0_md5fc67217d9b8ced = Runtime.getRuntime();
            long local1_1_md5fc67217d9b8ced = local0_0_md5fc67217d9b8ced.maxMemory();
            long local3_2_md5fc67217d9b8ced = local0_0_md5fc67217d9b8ced.totalMemory();
            long local5_3_md5fc67217d9b8ced = local0_0_md5fc67217d9b8ced.freeMemory();
            long local7_4_md5fc67217d9b8ced = local1_1_md5fc67217d9b8ced / 1048576L;
            long local9_5_md5fc67217d9b8ced = local3_2_md5fc67217d9b8ced / 1048576L;
            long local11_6_md5fc67217d9b8ced = local5_3_md5fc67217d9b8ced / 1048576L;
            return local5_3_md5fc67217d9b8ced
               + " bytes ("
               + local11_6_md5fc67217d9b8ced
               + " MiB) / "
               + local3_2_md5fc67217d9b8ced
               + " bytes ("
               + local9_5_md5fc67217d9b8ced
               + " MiB) up to "
               + local1_1_md5fc67217d9b8ced
               + " bytes ("
               + local7_4_md5fc67217d9b8ced
               + " MiB)";
         }
      );
      this.setDetail("CPUs", () -> String.valueOf(Runtime.getRuntime().availableProcessors()));
      this.ignoreErrors("hardware", () -> this.putHardware(new SystemInfo()));
      this.setDetail("JVM Flags", () -> {
         List<String> local0_0_ma8e72616c6d760a9 = Util.getVmArguments().collect(Collectors.toList());
         return String.format(Locale.ROOT, "%d total; %s", local0_0_ma8e72616c6d760a9.size(), String.join(" ", local0_0_ma8e72616c6d760a9));
      });
   }

   public void setDetail(String arg0_m0e91081a1d8dbe2c, String arg1_m0e91081a1d8dbe2c) {
      this.entries.put(arg0_m0e91081a1d8dbe2c, arg1_m0e91081a1d8dbe2c);
   }

   private void putHardware(SystemInfo arg0_m67574083b787d15a) {
      HardwareAbstractionLayer local2_1_m67574083b787d15a = arg0_m67574083b787d15a.getHardware();
      this.ignoreErrors("processor", () -> this.putProcessor(local2_1_m67574083b787d15a.getProcessor()));
      this.ignoreErrors("graphics", () -> this.putGraphics(local2_1_m67574083b787d15a.getGraphicsCards()));
      this.ignoreErrors("memory", () -> this.putMemory(local2_1_m67574083b787d15a.getMemory()));
      this.ignoreErrors("storage", this::putStorage);
   }

   private void putSpaceForPath(String arg0_m9f16da0a72be69d1, Supplier<String> arg1_m9f16da0a72be69d1) {
      String local3_1_m9f16da0a72be69d1 = "Space in storage for " + arg0_m9f16da0a72be69d1 + " (MiB)";

      try {
         String local4_2_m9f16da0a72be69d1 = arg1_m9f16da0a72be69d1.get();
         if (local4_2_m9f16da0a72be69d1 == null) {
            this.setDetail(local3_1_m9f16da0a72be69d1, "<path not set>");
            return;
         }

         FileStore local5_5_m9f16da0a72be69d1 = Files.getFileStore(Path.of(local4_2_m9f16da0a72be69d1));
         this.setDetail(
            local3_1_m9f16da0a72be69d1,
            String.format(
               Locale.ROOT,
               "available: %.2f, total: %.2f",
               sizeInMiB(local5_5_m9f16da0a72be69d1.getUsableSpace()),
               sizeInMiB(local5_5_m9f16da0a72be69d1.getTotalSpace())
            )
         );
      } catch (InvalidPathException local4_8_m9f16da0a72be69d1) {
         LOGGER.warn("{} is not a path", arg0_m9f16da0a72be69d1, local4_8_m9f16da0a72be69d1);
         this.setDetail(local3_1_m9f16da0a72be69d1, "<invalid path>");
      } catch (Exception local4_11_m9f16da0a72be69d1) {
         LOGGER.warn("Failed retrieving storage space for {}", arg0_m9f16da0a72be69d1, local4_11_m9f16da0a72be69d1);
         this.setDetail(local3_1_m9f16da0a72be69d1, "ERR");
      }
   }

   public void appendToCrashReportString(StringBuilder arg0_m6e26ca8b3f3e4df8) {
      arg0_m6e26ca8b3f3e4df8.append("-- ").append("System Details").append(" --\n");
      arg0_m6e26ca8b3f3e4df8.append("Details:");
      this.entries.forEach((arg1_mf3625c2ca7505862, arg2_mf3625c2ca7505862) -> {
         arg0_m6e26ca8b3f3e4df8.append("\n\t");
         arg0_m6e26ca8b3f3e4df8.append(arg1_mf3625c2ca7505862);
         arg0_m6e26ca8b3f3e4df8.append(": ");
         arg0_m6e26ca8b3f3e4df8.append(arg2_mf3625c2ca7505862);
      });
   }

   private void putMemory(GlobalMemory arg0_m3405d3e3a8424de0) {
      this.ignoreErrors("physical memory", () -> this.putPhysicalMemory(arg0_m3405d3e3a8424de0.getPhysicalMemory()));
      this.ignoreErrors("virtual memory", () -> this.putVirtualMemory(arg0_m3405d3e3a8424de0.getVirtualMemory()));
   }

   private void putProcessor(CentralProcessor arg0_meb23eaab40c7778a) {
      ProcessorIdentifier local2_1_meb23eaab40c7778a = arg0_meb23eaab40c7778a.getProcessorIdentifier();
      this.setDetail("Processor Vendor", local2_1_meb23eaab40c7778a::getVendor);
      this.setDetail("Processor Name", local2_1_meb23eaab40c7778a::getName);
      this.setDetail("Identifier", local2_1_meb23eaab40c7778a::getIdentifier);
      this.setDetail("Microarchitecture", local2_1_meb23eaab40c7778a::getMicroarchitecture);
      this.setDetail("Frequency (GHz)", () -> String.format(Locale.ROOT, "%.2f", (float)local2_1_meb23eaab40c7778a.getVendorFreq() / 1.0E9F));
      this.setDetail("Number of physical packages", () -> String.valueOf(arg0_meb23eaab40c7778a.getPhysicalPackageCount()));
      this.setDetail("Number of physical CPUs", () -> String.valueOf(arg0_meb23eaab40c7778a.getPhysicalProcessorCount()));
      this.setDetail("Number of logical CPUs", () -> String.valueOf(arg0_meb23eaab40c7778a.getLogicalProcessorCount()));
   }

   private void putGraphics(List<GraphicsCard> arg0_m0dd0266b8530cda6) {
      int local2_1_m0dd0266b8530cda6 = 0;

      for (GraphicsCard local4_3_m0dd0266b8530cda6 : arg0_m0dd0266b8530cda6) {
         String local5_4_m0dd0266b8530cda6 = String.format(Locale.ROOT, "Graphics card #%d ", local2_1_m0dd0266b8530cda6++);
         this.setDetail(local5_4_m0dd0266b8530cda6 + "name", local4_3_m0dd0266b8530cda6::getName);
         this.setDetail(local5_4_m0dd0266b8530cda6 + "vendor", local4_3_m0dd0266b8530cda6::getVendor);
         this.setDetail(local5_4_m0dd0266b8530cda6 + "VRAM (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(local4_3_m0dd0266b8530cda6.getVRam())));
         this.setDetail(local5_4_m0dd0266b8530cda6 + "deviceId", local4_3_m0dd0266b8530cda6::getDeviceId);
         this.setDetail(local5_4_m0dd0266b8530cda6 + "versionInfo", local4_3_m0dd0266b8530cda6::getVersionInfo);
      }
   }

   public String toLineSeparatedString() {
      return this.entries
         .entrySet()
         .stream()
         .map(arg0_m1bb80351295e3757 -> arg0_m1bb80351295e3757.getKey() + ": " + arg0_m1bb80351295e3757.getValue())
         .collect(Collectors.joining(System.lineSeparator()));
   }

   private void putSpaceForProperty(String arg0_m68d805090d94aa44) {
      this.putSpaceForPath(arg0_m68d805090d94aa44, () -> System.getProperty(arg0_m68d805090d94aa44));
   }

   private void putStorage() {
      this.putSpaceForProperty("jna.tmpdir");
      this.putSpaceForProperty("org.lwjgl.system.SharedLibraryExtractPath");
      this.putSpaceForProperty("io.netty.native.workdir");
      this.putSpaceForProperty("java.io.tmpdir");
      this.putSpaceForPath("workdir", () -> "");
   }

   private void ignoreErrors(String arg0_mc3b4406bc7517c17, Runnable arg1_mc3b4406bc7517c17) {
      try {
         arg1_mc3b4406bc7517c17.run();
      } catch (Throwable local3_3_mc3b4406bc7517c17) {
         LOGGER.warn("Failed retrieving info for group {}", arg0_mc3b4406bc7517c17, local3_3_mc3b4406bc7517c17);
      }
   }

   public void setDetail(String arg0_ma074fa5ad3f5fe22, Supplier<String> arg1_ma074fa5ad3f5fe22) {
      try {
         this.setDetail(arg0_ma074fa5ad3f5fe22, arg1_ma074fa5ad3f5fe22.get());
      } catch (Exception local3_3_ma074fa5ad3f5fe22) {
         LOGGER.warn("Failed to get system info for {}", arg0_ma074fa5ad3f5fe22, local3_3_ma074fa5ad3f5fe22);
         this.setDetail(arg0_ma074fa5ad3f5fe22, "ERR");
      }
   }

   public static float sizeInMiB(long arg0_m0413e25fa0a4ce65) {
      return (float)arg0_m0413e25fa0a4ce65 / 1048576.0F;
   }

   private void putVirtualMemory(VirtualMemory arg0_m9294645940ded486) {
      this.setDetail("Virtual memory max (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(arg0_m9294645940ded486.getVirtualMax())));
      this.setDetail("Virtual memory used (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(arg0_m9294645940ded486.getVirtualInUse())));
      this.setDetail("Swap memory total (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(arg0_m9294645940ded486.getSwapTotal())));
      this.setDetail("Swap memory used (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(arg0_m9294645940ded486.getSwapUsed())));
   }

   private void putPhysicalMemory(List<PhysicalMemory> arg0_mda281fc6a29d40cf) {
      int local2_1_mda281fc6a29d40cf = 0;

      for (PhysicalMemory local4_3_mda281fc6a29d40cf : arg0_mda281fc6a29d40cf) {
         String local5_4_mda281fc6a29d40cf = String.format(Locale.ROOT, "Memory slot #%d ", local2_1_mda281fc6a29d40cf++);
         this.setDetail(
            local5_4_mda281fc6a29d40cf + "capacity (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(local4_3_mda281fc6a29d40cf.getCapacity()))
         );
         this.setDetail(
            local5_4_mda281fc6a29d40cf + "clockSpeed (GHz)",
            () -> String.format(Locale.ROOT, "%.2f", (float)local4_3_mda281fc6a29d40cf.getClockSpeed() / 1.0E9F)
         );
         this.setDetail(local5_4_mda281fc6a29d40cf + "type", local4_3_mda281fc6a29d40cf::getMemoryType);
      }
   }
}
