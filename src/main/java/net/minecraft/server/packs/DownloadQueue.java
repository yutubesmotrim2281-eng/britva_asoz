package net.minecraft.server.packs;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.eventlog.JsonEventLog;
import net.minecraft.util.thread.ConsecutiveExecutor;
import org.slf4j.Logger;

public class DownloadQueue implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_KEPT_PACKS = 20;
   private final Path cacheDir;
   private final JsonEventLog<DownloadQueue.LogEntry> eventLog;
   private final ConsecutiveExecutor tasks = new ConsecutiveExecutor(Util.nonCriticalIoPool(), "download-queue");

   @Override
   public void close() throws IOException {
      this.tasks.close();
      this.eventLog.close();
   }

   public CompletableFuture<DownloadQueue.BatchResult> downloadBatch(
      DownloadQueue.BatchConfig arg0_m86c04d31f8a360d3, Map<UUID, DownloadQueue.DownloadRequest> arg1_m86c04d31f8a360d3
   ) {
      return CompletableFuture.supplyAsync(() -> this.runDownload(arg0_m86c04d31f8a360d3, arg1_m86c04d31f8a360d3), this.tasks::schedule);
   }

   private DownloadQueue.BatchResult runDownload(
      DownloadQueue.BatchConfig arg0_mb9e5cb6e9bb3e765, Map<UUID, DownloadQueue.DownloadRequest> arg1_mb9e5cb6e9bb3e765
   ) {
      DownloadQueue.BatchResult local3_1_mb9e5cb6e9bb3e765 = new DownloadQueue.BatchResult();
      arg1_mb9e5cb6e9bb3e765.forEach(
         (arg2_m748d3f8fd2d3f4c9, arg3_m748d3f8fd2d3f4c9) -> {
            Path local5_1_m748d3f8fd2d3f4c9 = this.cacheDir.resolve(arg2_m748d3f8fd2d3f4c9.toString());
            Path local6_2_m748d3f8fd2d3f4c9 = null;

            try {
               local6_2_m748d3f8fd2d3f4c9 = HttpUtil.downloadFile(
                  local5_1_m748d3f8fd2d3f4c9,
                  arg3_m748d3f8fd2d3f4c9.url,
                  arg0_mb9e5cb6e9bb3e765.headers,
                  arg0_mb9e5cb6e9bb3e765.hashFunction,
                  arg3_m748d3f8fd2d3f4c9.hash,
                  arg0_mb9e5cb6e9bb3e765.maxSize,
                  arg0_mb9e5cb6e9bb3e765.proxy,
                  arg0_mb9e5cb6e9bb3e765.listener
               );
               local3_1_mb9e5cb6e9bb3e765.downloaded.put(arg2_m748d3f8fd2d3f4c9, local6_2_m748d3f8fd2d3f4c9);
            } catch (Exception local7_5_m748d3f8fd2d3f4c9) {
               LOGGER.error("Failed to download {}", arg3_m748d3f8fd2d3f4c9.url, local7_5_m748d3f8fd2d3f4c9);
               local3_1_mb9e5cb6e9bb3e765.failed.add(arg2_m748d3f8fd2d3f4c9);
            }

            try {
               this.eventLog
                  .write(
                     new DownloadQueue.LogEntry(
                        arg2_m748d3f8fd2d3f4c9,
                        arg3_m748d3f8fd2d3f4c9.url.toString(),
                        Instant.now(),
                        Optional.ofNullable(arg3_m748d3f8fd2d3f4c9.hash).map(HashCode::toString),
                        local6_2_m748d3f8fd2d3f4c9 != null ? this.getFileInfo(local6_2_m748d3f8fd2d3f4c9) : Either.left("download_failed")
                     )
                  );
            } catch (Exception local7_12_m748d3f8fd2d3f4c9) {
               LOGGER.error("Failed to log download of {}", arg3_m748d3f8fd2d3f4c9.url, local7_12_m748d3f8fd2d3f4c9);
            }
         }
      );
      return local3_1_mb9e5cb6e9bb3e765;
   }

   private Either<String, DownloadQueue.FileInfoEntry> getFileInfo(Path arg0_m409c1ff21a9b082d) {
      try {
         long local2_1_m409c1ff21a9b082d = Files.size(arg0_m409c1ff21a9b082d);
         Path local4_2_m409c1ff21a9b082d = this.cacheDir.relativize(arg0_m409c1ff21a9b082d);
         return Either.right(new DownloadQueue.FileInfoEntry(local4_2_m409c1ff21a9b082d.toString(), local2_1_m409c1ff21a9b082d));
      } catch (IOException local2_5_m409c1ff21a9b082d) {
         LOGGER.error("Failed to get file size of {}", arg0_m409c1ff21a9b082d, local2_5_m409c1ff21a9b082d);
         return Either.left("no_access");
      }
   }

   public DownloadQueue(Path arg0_mda7bb2a4e622967a) throws IOException {
      this.cacheDir = arg0_mda7bb2a4e622967a;
      FileUtil.createDirectoriesSafe(arg0_mda7bb2a4e622967a);
      this.eventLog = JsonEventLog.open(DownloadQueue.LogEntry.CODEC, arg0_mda7bb2a4e622967a.resolve("log.json"));
      DownloadCacheCleaner.vacuumCacheDir(arg0_mda7bb2a4e622967a, 20);
   }

   public record BatchConfig(HashFunction hashFunction, int maxSize, Map<String, String> headers, Proxy proxy, HttpUtil.DownloadProgressListener listener) {
   }

   public record BatchResult(Map<UUID, Path> downloaded, Set<UUID> failed) {
      public BatchResult() {
         this(new HashMap<>(), new HashSet<>());
      }
   }

   public record DownloadRequest(URL url, @Nullable HashCode hash) {
   }

   record FileInfoEntry(String name, long size) {
      public static final Codec<DownloadQueue.FileInfoEntry> CODEC = RecordCodecBuilder.create(
         arg0_mfa9a2f02214b3475 -> arg0_mfa9a2f02214b3475.group(
               Codec.STRING.fieldOf("name").forGetter(DownloadQueue.FileInfoEntry::name),
               Codec.LONG.fieldOf("size").forGetter(DownloadQueue.FileInfoEntry::size)
            )
            .apply(arg0_mfa9a2f02214b3475, DownloadQueue.FileInfoEntry::new)
      );
   }

   record LogEntry(UUID id, String url, Instant time, Optional<String> hash, Either<String, DownloadQueue.FileInfoEntry> errorOrFileInfo) {
      public static final Codec<DownloadQueue.LogEntry> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(DownloadQueue.LogEntry::id),
               Codec.STRING.fieldOf("url").forGetter(DownloadQueue.LogEntry::url),
               ExtraCodecs.INSTANT_ISO8601.fieldOf("time").forGetter(DownloadQueue.LogEntry::time),
               Codec.STRING.optionalFieldOf("hash").forGetter(DownloadQueue.LogEntry::hash),
               Codec.mapEither(Codec.STRING.fieldOf("error"), DownloadQueue.FileInfoEntry.CODEC.fieldOf("file"))
                  .forGetter(DownloadQueue.LogEntry::errorOrFileInfo)
            )
            .apply(var0, DownloadQueue.LogEntry::new)
      );
   }
}
