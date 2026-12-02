package com.mojang.realmsclient.client.worldupload;

import com.mojang.realmsclient.client.worldupload.RealmsUploadTooLargeException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.zip.GZIPOutputStream;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;

@OnlyIn(Dist.CLIENT)
public class RealmsUploadWorldPacker {
   private static final long SIZE_LIMIT = 5368709120L;
   private static final String WORLD_FOLDER_NAME = "world";
   private final BooleanSupplier booleanSupplier;
   private final Path directoryToPack;

   private File tarGzipArchive() throws IOException {
      TarArchiveOutputStream local1_1_m3665d67438b3c099 = null;

      File local2_4_m3665d67438b3c099;
      try {
         File local3_2_m3665d67438b3c099 = File.createTempFile("realms-upload-file", ".tar.gz");
         local1_1_m3665d67438b3c099 = new TarArchiveOutputStream(new GZIPOutputStream(new FileOutputStream(local3_2_m3665d67438b3c099)));
         local1_1_m3665d67438b3c099.setLongFileMode(3);
         this.addFileToTarGz(local1_1_m3665d67438b3c099, this.directoryToPack, "world", true);
         if (this.booleanSupplier.getAsBoolean()) {
            throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
         }

         local1_1_m3665d67438b3c099.finish();
         this.verifyBelowSizeLimit(local3_2_m3665d67438b3c099.length());
         local2_4_m3665d67438b3c099 = local3_2_m3665d67438b3c099;
      } finally {
         if (local1_1_m3665d67438b3c099 != null) {
            local1_1_m3665d67438b3c099.close();
         }
      }

      return local2_4_m3665d67438b3c099;
   }

   private void addFileToTarGz(TarArchiveOutputStream arg0_m4e177ac038f75d1f, Path arg1_m4e177ac038f75d1f, String arg2_m4e177ac038f75d1f, boolean arg3_m4e177ac038f75d1f) throws IOException {
      if (this.booleanSupplier.getAsBoolean()) {
         throw new com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException();
      }

      this.verifyBelowSizeLimit(arg0_m4e177ac038f75d1f.getBytesWritten());
      File local5_2_m4e177ac038f75d1f = arg1_m4e177ac038f75d1f.toFile();
      String local6_5_m4e177ac038f75d1f = arg3_m4e177ac038f75d1f ? arg2_m4e177ac038f75d1f : arg2_m4e177ac038f75d1f + local5_2_m4e177ac038f75d1f.getName();
      TarArchiveEntry local7_6_m4e177ac038f75d1f = new TarArchiveEntry(local5_2_m4e177ac038f75d1f, local6_5_m4e177ac038f75d1f);
      arg0_m4e177ac038f75d1f.putArchiveEntry(local7_6_m4e177ac038f75d1f);
      if (local5_2_m4e177ac038f75d1f.isFile()) {
         try (InputStream local8_7_m4e177ac038f75d1f = new FileInputStream(local5_2_m4e177ac038f75d1f)) {
            local8_7_m4e177ac038f75d1f.transferTo(arg0_m4e177ac038f75d1f);
         }

         arg0_m4e177ac038f75d1f.closeArchiveEntry();
      } else {
         arg0_m4e177ac038f75d1f.closeArchiveEntry();
         File[] local8_16_m4e177ac038f75d1f = local5_2_m4e177ac038f75d1f.listFiles();
         if (local8_16_m4e177ac038f75d1f != null) {
            for (File local12_18_m4e177ac038f75d1f : local8_16_m4e177ac038f75d1f) {
               this.addFileToTarGz(arg0_m4e177ac038f75d1f, local12_18_m4e177ac038f75d1f.toPath(), local6_5_m4e177ac038f75d1f + "/", false);
            }
         }
      }
   }

   public static File pack(Path arg0_mc644e2d6d561f355, BooleanSupplier arg1_mc644e2d6d561f355) throws IOException {
      return new com.mojang.realmsclient.client.worldupload.RealmsUploadWorldPacker(arg0_mc644e2d6d561f355, arg1_mc644e2d6d561f355).tarGzipArchive();
   }

   private RealmsUploadWorldPacker(Path arg0_ma894f592a711c514, BooleanSupplier arg1_ma894f592a711c514) {
      this.booleanSupplier = arg1_ma894f592a711c514;
      this.directoryToPack = arg0_ma894f592a711c514;
   }

   private void verifyBelowSizeLimit(long arg0_me9fe406ab3b055cd) {
      if (arg0_me9fe406ab3b055cd > 5368709120L) {
         throw new RealmsUploadTooLargeException(5368709120L);
      }
   }
}
