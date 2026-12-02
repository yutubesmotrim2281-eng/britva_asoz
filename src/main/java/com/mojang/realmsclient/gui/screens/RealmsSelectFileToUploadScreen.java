package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsSelectFileToUploadScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Component TITLE = Component.translatable("mco.upload.select.world.title");
   private static final Component UNABLE_TO_LOAD_WORLD = Component.translatable("selectWorld.unable_to_load");
   static final Component WORLD_TEXT = Component.translatable("selectWorld.world");
   private static final Component HARDCORE_TEXT = Component.translatable("mco.upload.hardcore").withColor(-65536);
   private static final Component COMMANDS_TEXT = Component.translatable("selectWorld.commands");
   private static final DateFormat DATE_FORMAT = new SimpleDateFormat();
   @Nullable
   private final RealmCreationTask realmCreationTask;
   private final RealmsResetWorldScreen lastScreen;
   private final long realmId;
   private final int slotId;
   Button uploadButton;
   List<LevelSummary> levelList = Lists.newArrayList();
   int selectedWorld = -1;
   RealmsSelectFileToUploadScreen.WorldSelectionList worldSelectionList;

   @Override
   public boolean keyPressed(int arg0_m1841432a51b441f9, int arg1_m1841432a51b441f9, int arg2_m1841432a51b441f9) {
      if (arg0_m1841432a51b441f9 == 256) {
         this.minecraft.setScreen(this.lastScreen);
         return true;
      } else {
         return super.keyPressed(arg0_m1841432a51b441f9, arg1_m1841432a51b441f9, arg2_m1841432a51b441f9);
      }
   }

   private void upload() {
      if (this.selectedWorld != -1 && !this.levelList.get(this.selectedWorld).isHardcore()) {
         LevelSummary local1_1_m142b1a046f7ccc14 = this.levelList.get(this.selectedWorld);
         this.minecraft.setScreen(new RealmsUploadScreen(this.realmCreationTask, this.realmId, this.slotId, this.lastScreen, local1_1_m142b1a046f7ccc14));
      }
   }

   @Override
   public void render(GuiGraphics arg0_m680f8ee82e4741c6, int arg1_m680f8ee82e4741c6, int arg2_m680f8ee82e4741c6, float arg3_m680f8ee82e4741c6) {
      super.render(arg0_m680f8ee82e4741c6, arg1_m680f8ee82e4741c6, arg2_m680f8ee82e4741c6, arg3_m680f8ee82e4741c6);
      arg0_m680f8ee82e4741c6.drawCenteredString(this.font, this.title, this.width / 2, 13, -1);
   }

   private void loadLevelList() {
      LevelStorageSource.LevelCandidates local1_1_m0c1509928a4d7ba7 = this.minecraft.getLevelSource().findLevelCandidates();
      this.levelList = this.minecraft
         .getLevelSource()
         .loadLevelSummaries(local1_1_m0c1509928a4d7ba7)
         .join()
         .stream()
         .filter(LevelSummary::canUpload)
         .collect(Collectors.toList());

      for (LevelSummary local3_3_m0c1509928a4d7ba7 : this.levelList) {
         this.worldSelectionList.addEntry(local3_3_m0c1509928a4d7ba7);
      }
   }

   static String formatLastPlayed(LevelSummary arg0_mc5727eea3592f55e) {
      return DATE_FORMAT.format(new Date(arg0_mc5727eea3592f55e.getLastPlayed()));
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.getTitle(), this.createLabelNarration());
   }

   public RealmsSelectFileToUploadScreen(
      @Nullable RealmCreationTask arg0_md04291e8d8d6edea,
      long arg1_md04291e8d8d6edea,
      int arg2_md04291e8d8d6edea,
      RealmsResetWorldScreen arg3_md04291e8d8d6edea
   ) {
      super(TITLE);
      this.realmCreationTask = arg0_md04291e8d8d6edea;
      this.lastScreen = arg3_md04291e8d8d6edea;
      this.realmId = arg1_md04291e8d8d6edea;
      this.slotId = arg2_md04291e8d8d6edea;
   }

   @Override
   public void init() {
      this.worldSelectionList = this.addRenderableWidget(new RealmsSelectFileToUploadScreen.WorldSelectionList());

      try {
         this.loadLevelList();
      } catch (Exception local1_4_mb4bd08d93de95a3b) {
         LOGGER.error("Couldn't load level list", local1_4_mb4bd08d93de95a3b);
         this.minecraft
            .setScreen(new RealmsGenericErrorScreen(UNABLE_TO_LOAD_WORLD, Component.nullToEmpty(local1_4_mb4bd08d93de95a3b.getMessage()), this.lastScreen));
         return;
      }

      this.uploadButton = this.addRenderableWidget(
         Button.builder(Component.translatable("mco.upload.button.name"), arg0_m8c9567673d6b9840 -> this.upload())
            .bounds(this.width / 2 - 154, this.height - 32, 153, 20)
            .build()
      );
      this.uploadButton.active = this.selectedWorld >= 0 && this.selectedWorld < this.levelList.size();
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_mac75401db980baba -> this.minecraft.setScreen(this.lastScreen))
            .bounds(this.width / 2 + 6, this.height - 32, 153, 20)
            .build()
      );
      this.addLabel(new RealmsLabel(Component.translatable("mco.upload.select.world.subtitle"), this.width / 2, row(-1), -6250336));
      if (this.levelList.isEmpty()) {
         this.addLabel(new RealmsLabel(Component.translatable("mco.upload.select.world.none"), this.width / 2, this.height / 2 - 20, -1));
      }
   }

   static Component gameModeName(LevelSummary arg0_mb6ee0bb8b786b97b) {
      return arg0_mb6ee0bb8b786b97b.getGameMode().getLongDisplayName();
   }

   @OnlyIn(Dist.CLIENT)
   class Entry extends ObjectSelectionList.Entry<RealmsSelectFileToUploadScreen.Entry> {
      private final LevelSummary levelSummary;
      private final String name;
      private final Component id;
      private final Component info;

      protected void renderItem(GuiGraphics arg0_m669b04668fc0dd35, int arg1_m669b04668fc0dd35, int arg2_m669b04668fc0dd35, int arg3_m669b04668fc0dd35) {
         String local5_1_m669b04668fc0dd35;
         if (this.name.isEmpty()) {
            local5_1_m669b04668fc0dd35 = RealmsSelectFileToUploadScreen.WORLD_TEXT + " " + (arg1_m669b04668fc0dd35 + 1);
         } else {
            local5_1_m669b04668fc0dd35 = this.name;
         }

         arg0_m669b04668fc0dd35.drawString(
            RealmsSelectFileToUploadScreen.this.font, local5_1_m669b04668fc0dd35, arg2_m669b04668fc0dd35 + 2, arg3_m669b04668fc0dd35 + 1, -1
         );
         arg0_m669b04668fc0dd35.drawString(RealmsSelectFileToUploadScreen.this.font, this.id, arg2_m669b04668fc0dd35 + 2, arg3_m669b04668fc0dd35 + 12, -8355712);
         arg0_m669b04668fc0dd35.drawString(
            RealmsSelectFileToUploadScreen.this.font, this.info, arg2_m669b04668fc0dd35 + 2, arg3_m669b04668fc0dd35 + 12 + 10, -8355712
         );
      }

      public Entry(LevelSummary arg1_mfdb953a01820eb23) {
         this.levelSummary = arg1_mfdb953a01820eb23;
         this.name = arg1_mfdb953a01820eb23.getLevelName();
         this.id = Component.translatable(
            "mco.upload.entry.id", arg1_mfdb953a01820eb23.getLevelId(), RealmsSelectFileToUploadScreen.formatLastPlayed(arg1_mfdb953a01820eb23)
         );
         this.info = arg1_mfdb953a01820eb23.getInfo();
      }

      @Override
      public void render(
         GuiGraphics arg0_m250fe9ab67f8f63e,
         int arg1_m250fe9ab67f8f63e,
         int arg2_m250fe9ab67f8f63e,
         int arg3_m250fe9ab67f8f63e,
         int arg4_m250fe9ab67f8f63e,
         int arg5_m250fe9ab67f8f63e,
         int arg6_m250fe9ab67f8f63e,
         int arg7_m250fe9ab67f8f63e,
         boolean arg8_m250fe9ab67f8f63e,
         float arg9_m250fe9ab67f8f63e
      ) {
         this.renderItem(arg0_m250fe9ab67f8f63e, arg1_m250fe9ab67f8f63e, arg3_m250fe9ab67f8f63e, arg2_m250fe9ab67f8f63e);
      }

      @Override
      public Component getNarration() {
         Component local1_1_m43df0c6c7c2d2b57 = CommonComponents.joinLines(
            Component.literal(this.levelSummary.getLevelName()),
            Component.literal(RealmsSelectFileToUploadScreen.formatLastPlayed(this.levelSummary)),
            RealmsSelectFileToUploadScreen.gameModeName(this.levelSummary)
         );
         return Component.translatable("narrator.select", local1_1_m43df0c6c7c2d2b57);
      }

      @Override
      public boolean mouseClicked(double arg0_m68c10d1b00792c52, double arg1_m68c10d1b00792c52, int arg2_m68c10d1b00792c52) {
         RealmsSelectFileToUploadScreen.this.worldSelectionList.setSelectedIndex(RealmsSelectFileToUploadScreen.this.levelList.indexOf(this.levelSummary));
         return super.mouseClicked(arg0_m68c10d1b00792c52, arg1_m68c10d1b00792c52, arg2_m68c10d1b00792c52);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class WorldSelectionList extends ObjectSelectionList<RealmsSelectFileToUploadScreen.Entry> {
      public void setSelected(@Nullable RealmsSelectFileToUploadScreen.Entry arg0_m69e6e0b4254f4f02) {
         super.setSelected(arg0_m69e6e0b4254f4f02);
         RealmsSelectFileToUploadScreen.this.selectedWorld = this.children().indexOf(arg0_m69e6e0b4254f4f02);
         RealmsSelectFileToUploadScreen.this.uploadButton.active = RealmsSelectFileToUploadScreen.this.selectedWorld >= 0
            && RealmsSelectFileToUploadScreen.this.selectedWorld < this.getItemCount()
            && !RealmsSelectFileToUploadScreen.this.levelList.get(RealmsSelectFileToUploadScreen.this.selectedWorld).isHardcore();
      }

      @Override
      public int getRowWidth() {
         return (int)(this.width * 0.6);
      }

      public void addEntry(LevelSummary arg0_m59c8ba3f511476dc) {
         this.addEntry(RealmsSelectFileToUploadScreen.this.new Entry(arg0_m59c8ba3f511476dc));
      }

      public WorldSelectionList() {
         super(
            Minecraft.getInstance(),
            RealmsSelectFileToUploadScreen.this.width,
            RealmsSelectFileToUploadScreen.this.height - 40 - RealmsSelectFileToUploadScreen.row(0),
            RealmsSelectFileToUploadScreen.row(0),
            36
         );
      }
   }
}
