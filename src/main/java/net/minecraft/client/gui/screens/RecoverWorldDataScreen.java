package net.minecraft.client.gui.screens;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Instant;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonLinks;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.nbt.NbtException;

@OnlyIn(Dist.CLIENT)
public class RecoverWorldDataScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SCREEN_SIDE_MARGIN = 25;
   private static final Component TITLE = Component.translatable("recover_world.title").withStyle(ChatFormatting.BOLD);
   private static final Component BUGTRACKER_BUTTON = Component.translatable("recover_world.bug_tracker");
   private static final Component RESTORE_BUTTON = Component.translatable("recover_world.restore");
   private static final Component NO_FALLBACK_TOOLTIP = Component.translatable("recover_world.no_fallback");
   private static final Component DONE_TITLE = Component.translatable("recover_world.done.title");
   private static final Component DONE_SUCCESS = Component.translatable("recover_world.done.success");
   private static final Component DONE_FAILED = Component.translatable("recover_world.done.failed");
   private static final Component NO_ISSUES = Component.translatable("recover_world.issue.none").withStyle(ChatFormatting.GREEN);
   private static final Component MISSING_FILE = Component.translatable("recover_world.issue.missing_file").withStyle(ChatFormatting.RED);
   private final BooleanConsumer callback;
   private final LinearLayout layout = LinearLayout.vertical().spacing(8);
   private final Component message;
   private final MultiLineTextWidget messageWidget;
   private final MultiLineTextWidget issuesWidget;
   private final LevelStorageSource.LevelStorageAccess storageAccess;

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), this.message);
   }

   private Component buildInfo(
      LevelStorageSource.LevelStorageAccess arg0_m972669d6a3ca4e4e, boolean arg1_m972669d6a3ca4e4e, @Nullable Exception arg2_m972669d6a3ca4e4e
   ) {
      if (arg1_m972669d6a3ca4e4e && arg2_m972669d6a3ca4e4e instanceof FileNotFoundException) {
         return Component.empty();
      }

      MutableComponent local4_2_m972669d6a3ca4e4e = Component.empty();
      Instant local5_3_m972669d6a3ca4e4e = arg0_m972669d6a3ca4e4e.getFileModificationTime(arg1_m972669d6a3ca4e4e);
      MutableComponent local6_6_m972669d6a3ca4e4e = local5_3_m972669d6a3ca4e4e != null
         ? Component.literal(WorldSelectionList.DATE_FORMAT.format(local5_3_m972669d6a3ca4e4e))
         : Component.translatable("recover_world.state_entry.unknown");
      local4_2_m972669d6a3ca4e4e.append(Component.translatable("recover_world.state_entry", local6_6_m972669d6a3ca4e4e.withStyle(ChatFormatting.GRAY)));
      if (arg2_m972669d6a3ca4e4e == null) {
         local4_2_m972669d6a3ca4e4e.append(NO_ISSUES);
      } else if (arg2_m972669d6a3ca4e4e instanceof FileNotFoundException) {
         local4_2_m972669d6a3ca4e4e.append(MISSING_FILE);
      } else if (arg2_m972669d6a3ca4e4e instanceof ReportedNbtException) {
         local4_2_m972669d6a3ca4e4e.append(Component.literal(arg2_m972669d6a3ca4e4e.getCause().toString()).withStyle(ChatFormatting.RED));
      } else {
         local4_2_m972669d6a3ca4e4e.append(Component.literal(arg2_m972669d6a3ca4e4e.toString()).withStyle(ChatFormatting.RED));
      }

      return local4_2_m972669d6a3ca4e4e;
   }

   @Override
   public void onClose() {
      this.callback.accept(false);
   }

   @Override
   protected void repositionElements() {
      this.issuesWidget.setMaxWidth(this.width - 50);
      this.messageWidget.setMaxWidth(this.width - 50);
      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   protected void init() {
      super.init();
      this.repositionElements();
   }

   private void attemptRestore(Minecraft arg0_m6d14414579bf3f7e) {
      Exception local2_1_m6d14414579bf3f7e = this.collectIssue(this.storageAccess, false);
      Exception local3_2_m6d14414579bf3f7e = this.collectIssue(this.storageAccess, true);
      if (local2_1_m6d14414579bf3f7e != null && local3_2_m6d14414579bf3f7e == null) {
         arg0_m6d14414579bf3f7e.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("recover_world.restoring")));
         EditWorldScreen.makeBackupAndShowToast(this.storageAccess);
         if (this.storageAccess.restoreLevelDataFromOld()) {
            arg0_m6d14414579bf3f7e.setScreen(
               new ConfirmScreen(this.callback, DONE_TITLE, DONE_SUCCESS, CommonComponents.GUI_CONTINUE, CommonComponents.GUI_BACK)
            );
         } else {
            arg0_m6d14414579bf3f7e.setScreen(new AlertScreen(() -> this.callback.accept(false), DONE_TITLE, DONE_FAILED));
         }
      } else {
         LOGGER.error(
            "Failed to recover world, files not as expected. level.dat: {}, level.dat_old: {}",
            local2_1_m6d14414579bf3f7e != null ? local2_1_m6d14414579bf3f7e.getMessage() : "no issues",
            local3_2_m6d14414579bf3f7e != null ? local3_2_m6d14414579bf3f7e.getMessage() : "no issues"
         );
         arg0_m6d14414579bf3f7e.setScreen(new AlertScreen(() -> this.callback.accept(false), DONE_TITLE, DONE_FAILED));
      }
   }

   public RecoverWorldDataScreen(
      Minecraft arg0_m6c13f9e69f88aa98, BooleanConsumer arg1_m6c13f9e69f88aa98, LevelStorageSource.LevelStorageAccess arg2_m6c13f9e69f88aa98
   ) {
      super(TITLE);
      this.callback = arg1_m6c13f9e69f88aa98;
      this.message = Component.translatable("recover_world.message", Component.literal(arg2_m6c13f9e69f88aa98.getLevelId()).withStyle(ChatFormatting.GRAY));
      this.messageWidget = new MultiLineTextWidget(this.message, arg0_m6c13f9e69f88aa98.font);
      this.storageAccess = arg2_m6c13f9e69f88aa98;
      Exception local4_1_m6c13f9e69f88aa98 = this.collectIssue(arg2_m6c13f9e69f88aa98, false);
      Exception local5_2_m6c13f9e69f88aa98 = this.collectIssue(arg2_m6c13f9e69f88aa98, true);
      Component local6_3_m6c13f9e69f88aa98 = Component.empty()
         .append(this.buildInfo(arg2_m6c13f9e69f88aa98, false, local4_1_m6c13f9e69f88aa98))
         .append("\n")
         .append(this.buildInfo(arg2_m6c13f9e69f88aa98, true, local5_2_m6c13f9e69f88aa98));
      this.issuesWidget = new MultiLineTextWidget(local6_3_m6c13f9e69f88aa98, arg0_m6c13f9e69f88aa98.font);
      boolean local7_6_m6c13f9e69f88aa98 = local4_1_m6c13f9e69f88aa98 != null && local5_2_m6c13f9e69f88aa98 == null;
      this.layout.defaultCellSetting().alignHorizontallyCenter();
      this.layout.addChild(new StringWidget(this.title, arg0_m6c13f9e69f88aa98.font));
      this.layout.addChild(this.messageWidget.setCentered(true));
      this.layout.addChild(this.issuesWidget);
      LinearLayout local8_7_m6c13f9e69f88aa98 = LinearLayout.horizontal().spacing(5);
      local8_7_m6c13f9e69f88aa98.addChild(
         Button.builder(BUGTRACKER_BUTTON, ConfirmLinkScreen.confirmLink(this, CommonLinks.SNAPSHOT_BUGS_FEEDBACK)).size(120, 20).build()
      );
      local8_7_m6c13f9e69f88aa98.addChild(
            Button.builder(RESTORE_BUTTON, arg1_m113faea7da1d5f2a -> this.attemptRestore(arg0_m6c13f9e69f88aa98))
               .size(120, 20)
               .tooltip(local7_6_m6c13f9e69f88aa98 ? null : Tooltip.create(NO_FALLBACK_TOOLTIP))
               .build()
         )
         .active = local7_6_m6c13f9e69f88aa98;
      this.layout.addChild(local8_7_m6c13f9e69f88aa98);
      this.layout.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_m44fb1a36da6eef27 -> this.onClose()).size(120, 20).build());
      this.layout.visitWidgets(this::addRenderableWidget);
   }

   @Nullable
   private Exception collectIssue(LevelStorageSource.LevelStorageAccess arg0_m4636e7bd8bf6087c, boolean arg1_m4636e7bd8bf6087c) {
      try {
         if (!arg1_m4636e7bd8bf6087c) {
            arg0_m4636e7bd8bf6087c.getSummary(arg0_m4636e7bd8bf6087c.getDataTag());
         } else {
            arg0_m4636e7bd8bf6087c.getSummary(arg0_m4636e7bd8bf6087c.getDataTagFallback());
         }

         return null;
      } catch (net.minecraft.nbt.NbtException | ReportedNbtException | IOException local3_5_m4636e7bd8bf6087c) {
         return local3_5_m4636e7bd8bf6087c;
      }
   }
}
