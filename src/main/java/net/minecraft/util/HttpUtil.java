package net.minecraft.util;

import com.google.common.hash.Funnels;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hasher;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.Map;
import java.util.OptionalLong;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class HttpUtil {
   private static final Logger LOGGER = LogUtils.getLogger();

   private static void updateModificationTime(Path arg0_m50742f0171dcd6f8) {
      try {
         Files.setLastModifiedTime(arg0_m50742f0171dcd6f8, FileTime.from(Instant.now()));
      } catch (IOException local1_3_m50742f0171dcd6f8) {
         LOGGER.warn("Failed to update modification time of {}", arg0_m50742f0171dcd6f8, local1_3_m50742f0171dcd6f8);
      }
   }

   public static int getAvailablePort() {
      try (ServerSocket local1_1_m783dfb4732fd7b2c = new ServerSocket(0)) {
         return local1_1_m783dfb4732fd7b2c.getLocalPort();
      } catch (IOException local0_11_m783dfb4732fd7b2c) {
         return 25564;
      }
   }

   public static boolean isPortAvailable(int arg0_m8ebd61d234cab19e) {
      if (arg0_m8ebd61d234cab19e >= 0 && arg0_m8ebd61d234cab19e <= 65535) {
         try (ServerSocket local2_2_m8ebd61d234cab19e = new ServerSocket(arg0_m8ebd61d234cab19e)) {
            return local2_2_m8ebd61d234cab19e.getLocalPort() == arg0_m8ebd61d234cab19e;
         } catch (IOException local1_14_m8ebd61d234cab19e) {
            return false;
         }
      } else {
         return false;
      }
   }

   private HttpUtil() {
   }

   public static Path downloadFile(
      Path arg0_m9cbdfa03548c0e74,
      URL arg1_m9cbdfa03548c0e74,
      Map<String, String> arg2_m9cbdfa03548c0e74,
      HashFunction arg3_m9cbdfa03548c0e74,
      @Nullable HashCode arg4_m9cbdfa03548c0e74,
      int arg5_m9cbdfa03548c0e74,
      Proxy arg6_m9cbdfa03548c0e74,
      HttpUtil.DownloadProgressListener arg7_m9cbdfa03548c0e74
   ) {
      HttpURLConnection local8_1_m9cbdfa03548c0e74 = null;
      InputStream local9_2_m9cbdfa03548c0e74 = null;
      arg7_m9cbdfa03548c0e74.requestStart();
      Path local10_3_m9cbdfa03548c0e74;
      if (arg4_m9cbdfa03548c0e74 != null) {
         local10_3_m9cbdfa03548c0e74 = cachedFilePath(arg0_m9cbdfa03548c0e74, arg4_m9cbdfa03548c0e74);

         try {
            if (checkExistingFile(local10_3_m9cbdfa03548c0e74, arg3_m9cbdfa03548c0e74, arg4_m9cbdfa03548c0e74)) {
               LOGGER.info("Returning cached file since actual hash matches requested");
               arg7_m9cbdfa03548c0e74.requestFinished(true);
               updateModificationTime(local10_3_m9cbdfa03548c0e74);
               return local10_3_m9cbdfa03548c0e74;
            }
         } catch (IOException local11_7_m9cbdfa03548c0e74) {
            LOGGER.warn("Failed to check cached file {}", local10_3_m9cbdfa03548c0e74, local11_7_m9cbdfa03548c0e74);
         }

         try {
            LOGGER.warn("Existing file {} not found or had mismatched hash", local10_3_m9cbdfa03548c0e74);
            Files.deleteIfExists(local10_3_m9cbdfa03548c0e74);
         } catch (IOException local11_11_m9cbdfa03548c0e74) {
            arg7_m9cbdfa03548c0e74.requestFinished(false);
            throw new UncheckedIOException("Failed to remove existing file " + local10_3_m9cbdfa03548c0e74, local11_11_m9cbdfa03548c0e74);
         }
      } else {
         local10_3_m9cbdfa03548c0e74 = null;
      }

      Path local11_31_m9cbdfa03548c0e74;
      try {
         local8_1_m9cbdfa03548c0e74 = (HttpURLConnection)arg1_m9cbdfa03548c0e74.openConnection(arg6_m9cbdfa03548c0e74);
         local8_1_m9cbdfa03548c0e74.setInstanceFollowRedirects(true);
         arg2_m9cbdfa03548c0e74.forEach(local8_1_m9cbdfa03548c0e74::setRequestProperty);
         local9_2_m9cbdfa03548c0e74 = local8_1_m9cbdfa03548c0e74.getInputStream();
         long local12_14_m9cbdfa03548c0e74 = local8_1_m9cbdfa03548c0e74.getContentLengthLong();
         OptionalLong local14_17_m9cbdfa03548c0e74 = local12_14_m9cbdfa03548c0e74 != -1L ? OptionalLong.of(local12_14_m9cbdfa03548c0e74) : OptionalLong.empty();
         FileUtil.createDirectoriesSafe(arg0_m9cbdfa03548c0e74);
         arg7_m9cbdfa03548c0e74.downloadStart(local14_17_m9cbdfa03548c0e74);
         if (local14_17_m9cbdfa03548c0e74.isPresent() && local14_17_m9cbdfa03548c0e74.getAsLong() > arg5_m9cbdfa03548c0e74) {
            throw new IOException(
               "Filesize is bigger than maximum allowed (file is " + local14_17_m9cbdfa03548c0e74 + ", limit is " + arg5_m9cbdfa03548c0e74 + ")"
            );
         }

         if (local10_3_m9cbdfa03548c0e74 == null) {
            Path local15_19_m9cbdfa03548c0e74 = Files.createTempFile(arg0_m9cbdfa03548c0e74, "download", ".tmp");

            try {
               HashCode local16_20_m9cbdfa03548c0e74 = downloadAndHash(
                  arg3_m9cbdfa03548c0e74, arg5_m9cbdfa03548c0e74, arg7_m9cbdfa03548c0e74, local9_2_m9cbdfa03548c0e74, local15_19_m9cbdfa03548c0e74
               );
               Path local17_21_m9cbdfa03548c0e74 = cachedFilePath(arg0_m9cbdfa03548c0e74, local16_20_m9cbdfa03548c0e74);
               if (!checkExistingFile(local17_21_m9cbdfa03548c0e74, arg3_m9cbdfa03548c0e74, local16_20_m9cbdfa03548c0e74)) {
                  Files.move(local15_19_m9cbdfa03548c0e74, local17_21_m9cbdfa03548c0e74, StandardCopyOption.REPLACE_EXISTING);
               } else {
                  updateModificationTime(local17_21_m9cbdfa03548c0e74);
               }

               arg7_m9cbdfa03548c0e74.requestFinished(true);
               return local17_21_m9cbdfa03548c0e74;
            } finally {
               Files.deleteIfExists(local15_19_m9cbdfa03548c0e74);
            }
         }

         HashCode local15_29_m9cbdfa03548c0e74 = downloadAndHash(
            arg3_m9cbdfa03548c0e74, arg5_m9cbdfa03548c0e74, arg7_m9cbdfa03548c0e74, local9_2_m9cbdfa03548c0e74, local10_3_m9cbdfa03548c0e74
         );
         if (!local15_29_m9cbdfa03548c0e74.equals(arg4_m9cbdfa03548c0e74)) {
            throw new IOException("Hash of downloaded file (" + local15_29_m9cbdfa03548c0e74 + ") did not match requested (" + arg4_m9cbdfa03548c0e74 + ")");
         }

         arg7_m9cbdfa03548c0e74.requestFinished(true);
         local11_31_m9cbdfa03548c0e74 = local10_3_m9cbdfa03548c0e74;
      } catch (Throwable local12_33_m9cbdfa03548c0e74) {
         if (local8_1_m9cbdfa03548c0e74 != null) {
            InputStream local13_34_m9cbdfa03548c0e74 = local8_1_m9cbdfa03548c0e74.getErrorStream();
            if (local13_34_m9cbdfa03548c0e74 != null) {
               try {
                  LOGGER.error("HTTP response error: {}", IOUtils.toString(local13_34_m9cbdfa03548c0e74, StandardCharsets.UTF_8));
               } catch (Exception local14_38_m9cbdfa03548c0e74) {
                  LOGGER.error("Failed to read response from server");
               }
            }
         }

         arg7_m9cbdfa03548c0e74.requestFinished(false);
         throw new IllegalStateException("Failed to download file " + arg1_m9cbdfa03548c0e74, local12_33_m9cbdfa03548c0e74);
      } finally {
         IOUtils.closeQuietly(local9_2_m9cbdfa03548c0e74);
      }

      return local11_31_m9cbdfa03548c0e74;
   }

   private static Path cachedFilePath(Path arg0_m7f5128409120ed84, HashCode arg1_m7f5128409120ed84) {
      return arg0_m7f5128409120ed84.resolve(arg1_m7f5128409120ed84.toString());
   }

   private static HashCode downloadAndHash(
      HashFunction arg0_m88c1dd7bf917a98e,
      int arg1_m88c1dd7bf917a98e,
      HttpUtil.DownloadProgressListener arg2_m88c1dd7bf917a98e,
      InputStream arg3_m88c1dd7bf917a98e,
      Path arg4_m88c1dd7bf917a98e
   ) throws IOException {
      try (OutputStream local6_1_m88c1dd7bf917a98e = Files.newOutputStream(arg4_m88c1dd7bf917a98e, StandardOpenOption.CREATE)) {
         Hasher local7_2_m88c1dd7bf917a98e = arg0_m88c1dd7bf917a98e.newHasher();
         byte[] local8_3_m88c1dd7bf917a98e = new byte[8196];
         long local9_4_m88c1dd7bf917a98e = 0L;

         int local11_5_m88c1dd7bf917a98e;
         while ((local11_5_m88c1dd7bf917a98e = arg3_m88c1dd7bf917a98e.read(local8_3_m88c1dd7bf917a98e)) >= 0) {
            local9_4_m88c1dd7bf917a98e += local11_5_m88c1dd7bf917a98e;
            arg2_m88c1dd7bf917a98e.downloadedBytes(local9_4_m88c1dd7bf917a98e);
            if (local9_4_m88c1dd7bf917a98e > arg1_m88c1dd7bf917a98e) {
               throw new IOException(
                  "Filesize was bigger than maximum allowed (got >= " + local9_4_m88c1dd7bf917a98e + ", limit was " + arg1_m88c1dd7bf917a98e + ")"
               );
            }

            if (Thread.interrupted()) {
               LOGGER.error("INTERRUPTED");
               throw new IOException("Download interrupted");
            }

            local6_1_m88c1dd7bf917a98e.write(local8_3_m88c1dd7bf917a98e, 0, local11_5_m88c1dd7bf917a98e);
            local7_2_m88c1dd7bf917a98e.putBytes(local8_3_m88c1dd7bf917a98e, 0, local11_5_m88c1dd7bf917a98e);
         }

         return local7_2_m88c1dd7bf917a98e.hash();
      }
   }

   private static HashCode hashFile(Path arg0_m98c1610d7af3dd44, HashFunction arg1_m98c1610d7af3dd44) throws IOException {
      Hasher local2_1_m98c1610d7af3dd44 = arg1_m98c1610d7af3dd44.newHasher();

      try (
         OutputStream local3_2_m98c1610d7af3dd44 = Funnels.asOutputStream(local2_1_m98c1610d7af3dd44);
         InputStream local4_3_m98c1610d7af3dd44 = Files.newInputStream(arg0_m98c1610d7af3dd44);
      ) {
         local4_3_m98c1610d7af3dd44.transferTo(local3_2_m98c1610d7af3dd44);
      }

      return local2_1_m98c1610d7af3dd44.hash();
   }

   private static boolean checkExistingFile(Path arg0_mdfcce0334502cb7f, HashFunction arg1_mdfcce0334502cb7f, HashCode arg2_mdfcce0334502cb7f) throws IOException {
      if (Files.exists(arg0_mdfcce0334502cb7f)) {
         HashCode local3_1_mdfcce0334502cb7f = hashFile(arg0_mdfcce0334502cb7f, arg1_mdfcce0334502cb7f);
         if (local3_1_mdfcce0334502cb7f.equals(arg2_mdfcce0334502cb7f)) {
            return true;
         }

         LOGGER.warn("Mismatched hash of file {}, expected {} but found {}", arg0_mdfcce0334502cb7f, arg2_mdfcce0334502cb7f, local3_1_mdfcce0334502cb7f);
      }

      return false;
   }

   public interface DownloadProgressListener {
      void requestStart();

      void downloadedBytes(long var1);

      void requestFinished(boolean var1);

      void downloadStart(OptionalLong var1);
   }
}
