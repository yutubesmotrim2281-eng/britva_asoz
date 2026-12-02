package net.minecraft.server.packs;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class FilePackResources extends AbstractPackResources {
   static final Logger LOGGER = LogUtils.getLogger();
   private final FilePackResources.SharedZipFileAccess zipFileAccess;
   private final String prefix;

   @Override
   public Set<String> getNamespaces(PackType arg0_m7e240dc25cee736b) {
      ZipFile local2_1_m7e240dc25cee736b = this.zipFileAccess.getOrCreateZipFile();
      if (local2_1_m7e240dc25cee736b == null) {
         return Set.of();
      }

      Enumeration<? extends ZipEntry> local3_3_m7e240dc25cee736b = local2_1_m7e240dc25cee736b.entries();
      Set<String> local4_4_m7e240dc25cee736b = Sets.newHashSet();
      String local5_5_m7e240dc25cee736b = this.addPrefix(arg0_m7e240dc25cee736b.getDirectory() + "/");

      while (local3_3_m7e240dc25cee736b.hasMoreElements()) {
         ZipEntry local6_6_m7e240dc25cee736b = local3_3_m7e240dc25cee736b.nextElement();
         String local7_7_m7e240dc25cee736b = local6_6_m7e240dc25cee736b.getName();
         String local8_8_m7e240dc25cee736b = extractNamespace(local5_5_m7e240dc25cee736b, local7_7_m7e240dc25cee736b);
         if (!local8_8_m7e240dc25cee736b.isEmpty()) {
            if (ResourceLocation.isValidNamespace(local8_8_m7e240dc25cee736b)) {
               local4_4_m7e240dc25cee736b.add(local8_8_m7e240dc25cee736b);
            } else {
               LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", local8_8_m7e240dc25cee736b, this.zipFileAccess.file);
            }
         }
      }

      return local4_4_m7e240dc25cee736b;
   }

   @Override
   public void close() {
      this.zipFileAccess.close();
   }

   @VisibleForTesting
   public static String extractNamespace(String arg0_me75abf23f0ff0356, String arg1_me75abf23f0ff0356) {
      if (!arg1_me75abf23f0ff0356.startsWith(arg0_me75abf23f0ff0356)) {
         return "";
      }

      int local2_2_me75abf23f0ff0356 = arg0_me75abf23f0ff0356.length();
      int local3_3_me75abf23f0ff0356 = arg1_me75abf23f0ff0356.indexOf(47, local2_2_me75abf23f0ff0356);
      return local3_3_me75abf23f0ff0356 == -1
         ? arg1_me75abf23f0ff0356.substring(local2_2_me75abf23f0ff0356)
         : arg1_me75abf23f0ff0356.substring(local2_2_me75abf23f0ff0356, local3_3_me75abf23f0ff0356);
   }

   @Override
   public IoSupplier<InputStream> getResource(PackType arg0_ma6971e49ff627875, ResourceLocation arg1_ma6971e49ff627875) {
      return this.getResource(getPathFromLocation(arg0_ma6971e49ff627875, arg1_ma6971e49ff627875));
   }

   @Nullable
   private IoSupplier<InputStream> getResource(String arg0_me7d8b2ba6211a377) {
      ZipFile local2_1_me7d8b2ba6211a377 = this.zipFileAccess.getOrCreateZipFile();
      if (local2_1_me7d8b2ba6211a377 == null) {
         return null;
      }

      ZipEntry local3_3_me7d8b2ba6211a377 = local2_1_me7d8b2ba6211a377.getEntry(this.addPrefix(arg0_me7d8b2ba6211a377));
      return local3_3_me7d8b2ba6211a377 == null ? null : IoSupplier.create(local2_1_me7d8b2ba6211a377, local3_3_me7d8b2ba6211a377);
   }

   @Nullable
   @Override
   public IoSupplier<InputStream> getRootResource(String... arg0_mb804dd548fee3fda) {
      return this.getResource(String.join("/", arg0_mb804dd548fee3fda));
   }

   private static String getPathFromLocation(PackType arg0_m9963f6c353f6bd23, ResourceLocation arg1_m9963f6c353f6bd23) {
      return String.format(
         Locale.ROOT, "%s/%s/%s", arg0_m9963f6c353f6bd23.getDirectory(), arg1_m9963f6c353f6bd23.getNamespace(), arg1_m9963f6c353f6bd23.getPath()
      );
   }

   @Override
   public void listResources(
      PackType arg0_m7d9d42c07d0a2e0f, String arg1_m7d9d42c07d0a2e0f, String arg2_m7d9d42c07d0a2e0f, PackResources.ResourceOutput arg3_m7d9d42c07d0a2e0f
   ) {
      ZipFile local5_1_m7d9d42c07d0a2e0f = this.zipFileAccess.getOrCreateZipFile();
      if (local5_1_m7d9d42c07d0a2e0f != null) {
         Enumeration<? extends ZipEntry> local6_2_m7d9d42c07d0a2e0f = local5_1_m7d9d42c07d0a2e0f.entries();
         String local7_3_m7d9d42c07d0a2e0f = this.addPrefix(arg0_m7d9d42c07d0a2e0f.getDirectory() + "/" + arg1_m7d9d42c07d0a2e0f + "/");
         String local8_4_m7d9d42c07d0a2e0f = local7_3_m7d9d42c07d0a2e0f + arg2_m7d9d42c07d0a2e0f + "/";

         while (local6_2_m7d9d42c07d0a2e0f.hasMoreElements()) {
            ZipEntry local9_5_m7d9d42c07d0a2e0f = local6_2_m7d9d42c07d0a2e0f.nextElement();
            if (!local9_5_m7d9d42c07d0a2e0f.isDirectory()) {
               String local10_6_m7d9d42c07d0a2e0f = local9_5_m7d9d42c07d0a2e0f.getName();
               if (local10_6_m7d9d42c07d0a2e0f.startsWith(local8_4_m7d9d42c07d0a2e0f)) {
                  String local11_7_m7d9d42c07d0a2e0f = local10_6_m7d9d42c07d0a2e0f.substring(local7_3_m7d9d42c07d0a2e0f.length());
                  ResourceLocation local12_8_m7d9d42c07d0a2e0f = ResourceLocation.tryBuild(arg1_m7d9d42c07d0a2e0f, local11_7_m7d9d42c07d0a2e0f);
                  if (local12_8_m7d9d42c07d0a2e0f != null) {
                     arg3_m7d9d42c07d0a2e0f.accept(local12_8_m7d9d42c07d0a2e0f, IoSupplier.create(local5_1_m7d9d42c07d0a2e0f, local9_5_m7d9d42c07d0a2e0f));
                  } else {
                     LOGGER.warn("Invalid path in datapack: {}:{}, ignoring", arg1_m7d9d42c07d0a2e0f, local11_7_m7d9d42c07d0a2e0f);
                  }
               }
            }
         }
      }
   }

   private String addPrefix(String arg0_m3f3897ada3cd2519) {
      return this.prefix.isEmpty() ? arg0_m3f3897ada3cd2519 : this.prefix + "/" + arg0_m3f3897ada3cd2519;
   }

   FilePackResources(PackLocationInfo arg0_m1e9a2206edea9038, FilePackResources.SharedZipFileAccess arg1_m1e9a2206edea9038, String arg2_m1e9a2206edea9038) {
      super(arg0_m1e9a2206edea9038);
      this.zipFileAccess = arg1_m1e9a2206edea9038;
      this.prefix = arg2_m1e9a2206edea9038;
   }

   public static class FileResourcesSupplier implements Pack.ResourcesSupplier {
      private final File content;

      @Override
      public PackResources openPrimary(PackLocationInfo var1) {
         FilePackResources.SharedZipFileAccess var2 = new FilePackResources.SharedZipFileAccess(this.content);
         return new FilePackResources(var1, var2, "");
      }

      public FileResourcesSupplier(Path var1) {
         this(var1.toFile());
      }

      public FileResourcesSupplier(File var1) {
         this.content = var1;
      }

      @Override
      public PackResources openFull(PackLocationInfo var1, Pack.Metadata var2) {
         FilePackResources.SharedZipFileAccess var3 = new FilePackResources.SharedZipFileAccess(this.content);
         FilePackResources var4 = new FilePackResources(var1, var3, "");
         java.util.List<java.lang.String> var5 = var2.overlays();
         if (var5.isEmpty()) {
            return var4;
         }

         ArrayList var6 = new ArrayList(var5.size());

         for (String var8 : var5) {
            var6.add(new FilePackResources(var1, var3, var8));
         }

         return new CompositePackResources(var4, var6);
      }
   }

   static class SharedZipFileAccess implements AutoCloseable {
      final File file;
      @Nullable
      private ZipFile zipFile;
      private boolean failedToLoad;

      @Override
      protected void finalize() throws Throwable {
         this.close();
         super.finalize();
      }

      SharedZipFileAccess(File var1) {
         this.file = var1;
      }

      @Override
      public void close() {
         if (this.zipFile != null) {
            IOUtils.closeQuietly(this.zipFile);
            this.zipFile = null;
         }
      }

      @Nullable
      ZipFile getOrCreateZipFile() {
         if (this.failedToLoad) {
            return null;
         }

         if (this.zipFile == null) {
            try {
               this.zipFile = new ZipFile(this.file);
            } catch (IOException var2) {
               FilePackResources.LOGGER.error("Failed to open pack {}", this.file, var2);
               this.failedToLoad = true;
               return null;
            }
         }

         return this.zipFile;
      }
   }
}
