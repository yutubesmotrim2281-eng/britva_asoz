package net.minecraft.server.packs;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;

public class DownloadCacheCleaner {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static void vacuumCacheDir(Path arg0_mf52ec0727a961cb8, int arg1_mf52ec0727a961cb8) {
      try {
         List<DownloadCacheCleaner.PathAndTime> local2_1_mf52ec0727a961cb8 = listFilesWithModificationTimes(arg0_mf52ec0727a961cb8);
         int local3_2_mf52ec0727a961cb8 = local2_1_mf52ec0727a961cb8.size() - arg1_mf52ec0727a961cb8;
         if (local3_2_mf52ec0727a961cb8 <= 0) {
            return;
         }

         local2_1_mf52ec0727a961cb8.sort(DownloadCacheCleaner.PathAndTime.NEWEST_FIRST);
         List<DownloadCacheCleaner.PathAndPriority> local4_5_mf52ec0727a961cb8 = prioritizeFilesInDirs(local2_1_mf52ec0727a961cb8);
         Collections.reverse(local4_5_mf52ec0727a961cb8);
         local4_5_mf52ec0727a961cb8.sort(DownloadCacheCleaner.PathAndPriority.HIGHEST_PRIORITY_FIRST);
         Set<Path> local5_6_mf52ec0727a961cb8 = new HashSet<>();

         for (int local6_7_mf52ec0727a961cb8 = 0; local6_7_mf52ec0727a961cb8 < local3_2_mf52ec0727a961cb8; local6_7_mf52ec0727a961cb8++) {
            DownloadCacheCleaner.PathAndPriority local7_8_mf52ec0727a961cb8 = local4_5_mf52ec0727a961cb8.get(local6_7_mf52ec0727a961cb8);
            Path local8_9_mf52ec0727a961cb8 = local7_8_mf52ec0727a961cb8.path;

            try {
               Files.delete(local8_9_mf52ec0727a961cb8);
               if (local7_8_mf52ec0727a961cb8.removalPriority == 0) {
                  local5_6_mf52ec0727a961cb8.add(local8_9_mf52ec0727a961cb8.getParent());
               }
            } catch (IOException local9_12_mf52ec0727a961cb8) {
               LOGGER.warn("Failed to delete cache file {}", local8_9_mf52ec0727a961cb8, local9_12_mf52ec0727a961cb8);
            }
         }

         local5_6_mf52ec0727a961cb8.remove(arg0_mf52ec0727a961cb8);

         for (Path local7_16_mf52ec0727a961cb8 : local5_6_mf52ec0727a961cb8) {
            try {
               Files.delete(local7_16_mf52ec0727a961cb8);
            } catch (DirectoryNotEmptyException var10) {
            } catch (IOException local8_20_mf52ec0727a961cb8) {
               LOGGER.warn("Failed to delete empty(?) cache directory {}", local7_16_mf52ec0727a961cb8, local8_20_mf52ec0727a961cb8);
            }
         }
      } catch (UncheckedIOException | IOException local2_24_mf52ec0727a961cb8) {
         LOGGER.error("Failed to vacuum cache dir {}", arg0_mf52ec0727a961cb8, local2_24_mf52ec0727a961cb8);
      }
   }

   private static List<DownloadCacheCleaner.PathAndTime> listFilesWithModificationTimes(final Path arg0_mac6941f79cc2a755) throws IOException {
      try {
         final List<DownloadCacheCleaner.PathAndTime> local1_1_mac6941f79cc2a755 = new ArrayList<>();
         Files.walkFileTree(arg0_mac6941f79cc2a755, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path var1, BasicFileAttributes var2) {
               if (var2.isRegularFile() && !var1.getParent().equals(arg0_mac6941f79cc2a755)) {
                  FileTime var3 = var2.lastModifiedTime();
                  local1_1_mac6941f79cc2a755.add(new DownloadCacheCleaner.PathAndTime(var1, var3));
               }

               return FileVisitResult.CONTINUE;
            }
         });
         return local1_1_mac6941f79cc2a755;
      } catch (NoSuchFileException local1_4_mac6941f79cc2a755) {
         return List.of();
      }
   }

   private static List<DownloadCacheCleaner.PathAndPriority> prioritizeFilesInDirs(List<DownloadCacheCleaner.PathAndTime> arg0_mc5063335b9d3a1a0) {
      List<DownloadCacheCleaner.PathAndPriority> local1_1_mc5063335b9d3a1a0 = new ArrayList<>();
      Object2IntOpenHashMap<Path> local2_2_mc5063335b9d3a1a0 = new Object2IntOpenHashMap<>();

      for (DownloadCacheCleaner.PathAndTime local4_4_mc5063335b9d3a1a0 : arg0_mc5063335b9d3a1a0) {
         int local5_5_mc5063335b9d3a1a0 = local2_2_mc5063335b9d3a1a0.addTo(local4_4_mc5063335b9d3a1a0.path.getParent(), 1);
         local1_1_mc5063335b9d3a1a0.add(new DownloadCacheCleaner.PathAndPriority(local4_4_mc5063335b9d3a1a0.path, local5_5_mc5063335b9d3a1a0));
      }

      return local1_1_mc5063335b9d3a1a0;
   }

   record PathAndPriority(Path path, int removalPriority) {
      public static final Comparator<DownloadCacheCleaner.PathAndPriority> HIGHEST_PRIORITY_FIRST = Comparator.comparing(
            DownloadCacheCleaner.PathAndPriority::removalPriority
         )
         .reversed();
   }

   record PathAndTime(Path path, FileTime modifiedTime) {
      public static final Comparator<DownloadCacheCleaner.PathAndTime> NEWEST_FIRST = Comparator.comparing(DownloadCacheCleaner.PathAndTime::modifiedTime)
         .reversed();
   }
}
