package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.RestoreTask;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.util.task.DownloadTask;

@OnlyIn(Dist.CLIENT)
public class RealmsBackupScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.configure.world.backup");
   static final Component RESTORE_TOOLTIP = Component.translatable("mco.backup.button.restore");
   static final Component HAS_CHANGES_TOOLTIP = Component.translatable("mco.backup.changes.tooltip");
   private static final Component NO_BACKUPS_LABEL = Component.translatable("mco.backup.nobackups");
   private static final Component DOWNLOAD_LATEST = Component.translatable("mco.backup.button.download");
   private static final String UPLOADED_KEY = "uploaded";
   private static final int PADDING = 8;
   final RealmsConfigureWorldScreen lastScreen;
   List<Backup> backups = Collections.emptyList();
   @Nullable
   RealmsBackupScreen.BackupObjectSelectionList backupList;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final int slotId;
   @Nullable
   Button downloadButton;
   final RealmsServer serverData;
   boolean noBackups = false;

   @Override
   public void render(GuiGraphics arg0_m79af3d3e91f7e54a, int arg1_m79af3d3e91f7e54a, int arg2_m79af3d3e91f7e54a, float arg3_m79af3d3e91f7e54a) {
      super.render(arg0_m79af3d3e91f7e54a, arg1_m79af3d3e91f7e54a, arg2_m79af3d3e91f7e54a, arg3_m79af3d3e91f7e54a);
      if (this.noBackups && this.backupList != null) {
         arg0_m79af3d3e91f7e54a.drawString(
            this.font,
            NO_BACKUPS_LABEL,
            this.width / 2 - this.font.width(NO_BACKUPS_LABEL) / 2,
            this.backupList.getY() + this.backupList.getHeight() / 2 - 4,
            -1
         );
      }
   }

   public RealmsBackupScreen(RealmsConfigureWorldScreen arg0_m5b334dd8ff70fd82, RealmsServer arg1_m5b334dd8ff70fd82, int arg2_m5b334dd8ff70fd82) {
      super(TITLE);
      this.lastScreen = arg0_m5b334dd8ff70fd82;
      this.serverData = arg1_m5b334dd8ff70fd82;
      this.slotId = arg2_m5b334dd8ff70fd82;
   }

   private void fetchRealmsBackups() {
      (new Thread("Realms-fetch-backups") {
            @Override
            public void run() {
               RealmsClient local1_1_mbbd4a9131bbe3ae1 = RealmsClient.create();

               try {
                  List<Backup> local2_2_mbbd4a9131bbe3ae1 = local1_1_mbbd4a9131bbe3ae1.backupsFor(RealmsBackupScreen.this.serverData.id).backups;
                  RealmsBackupScreen.this.minecraft
                     .execute(
                        () -> {
                           RealmsBackupScreen.this.backups = local2_2_mbbd4a9131bbe3ae1;
                           RealmsBackupScreen.this.noBackups = RealmsBackupScreen.this.backups.isEmpty();
                           if (!RealmsBackupScreen.this.noBackups && RealmsBackupScreen.this.downloadButton != null) {
                              RealmsBackupScreen.this.downloadButton.active = true;
                           }

                           if (RealmsBackupScreen.this.backupList != null) {
                              RealmsBackupScreen.this.backupList
                                 .replaceEntries(
                                    RealmsBackupScreen.this.backups
                                       .stream()
                                       .map(arg0_mebf43cf3553b4d42 -> RealmsBackupScreen.this.new Entry(arg0_mebf43cf3553b4d42))
                                       .toList()
                                 );
                           }
                        }
                     );
               } catch (RealmsServiceException local2_5_mbbd4a9131bbe3ae1) {
                  RealmsBackupScreen.LOGGER.error("Couldn't request backups", local2_5_mbbd4a9131bbe3ae1);
               }
            }
         })
         .start();
   }

   private void downloadClicked() {
      this.minecraft
         .setScreen(
            RealmsPopups.infoPopupScreen(
               this,
               Component.translatable("mco.configure.world.restore.download.question.line1"),
               arg0_m1065e671e5c6d0c5 -> this.minecraft
                  .setScreen(
                     new RealmsLongRunningMcoTaskScreen(
                        this.lastScreen.getNewScreen(),
                        new com.mojang.realmsclient.util.task.DownloadTask(
                           this.serverData.id,
                           this.slotId,
                           Objects.requireNonNullElse(this.serverData.name, "")
                              + " ("
                              + this.serverData.slots.get(this.serverData.activeSlot).getSlotName(this.serverData.activeSlot)
                              + ")",
                           this
                        )
                     )
                  )
            )
         );
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.backupList = this.layout.addToContents(new RealmsBackupScreen.BackupObjectSelectionList());
      LinearLayout local1_1_md74eccea26a083af = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.downloadButton = local1_1_md74eccea26a083af.addChild(Button.builder(DOWNLOAD_LATEST, arg0_mff416e9d2421dfb9 -> this.downloadClicked()).build());
      this.downloadButton.active = false;
      local1_1_md74eccea26a083af.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_me0c255e5e5715aa6 -> this.onClose()).build());
      this.layout.visitWidgets(arg0_m91c8a099a10e74a0 -> {
         AbstractWidget local2_1_m91c8a099a10e74a0 = this.addRenderableWidget(arg0_m91c8a099a10e74a0);
      });
      this.repositionElements();
      this.fetchRealmsBackups();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.backupList != null) {
         this.backupList.updateSize(this.width, this.layout);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class BackupObjectSelectionList extends ContainerObjectSelectionList<RealmsBackupScreen.Entry> {
      private static final int ITEM_HEIGHT = 36;

      public BackupObjectSelectionList() {
         super(
            Minecraft.getInstance(),
            RealmsBackupScreen.this.width,
            RealmsBackupScreen.this.layout.getContentHeight(),
            RealmsBackupScreen.this.layout.getHeaderHeight(),
            36
         );
      }

      @Override
      public int getRowWidth() {
         return 300;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Entry extends ContainerObjectSelectionList.Entry<RealmsBackupScreen.Entry> {
      private static final int Y_PADDING = 2;
      private final Backup backup;
      @Nullable
      private Button restoreButton;
      @Nullable
      private Button changesButton;
      private final List<AbstractWidget> children = new ArrayList<>();

      private String getShortBackupDate() {
         return DateFormat.getDateTimeInstance(3, 3).format(this.backup.lastModifiedDate);
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      private void addToChangeList(String arg0_mfafa0c9899a7767b) {
         if (arg0_mfafa0c9899a7767b.contains("uploaded")) {
            String local2_1_mfafa0c9899a7767b = DateFormat.getDateTimeInstance(3, 3).format(this.backup.lastModifiedDate);
            this.backup.changeList.put(arg0_mfafa0c9899a7767b, local2_1_mfafa0c9899a7767b);
            this.backup.setUploadedVersion(true);
         } else {
            this.backup.changeList.put(arg0_mfafa0c9899a7767b, this.backup.metadata.get(arg0_mfafa0c9899a7767b));
         }
      }

      public Entry(Backup arg1_mdb6626435825a715) {
         this.backup = arg1_mdb6626435825a715;
         this.populateChangeList(arg1_mdb6626435825a715);
         if (!arg1_mdb6626435825a715.changeList.isEmpty()) {
            this.changesButton = Button.builder(
                  RealmsBackupScreen.HAS_CHANGES_TOOLTIP,
                  arg0_mc4a1fa7cf161bda1 -> RealmsBackupScreen.this.minecraft.setScreen(new RealmsBackupInfoScreen(RealmsBackupScreen.this, this.backup))
               )
               .width(8 + RealmsBackupScreen.this.font.width(RealmsBackupScreen.HAS_CHANGES_TOOLTIP))
               .createNarration(
                  arg0_m4b899d2f9469c1ea -> CommonComponents.joinForNarration(
                     Component.translatable("mco.backup.narration", this.getShortBackupDate()), arg0_m4b899d2f9469c1ea.get()
                  )
               )
               .build();
            this.children.add(this.changesButton);
         }

         if (!RealmsBackupScreen.this.serverData.expired) {
            this.restoreButton = Button.builder(RealmsBackupScreen.RESTORE_TOOLTIP, arg0_ma79d71a6e0e3a362 -> this.restoreClicked())
               .width(8 + RealmsBackupScreen.this.font.width(RealmsBackupScreen.HAS_CHANGES_TOOLTIP))
               .createNarration(
                  arg0_m3252cc69a9f84c89 -> CommonComponents.joinForNarration(
                     Component.translatable("mco.backup.narration", this.getShortBackupDate()), arg0_m3252cc69a9f84c89.get()
                  )
               )
               .build();
            this.children.add(this.restoreButton);
         }
      }

      private String getMediumDatePresentation(Date arg0_m54e981fc642c86b6) {
         return DateFormat.getDateTimeInstance(3, 3).format(arg0_m54e981fc642c86b6);
      }

      @Override
      public void render(
         GuiGraphics arg0_m3310852be3638679,
         int arg1_m3310852be3638679,
         int arg2_m3310852be3638679,
         int arg3_m3310852be3638679,
         int arg4_m3310852be3638679,
         int arg5_m3310852be3638679,
         int arg6_m3310852be3638679,
         int arg7_m3310852be3638679,
         boolean arg8_m3310852be3638679,
         float arg9_m3310852be3638679
      ) {
         int local11_1_m3310852be3638679 = arg2_m3310852be3638679 + arg5_m3310852be3638679 / 2;
         int local12_2_m3310852be3638679 = local11_1_m3310852be3638679 - 9 - 2;
         int local13_3_m3310852be3638679 = local11_1_m3310852be3638679 + 2;
         int local14_6_m3310852be3638679 = this.backup.isUploadedVersion() ? -8388737 : -1;
         arg0_m3310852be3638679.drawString(
            RealmsBackupScreen.this.font,
            Component.translatable("mco.backup.entry", RealmsUtil.convertToAgePresentationFromInstant(this.backup.lastModifiedDate)),
            arg3_m3310852be3638679,
            local12_2_m3310852be3638679,
            local14_6_m3310852be3638679
         );
         arg0_m3310852be3638679.drawString(
            RealmsBackupScreen.this.font,
            this.getMediumDatePresentation(this.backup.lastModifiedDate),
            arg3_m3310852be3638679,
            local13_3_m3310852be3638679,
            5000268
         );
         int local15_7_m3310852be3638679 = 0;
         int local16_8_m3310852be3638679 = arg2_m3310852be3638679 + arg5_m3310852be3638679 / 2 - 10;
         if (this.restoreButton != null) {
            local15_7_m3310852be3638679 += this.restoreButton.getWidth() + 8;
            this.restoreButton.setX(arg3_m3310852be3638679 + arg4_m3310852be3638679 - local15_7_m3310852be3638679);
            this.restoreButton.setY(local16_8_m3310852be3638679);
            this.restoreButton.render(arg0_m3310852be3638679, arg6_m3310852be3638679, arg7_m3310852be3638679, arg9_m3310852be3638679);
         }

         if (this.changesButton != null) {
            local15_7_m3310852be3638679 += this.changesButton.getWidth() + 8;
            this.changesButton.setX(arg3_m3310852be3638679 + arg4_m3310852be3638679 - local15_7_m3310852be3638679);
            this.changesButton.setY(local16_8_m3310852be3638679);
            this.changesButton.render(arg0_m3310852be3638679, arg6_m3310852be3638679, arg7_m3310852be3638679, arg9_m3310852be3638679);
         }
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      private void populateChangeList(Backup arg0_mfac9a632e25aa3f0) {
         int local2_1_mfac9a632e25aa3f0 = RealmsBackupScreen.this.backups.indexOf(arg0_mfac9a632e25aa3f0);
         if (local2_1_mfac9a632e25aa3f0 != RealmsBackupScreen.this.backups.size() - 1) {
            Backup local3_2_mfac9a632e25aa3f0 = RealmsBackupScreen.this.backups.get(local2_1_mfac9a632e25aa3f0 + 1);

            for (String local5_4_mfac9a632e25aa3f0 : arg0_mfac9a632e25aa3f0.metadata.keySet()) {
               if (!local5_4_mfac9a632e25aa3f0.contains("uploaded") && local3_2_mfac9a632e25aa3f0.metadata.containsKey(local5_4_mfac9a632e25aa3f0)) {
                  if (!arg0_mfac9a632e25aa3f0.metadata
                     .get(local5_4_mfac9a632e25aa3f0)
                     .equals(local3_2_mfac9a632e25aa3f0.metadata.get(local5_4_mfac9a632e25aa3f0))) {
                     this.addToChangeList(local5_4_mfac9a632e25aa3f0);
                  }
               } else {
                  this.addToChangeList(local5_4_mfac9a632e25aa3f0);
               }
            }
         }
      }

      private void restoreClicked() {
         Component local1_1_mb31a22510fef915d = RealmsUtil.convertToAgePresentationFromInstant(this.backup.lastModifiedDate);
         Component local2_2_mb31a22510fef915d = Component.translatable(
            "mco.configure.world.restore.question.line1", this.getShortBackupDate(), local1_1_mb31a22510fef915d
         );
         RealmsBackupScreen.this.minecraft
            .setScreen(
               RealmsPopups.warningPopupScreen(
                  RealmsBackupScreen.this,
                  local2_2_mb31a22510fef915d,
                  arg0_m6f8824bac608d115 -> RealmsBackupScreen.this.minecraft
                     .setScreen(
                        new RealmsLongRunningMcoTaskScreen(
                           RealmsBackupScreen.this.lastScreen.getNewScreen(),
                           new RestoreTask(this.backup, RealmsBackupScreen.this.serverData.id, RealmsBackupScreen.this.lastScreen)
                        )
                     )
               )
            );
      }
   }
}
