package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import net.minecraft.nbt.NbtException;

@OnlyIn(Dist.CLIENT)
public class EditWorldScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component NAME_LABEL = Component.translatable("selectWorld.enterName").withStyle(ChatFormatting.GRAY);
   private static final Component RESET_ICON_BUTTON = Component.translatable("selectWorld.edit.resetIcon");
   private static final Component FOLDER_BUTTON = Component.translatable("selectWorld.edit.openFolder");
   private static final Component BACKUP_BUTTON = Component.translatable("selectWorld.edit.backup");
   private static final Component BACKUP_FOLDER_BUTTON = Component.translatable("selectWorld.edit.backupFolder");
   private static final Component OPTIMIZE_BUTTON = Component.translatable("selectWorld.edit.optimize");
   private static final Component OPTIMIZE_TITLE = Component.translatable("optimizeWorld.confirm.title");
   private static final Component OPTIMIIZE_DESCRIPTION = Component.translatable("optimizeWorld.confirm.description");
   private static final Component OPTIMIIZE_CONFIRMATION = Component.translatable("optimizeWorld.confirm.proceed");
   private static final Component SAVE_BUTTON = Component.translatable("selectWorld.edit.save");
   private static final int DEFAULT_WIDTH = 200;
   private static final int VERTICAL_SPACING = 4;
   private static final int HALF_WIDTH = 98;
   private final LinearLayout layout = LinearLayout.vertical().spacing(5);
   private final BooleanConsumer callback;
   private final LevelStorageSource.LevelStorageAccess levelAccess;
   private final EditBox nameEdit;

   public static boolean makeBackupAndShowToast(LevelStorageSource.LevelStorageAccess arg0_m853832620c6bb1f1) {
      long local1_1_m853832620c6bb1f1 = 0L;
      IOException local3_2_m853832620c6bb1f1 = null;

      try {
         local1_1_m853832620c6bb1f1 = arg0_m853832620c6bb1f1.makeWorldBackup();
      } catch (IOException local4_5_m853832620c6bb1f1) {
         local3_2_m853832620c6bb1f1 = local4_5_m853832620c6bb1f1;
      }

      if (local3_2_m853832620c6bb1f1 != null) {
         Component local4_7_m853832620c6bb1f1 = Component.translatable("selectWorld.edit.backupFailed");
         Component local5_8_m853832620c6bb1f1 = Component.literal(local3_2_m853832620c6bb1f1.getMessage());
         Minecraft.getInstance()
            .getToastManager()
            .addToast(new SystemToast(SystemToast.SystemToastId.WORLD_BACKUP, local4_7_m853832620c6bb1f1, local5_8_m853832620c6bb1f1));
         return false;
      } else {
         Component local4_10_m853832620c6bb1f1 = Component.translatable("selectWorld.edit.backupCreated", arg0_m853832620c6bb1f1.getLevelId());
         Component local5_11_m853832620c6bb1f1 = Component.translatable("selectWorld.edit.backupSize", Mth.ceil(local1_1_m853832620c6bb1f1 / 1048576.0));
         Minecraft.getInstance()
            .getToastManager()
            .addToast(new SystemToast(SystemToast.SystemToastId.WORLD_BACKUP, local4_10_m853832620c6bb1f1, local5_11_m853832620c6bb1f1));
         return true;
      }
   }

   @Override
   public void onClose() {
      this.callback.accept(false);
   }

   private EditWorldScreen(
      Minecraft arg0_mdab5841dc2dc8c6a,
      LevelStorageSource.LevelStorageAccess arg1_mdab5841dc2dc8c6a,
      String arg2_mdab5841dc2dc8c6a,
      BooleanConsumer arg3_mdab5841dc2dc8c6a
   ) {
      super(Component.translatable("selectWorld.edit.title"));
      this.callback = arg3_mdab5841dc2dc8c6a;
      this.levelAccess = arg1_mdab5841dc2dc8c6a;
      Font local5_1_mdab5841dc2dc8c6a = arg0_mdab5841dc2dc8c6a.font;
      this.layout.addChild(new SpacerElement(200, 20));
      this.layout.addChild(new StringWidget(NAME_LABEL, local5_1_mdab5841dc2dc8c6a));
      this.nameEdit = this.layout.addChild(new EditBox(local5_1_mdab5841dc2dc8c6a, 200, 20, NAME_LABEL));
      this.nameEdit.setValue(arg2_mdab5841dc2dc8c6a);
      LinearLayout local6_2_mdab5841dc2dc8c6a = LinearLayout.horizontal().spacing(4);
      Button local7_3_mdab5841dc2dc8c6a = local6_2_mdab5841dc2dc8c6a.addChild(
         Button.builder(SAVE_BUTTON, arg0_ma3337063b7fc397a -> this.onRename(this.nameEdit.getValue())).width(98).build()
      );
      local6_2_mdab5841dc2dc8c6a.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_m6acc70f4782ac520 -> this.onClose()).width(98).build());
      this.nameEdit.setResponder(arg1_md971d168d80b3c55 -> local7_3_mdab5841dc2dc8c6a.active = !StringUtil.isBlank(arg1_md971d168d80b3c55));
      this.layout.addChild(Button.builder(RESET_ICON_BUTTON, arg1_m394fa6f3d15b4257 -> {
         arg1_mdab5841dc2dc8c6a.getIconFile().ifPresent(arg0_mf342e1011ab51009 -> FileUtils.deleteQuietly(arg0_mf342e1011ab51009.toFile()));
         arg1_m394fa6f3d15b4257.active = false;
      }).width(200).build()).active = arg1_mdab5841dc2dc8c6a.getIconFile()
         .filter(arg0_m8f91a6f68c949a3f -> Files.isRegularFile(arg0_m8f91a6f68c949a3f))
         .isPresent();
      this.layout
         .addChild(
            Button.builder(FOLDER_BUTTON, arg1_m8042ccf067897fcf -> Util.getPlatform().openPath(arg1_mdab5841dc2dc8c6a.getLevelPath(LevelResource.ROOT)))
               .width(200)
               .build()
         );
      this.layout.addChild(Button.builder(BACKUP_BUTTON, arg1_m0c86aabd184c6b57 -> {
         boolean local3_1_m0c86aabd184c6b57 = makeBackupAndShowToast(arg1_mdab5841dc2dc8c6a);
         this.callback.accept(!local3_1_m0c86aabd184c6b57);
      }).width(200).build());
      this.layout.addChild(Button.builder(BACKUP_FOLDER_BUTTON, arg1_m9f6667067c0df3e0 -> {
         LevelStorageSource local2_1_m9f6667067c0df3e0 = arg0_mdab5841dc2dc8c6a.getLevelSource();
         Path local3_2_m9f6667067c0df3e0 = local2_1_m9f6667067c0df3e0.getBackupPath();

         try {
            FileUtil.createDirectoriesSafe(local3_2_m9f6667067c0df3e0);
         } catch (IOException local4_5_m9f6667067c0df3e0) {
            throw new RuntimeException(local4_5_m9f6667067c0df3e0);
         }

         Util.getPlatform().openPath(local3_2_m9f6667067c0df3e0);
      }).width(200).build());
      this.layout
         .addChild(
            Button.builder(
                  OPTIMIZE_BUTTON,
                  arg2_mcd1162470b644a0d -> arg0_mdab5841dc2dc8c6a.setScreen(
                     new BackupConfirmScreen(
                        () -> arg0_mdab5841dc2dc8c6a.setScreen(this),
                        (arg2_m793c633478cb9522, arg3_m793c633478cb9522) -> {
                           if (arg2_m793c633478cb9522) {
                              makeBackupAndShowToast(arg1_mdab5841dc2dc8c6a);
                           }

                           arg0_mdab5841dc2dc8c6a.setScreen(
                              OptimizeWorldScreen.create(
                                 arg0_mdab5841dc2dc8c6a, this.callback, arg0_mdab5841dc2dc8c6a.getFixerUpper(), arg1_mdab5841dc2dc8c6a, arg3_m793c633478cb9522
                              )
                           );
                        },
                        OPTIMIZE_TITLE,
                        OPTIMIIZE_DESCRIPTION,
                        OPTIMIIZE_CONFIRMATION,
                        true
                     )
                  )
               )
               .width(200)
               .build()
         );
      this.layout.addChild(new SpacerElement(200, 20));
      this.layout.addChild(local6_2_mdab5841dc2dc8c6a);
      this.layout.visitWidgets(arg0_m6c8aca0dd0322374 -> {
         AbstractWidget local2_1_m6c8aca0dd0322374 = this.addRenderableWidget(arg0_m6c8aca0dd0322374);
      });
   }

   @Override
   protected void init() {
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameEdit);
   }

   public static EditWorldScreen create(
      Minecraft arg0_md8d567131d153d66, LevelStorageSource.LevelStorageAccess arg1_md8d567131d153d66, BooleanConsumer arg2_md8d567131d153d66
   ) throws IOException {
      LevelSummary local3_1_md8d567131d153d66 = arg1_md8d567131d153d66.getSummary(arg1_md8d567131d153d66.getDataTag());
      return new EditWorldScreen(arg0_md8d567131d153d66, arg1_md8d567131d153d66, local3_1_md8d567131d153d66.getLevelName(), arg2_md8d567131d153d66);
   }

   @Override
   public void render(GuiGraphics arg0_m7ef9c73a84c817c6, int arg1_m7ef9c73a84c817c6, int arg2_m7ef9c73a84c817c6, float arg3_m7ef9c73a84c817c6) {
      super.render(arg0_m7ef9c73a84c817c6, arg1_m7ef9c73a84c817c6, arg2_m7ef9c73a84c817c6, arg3_m7ef9c73a84c817c6);
      arg0_m7ef9c73a84c817c6.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
   }

   private void onRename(String arg0_m7850adae53053556) {
      try {
         this.levelAccess.renameLevel(arg0_m7850adae53053556);
      } catch (net.minecraft.nbt.NbtException | ReportedNbtException | IOException local2_3_m7850adae53053556) {
         LOGGER.error("Failed to access world '{}'", this.levelAccess.getLevelId(), local2_3_m7850adae53053556);
         SystemToast.onWorldAccessFailure(this.minecraft, this.levelAccess.getLevelId());
      }

      this.callback.accept(true);
   }
}
