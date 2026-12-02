package net.minecraft.client.resources.server;

import com.google.common.hash.HashCode;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.packs.DownloadQueue;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ServerPackManager {
   private final PackDownloader downloader;
   final PackLoadFeedback packLoadFeedback;
   private final PackReloadConfig reloadConfig;
   private final Runnable updateRequest;
   private ServerPackManager.PackPromptStatus packPromptStatus;
   final List<ServerPackManager.ServerPackData> packs = new ArrayList<>();

   void registerForUpdate() {
      this.updateRequest.run();
   }

   private void cleanupRemovedPacks() {
      this.packs.removeIf(arg0_mdf3b39773371b7a1 -> {
         if (arg0_mdf3b39773371b7a1.activationStatus != ServerPackManager.ActivationStatus.INACTIVE) {
            return false;
         }

         if (arg0_mdf3b39773371b7a1.removalReason != null) {
            PackLoadFeedback.FinalResult local2_2_mdf3b39773371b7a1 = arg0_mdf3b39773371b7a1.removalReason.serverResponse;
            if (local2_2_mdf3b39773371b7a1 != null) {
               this.packLoadFeedback.reportFinalResult(arg0_mdf3b39773371b7a1.id, local2_2_mdf3b39773371b7a1);
            }

            return true;
         } else {
            return false;
         }
      });
   }

   public ServerPackManager(
      PackDownloader arg0_m58f3db022c94a178,
      PackLoadFeedback arg1_m58f3db022c94a178,
      PackReloadConfig arg2_m58f3db022c94a178,
      Runnable arg3_m58f3db022c94a178,
      ServerPackManager.PackPromptStatus arg4_m58f3db022c94a178
   ) {
      this.downloader = arg0_m58f3db022c94a178;
      this.packLoadFeedback = arg1_m58f3db022c94a178;
      this.reloadConfig = arg2_m58f3db022c94a178;
      this.updateRequest = arg3_m58f3db022c94a178;
      this.packPromptStatus = arg4_m58f3db022c94a178;
   }

   private void triggerReloadIfNeeded() {
      boolean local1_1_mf98878918d51066a = false;
      final List<ServerPackManager.ServerPackData> local2_2_mf98878918d51066a = new ArrayList<>();
      final List<ServerPackManager.ServerPackData> local3_3_mf98878918d51066a = new ArrayList<>();

      for (ServerPackManager.ServerPackData local5_5_mf98878918d51066a : this.packs) {
         if (local5_5_mf98878918d51066a.activationStatus == ServerPackManager.ActivationStatus.PENDING) {
            return;
         }

         boolean local6_9_mf98878918d51066a = local5_5_mf98878918d51066a.promptAccepted
            && local5_5_mf98878918d51066a.downloadStatus == ServerPackManager.PackDownloadStatus.DONE
            && !local5_5_mf98878918d51066a.isRemoved();
         if (local6_9_mf98878918d51066a && local5_5_mf98878918d51066a.activationStatus == ServerPackManager.ActivationStatus.INACTIVE) {
            local2_2_mf98878918d51066a.add(local5_5_mf98878918d51066a);
            local1_1_mf98878918d51066a = true;
         }

         if (local5_5_mf98878918d51066a.activationStatus == ServerPackManager.ActivationStatus.ACTIVE) {
            if (!local6_9_mf98878918d51066a) {
               local1_1_mf98878918d51066a = true;
               local3_3_mf98878918d51066a.add(local5_5_mf98878918d51066a);
            } else {
               local2_2_mf98878918d51066a.add(local5_5_mf98878918d51066a);
            }
         }
      }

      if (local1_1_mf98878918d51066a) {
         for (ServerPackManager.ServerPackData local5_15_mf98878918d51066a : local2_2_mf98878918d51066a) {
            if (local5_15_mf98878918d51066a.activationStatus != ServerPackManager.ActivationStatus.ACTIVE) {
               local5_15_mf98878918d51066a.activationStatus = ServerPackManager.ActivationStatus.PENDING;
            }
         }

         for (ServerPackManager.ServerPackData local5_19_mf98878918d51066a : local3_3_mf98878918d51066a) {
            local5_19_mf98878918d51066a.activationStatus = ServerPackManager.ActivationStatus.PENDING;
         }

         this.reloadConfig
            .scheduleReload(
               new PackReloadConfig.Callbacks() {
                  @Override
                  public void onSuccess() {
                     for (ServerPackManager.ServerPackData local2_2_m59c8c8c5c1cabeab : local2_2_mf98878918d51066a) {
                        local2_2_m59c8c8c5c1cabeab.activationStatus = ServerPackManager.ActivationStatus.ACTIVE;
                        if (local2_2_m59c8c8c5c1cabeab.removalReason == null) {
                           ServerPackManager.this.packLoadFeedback.reportFinalResult(local2_2_m59c8c8c5c1cabeab.id, PackLoadFeedback.FinalResult.APPLIED);
                        }
                     }

                     for (ServerPackManager.ServerPackData local2_6_m59c8c8c5c1cabeab : local3_3_mf98878918d51066a) {
                        local2_6_m59c8c8c5c1cabeab.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
                     }

                     ServerPackManager.this.registerForUpdate();
                  }

                  @Override
                  public List<PackReloadConfig.IdAndPath> packsToLoad() {
                     return local2_2_mf98878918d51066a.stream()
                        .map(arg0_m656c90259f57ae33 -> new PackReloadConfig.IdAndPath(arg0_m656c90259f57ae33.id, arg0_m656c90259f57ae33.path))
                        .toList();
                  }

                  @Override
                  public void onFailure(boolean arg0_m17473686ff78dc7c) {
                     if (!arg0_m17473686ff78dc7c) {
                        local2_2_mf98878918d51066a.clear();

                        for (ServerPackManager.ServerPackData local3_2_m17473686ff78dc7c : ServerPackManager.this.packs) {
                           switch (local3_2_m17473686ff78dc7c.activationStatus) {
                              case INACTIVE:
                                 local3_2_m17473686ff78dc7c.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DISCARDED);
                                 break;
                              case PENDING:
                                 local3_2_m17473686ff78dc7c.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
                                 local3_2_m17473686ff78dc7c.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.ACTIVATION_FAILED);
                                 break;
                              case ACTIVE:
                                 local2_2_mf98878918d51066a.add(local3_2_m17473686ff78dc7c);
                           }
                        }

                        ServerPackManager.this.registerForUpdate();
                     } else {
                        for (ServerPackManager.ServerPackData local3_10_m17473686ff78dc7c : ServerPackManager.this.packs) {
                           if (local3_10_m17473686ff78dc7c.activationStatus == ServerPackManager.ActivationStatus.PENDING) {
                              local3_10_m17473686ff78dc7c.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
                           }
                        }
                     }
                  }
               }
            );
      }
   }

   public void popPack(UUID arg0_mcd1ba59d9d2fcf62) {
      ServerPackManager.ServerPackData local2_1_mcd1ba59d9d2fcf62 = this.findPackInfo(arg0_mcd1ba59d9d2fcf62);
      if (local2_1_mcd1ba59d9d2fcf62 != null) {
         local2_1_mcd1ba59d9d2fcf62.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REMOVED);
         this.registerForUpdate();
      }
   }

   private void acceptPack(ServerPackManager.ServerPackData arg0_m785f30a24f0471d9) {
      this.packLoadFeedback.reportUpdate(arg0_m785f30a24f0471d9.id, PackLoadFeedback.Update.ACCEPTED);
      arg0_m785f30a24f0471d9.promptAccepted = true;
   }

   public void rejectServerPacks() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.DECLINED;

      for (ServerPackManager.ServerPackData local2_2_mfa62335097fa22fc : this.packs) {
         if (!local2_2_mfa62335097fa22fc.promptAccepted) {
            local2_2_mfa62335097fa22fc.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DECLINED);
         }
      }

      this.registerForUpdate();
   }

   public void pushLocalPack(UUID arg0_m71271b21259b1bd0, Path arg1_m71271b21259b1bd0) {
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.DECLINED) {
         this.packLoadFeedback.reportFinalResult(arg0_m71271b21259b1bd0, PackLoadFeedback.FinalResult.DECLINED);
      } else {
         URL local3_2_m71271b21259b1bd0;
         try {
            local3_2_m71271b21259b1bd0 = arg1_m71271b21259b1bd0.toUri().toURL();
         } catch (MalformedURLException local4_4_m71271b21259b1bd0) {
            throw new IllegalStateException("Can't convert path to URL " + arg1_m71271b21259b1bd0, local4_4_m71271b21259b1bd0);
         }

         ServerPackManager.ServerPackData local4_6_m71271b21259b1bd0 = new ServerPackManager.ServerPackData(
            arg0_m71271b21259b1bd0, local3_2_m71271b21259b1bd0, null
         );
         local4_6_m71271b21259b1bd0.downloadStatus = ServerPackManager.PackDownloadStatus.DONE;
         local4_6_m71271b21259b1bd0.path = arg1_m71271b21259b1bd0;
         this.pushNewPack(arg0_m71271b21259b1bd0, local4_6_m71271b21259b1bd0);
      }
   }

   private boolean updateDownloads() {
      List<ServerPackManager.ServerPackData> local1_1_mcd5e4f2b68ef7ef0 = new ArrayList<>();
      boolean local2_2_mcd5e4f2b68ef7ef0 = false;

      for (ServerPackManager.ServerPackData local4_4_mcd5e4f2b68ef7ef0 : this.packs) {
         if (!local4_4_mcd5e4f2b68ef7ef0.isRemoved() && local4_4_mcd5e4f2b68ef7ef0.promptAccepted) {
            if (local4_4_mcd5e4f2b68ef7ef0.downloadStatus != ServerPackManager.PackDownloadStatus.DONE) {
               local2_2_mcd5e4f2b68ef7ef0 = true;
            }

            if (local4_4_mcd5e4f2b68ef7ef0.downloadStatus == ServerPackManager.PackDownloadStatus.REQUESTED) {
               local4_4_mcd5e4f2b68ef7ef0.downloadStatus = ServerPackManager.PackDownloadStatus.PENDING;
               local1_1_mcd5e4f2b68ef7ef0.add(local4_4_mcd5e4f2b68ef7ef0);
            }
         }
      }

      if (!local1_1_mcd5e4f2b68ef7ef0.isEmpty()) {
         Map<UUID, DownloadQueue.DownloadRequest> local3_8_mcd5e4f2b68ef7ef0 = new HashMap<>();

         for (ServerPackManager.ServerPackData local5_10_mcd5e4f2b68ef7ef0 : local1_1_mcd5e4f2b68ef7ef0) {
            local3_8_mcd5e4f2b68ef7ef0.put(
               local5_10_mcd5e4f2b68ef7ef0.id, new DownloadQueue.DownloadRequest(local5_10_mcd5e4f2b68ef7ef0.url, local5_10_mcd5e4f2b68ef7ef0.hash)
            );
         }

         this.downloader.download(local3_8_mcd5e4f2b68ef7ef0, arg1_me94bb49d98f1f26d -> this.onDownload(local1_1_mcd5e4f2b68ef7ef0, arg1_me94bb49d98f1f26d));
      }

      return local2_2_mcd5e4f2b68ef7ef0;
   }

   public void resetPromptStatus() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.PENDING;
   }

   public void tick() {
      boolean local1_1_m0d1492754816a554 = this.updateDownloads();
      if (!local1_1_m0d1492754816a554) {
         this.triggerReloadIfNeeded();
      }

      this.cleanupRemovedPacks();
   }

   @Nullable
   private ServerPackManager.ServerPackData findPackInfo(UUID arg0_m32a5d7d474c778ff) {
      for (ServerPackManager.ServerPackData local3_2_m32a5d7d474c778ff : this.packs) {
         if (!local3_2_m32a5d7d474c778ff.isRemoved() && local3_2_m32a5d7d474c778ff.id.equals(arg0_m32a5d7d474c778ff)) {
            return local3_2_m32a5d7d474c778ff;
         }
      }

      return null;
   }

   public void pushPack(UUID arg0_me3e17dbfd7170869, URL arg1_me3e17dbfd7170869, @Nullable HashCode arg2_me3e17dbfd7170869) {
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.DECLINED) {
         this.packLoadFeedback.reportFinalResult(arg0_me3e17dbfd7170869, PackLoadFeedback.FinalResult.DECLINED);
      } else {
         this.pushNewPack(arg0_me3e17dbfd7170869, new ServerPackManager.ServerPackData(arg0_me3e17dbfd7170869, arg1_me3e17dbfd7170869, arg2_me3e17dbfd7170869));
      }
   }

   private void onDownload(Collection<ServerPackManager.ServerPackData> arg0_mf871fa46ce8fb285, DownloadQueue.BatchResult arg1_mf871fa46ce8fb285) {
      if (!arg1_mf871fa46ce8fb285.failed().isEmpty()) {
         for (ServerPackManager.ServerPackData local4_2_mf871fa46ce8fb285 : this.packs) {
            if (local4_2_mf871fa46ce8fb285.activationStatus != ServerPackManager.ActivationStatus.ACTIVE) {
               if (arg1_mf871fa46ce8fb285.failed().contains(local4_2_mf871fa46ce8fb285.id)) {
                  local4_2_mf871fa46ce8fb285.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DOWNLOAD_FAILED);
               } else {
                  local4_2_mf871fa46ce8fb285.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DISCARDED);
               }
            }
         }
      }

      for (ServerPackManager.ServerPackData local4_7_mf871fa46ce8fb285 : arg0_mf871fa46ce8fb285) {
         Path local5_8_mf871fa46ce8fb285 = arg1_mf871fa46ce8fb285.downloaded().get(local4_7_mf871fa46ce8fb285.id);
         if (local5_8_mf871fa46ce8fb285 != null) {
            local4_7_mf871fa46ce8fb285.downloadStatus = ServerPackManager.PackDownloadStatus.DONE;
            local4_7_mf871fa46ce8fb285.path = local5_8_mf871fa46ce8fb285;
            if (!local4_7_mf871fa46ce8fb285.isRemoved()) {
               this.packLoadFeedback.reportUpdate(local4_7_mf871fa46ce8fb285.id, PackLoadFeedback.Update.DOWNLOADED);
            }
         }
      }

      this.registerForUpdate();
   }

   private void pushNewPack(UUID arg0_m292271ec30b3f6a1, ServerPackManager.ServerPackData arg1_m292271ec30b3f6a1) {
      this.markExistingPacksAsRemoved(arg0_m292271ec30b3f6a1);
      this.packs.add(arg1_m292271ec30b3f6a1);
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.ALLOWED) {
         this.acceptPack(arg1_m292271ec30b3f6a1);
      }

      this.registerForUpdate();
   }

   public void popAll() {
      for (ServerPackManager.ServerPackData local2_2_m39ae8ce89b216496 : this.packs) {
         local2_2_m39ae8ce89b216496.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REMOVED);
      }

      this.registerForUpdate();
   }

   public void allowServerPacks() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.ALLOWED;

      for (ServerPackManager.ServerPackData local2_2_m1e4b4786d647a468 : this.packs) {
         if (!local2_2_m1e4b4786d647a468.promptAccepted && !local2_2_m1e4b4786d647a468.isRemoved()) {
            this.acceptPack(local2_2_m1e4b4786d647a468);
         }
      }

      this.registerForUpdate();
   }

   private void markExistingPacksAsRemoved(UUID arg0_mb22fa426c6a1c442) {
      for (ServerPackManager.ServerPackData local3_2_mb22fa426c6a1c442 : this.packs) {
         if (local3_2_mb22fa426c6a1c442.id.equals(arg0_mb22fa426c6a1c442)) {
            local3_2_mb22fa426c6a1c442.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REPLACED);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum ActivationStatus {
      INACTIVE,
      PENDING,
      ACTIVE;
   }

   @OnlyIn(Dist.CLIENT)
   enum PackDownloadStatus {
      REQUESTED,
      PENDING,
      DONE;
   }

   @OnlyIn(Dist.CLIENT)
   public enum PackPromptStatus {
      PENDING,
      ALLOWED,
      DECLINED;
   }

   @OnlyIn(Dist.CLIENT)
   enum RemovalReason {
      DOWNLOAD_FAILED(PackLoadFeedback.FinalResult.DOWNLOAD_FAILED),
      ACTIVATION_FAILED(PackLoadFeedback.FinalResult.ACTIVATION_FAILED),
      DECLINED(PackLoadFeedback.FinalResult.DECLINED),
      DISCARDED(PackLoadFeedback.FinalResult.DISCARDED),
      SERVER_REMOVED(null),
      SERVER_REPLACED(null);

      @Nullable
      final PackLoadFeedback.FinalResult serverResponse;

      RemovalReason(@Nullable PackLoadFeedback.FinalResult var3) {
         this.serverResponse = var3;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class ServerPackData {
      final UUID id;
      final URL url;
      @Nullable
      final HashCode hash;
      @Nullable
      Path path;
      @Nullable
      ServerPackManager.RemovalReason removalReason;
      ServerPackManager.PackDownloadStatus downloadStatus = ServerPackManager.PackDownloadStatus.REQUESTED;
      ServerPackManager.ActivationStatus activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
      boolean promptAccepted;

      public void setRemovalReasonIfNotSet(ServerPackManager.RemovalReason var1) {
         if (this.removalReason == null) {
            this.removalReason = var1;
         }
      }

      public boolean isRemoved() {
         return this.removalReason != null;
      }

      ServerPackData(UUID var1, URL var2, @Nullable HashCode var3) {
         this.id = var1;
         this.url = var2;
         this.hash = var3;
      }
   }
}
