package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.Unit;
import com.mojang.realmsclient.client.UploadStatus;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.util.task.LongRunningTask;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUpload;
import com.mojang.realmsclient.client.worldupload.RealmsUploadException;

@OnlyIn(Dist.CLIENT)
public class RealmsUploadScreen extends RealmsScreen implements com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker {
   private static final int BAR_WIDTH = 200;
   private static final int BAR_TOP = 80;
   private static final int BAR_BOTTOM = 95;
   private static final int BAR_BORDER = 1;
   private static final String[] DOTS = new String[]{"", ".", ". .", ". . ."};
   private static final Component VERIFYING_TEXT = Component.translatable("mco.upload.verifying");
   private final RealmsResetWorldScreen lastScreen;
   private final LevelSummary selectedLevel;
   @Nullable
   private final RealmCreationTask realmCreationTask;
   private final long realmId;
   private final int slotId;
   final AtomicReference<com.mojang.realmsclient.client.worldupload.RealmsWorldUpload> currentUpload = new AtomicReference<>();
   private final UploadStatus uploadStatus;
   private final RateLimiter narrationRateLimiter;
   @Nullable
   private volatile Component[] errorMessage;
   private volatile Component status = Component.translatable("mco.upload.preparing");
   @Nullable
   private volatile String progress;
   private volatile boolean cancelled;
   private volatile boolean uploadFinished;
   private volatile boolean showDots = true;
   private volatile boolean uploadStarted;
   @Nullable
   private Button backButton;
   @Nullable
   private Button cancelButton;
   private int tickCount;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

   @Override
   public UploadStatus getUploadStatus() {
      return this.uploadStatus;
   }

   private void drawUploadSpeed(GuiGraphics arg0_m873375c53eed406c) {
      this.drawUploadSpeed0(arg0_m873375c53eed406c, this.uploadStatus.getBytesPerSecond());
   }

   @Override
   public void setUploading() {
      this.status = Component.translatable("mco.upload.uploading", this.selectedLevel.getLevelName());
   }

   @Override
   public void render(GuiGraphics arg0_m10edda2cc91dd891, int arg1_m10edda2cc91dd891, int arg2_m10edda2cc91dd891, float arg3_m10edda2cc91dd891) {
      super.render(arg0_m10edda2cc91dd891, arg1_m10edda2cc91dd891, arg2_m10edda2cc91dd891, arg3_m10edda2cc91dd891);
      if (!this.uploadFinished && this.uploadStatus.uploadStarted() && this.uploadStatus.uploadCompleted() && this.cancelButton != null) {
         this.status = VERIFYING_TEXT;
         this.cancelButton.active = false;
      }

      arg0_m10edda2cc91dd891.drawCenteredString(this.font, this.status, this.width / 2, 50, -1);
      if (this.showDots) {
         arg0_m10edda2cc91dd891.drawString(this.font, DOTS[this.tickCount / 10 % DOTS.length], this.width / 2 + this.font.width(this.status) / 2 + 5, 50, -1);
      }

      if (this.uploadStatus.uploadStarted() && !this.cancelled) {
         this.drawProgressBar(arg0_m10edda2cc91dd891);
         this.drawUploadSpeed(arg0_m10edda2cc91dd891);
      }

      Component[] local5_4_m10edda2cc91dd891 = this.errorMessage;
      if (local5_4_m10edda2cc91dd891 != null) {
         for (int local6_5_m10edda2cc91dd891 = 0; local6_5_m10edda2cc91dd891 < local5_4_m10edda2cc91dd891.length; local6_5_m10edda2cc91dd891++) {
            arg0_m10edda2cc91dd891.drawCenteredString(
               this.font, local5_4_m10edda2cc91dd891[local6_5_m10edda2cc91dd891], this.width / 2, 110 + 12 * local6_5_m10edda2cc91dd891, -65536
            );
         }
      }
   }

   private void drawUploadSpeed0(GuiGraphics arg0_m3d11ddb6f6ca1135, long arg1_m3d11ddb6f6ca1135) {
      String local4_1_m3d11ddb6f6ca1135 = this.progress;
      if (arg1_m3d11ddb6f6ca1135 > 0L && local4_1_m3d11ddb6f6ca1135 != null) {
         int local5_2_m3d11ddb6f6ca1135 = this.font.width(local4_1_m3d11ddb6f6ca1135);
         String local6_3_m3d11ddb6f6ca1135 = "(" + Unit.humanReadable(arg1_m3d11ddb6f6ca1135) + "/s)";
         arg0_m3d11ddb6f6ca1135.drawString(this.font, local6_3_m3d11ddb6f6ca1135, this.width / 2 + local5_2_m3d11ddb6f6ca1135 / 2 + 15, 84, -1);
      }
   }

   private void setErrorMessage(@Nullable Component... arg0_m0e578d12e4099baa) {
      this.errorMessage = arg0_m0e578d12e4099baa;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   @Override
   public boolean keyPressed(int arg0_m8ab518571f43992d, int arg1_m8ab518571f43992d, int arg2_m8ab518571f43992d) {
      if (arg0_m8ab518571f43992d == 256) {
         if (this.showDots) {
            this.onCancel();
         } else {
            this.onBack();
         }

         return true;
      } else {
         return super.keyPressed(arg0_m8ab518571f43992d, arg1_m8ab518571f43992d, arg2_m8ab518571f43992d);
      }
   }

   private Component createProgressNarrationMessage() {
      List<Component> local1_1_m1e3dbd7f1850cc71 = Lists.newArrayList();
      local1_1_m1e3dbd7f1850cc71.add(this.status);
      if (this.progress != null) {
         local1_1_m1e3dbd7f1850cc71.add(Component.translatable("mco.upload.percent", this.progress));
      }

      Component[] local2_3_m1e3dbd7f1850cc71 = this.errorMessage;
      if (local2_3_m1e3dbd7f1850cc71 != null) {
         local1_1_m1e3dbd7f1850cc71.addAll(Arrays.asList(local2_3_m1e3dbd7f1850cc71));
      }

      return CommonComponents.joinLines(local1_1_m1e3dbd7f1850cc71);
   }

   @Override
   public void tick() {
      super.tick();
      this.tickCount++;
      this.uploadStatus.refreshBytesPerSecond();
      if (this.narrationRateLimiter.tryAcquire(1)) {
         Component local1_1_m320cabab95c96f2a = this.createProgressNarrationMessage();
         this.minecraft.getNarrator().sayNow(local1_1_m320cabab95c96f2a);
      }
   }

   private void onCancel() {
      this.cancelled = true;
      com.mojang.realmsclient.client.worldupload.RealmsWorldUpload local1_1_m80cb74942a5dc702 = this.currentUpload.get();
      if (local1_1_m80cb74942a5dc702 != null) {
         local1_1_m80cb74942a5dc702.cancel();
      } else {
         this.minecraft.setScreen(this.lastScreen);
      }
   }

   private void drawProgressBar(GuiGraphics arg0_mae9fbf4a4d2eadd8) {
      double local2_1_mae9fbf4a4d2eadd8 = this.uploadStatus.getPercentage();
      this.progress = String.format(Locale.ROOT, "%.1f", local2_1_mae9fbf4a4d2eadd8 * 100.0);
      int local4_2_mae9fbf4a4d2eadd8 = (this.width - 200) / 2;
      int local5_3_mae9fbf4a4d2eadd8 = local4_2_mae9fbf4a4d2eadd8 + (int)Math.round(200.0 * local2_1_mae9fbf4a4d2eadd8);
      arg0_mae9fbf4a4d2eadd8.fill(local4_2_mae9fbf4a4d2eadd8 - 1, 79, local5_3_mae9fbf4a4d2eadd8 + 1, 96, -1);
      arg0_mae9fbf4a4d2eadd8.fill(local4_2_mae9fbf4a4d2eadd8, 80, local5_3_mae9fbf4a4d2eadd8, 95, -8355712);
      arg0_mae9fbf4a4d2eadd8.drawCenteredString(this.font, Component.translatable("mco.upload.percent", this.progress), this.width / 2, 84, -1);
   }

   public RealmsUploadScreen(
      @Nullable RealmCreationTask arg0_m3ce042e51c791820,
      long arg1_m3ce042e51c791820,
      int arg2_m3ce042e51c791820,
      RealmsResetWorldScreen arg3_m3ce042e51c791820,
      LevelSummary arg4_m3ce042e51c791820
   ) {
      super(GameNarrator.NO_TITLE);
      this.realmCreationTask = arg0_m3ce042e51c791820;
      this.realmId = arg1_m3ce042e51c791820;
      this.slotId = arg2_m3ce042e51c791820;
      this.lastScreen = arg3_m3ce042e51c791820;
      this.selectedLevel = arg4_m3ce042e51c791820;
      this.uploadStatus = new UploadStatus();
      this.narrationRateLimiter = RateLimiter.create(0.1F);
   }

   private void upload() {
      Path local1_1_m90faab7608ca5f03 = this.minecraft.gameDirectory.toPath().resolve("saves").resolve(this.selectedLevel.getLevelId());
      RealmsWorldOptions local2_2_m90faab7608ca5f03 = RealmsWorldOptions.createFromSettings(
         this.selectedLevel.getSettings(), this.selectedLevel.levelVersion().minecraftVersionName()
      );
      com.mojang.realmsclient.client.worldupload.RealmsWorldUpload local3_3_m90faab7608ca5f03 = new com.mojang.realmsclient.client.worldupload.RealmsWorldUpload(
         local1_1_m90faab7608ca5f03, local2_2_m90faab7608ca5f03, this.minecraft.getUser(), this.realmId, this.slotId, this
      );
      if (!this.currentUpload.compareAndSet(null, local3_3_m90faab7608ca5f03)) {
         throw new IllegalStateException("Tried to start uploading but was already uploading");
      }

      local3_3_m90faab7608ca5f03.packAndUpload().handleAsync((arg0_mb8bc93b115d3b985, arg1_mb8bc93b115d3b985) -> {
         if (arg1_mb8bc93b115d3b985 != null) {
            if (arg1_mb8bc93b115d3b985 instanceof CompletionException local3_1_mb8bc93b115d3b985) {
               arg1_mb8bc93b115d3b985 = local3_1_mb8bc93b115d3b985.getCause();
            }

            if (arg1_mb8bc93b115d3b985 instanceof com.mojang.realmsclient.client.worldupload.RealmsUploadException local3_3_mb8bc93b115d3b985) {
               if (local3_3_mb8bc93b115d3b985.getStatusMessage() != null) {
                  this.status = local3_3_mb8bc93b115d3b985.getStatusMessage();
               }

               this.setErrorMessage(local3_3_mb8bc93b115d3b985.getErrorMessages());
            } else {
               this.status = Component.translatable("mco.upload.failed", arg1_mb8bc93b115d3b985.getMessage());
            }
         } else {
            this.status = Component.translatable("mco.upload.done");
            if (this.backButton != null) {
               this.backButton.setMessage(CommonComponents.GUI_DONE);
            }
         }

         this.uploadFinished = true;
         this.showDots = false;
         if (this.backButton != null) {
            this.backButton.visible = true;
         }

         if (this.cancelButton != null) {
            this.cancelButton.visible = false;
         }

         this.currentUpload.set(null);
         return null;
      }, this.minecraft);
   }

   private void onBack() {
      this.minecraft.setScreen(new RealmsConfigureWorldScreen(new RealmsMainScreen(new TitleScreen()), this.realmId));
   }

   @Override
   public void init() {
      this.backButton = this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, arg0_m49301e61130a0f57 -> this.onBack()).build());
      this.backButton.visible = false;
      this.cancelButton = this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, arg0_m1d065a0cde7730eb -> this.onCancel()).build());
      if (!this.uploadStarted) {
         if (this.lastScreen.slot == -1) {
            this.uploadStarted = true;
            this.upload();
         } else {
            List<LongRunningTask> local1_2_m96a6578b66217613 = new ArrayList<>();
            if (this.realmCreationTask != null) {
               local1_2_m96a6578b66217613.add(this.realmCreationTask);
            }

            local1_2_m96a6578b66217613.add(new SwitchSlotTask(this.realmId, this.lastScreen.slot, () -> {
               if (!this.uploadStarted) {
                  this.uploadStarted = true;
                  this.minecraft.execute(() -> {
                     this.minecraft.setScreen(this);
                     this.upload();
                  });
               }
            }));
            this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, local1_2_m96a6578b66217613.toArray(new LongRunningTask[0])));
         }
      }

      this.layout.visitWidgets(arg0_md6517231d85f15d2 -> {
         AbstractWidget local2_1_md6517231d85f15d2 = this.addRenderableWidget(arg0_md6517231d85f15d2);
      });
      this.repositionElements();
   }
}
