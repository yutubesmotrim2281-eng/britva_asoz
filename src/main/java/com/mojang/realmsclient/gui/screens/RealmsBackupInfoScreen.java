package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.dto.Backup;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsBackupInfoScreen extends RealmsScreen {
   private static final Component TITLE = Component.translatable("mco.backup.info.title");
   private static final Component UNKNOWN = Component.translatable("mco.backup.unknown");
   private final Screen lastScreen;
   final Backup backup;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private RealmsBackupInfoScreen.BackupInfoList backupInfoList;

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected void repositionElements() {
      this.backupInfoList.setSize(this.width, this.layout.getContentHeight());
      this.layout.arrangeElements();
   }

   private Component gameDifficultyMetadata(String arg0_mb79f1fc8341a716a) {
      try {
         return RealmsSlotOptionsScreen.DIFFICULTIES.get(Integer.parseInt(arg0_mb79f1fc8341a716a)).getDisplayName();
      } catch (Exception local2_3_mb79f1fc8341a716a) {
         return UNKNOWN;
      }
   }

   Component checkForSpecificMetadata(String arg0_m4a3f7bc7e875fb77, String arg1_m4a3f7bc7e875fb77) {
      String local3_1_m4a3f7bc7e875fb77 = arg0_m4a3f7bc7e875fb77.toLowerCase(Locale.ROOT);
      if (local3_1_m4a3f7bc7e875fb77.contains("game") && local3_1_m4a3f7bc7e875fb77.contains("mode")) {
         return this.gameModeMetadata(arg1_m4a3f7bc7e875fb77);
      } else {
         return local3_1_m4a3f7bc7e875fb77.contains("game") && local3_1_m4a3f7bc7e875fb77.contains("difficulty")
            ? this.gameDifficultyMetadata(arg1_m4a3f7bc7e875fb77)
            : Component.literal(arg1_m4a3f7bc7e875fb77);
      }
   }

   private Component gameModeMetadata(String arg0_m4bfcdc1eb481d1da) {
      try {
         return RealmsSlotOptionsScreen.GAME_MODES.get(Integer.parseInt(arg0_m4bfcdc1eb481d1da)).getShortDisplayName();
      } catch (Exception local2_3_m4bfcdc1eb481d1da) {
         return UNKNOWN;
      }
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.backupInfoList = this.layout.addToContents(new RealmsBackupInfoScreen.BackupInfoList(this.minecraft));
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, arg0_m704b59862236ec0e -> this.onClose()).build());
      this.repositionElements();
      this.layout.visitWidgets(arg0_mee4e2c25b2c02f8f -> {
         AbstractWidget local2_1_mee4e2c25b2c02f8f = this.addRenderableWidget(arg0_mee4e2c25b2c02f8f);
      });
   }

   public RealmsBackupInfoScreen(Screen arg0_m9190e4f1f21496d9, Backup arg1_m9190e4f1f21496d9) {
      super(TITLE);
      this.lastScreen = arg0_m9190e4f1f21496d9;
      this.backup = arg1_m9190e4f1f21496d9;
   }

   @OnlyIn(Dist.CLIENT)
   class BackupInfoList extends ObjectSelectionList<RealmsBackupInfoScreen.BackupInfoListEntry> {
      public BackupInfoList(Minecraft arg1_m8a200e8959174d3e) {
         super(
            arg1_m8a200e8959174d3e,
            RealmsBackupInfoScreen.this.width,
            RealmsBackupInfoScreen.this.layout.getContentHeight(),
            RealmsBackupInfoScreen.this.layout.getHeaderHeight(),
            36
         );
         if (RealmsBackupInfoScreen.this.backup.changeList != null) {
            RealmsBackupInfoScreen.this.backup
               .changeList
               .forEach(
                  (arg0_m30dd046344bea4b3, arg1_m30dd046344bea4b3) -> this.addEntry(
                     RealmsBackupInfoScreen.this.new BackupInfoListEntry(arg0_m30dd046344bea4b3, arg1_m30dd046344bea4b3)
                  )
               );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class BackupInfoListEntry extends ObjectSelectionList.Entry<RealmsBackupInfoScreen.BackupInfoListEntry> {
      private static final Component TEMPLATE_NAME = Component.translatable("mco.backup.entry.templateName");
      private static final Component GAME_DIFFICULTY = Component.translatable("mco.backup.entry.gameDifficulty");
      private static final Component NAME = Component.translatable("mco.backup.entry.name");
      private static final Component GAME_SERVER_VERSION = Component.translatable("mco.backup.entry.gameServerVersion");
      private static final Component UPLOADED = Component.translatable("mco.backup.entry.uploaded");
      private static final Component ENABLED_PACK = Component.translatable("mco.backup.entry.enabledPack");
      private static final Component DESCRIPTION = Component.translatable("mco.backup.entry.description");
      private static final Component GAME_MODE = Component.translatable("mco.backup.entry.gameMode");
      private static final Component SEED = Component.translatable("mco.backup.entry.seed");
      private static final Component WORLD_TYPE = Component.translatable("mco.backup.entry.worldType");
      private static final Component UNDEFINED = Component.translatable("mco.backup.entry.undefined");
      private final String key;
      private final String value;

      private Component translateKey(String arg0_m240da09c73f2a28a) {
         return switch (arg0_m240da09c73f2a28a) {
            case "template_name" -> TEMPLATE_NAME;
            case "game_difficulty" -> GAME_DIFFICULTY;
            case "name" -> NAME;
            case "game_server_version" -> GAME_SERVER_VERSION;
            case "uploaded" -> UPLOADED;
            case "enabled_packs" -> ENABLED_PACK;
            case "description" -> DESCRIPTION;
            case "game_mode" -> GAME_MODE;
            case "seed" -> SEED;
            case "world_type" -> WORLD_TYPE;
            default -> UNDEFINED;
         };
      }

      @Override
      public void render(
         GuiGraphics arg0_m82884f0eec284845,
         int arg1_m82884f0eec284845,
         int arg2_m82884f0eec284845,
         int arg3_m82884f0eec284845,
         int arg4_m82884f0eec284845,
         int arg5_m82884f0eec284845,
         int arg6_m82884f0eec284845,
         int arg7_m82884f0eec284845,
         boolean arg8_m82884f0eec284845,
         float arg9_m82884f0eec284845
      ) {
         arg0_m82884f0eec284845.drawString(
            RealmsBackupInfoScreen.this.font, this.translateKey(this.key), arg3_m82884f0eec284845, arg2_m82884f0eec284845, -6250336
         );
         arg0_m82884f0eec284845.drawString(
            RealmsBackupInfoScreen.this.font,
            RealmsBackupInfoScreen.this.checkForSpecificMetadata(this.key, this.value),
            arg3_m82884f0eec284845,
            arg2_m82884f0eec284845 + 12,
            -1
         );
      }

      public BackupInfoListEntry(String arg1_m40a0f899286ee5de, String arg2_m40a0f899286ee5de) {
         this.key = arg1_m40a0f899286ee5de;
         this.value = arg2_m40a0f899286ee5de;
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.key + " " + this.value);
      }
   }
}
