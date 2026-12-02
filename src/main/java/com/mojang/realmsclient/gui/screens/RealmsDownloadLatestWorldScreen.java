package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.Unit;
import com.mojang.realmsclient.client.FileDownload;
import com.mojang.realmsclient.dto.WorldDownload;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsDownloadLatestWorldScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ReentrantLock DOWNLOAD_LOCK = new ReentrantLock();
   private static final int BAR_WIDTH = 200;
   private static final int BAR_TOP = 80;
   private static final int BAR_BOTTOM = 95;
   private static final int BAR_BORDER = 1;
   private final Screen lastScreen;
   private final WorldDownload worldDownload;
   private final Component downloadTitle;
   private final RateLimiter narrationRateLimiter;
   private Button cancelButton;
   private final String worldName;
   private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;
   @Nullable
   private volatile Component errorMessage;
   private volatile Component status = Component.translatable("mco.download.preparing");
   @Nullable
   private volatile String progress;
   private volatile boolean cancelled;
   private volatile boolean showDots = true;
   private volatile boolean finished;
   private volatile boolean extracting;
   @Nullable
   private Long previousWrittenBytes;
   @Nullable
   private Long previousTimeSnapshot;
   private long bytesPersSecond;
   private int animTick;
   private static final String[] DOTS = new String[]{"", ".", ". .", ". . ."};
   private int dotIndex;
   private boolean checked;
   private final BooleanConsumer callback;

   @Override
   public void onClose() {
      this.cancelled = true;
      if (this.finished && this.callback != null && this.errorMessage == null) {
         this.callback.accept(true);
      }

      this.minecraft.setScreen(this.lastScreen);
   }

   private void downloadCancelled() {
      this.status = Component.translatable("mco.download.cancelled");
   }

   private void checkDownloadSize() {
      if (!this.finished && !this.checked) {
         this.checked = true;
         if (this.getContentLength(this.worldDownload.downloadLink) >= 5368709120L) {
            Component local1_1_m81514a228184df5e = Component.translatable("mco.download.confirmation.oversized", Unit.humanReadable(5368709120L));
            this.minecraft.setScreen(RealmsPopups.warningAcknowledgePopupScreen(this, local1_1_m81514a228184df5e, arg0_mb134031a4cd7010a -> {
               this.minecraft.setScreen(this);
               this.downloadSave();
            }));
         } else {
            this.downloadSave();
         }
      }
   }

   private void drawDots(GuiGraphics arg0_m3edd0651b702074b) {
      int local2_1_m3edd0651b702074b = this.font.width(this.status);
      if (this.animTick != 0 && this.animTick % 10 == 0) {
         this.dotIndex++;
      }

      arg0_m3edd0651b702074b.drawString(this.font, DOTS[this.dotIndex % DOTS.length], this.width / 2 + local2_1_m3edd0651b702074b / 2 + 5, 50, -1);
   }

   private void drawDownloadSpeed(GuiGraphics arg0_m3c08ef325b1db913) {
      if (this.animTick % 20 == 0) {
         if (this.previousWrittenBytes != null) {
            long local2_1_m3c08ef325b1db913 = Util.getMillis() - this.previousTimeSnapshot;
            if (local2_1_m3c08ef325b1db913 == 0L) {
               local2_1_m3c08ef325b1db913 = 1L;
            }

            this.bytesPersSecond = 1000L * (this.downloadStatus.bytesWritten - this.previousWrittenBytes) / local2_1_m3c08ef325b1db913;
            this.drawDownloadSpeed0(arg0_m3c08ef325b1db913, this.bytesPersSecond);
         }

         this.previousWrittenBytes = this.downloadStatus.bytesWritten;
         this.previousTimeSnapshot = Util.getMillis();
      } else {
         this.drawDownloadSpeed0(arg0_m3c08ef325b1db913, this.bytesPersSecond);
      }
   }

   private void downloadSave() {
      new Thread(() -> {
         try {
            try {
               if (!DOWNLOAD_LOCK.tryLock(1L, TimeUnit.SECONDS)) {
                  this.status = Component.translatable("mco.download.failed");
                  return;
               }

               if (this.cancelled) {
                  this.downloadCancelled();
                  return;
               }

               this.status = Component.translatable("mco.download.downloading", this.worldName);
               FileDownload local1_7_m39611786511eca80 = new FileDownload();
               local1_7_m39611786511eca80.contentLength(this.worldDownload.downloadLink);
               local1_7_m39611786511eca80.download(this.worldDownload, this.worldName, this.downloadStatus, this.minecraft.getLevelSource());

               while (!local1_7_m39611786511eca80.isFinished()) {
                  if (local1_7_m39611786511eca80.isError()) {
                     local1_7_m39611786511eca80.cancel();
                     this.errorMessage = Component.translatable("mco.download.failed");
                     this.cancelButton.setMessage(CommonComponents.GUI_DONE);
                     return;
                  }

                  if (local1_7_m39611786511eca80.isExtracting()) {
                     if (!this.extracting) {
                        this.status = Component.translatable("mco.download.extracting");
                     }

                     this.extracting = true;
                  }

                  if (this.cancelled) {
                     local1_7_m39611786511eca80.cancel();
                     this.downloadCancelled();
                     return;
                  }

                  try {
                     Thread.sleep(500L);
                  } catch (InterruptedException local2_19_m39611786511eca80) {
                     LOGGER.error("Failed to check Realms backup download status");
                  }
               }

               this.finished = true;
               this.status = Component.translatable("mco.download.done");
               this.cancelButton.setMessage(CommonComponents.GUI_DONE);
               return;
            } catch (InterruptedException local1_25_m39611786511eca80) {
               LOGGER.error("Could not acquire upload lock");
            } catch (Exception local1_28_m39611786511eca80) {
               this.errorMessage = Component.translatable("mco.download.failed");
               LOGGER.info("Exception while downloading world", local1_28_m39611786511eca80);
            }
         } finally {
            if (!DOWNLOAD_LOCK.isHeldByCurrentThread()) {
               return;
            }

            DOWNLOAD_LOCK.unlock();
            this.showDots = false;
            this.finished = true;
         }
      }).start();
   }

   private Component createProgressNarrationMessage() {
      List<Component> local1_1_mf9424521340f3467 = Lists.newArrayList();
      local1_1_mf9424521340f3467.add(this.downloadTitle);
      local1_1_mf9424521340f3467.add(this.status);
      if (this.progress != null) {
         local1_1_mf9424521340f3467.add(Component.translatable("mco.download.percent", this.progress));
         local1_1_mf9424521340f3467.add(Component.translatable("mco.download.speed.narration", Unit.humanReadable(this.bytesPersSecond)));
      }

      if (this.errorMessage != null) {
         local1_1_mf9424521340f3467.add(this.errorMessage);
      }

      return CommonComponents.joinLines(local1_1_mf9424521340f3467);
   }

   @Override
   public void render(GuiGraphics arg0_m934391c3796abc21, int arg1_m934391c3796abc21, int arg2_m934391c3796abc21, float arg3_m934391c3796abc21) {
      super.render(arg0_m934391c3796abc21, arg1_m934391c3796abc21, arg2_m934391c3796abc21, arg3_m934391c3796abc21);
      arg0_m934391c3796abc21.drawCenteredString(this.font, this.downloadTitle, this.width / 2, 20, -1);
      arg0_m934391c3796abc21.drawCenteredString(this.font, this.status, this.width / 2, 50, -1);
      if (this.showDots) {
         this.drawDots(arg0_m934391c3796abc21);
      }

      if (this.downloadStatus.bytesWritten != 0L && !this.cancelled) {
         this.drawProgressBar(arg0_m934391c3796abc21);
         this.drawDownloadSpeed(arg0_m934391c3796abc21);
      }

      if (this.errorMessage != null) {
         arg0_m934391c3796abc21.drawCenteredString(this.font, this.errorMessage, this.width / 2, 110, -65536);
      }
   }

   @Override
   public void init() {
      this.cancelButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_md9f6d0a32fe773e0 -> this.onClose())
            .bounds((this.width - 200) / 2, this.height - 42, 200, 20)
            .build()
      );
      this.checkDownloadSize();
   }

   private long getContentLength(String arg0_m729f128d4d3ab05a) {
      FileDownload local2_1_m729f128d4d3ab05a = new FileDownload();
      return local2_1_m729f128d4d3ab05a.contentLength(arg0_m729f128d4d3ab05a);
   }

   @Override
   public void tick() {
      super.tick();
      this.animTick++;
      if (this.status != null && this.narrationRateLimiter.tryAcquire(1)) {
         Component local1_1_m767cddf9982aba5e = this.createProgressNarrationMessage();
         this.minecraft.getNarrator().sayNow(local1_1_m767cddf9982aba5e);
      }
   }

   private void drawProgressBar(GuiGraphics arg0_mdcc24346b50eb666) {
      double local2_1_mdcc24346b50eb666 = Math.min((double)this.downloadStatus.bytesWritten / this.downloadStatus.totalBytes, 1.0);
      this.progress = String.format(Locale.ROOT, "%.1f", local2_1_mdcc24346b50eb666 * 100.0);
      int local4_2_mdcc24346b50eb666 = (this.width - 200) / 2;
      int local5_3_mdcc24346b50eb666 = local4_2_mdcc24346b50eb666 + (int)Math.round(200.0 * local2_1_mdcc24346b50eb666);
      arg0_mdcc24346b50eb666.fill(local4_2_mdcc24346b50eb666 - 1, 79, local5_3_mdcc24346b50eb666 + 1, 96, -1);
      arg0_mdcc24346b50eb666.fill(local4_2_mdcc24346b50eb666, 80, local5_3_mdcc24346b50eb666, 95, -8355712);
      arg0_mdcc24346b50eb666.drawCenteredString(this.font, Component.translatable("mco.download.percent", this.progress), this.width / 2, 84, -1);
   }

   private void drawDownloadSpeed0(GuiGraphics arg0_m1539689ba1422ef6, long arg1_m1539689ba1422ef6) {
      if (arg1_m1539689ba1422ef6 > 0L) {
         int local4_1_m1539689ba1422ef6 = this.font.width(this.progress);
         arg0_m1539689ba1422ef6.drawString(
            this.font,
            Component.translatable("mco.download.speed", Unit.humanReadable(arg1_m1539689ba1422ef6)),
            this.width / 2 + local4_1_m1539689ba1422ef6 / 2 + 15,
            84,
            -1
         );
      }
   }

   public RealmsDownloadLatestWorldScreen(
      Screen arg0_mf9cafdfa43feb2d0, WorldDownload arg1_mf9cafdfa43feb2d0, String arg2_mf9cafdfa43feb2d0, BooleanConsumer arg3_mf9cafdfa43feb2d0
   ) {
      super(GameNarrator.NO_TITLE);
      this.callback = arg3_mf9cafdfa43feb2d0;
      this.lastScreen = arg0_mf9cafdfa43feb2d0;
      this.worldName = arg2_mf9cafdfa43feb2d0;
      this.worldDownload = arg1_mf9cafdfa43feb2d0;
      this.downloadStatus = new RealmsDownloadLatestWorldScreen.DownloadStatus();
      this.downloadTitle = Component.translatable("mco.download.title");
      this.narrationRateLimiter = RateLimiter.create(0.1F);
   }

   @OnlyIn(Dist.CLIENT)
   public static class DownloadStatus {
      public volatile long bytesWritten;
      public volatile long totalBytes;
   }
}
