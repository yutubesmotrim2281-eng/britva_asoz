package com.mojang.realmsclient.client;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.CountingOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.slf4j.Logger;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;
import net.minecraft.nbt.NbtException;

@OnlyIn(Dist.CLIENT)
public class FileDownload {
   static final Logger LOGGER = LogUtils.getLogger();
   volatile boolean cancelled;
   volatile boolean finished;
   volatile boolean error;
   volatile boolean extracting;
   @Nullable
   private volatile File tempFile;
   volatile File resourcePackPath;
   @Nullable
   private volatile HttpGet request;
   @Nullable
   private Thread currentThread;
   private final RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(120000).setConnectTimeout(120000).build();
   private static final String[] INVALID_FILE_NAMES = new String[]{
      "CON",
      "COM",
      "PRN",
      "AUX",
      "CLOCK$",
      "NUL",
      "COM1",
      "COM2",
      "COM3",
      "COM4",
      "COM5",
      "COM6",
      "COM7",
      "COM8",
      "COM9",
      "LPT1",
      "LPT2",
      "LPT3",
      "LPT4",
      "LPT5",
      "LPT6",
      "LPT7",
      "LPT8",
      "LPT9"
   };

   public long contentLength(String arg0_m354ba26942381bfe) {
      CloseableHttpClient local2_1_m354ba26942381bfe = null;
      HttpGet local3_2_m354ba26942381bfe = null;

      long local4_13_m354ba26942381bfe;
      try {
         local3_2_m354ba26942381bfe = new HttpGet(arg0_m354ba26942381bfe);
         local2_1_m354ba26942381bfe = HttpClientBuilder.create().setDefaultRequestConfig(this.requestConfig).build();
         CloseableHttpResponse local6_3_m354ba26942381bfe = local2_1_m354ba26942381bfe.execute(local3_2_m354ba26942381bfe);
         return Long.parseLong(local6_3_m354ba26942381bfe.getFirstHeader("Content-Length").getValue());
      } catch (Throwable local6_12_m354ba26942381bfe) {
         LOGGER.error("Unable to get content length for download");
         local4_13_m354ba26942381bfe = 0L;
      } finally {
         if (local3_2_m354ba26942381bfe != null) {
            local3_2_m354ba26942381bfe.releaseConnection();
         }

         if (local2_1_m354ba26942381bfe != null) {
            try {
               local2_1_m354ba26942381bfe.close();
            } catch (IOException local11_26_m354ba26942381bfe) {
               LOGGER.error("Could not close http client", local11_26_m354ba26942381bfe);
            }
         }
      }

      return local4_13_m354ba26942381bfe;
   }

   public void cancel() {
      if (this.request != null) {
         this.request.abort();
      }

      if (this.tempFile != null) {
         this.tempFile.delete();
      }

      this.cancelled = true;
   }

   public boolean isError() {
      return this.error;
   }

   public boolean isFinished() {
      return this.finished;
   }

   public boolean isExtracting() {
      return this.extracting;
   }

   public void download(
      WorldDownload arg0_me2f60a2778d89441,
      String arg1_me2f60a2778d89441,
      RealmsDownloadLatestWorldScreen.DownloadStatus arg2_me2f60a2778d89441,
      LevelStorageSource arg3_me2f60a2778d89441
   ) {
      if (this.currentThread == null) {
         this.currentThread = new Thread(
            () -> {
               CloseableHttpClient local5_1_m219bd67799b0056d = null;

               try {
                  this.tempFile = File.createTempFile("backup", ".tar.gz");
                  this.request = new HttpGet(arg0_me2f60a2778d89441.downloadLink);
                  local5_1_m219bd67799b0056d = HttpClientBuilder.create().setDefaultRequestConfig(this.requestConfig).build();
                  HttpResponse local6_2_m219bd67799b0056d = local5_1_m219bd67799b0056d.execute(this.request);
                  arg2_me2f60a2778d89441.totalBytes = Long.parseLong(local6_2_m219bd67799b0056d.getFirstHeader("Content-Length").getValue());
                  if (local6_2_m219bd67799b0056d.getStatusLine().getStatusCode() != 200) {
                     this.error = true;
                     this.request.abort();
                     return;
                  }

                  OutputStream local7_3_m219bd67799b0056d = new FileOutputStream(this.tempFile);
                  FileDownload.ProgressListener local8_4_m219bd67799b0056d = new FileDownload.ProgressListener(
                     arg1_me2f60a2778d89441.trim(), this.tempFile, arg3_me2f60a2778d89441, arg2_me2f60a2778d89441
                  );
                  FileDownload.DownloadCountingOutputStream local9_5_m219bd67799b0056d = new FileDownload.DownloadCountingOutputStream(
                     local7_3_m219bd67799b0056d
                  );
                  local9_5_m219bd67799b0056d.setListener(local8_4_m219bd67799b0056d);
                  IOUtils.copy(local6_2_m219bd67799b0056d.getEntity().getContent(), local9_5_m219bd67799b0056d);
               } catch (Exception local6_58_m219bd67799b0056d) {
                  LOGGER.error("Caught exception while downloading: {}", local6_58_m219bd67799b0056d.getMessage());
                  this.error = true;
                  return;
               } finally {
                  this.request.releaseConnection();
                  if (this.tempFile != null) {
                     this.tempFile.delete();
                  }

                  if (!this.error) {
                     if (!arg0_me2f60a2778d89441.resourcePackUrl.isEmpty() && !arg0_me2f60a2778d89441.resourcePackHash.isEmpty()) {
                        try {
                           this.tempFile = File.createTempFile("resources", ".tar.gz");
                           this.request = new HttpGet(arg0_me2f60a2778d89441.resourcePackUrl);
                           HttpResponse local18_88_m219bd67799b0056d = local5_1_m219bd67799b0056d.execute(this.request);
                           arg2_me2f60a2778d89441.totalBytes = Long.parseLong(local18_88_m219bd67799b0056d.getFirstHeader("Content-Length").getValue());
                           if (local18_88_m219bd67799b0056d.getStatusLine().getStatusCode() != 200) {
                              this.error = true;
                              this.request.abort();
                              return;
                           }

                           OutputStream local19_92_m219bd67799b0056d = new FileOutputStream(this.tempFile);
                           FileDownload.ResourcePackProgressListener local20_93_m219bd67799b0056d = new FileDownload.ResourcePackProgressListener(
                              this.tempFile, arg2_me2f60a2778d89441, arg0_me2f60a2778d89441
                           );
                           FileDownload.DownloadCountingOutputStream local21_94_m219bd67799b0056d = new FileDownload.DownloadCountingOutputStream(
                              local19_92_m219bd67799b0056d
                           );
                           local21_94_m219bd67799b0056d.setListener(local20_93_m219bd67799b0056d);
                           IOUtils.copy(local18_88_m219bd67799b0056d.getEntity().getContent(), local21_94_m219bd67799b0056d);
                        } catch (Exception local18_97_m219bd67799b0056d) {
                           LOGGER.error("Caught exception while downloading: {}", local18_97_m219bd67799b0056d.getMessage());
                           this.error = true;
                        } finally {
                           this.request.releaseConnection();
                           if (this.tempFile != null) {
                              this.tempFile.delete();
                           }
                        }
                     } else {
                        this.finished = true;
                     }
                  }

                  if (local5_1_m219bd67799b0056d != null) {
                     try {
                        local5_1_m219bd67799b0056d.close();
                     } catch (IOException local18_108_m219bd67799b0056d) {
                        LOGGER.error("Failed to close Realms download client");
                     }
                  }
               }
            }
         );
         this.currentThread.setUncaughtExceptionHandler(new com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler(LOGGER));
         this.currentThread.start();
      }
   }

   public static String findAvailableFolderName(String arg0_mca7d11e02556f306) {
      arg0_mca7d11e02556f306 = arg0_mca7d11e02556f306.replaceAll("[\\./\"]", "_");

      for (String local4_2_mca7d11e02556f306 : INVALID_FILE_NAMES) {
         if (arg0_mca7d11e02556f306.equalsIgnoreCase(local4_2_mca7d11e02556f306)) {
            arg0_mca7d11e02556f306 = "_" + arg0_mca7d11e02556f306 + "_";
         }
      }

      return arg0_mca7d11e02556f306;
   }

   void untarGzipArchive(String arg0_m78995b5427b573c3, @Nullable File arg1_m78995b5427b573c3, LevelStorageSource arg2_m78995b5427b573c3) throws IOException {
      Pattern local4_1_m78995b5427b573c3 = Pattern.compile(".*-([0-9]+)$");
      int local5_2_m78995b5427b573c3 = 1;

      for (char local9_4_m78995b5427b573c3 : SharedConstants.ILLEGAL_FILE_CHARACTERS) {
         arg0_m78995b5427b573c3 = arg0_m78995b5427b573c3.replace(local9_4_m78995b5427b573c3, '_');
      }

      if (StringUtils.isEmpty(arg0_m78995b5427b573c3)) {
         arg0_m78995b5427b573c3 = "Realm";
      }

      arg0_m78995b5427b573c3 = findAvailableFolderName(arg0_m78995b5427b573c3);

      try {
         for (LevelStorageSource.LevelDirectory local7_10_m78995b5427b573c3 : arg2_m78995b5427b573c3.findLevelCandidates()) {
            String local8_11_m78995b5427b573c3 = local7_10_m78995b5427b573c3.directoryName();
            if (local8_11_m78995b5427b573c3.toLowerCase(Locale.ROOT).startsWith(arg0_m78995b5427b573c3.toLowerCase(Locale.ROOT))) {
               Matcher local9_12_m78995b5427b573c3 = local4_1_m78995b5427b573c3.matcher(local8_11_m78995b5427b573c3);
               if (local9_12_m78995b5427b573c3.matches()) {
                  int local10_13_m78995b5427b573c3 = Integer.parseInt(local9_12_m78995b5427b573c3.group(1));
                  if (local10_13_m78995b5427b573c3 > local5_2_m78995b5427b573c3) {
                     local5_2_m78995b5427b573c3 = local10_13_m78995b5427b573c3;
                  }
               } else {
                  local5_2_m78995b5427b573c3++;
               }
            }
         }
      } catch (Exception local6_19_m78995b5427b573c3) {
         LOGGER.error("Error getting level list", local6_19_m78995b5427b573c3);
         this.error = true;
         return;
      }

      String local6_21_m78995b5427b573c3;
      if (arg2_m78995b5427b573c3.isNewLevelIdAcceptable(arg0_m78995b5427b573c3) && local5_2_m78995b5427b573c3 <= 1) {
         local6_21_m78995b5427b573c3 = arg0_m78995b5427b573c3;
      } else {
         local6_21_m78995b5427b573c3 = arg0_m78995b5427b573c3 + (local5_2_m78995b5427b573c3 == 1 ? "" : "-" + local5_2_m78995b5427b573c3);
         if (!arg2_m78995b5427b573c3.isNewLevelIdAcceptable(local6_21_m78995b5427b573c3)) {
            boolean local7_26_m78995b5427b573c3 = false;

            while (!local7_26_m78995b5427b573c3) {
               local5_2_m78995b5427b573c3++;
               local6_21_m78995b5427b573c3 = arg0_m78995b5427b573c3 + (local5_2_m78995b5427b573c3 == 1 ? "" : "-" + local5_2_m78995b5427b573c3);
               if (arg2_m78995b5427b573c3.isNewLevelIdAcceptable(local6_21_m78995b5427b573c3)) {
                  local7_26_m78995b5427b573c3 = true;
               }
            }
         }
      }

      TarArchiveInputStream local7_30_m78995b5427b573c3 = null;
      File local8_31_m78995b5427b573c3 = new File(Minecraft.getInstance().gameDirectory.getAbsolutePath(), "saves");

      try {
         local8_31_m78995b5427b573c3.mkdir();
         local7_30_m78995b5427b573c3 = new TarArchiveInputStream(
            new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(arg1_m78995b5427b573c3)))
         );

         for (TarArchiveEntry local9_32_m78995b5427b573c3 = local7_30_m78995b5427b573c3.getNextTarEntry();
            local9_32_m78995b5427b573c3 != null;
            local9_32_m78995b5427b573c3 = local7_30_m78995b5427b573c3.getNextTarEntry()
         ) {
            File local10_33_m78995b5427b573c3 = new File(
               local8_31_m78995b5427b573c3, local9_32_m78995b5427b573c3.getName().replace("world", local6_21_m78995b5427b573c3)
            );
            if (local9_32_m78995b5427b573c3.isDirectory()) {
               local10_33_m78995b5427b573c3.mkdirs();
            } else {
               local10_33_m78995b5427b573c3.createNewFile();

               try (FileOutputStream local11_35_m78995b5427b573c3 = new FileOutputStream(local10_33_m78995b5427b573c3)) {
                  IOUtils.copy(local7_30_m78995b5427b573c3, local11_35_m78995b5427b573c3);
               }
            }
         }
      } catch (Exception local9_61_m78995b5427b573c3) {
         LOGGER.error("Error extracting world", local9_61_m78995b5427b573c3);
         this.error = true;
      } finally {
         if (local7_30_m78995b5427b573c3 != null) {
            local7_30_m78995b5427b573c3.close();
         }

         if (arg1_m78995b5427b573c3 != null) {
            arg1_m78995b5427b573c3.delete();
         }

         try (LevelStorageSource.LevelStorageAccess local15_83_m78995b5427b573c3 = arg2_m78995b5427b573c3.validateAndCreateAccess(local6_21_m78995b5427b573c3)) {
            local15_83_m78995b5427b573c3.renameAndDropPlayer(local6_21_m78995b5427b573c3);
         } catch (net.minecraft.nbt.NbtException | ReportedNbtException | IOException local15_92_m78995b5427b573c3) {
            LOGGER.error("Failed to modify unpacked realms level {}", local6_21_m78995b5427b573c3, local15_92_m78995b5427b573c3);
         } catch (ContentValidationException local15_95_m78995b5427b573c3) {
            LOGGER.warn("{}", local15_95_m78995b5427b573c3.getMessage());
         }

         this.resourcePackPath = new File(local8_31_m78995b5427b573c3, local6_21_m78995b5427b573c3 + File.separator + "resources.zip");
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class DownloadCountingOutputStream extends CountingOutputStream {
      @Nullable
      private ActionListener listener;

      @Override
      protected void afterWrite(int arg0_m13778486b66f8f0d) throws IOException {
         super.afterWrite(arg0_m13778486b66f8f0d);
         if (this.listener != null) {
            this.listener.actionPerformed(new ActionEvent(this, 0, null));
         }
      }

      public DownloadCountingOutputStream(OutputStream arg0_m827ef3f9facdcfa3) {
         super(arg0_m827ef3f9facdcfa3);
      }

      public void setListener(ActionListener arg0_m3bc0ecb99dc12645) {
         this.listener = arg0_m3bc0ecb99dc12645;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ProgressListener implements ActionListener {
      private final String worldName;
      private final File tempFile;
      private final LevelStorageSource levelStorageSource;
      private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;

      @Override
      public void actionPerformed(ActionEvent arg0_m8419ba323a750c74) {
         this.downloadStatus.bytesWritten = ((FileDownload.DownloadCountingOutputStream)arg0_m8419ba323a750c74.getSource()).getByteCount();
         if (this.downloadStatus.bytesWritten >= this.downloadStatus.totalBytes && !FileDownload.this.cancelled && !FileDownload.this.error) {
            try {
               FileDownload.this.extracting = true;
               FileDownload.this.untarGzipArchive(this.worldName, this.tempFile, this.levelStorageSource);
            } catch (IOException local2_4_m8419ba323a750c74) {
               FileDownload.LOGGER.error("Error extracting archive", local2_4_m8419ba323a750c74);
               FileDownload.this.error = true;
            }
         }
      }

      ProgressListener(
         String arg1_m84a3fa60d8aab87f,
         File arg2_m84a3fa60d8aab87f,
         LevelStorageSource arg3_m84a3fa60d8aab87f,
         RealmsDownloadLatestWorldScreen.DownloadStatus arg4_m84a3fa60d8aab87f
      ) {
         this.worldName = arg1_m84a3fa60d8aab87f;
         this.tempFile = arg2_m84a3fa60d8aab87f;
         this.levelStorageSource = arg3_m84a3fa60d8aab87f;
         this.downloadStatus = arg4_m84a3fa60d8aab87f;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class ResourcePackProgressListener implements ActionListener {
      private final File tempFile;
      private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;
      private final WorldDownload worldDownload;

      ResourcePackProgressListener(
         File arg1_mb94d0d027d328466, RealmsDownloadLatestWorldScreen.DownloadStatus arg2_mb94d0d027d328466, WorldDownload arg3_mb94d0d027d328466
      ) {
         this.tempFile = arg1_mb94d0d027d328466;
         this.downloadStatus = arg2_mb94d0d027d328466;
         this.worldDownload = arg3_mb94d0d027d328466;
      }

      @Override
      public void actionPerformed(ActionEvent arg0_mad030c74040e8f1a) {
         this.downloadStatus.bytesWritten = ((FileDownload.DownloadCountingOutputStream)arg0_mad030c74040e8f1a.getSource()).getByteCount();
         if (this.downloadStatus.bytesWritten >= this.downloadStatus.totalBytes && !FileDownload.this.cancelled) {
            try {
               String local2_2_mad030c74040e8f1a = Hashing.sha1().hashBytes(Files.toByteArray(this.tempFile)).toString();
               if (local2_2_mad030c74040e8f1a.equals(this.worldDownload.resourcePackHash)) {
                  FileUtils.copyFile(this.tempFile, FileDownload.this.resourcePackPath);
                  FileDownload.this.finished = true;
               } else {
                  FileDownload.LOGGER
                     .error(
                        "Resourcepack had wrong hash (expected {}, found {}). Deleting it.", this.worldDownload.resourcePackHash, local2_2_mad030c74040e8f1a
                     );
                  FileUtils.deleteQuietly(this.tempFile);
                  FileDownload.this.error = true;
               }
            } catch (IOException local2_6_mad030c74040e8f1a) {
               FileDownload.LOGGER.error("Error copying resourcepack file: {}", local2_6_mad030c74040e8f1a.getMessage());
               FileDownload.this.error = true;
            }
         }
      }
   }
}
