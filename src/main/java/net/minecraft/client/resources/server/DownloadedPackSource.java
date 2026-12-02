package net.minecraft.client.resources.server;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.Unit;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.main.GameConfig;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.packs.DownloadQueue;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.util.HttpUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class DownloadedPackSource implements AutoCloseable {
   private static final Component SERVER_NAME = Component.translatable("resourcePack.server.name");
   private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final RepositorySource EMPTY_SOURCE = arg0_m927d6932309c50e7 -> {};
   private static final PackSelectionConfig DOWNLOADED_PACK_SELECTION = new PackSelectionConfig(true, Pack.Position.TOP, true);
   private static final PackLoadFeedback LOG_ONLY_FEEDBACK = new PackLoadFeedback() {
      @Override
      public void reportUpdate(UUID var1, PackLoadFeedback.Update var2) {
         DownloadedPackSource.LOGGER.debug("Downloaded pack {} changed state to {}", var1, var2);
      }

      @Override
      public void reportFinalResult(UUID var1, PackLoadFeedback.FinalResult var2) {
         DownloadedPackSource.LOGGER.debug("Downloaded pack {} finished with state {}", var1, var2);
      }
   };
   final Minecraft minecraft;
   private RepositorySource packSource = EMPTY_SOURCE;
   @Nullable
   private PackReloadConfig.Callbacks pendingReload;
   final ServerPackManager manager;
   private final DownloadQueue downloadQueue;
   private PackSource packType = PackSource.SERVER;
   PackLoadFeedback packFeedback = LOG_ONLY_FEEDBACK;
   private int packIdSerialNumber;

   public void onRecovery() {
      if (this.pendingReload != null) {
         this.pendingReload.onFailure(false);
         List<Pack> local1_1_m3d299b6148d909f0 = this.loadRequestedPacks(this.pendingReload.packsToLoad());
         if (local1_1_m3d299b6148d909f0 == null) {
            LOGGER.warn("Double failure in loading server packs");
            local1_1_m3d299b6148d909f0 = List.of();
         }

         this.packSource = configureSource(local1_1_m3d299b6148d909f0);
      }
   }

   public void rejectServerPacks() {
      this.manager.rejectServerPacks();
   }

   public void configureForLocalWorld() {
      this.packType = PackSource.WORLD;
      this.packFeedback = LOG_ONLY_FEEDBACK;
      this.manager.allowServerPacks();
   }

   public void pushLocalPack(UUID arg0_m0823e2a6f3eaa5ef, Path arg1_m0823e2a6f3eaa5ef) {
      this.manager.pushLocalPack(arg0_m0823e2a6f3eaa5ef, arg1_m0823e2a6f3eaa5ef);
   }

   public void pushPack(UUID arg0_mf4dc4852f2c9ca30, URL arg1_mf4dc4852f2c9ca30, @Nullable String arg2_mf4dc4852f2c9ca30) {
      HashCode local4_1_mf4dc4852f2c9ca30 = tryParseSha1Hash(arg2_mf4dc4852f2c9ca30);
      this.manager.pushPack(arg0_mf4dc4852f2c9ca30, arg1_mf4dc4852f2c9ca30, local4_1_mf4dc4852f2c9ca30);
   }

   public RepositorySource createRepositorySource() {
      return arg0_m8822a7e7d6a6caec -> this.packSource.loadPacks(arg0_m8822a7e7d6a6caec);
   }

   public void onRecoveryFailure() {
      if (this.pendingReload != null) {
         this.pendingReload.onFailure(true);
         this.pendingReload = null;
         this.packSource = EMPTY_SOURCE;
      }
   }

   private PackReloadConfig createReloadConfig() {
      return this::startReload;
   }

   public CompletableFuture<Void> waitForPackFeedback(final UUID arg0_mec84bcc89f23ea8c) {
      final CompletableFuture<Void> local2_1_mec84bcc89f23ea8c = new CompletableFuture<>();
      final PackLoadFeedback local3_2_mec84bcc89f23ea8c = this.packFeedback;
      this.packFeedback = new PackLoadFeedback() {
         @Override
         public void reportFinalResult(UUID var1, PackLoadFeedback.FinalResult var2) {
            if (arg0_mec84bcc89f23ea8c.equals(var1)) {
               DownloadedPackSource.this.packFeedback = local3_2_mec84bcc89f23ea8c;
               if (var2 == PackLoadFeedback.FinalResult.APPLIED) {
                  local2_1_mec84bcc89f23ea8c.complete(null);
               } else {
                  local2_1_mec84bcc89f23ea8c.completeExceptionally(new IllegalStateException("Failed to apply pack " + var1 + ", reason: " + var2));
               }
            }

            local3_2_mec84bcc89f23ea8c.reportFinalResult(var1, var2);
         }

         @Override
         public void reportUpdate(UUID var1, PackLoadFeedback.Update var2) {
            local3_2_mec84bcc89f23ea8c.reportUpdate(var1, var2);
         }
      };
      return local2_1_mec84bcc89f23ea8c;
   }

   private Runnable createUpdateScheduler(final Executor arg0_mef003930431264a0) {
      return new Runnable() {
         private boolean scheduledInMainExecutor;
         private boolean hasUpdates;

         private void runAllUpdates() {
            while (this.hasUpdates) {
               this.hasUpdates = false;
               DownloadedPackSource.this.manager.tick();
            }

            this.scheduledInMainExecutor = false;
         }

         @Override
         public void run() {
            this.hasUpdates = true;
            if (!this.scheduledInMainExecutor) {
               this.scheduledInMainExecutor = true;
               arg0_mef003930431264a0.execute(this::runAllUpdates);
            }
         }
      };
   }

   HttpUtil.DownloadProgressListener createDownloadNotifier(final int arg0_mcdac952002fc1721) {
      return new HttpUtil.DownloadProgressListener() {
         private final SystemToast.SystemToastId toastId = new SystemToast.SystemToastId();
         private Component title = Component.empty();
         @Nullable
         private Component message = null;
         private int count;
         private int failCount;
         private OptionalLong totalBytes = OptionalLong.empty();

         private void updateProgress(long arg0_m65653621f47d4caf) {
            if (this.totalBytes.isPresent()) {
               this.message = Component.translatable("download.pack.progress.percent", arg0_m65653621f47d4caf * 100L / this.totalBytes.getAsLong());
            } else {
               this.message = Component.translatable("download.pack.progress.bytes", Unit.humanReadable(arg0_m65653621f47d4caf));
            }

            this.updateToast();
         }

         private void updateToast() {
            DownloadedPackSource.this.minecraft
               .execute(() -> SystemToast.addOrUpdate(DownloadedPackSource.this.minecraft.getToastManager(), this.toastId, this.title, this.message));
         }

         @Override
         public void downloadStart(OptionalLong arg0_maeec274e517c9e48) {
            DownloadedPackSource.LOGGER.debug("File size = {} bytes", arg0_maeec274e517c9e48);
            this.totalBytes = arg0_maeec274e517c9e48;
            this.updateProgress(0L);
         }

         @Override
         public void requestFinished(boolean arg0_m9a9133711581e31b) {
            if (!arg0_m9a9133711581e31b) {
               DownloadedPackSource.LOGGER.info("Pack {} failed to download", this.count);
               this.failCount++;
            } else {
               DownloadedPackSource.LOGGER.debug("Download ended for pack {}", this.count);
            }

            if (this.count == arg0_mcdac952002fc1721) {
               if (this.failCount > 0) {
                  this.title = Component.translatable("download.pack.failed", this.failCount, arg0_mcdac952002fc1721);
                  this.message = null;
                  this.updateToast();
               } else {
                  SystemToast.forceHide(DownloadedPackSource.this.minecraft.getToastManager(), this.toastId);
               }
            }
         }

         @Override
         public void downloadedBytes(long arg0_m748a6502cf7ef448) {
            DownloadedPackSource.LOGGER.debug("Progress for pack {}: {} bytes", this.count, arg0_m748a6502cf7ef448);
            this.updateProgress(arg0_m748a6502cf7ef448);
         }

         @Override
         public void requestStart() {
            this.count++;
            this.title = Component.translatable("download.pack.title", this.count, arg0_mcdac952002fc1721);
            this.updateToast();
            DownloadedPackSource.LOGGER.debug("Starting pack {}/{} download", this.count, arg0_mcdac952002fc1721);
         }
      };
   }

   public void popAll() {
      this.manager.popAll();
   }

   public void configureForServerControl(Connection arg0_mab30c1722505a2cd, ServerPackManager.PackPromptStatus arg1_mab30c1722505a2cd) {
      this.packType = PackSource.SERVER;
      this.packFeedback = createPackResponseSender(arg0_mab30c1722505a2cd);
      switch (arg1_mab30c1722505a2cd) {
         case ALLOWED:
            this.manager.allowServerPacks();
            break;
         case DECLINED:
            this.manager.rejectServerPacks();
            break;
         case PENDING:
            this.manager.resetPromptStatus();
      }
   }

   private void startReload(PackReloadConfig.Callbacks arg0_m5885283387a3019b) {
      this.pendingReload = arg0_m5885283387a3019b;
      List<PackReloadConfig.IdAndPath> local2_1_m5885283387a3019b = arg0_m5885283387a3019b.packsToLoad();
      List<Pack> local3_2_m5885283387a3019b = this.loadRequestedPacks(local2_1_m5885283387a3019b);
      if (local3_2_m5885283387a3019b == null) {
         arg0_m5885283387a3019b.onFailure(false);
         List<PackReloadConfig.IdAndPath> local4_3_m5885283387a3019b = arg0_m5885283387a3019b.packsToLoad();
         local3_2_m5885283387a3019b = this.loadRequestedPacks(local4_3_m5885283387a3019b);
         if (local3_2_m5885283387a3019b == null) {
            LOGGER.warn("Double failure in loading server packs");
            local3_2_m5885283387a3019b = List.of();
         }
      }

      this.packSource = configureSource(local3_2_m5885283387a3019b);
      this.minecraft.reloadResourcePacks();
   }

   private static RepositorySource configureSource(List<Pack> arg0_m7a726bd8ae553a00) {
      return arg0_m7a726bd8ae553a00.isEmpty() ? EMPTY_SOURCE : arg0_m7a726bd8ae553a00::forEach;
   }

   public void britvaReportTo(Connection arg0_mb45c15c0f7ba9666) {
      this.packType = PackSource.SERVER;
      this.packFeedback = createPackResponseSender(arg0_mb45c15c0f7ba9666);
      this.manager.allowServerPacks();
   }

   @Override
   public void close() throws IOException {
      this.downloadQueue.close();
   }

   public void onReloadSuccess() {
      if (this.pendingReload != null) {
         this.pendingReload.onSuccess();
         this.pendingReload = null;
      }
   }

   @Nullable
   private static HashCode tryParseSha1Hash(@Nullable String arg0_mab8af593e724b795) {
      return arg0_mab8af593e724b795 != null && SHA1.matcher(arg0_mab8af593e724b795).matches()
         ? HashCode.fromString(arg0_mab8af593e724b795.toLowerCase(Locale.ROOT))
         : null;
   }

   public void allowServerPacks() {
      this.manager.allowServerPacks();
   }

   private static PackLoadFeedback createPackResponseSender(final Connection arg0_ma9ace515e6fedbb4) {
      return new PackLoadFeedback() {
         @Override
         public void reportUpdate(UUID var1, PackLoadFeedback.Update var2) {
            DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", var1, var2);

            ServerboundResourcePackPacket.Action var3 = switch (var2) {
               case ACCEPTED -> ServerboundResourcePackPacket.Action.ACCEPTED;
               case DOWNLOADED -> ServerboundResourcePackPacket.Action.DOWNLOADED;
            };
            arg0_ma9ace515e6fedbb4.send(new ServerboundResourcePackPacket(var1, var3));
         }

         @Override
         public void reportFinalResult(UUID var1, PackLoadFeedback.FinalResult var2) {
            DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", var1, var2);

            ServerboundResourcePackPacket.Action var3 = switch (var2) {
               case APPLIED -> ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED;
               case DOWNLOAD_FAILED -> ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD;
               case DECLINED -> ServerboundResourcePackPacket.Action.DECLINED;
               case DISCARDED -> ServerboundResourcePackPacket.Action.DISCARDED;
               case ACTIVATION_FAILED -> ServerboundResourcePackPacket.Action.FAILED_RELOAD;
            };
            arg0_ma9ace515e6fedbb4.send(new ServerboundResourcePackPacket(var1, var3));
         }
      };
   }

   public void cleanupAfterDisconnect() {
      this.manager.popAll();
      this.packFeedback = LOG_ONLY_FEEDBACK;
      this.manager.resetPromptStatus();
   }

   public void popPack(UUID arg0_m5270fdf0fd44b23d) {
      this.manager.popPack(arg0_m5270fdf0fd44b23d);
   }

   public DownloadedPackSource(Minecraft arg0_m16d7ce4ad4e323e9, Path arg1_m16d7ce4ad4e323e9, GameConfig.UserData arg2_m16d7ce4ad4e323e9) {
      this.minecraft = arg0_m16d7ce4ad4e323e9;

      try {
         this.downloadQueue = new DownloadQueue(arg1_m16d7ce4ad4e323e9);
      } catch (IOException local4_4_m16d7ce4ad4e323e9) {
         throw new UncheckedIOException("Failed to open download queue in directory " + arg1_m16d7ce4ad4e323e9, local4_4_m16d7ce4ad4e323e9);
      }

      Executor local4_6_m16d7ce4ad4e323e9 = arg0_m16d7ce4ad4e323e9::schedule;
      this.manager = new ServerPackManager(
         this.createDownloader(this.downloadQueue, local4_6_m16d7ce4ad4e323e9, arg2_m16d7ce4ad4e323e9.user, arg2_m16d7ce4ad4e323e9.proxy),
         new PackLoadFeedback() {
            @Override
            public void reportFinalResult(UUID var1, PackLoadFeedback.FinalResult var2) {
               DownloadedPackSource.this.packFeedback.reportFinalResult(var1, var2);
            }

            @Override
            public void reportUpdate(UUID var1, PackLoadFeedback.Update var2) {
               DownloadedPackSource.this.packFeedback.reportUpdate(var1, var2);
            }
         },
         this.createReloadConfig(),
         this.createUpdateScheduler(local4_6_m16d7ce4ad4e323e9),
         ServerPackManager.PackPromptStatus.PENDING
      );
   }

   private PackDownloader createDownloader(
      final DownloadQueue arg0_mf0b850411cea3c34, final Executor arg1_mf0b850411cea3c34, final User arg2_mf0b850411cea3c34, final Proxy arg3_mf0b850411cea3c34
   ) {
      return new PackDownloader() {
         private static final int MAX_PACK_SIZE_BYTES = 262144000;
         private static final HashFunction CACHE_HASHING_FUNCTION = Hashing.sha1();

         @Override
         public void download(Map<UUID, DownloadQueue.DownloadRequest> var1, Consumer<DownloadQueue.BatchResult> var2) {
            arg0_mf0b850411cea3c34.downloadBatch(
                  new DownloadQueue.BatchConfig(
                     CACHE_HASHING_FUNCTION,
                     262144000,
                     this.createDownloadHeaders(),
                     arg3_mf0b850411cea3c34,
                     DownloadedPackSource.this.createDownloadNotifier(var1.size())
                  ),
                  var1
               )
               .thenAcceptAsync(var2, arg1_mf0b850411cea3c34);
         }

         private Map<String, String> createDownloadHeaders() {
            WorldVersion var1 = SharedConstants.getCurrentVersion();
            return Map.of(
               "X-Minecraft-Username",
               arg2_mf0b850411cea3c34.getName(),
               "X-Minecraft-UUID",
               UndashedUuid.toString(arg2_mf0b850411cea3c34.getProfileId()),
               "X-Minecraft-Version",
               var1.getName(),
               "X-Minecraft-Version-ID",
               var1.getId(),
               "X-Minecraft-Pack-Format",
               String.valueOf(var1.getPackVersion(PackType.CLIENT_RESOURCES)),
               "User-Agent",
               "Minecraft Java/" + var1.getName()
            );
         }
      };
   }

   @Nullable
   private List<Pack> loadRequestedPacks(List<PackReloadConfig.IdAndPath> arg0_m6333bd73468a2804) {
      List<Pack> local2_1_m6333bd73468a2804 = new ArrayList<>(arg0_m6333bd73468a2804.size());

      for (PackReloadConfig.IdAndPath local4_3_m6333bd73468a2804 : Lists.reverse(arg0_m6333bd73468a2804)) {
         String local5_4_m6333bd73468a2804 = String.format(Locale.ROOT, "server/%08X/%s", this.packIdSerialNumber++, local4_3_m6333bd73468a2804.id());
         Path local6_5_m6333bd73468a2804 = local4_3_m6333bd73468a2804.path();
         PackLocationInfo local7_6_m6333bd73468a2804 = new PackLocationInfo(local5_4_m6333bd73468a2804, SERVER_NAME, this.packType, Optional.empty());
         Pack.ResourcesSupplier local8_7_m6333bd73468a2804 = new FilePackResources.FileResourcesSupplier(local6_5_m6333bd73468a2804);
         int local9_8_m6333bd73468a2804 = SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES);
         Pack.Metadata local10_9_m6333bd73468a2804 = Pack.readPackMetadata(local7_6_m6333bd73468a2804, local8_7_m6333bd73468a2804, local9_8_m6333bd73468a2804);
         if (local10_9_m6333bd73468a2804 == null) {
            LOGGER.warn("Invalid pack metadata in {}, ignoring all", local6_5_m6333bd73468a2804);
            return null;
         }

         local2_1_m6333bd73468a2804.add(
            new Pack(local7_6_m6333bd73468a2804, local8_7_m6333bd73468a2804, local10_9_m6333bd73468a2804, DOWNLOADED_PACK_SELECTION)
         );
      }

      return local2_1_m6333bd73468a2804;
   }
}
