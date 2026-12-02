package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ErrorScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.nbt.NbtException;

@OnlyIn(Dist.CLIENT)
public class WorldSelectionList extends ObjectSelectionList<WorldSelectionList.Entry> {
   public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault());
   static final ResourceLocation ERROR_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/error_highlighted");
   static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("world_list/error");
   static final ResourceLocation MARKED_JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/marked_join_highlighted");
   static final ResourceLocation MARKED_JOIN_SPRITE = ResourceLocation.withDefaultNamespace("world_list/marked_join");
   static final ResourceLocation WARNING_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/warning_highlighted");
   static final ResourceLocation WARNING_SPRITE = ResourceLocation.withDefaultNamespace("world_list/warning");
   static final ResourceLocation JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/join_highlighted");
   static final ResourceLocation JOIN_SPRITE = ResourceLocation.withDefaultNamespace("world_list/join");
   static final Logger LOGGER = LogUtils.getLogger();
   static final Component FROM_NEWER_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.fromNewerVersion1").withStyle(ChatFormatting.RED);
   static final Component FROM_NEWER_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.fromNewerVersion2").withStyle(ChatFormatting.RED);
   static final Component SNAPSHOT_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.snapshot1").withStyle(ChatFormatting.GOLD);
   static final Component SNAPSHOT_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.snapshot2").withStyle(ChatFormatting.GOLD);
   static final Component WORLD_LOCKED_TOOLTIP = Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
   static final Component WORLD_REQUIRES_CONVERSION = Component.translatable("selectWorld.conversion.tooltip").withStyle(ChatFormatting.RED);
   static final Component INCOMPATIBLE_VERSION_TOOLTIP = Component.translatable("selectWorld.incompatible.tooltip").withStyle(ChatFormatting.RED);
   static final Component WORLD_EXPERIMENTAL = Component.translatable("selectWorld.experimental");
   private final SelectWorldScreen screen;
   private CompletableFuture<List<LevelSummary>> pendingLevels;
   @Nullable
   private List<LevelSummary> currentlyDisplayedLevels;
   private String filter;
   private final WorldSelectionList.LoadingHeader loadingHeader;

   @Override
   public boolean keyPressed(int arg0_m97e3cab11a6b0297, int arg1_m97e3cab11a6b0297, int arg2_m97e3cab11a6b0297) {
      if (CommonInputs.selected(arg0_m97e3cab11a6b0297)) {
         Optional<WorldSelectionList.WorldListEntry> local4_1_m97e3cab11a6b0297 = this.getSelectedOpt();
         if (local4_1_m97e3cab11a6b0297.isPresent()) {
            if (local4_1_m97e3cab11a6b0297.get().canJoin()) {
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
               local4_1_m97e3cab11a6b0297.get().joinWorld();
            }

            return true;
         }
      }

      return super.keyPressed(arg0_m97e3cab11a6b0297, arg1_m97e3cab11a6b0297, arg2_m97e3cab11a6b0297);
   }

   private void handleLevelLoadFailure(Component arg0_ma262ae50e81a861b) {
      this.minecraft.setScreen(new ErrorScreen(Component.translatable("selectWorld.unable_to_load"), arg0_ma262ae50e81a861b));
   }

   public WorldSelectionList(
      SelectWorldScreen arg0_m0b2a0e46933c5702,
      Minecraft arg1_m0b2a0e46933c5702,
      int arg2_m0b2a0e46933c5702,
      int arg3_m0b2a0e46933c5702,
      int arg4_m0b2a0e46933c5702,
      int arg5_m0b2a0e46933c5702,
      String arg6_m0b2a0e46933c5702,
      @Nullable WorldSelectionList arg7_m0b2a0e46933c5702
   ) {
      super(arg1_m0b2a0e46933c5702, arg2_m0b2a0e46933c5702, arg3_m0b2a0e46933c5702, arg4_m0b2a0e46933c5702, arg5_m0b2a0e46933c5702);
      this.screen = arg0_m0b2a0e46933c5702;
      this.loadingHeader = new WorldSelectionList.LoadingHeader(arg1_m0b2a0e46933c5702);
      this.filter = arg6_m0b2a0e46933c5702;
      if (arg7_m0b2a0e46933c5702 != null) {
         this.pendingLevels = arg7_m0b2a0e46933c5702.pendingLevels;
      } else {
         this.pendingLevels = this.loadLevels();
      }

      this.handleNewLevels(this.pollLevelsIgnoreErrors());
   }

   public Optional<WorldSelectionList.WorldListEntry> getSelectedOpt() {
      WorldSelectionList.Entry local1_1_m9c3ddce4f5b3f63c = this.getSelected();
      return local1_1_m9c3ddce4f5b3f63c instanceof WorldSelectionList.WorldListEntry local2_2_m9c3ddce4f5b3f63c
         ? Optional.of(local2_2_m9c3ddce4f5b3f63c)
         : Optional.empty();
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m87bbbf489ab3e3b8, int arg1_m87bbbf489ab3e3b8, int arg2_m87bbbf489ab3e3b8, float arg3_m87bbbf489ab3e3b8) {
      List<LevelSummary> local5_1_m87bbbf489ab3e3b8 = this.pollLevelsIgnoreErrors();
      if (local5_1_m87bbbf489ab3e3b8 != this.currentlyDisplayedLevels) {
         this.handleNewLevels(local5_1_m87bbbf489ab3e3b8);
      }

      super.renderWidget(arg0_m87bbbf489ab3e3b8, arg1_m87bbbf489ab3e3b8, arg2_m87bbbf489ab3e3b8, arg3_m87bbbf489ab3e3b8);
   }

   @Nullable
   private List<LevelSummary> pollLevelsIgnoreErrors() {
      try {
         return this.pendingLevels.getNow(null);
      } catch (CancellationException | CompletionException local1_3_md482fb97ea46ae1b) {
         return null;
      }
   }

   private void fillLevels(String arg0_md106aedcca3c8969, List<LevelSummary> arg1_md106aedcca3c8969) {
      this.clearEntries();
      arg0_md106aedcca3c8969 = arg0_md106aedcca3c8969.toLowerCase(Locale.ROOT);

      for (LevelSummary local4_2_md106aedcca3c8969 : arg1_md106aedcca3c8969) {
         if (this.filterAccepts(arg0_md106aedcca3c8969, local4_2_md106aedcca3c8969)) {
            this.addEntry(new WorldSelectionList.WorldListEntry(this, local4_2_md106aedcca3c8969));
         }
      }

      this.notifyListUpdated();
   }

   private void fillLoadingLevels() {
      this.clearEntries();
      this.addEntry(this.loadingHeader);
      this.notifyListUpdated();
   }

   private void handleNewLevels(@Nullable List<LevelSummary> arg0_m05890afa82bf037b) {
      if (arg0_m05890afa82bf037b == null) {
         this.fillLoadingLevels();
      } else {
         this.fillLevels(this.filter, arg0_m05890afa82bf037b);
      }

      this.currentlyDisplayedLevels = arg0_m05890afa82bf037b;
   }

   void reloadWorldList() {
      this.pendingLevels = this.loadLevels();
   }

   public SelectWorldScreen getScreen() {
      return this.screen;
   }

   public void setSelected(@Nullable WorldSelectionList.Entry arg0_m4caa4436c1601dfa) {
      super.setSelected(arg0_m4caa4436c1601dfa);
      this.screen
         .updateButtonStatus(
            arg0_m4caa4436c1601dfa instanceof WorldSelectionList.WorldListEntry local2_1_m4caa4436c1601dfa ? local2_1_m4caa4436c1601dfa.summary : null
         );
   }

   private void notifyListUpdated() {
      this.refreshScrollAmount();
      this.screen.triggerImmediateNarration(true);
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_mab9e646629547327) {
      if (this.children().contains(this.loadingHeader)) {
         this.loadingHeader.updateNarration(arg0_mab9e646629547327);
      } else {
         super.updateWidgetNarration(arg0_mab9e646629547327);
      }
   }

   @Override
   public int getRowWidth() {
      return 270;
   }

   @Override
   protected void clearEntries() {
      this.children().forEach(WorldSelectionList.Entry::close);
      super.clearEntries();
   }

   private CompletableFuture<List<LevelSummary>> loadLevels() {
      LevelStorageSource.LevelCandidates local1_1_m9de5d109ca7b6f8e;
      try {
         local1_1_m9de5d109ca7b6f8e = this.minecraft.getLevelSource().findLevelCandidates();
      } catch (LevelStorageException local2_3_m9de5d109ca7b6f8e) {
         LOGGER.error("Couldn't load level list", local2_3_m9de5d109ca7b6f8e);
         this.handleLevelLoadFailure(local2_3_m9de5d109ca7b6f8e.getMessageComponent());
         return CompletableFuture.completedFuture(List.of());
      }

      if (local1_1_m9de5d109ca7b6f8e.isEmpty()) {
         CreateWorldScreen.openFresh(this.minecraft, null);
         return CompletableFuture.completedFuture(List.of());
      } else {
         return this.minecraft.getLevelSource().loadLevelSummaries(local1_1_m9de5d109ca7b6f8e).exceptionally(arg0_m7ac50314b52d861b -> {
            this.minecraft.delayCrash(CrashReport.forThrowable(arg0_m7ac50314b52d861b, "Couldn't load level list"));
            return List.of();
         });
      }
   }

   public void updateFilter(String arg0_mb373025c8784f98a) {
      if (this.currentlyDisplayedLevels != null && !arg0_mb373025c8784f98a.equals(this.filter)) {
         this.fillLevels(arg0_mb373025c8784f98a, this.currentlyDisplayedLevels);
      }

      this.filter = arg0_mb373025c8784f98a;
   }

   private boolean filterAccepts(String arg0_m8cc6d20c131fc7a6, LevelSummary arg1_m8cc6d20c131fc7a6) {
      return arg1_m8cc6d20c131fc7a6.getLevelName().toLowerCase(Locale.ROOT).contains(arg0_m8cc6d20c131fc7a6)
         || arg1_m8cc6d20c131fc7a6.getLevelId().toLowerCase(Locale.ROOT).contains(arg0_m8cc6d20c131fc7a6);
   }

   @OnlyIn(Dist.CLIENT)
   public abstract static class Entry extends ObjectSelectionList.Entry<WorldSelectionList.Entry> implements AutoCloseable {
      @Override
      public void close() {
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class LoadingHeader extends WorldSelectionList.Entry {
      private static final Component LOADING_LABEL = Component.translatable("selectWorld.loading_list");
      private final Minecraft minecraft;

      @Override
      public Component getNarration() {
         return LOADING_LABEL;
      }

      public LoadingHeader(Minecraft arg0_madc0e3440a1049f9) {
         this.minecraft = arg0_madc0e3440a1049f9;
      }

      @Override
      public void render(
         GuiGraphics arg0_m8548474d1b446cb0,
         int arg1_m8548474d1b446cb0,
         int arg2_m8548474d1b446cb0,
         int arg3_m8548474d1b446cb0,
         int arg4_m8548474d1b446cb0,
         int arg5_m8548474d1b446cb0,
         int arg6_m8548474d1b446cb0,
         int arg7_m8548474d1b446cb0,
         boolean arg8_m8548474d1b446cb0,
         float arg9_m8548474d1b446cb0
      ) {
         int local11_1_m8548474d1b446cb0 = (this.minecraft.screen.width - this.minecraft.font.width(LOADING_LABEL)) / 2;
         int local12_2_m8548474d1b446cb0 = arg2_m8548474d1b446cb0 + (arg5_m8548474d1b446cb0 - 9) / 2;
         arg0_m8548474d1b446cb0.drawString(this.minecraft.font, LOADING_LABEL, local11_1_m8548474d1b446cb0, local12_2_m8548474d1b446cb0, -1);
         String local13_3_m8548474d1b446cb0 = LoadingDotsText.get(Util.getMillis());
         int local14_4_m8548474d1b446cb0 = (this.minecraft.screen.width - this.minecraft.font.width(local13_3_m8548474d1b446cb0)) / 2;
         int local15_5_m8548474d1b446cb0 = local12_2_m8548474d1b446cb0 + 9;
         arg0_m8548474d1b446cb0.drawString(this.minecraft.font, local13_3_m8548474d1b446cb0, local14_4_m8548474d1b446cb0, local15_5_m8548474d1b446cb0, -8355712);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public final class WorldListEntry extends WorldSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final int ICON_HEIGHT = 32;
      private final Minecraft minecraft;
      private final SelectWorldScreen screen;
      final LevelSummary summary;
      private final FaviconTexture icon;
      @Nullable
      private Path iconFile;
      private long lastClickTime;

      @Override
      public Component getNarration() {
         Component local1_1_me0b65f38a33464dd = Component.translatable(
            "narrator.select.world_info", this.summary.getLevelName(), Component.translationArg(new Date(this.summary.getLastPlayed())), this.summary.getInfo()
         );
         if (this.summary.isLocked()) {
            local1_1_me0b65f38a33464dd = CommonComponents.joinForNarration(local1_1_me0b65f38a33464dd, WorldSelectionList.WORLD_LOCKED_TOOLTIP);
         }

         if (this.summary.isExperimental()) {
            local1_1_me0b65f38a33464dd = CommonComponents.joinForNarration(local1_1_me0b65f38a33464dd, WorldSelectionList.WORLD_EXPERIMENTAL);
         }

         return Component.translatable("narrator.select", local1_1_me0b65f38a33464dd);
      }

      private void validateIconFile() {
         if (this.iconFile != null) {
            try {
               BasicFileAttributes local1_2_m919abcf398684c97 = Files.readAttributes(this.iconFile, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
               if (local1_2_m919abcf398684c97.isSymbolicLink()) {
                  List<ForbiddenSymlinkInfo> local2_3_m919abcf398684c97 = this.minecraft.directoryValidator().validateSymlink(this.iconFile);
                  if (!local2_3_m919abcf398684c97.isEmpty()) {
                     WorldSelectionList.LOGGER.warn("{}", ContentValidationException.getMessage(this.iconFile, local2_3_m919abcf398684c97));
                     this.iconFile = null;
                  } else {
                     local1_2_m919abcf398684c97 = Files.readAttributes(this.iconFile, BasicFileAttributes.class);
                  }
               }

               if (!local1_2_m919abcf398684c97.isRegularFile()) {
                  this.iconFile = null;
               }
            } catch (NoSuchFileException local1_8_m919abcf398684c97) {
               this.iconFile = null;
            } catch (IOException local1_11_m919abcf398684c97) {
               WorldSelectionList.LOGGER.error("could not validate symlink", local1_11_m919abcf398684c97);
               this.iconFile = null;
            }
         }
      }

      public void editWorld() {
         this.queueLoadScreen();
         String local1_1_m1cdbf581f7a9eee7 = this.summary.getLevelId();

         LevelStorageSource.LevelStorageAccess local2_2_m1cdbf581f7a9eee7;
         try {
            local2_2_m1cdbf581f7a9eee7 = this.minecraft.getLevelSource().validateAndCreateAccess(local1_1_m1cdbf581f7a9eee7);
         } catch (IOException local3_4_m1cdbf581f7a9eee7) {
            SystemToast.onWorldAccessFailure(this.minecraft, local1_1_m1cdbf581f7a9eee7);
            WorldSelectionList.LOGGER.error("Failed to access level {}", local1_1_m1cdbf581f7a9eee7, local3_4_m1cdbf581f7a9eee7);
            WorldSelectionList.this.reloadWorldList();
            return;
         } catch (ContentValidationException local3_6_m1cdbf581f7a9eee7) {
            WorldSelectionList.LOGGER.warn("{}", local3_6_m1cdbf581f7a9eee7.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
            return;
         }

         EditWorldScreen local3_8_m1cdbf581f7a9eee7;
         try {
            local3_8_m1cdbf581f7a9eee7 = EditWorldScreen.create(this.minecraft, local2_2_m1cdbf581f7a9eee7, arg1_ma4a7a7f40e3ba5da -> {
               local2_2_m1cdbf581f7a9eee7.safeClose();
               if (arg1_ma4a7a7f40e3ba5da) {
                  WorldSelectionList.this.reloadWorldList();
               }

               this.minecraft.setScreen(this.screen);
            });
         } catch (net.minecraft.nbt.NbtException | ReportedNbtException | IOException local4_10_m1cdbf581f7a9eee7) {
            local2_2_m1cdbf581f7a9eee7.safeClose();
            SystemToast.onWorldAccessFailure(this.minecraft, local1_1_m1cdbf581f7a9eee7);
            WorldSelectionList.LOGGER.error("Failed to load world data {}", local1_1_m1cdbf581f7a9eee7, local4_10_m1cdbf581f7a9eee7);
            WorldSelectionList.this.reloadWorldList();
            return;
         }

         this.minecraft.setScreen(local3_8_m1cdbf581f7a9eee7);
      }

      @Override
      public void close() {
         this.icon.close();
      }

      public String getLevelName() {
         return this.summary.getLevelName();
      }

      @Override
      public void render(
         GuiGraphics arg0_m9c505d6581187e40,
         int arg1_m9c505d6581187e40,
         int arg2_m9c505d6581187e40,
         int arg3_m9c505d6581187e40,
         int arg4_m9c505d6581187e40,
         int arg5_m9c505d6581187e40,
         int arg6_m9c505d6581187e40,
         int arg7_m9c505d6581187e40,
         boolean arg8_m9c505d6581187e40,
         float arg9_m9c505d6581187e40
      ) {
         String local11_1_m9c505d6581187e40 = this.summary.getLevelName();
         String local12_2_m9c505d6581187e40 = this.summary.getLevelId();
         long local13_3_m9c505d6581187e40 = this.summary.getLastPlayed();
         if (local13_3_m9c505d6581187e40 != -1L) {
            local12_2_m9c505d6581187e40 = local12_2_m9c505d6581187e40
               + " ("
               + WorldSelectionList.DATE_FORMAT.format(Instant.ofEpochMilli(local13_3_m9c505d6581187e40))
               + ")";
         }

         if (StringUtils.isEmpty(local11_1_m9c505d6581187e40)) {
            local11_1_m9c505d6581187e40 = I18n.get("selectWorld.world") + " " + (arg1_m9c505d6581187e40 + 1);
         }

         Component local15_6_m9c505d6581187e40 = this.summary.getInfo();
         arg0_m9c505d6581187e40.drawString(this.minecraft.font, local11_1_m9c505d6581187e40, arg3_m9c505d6581187e40 + 32 + 3, arg2_m9c505d6581187e40 + 1, -1);
         arg0_m9c505d6581187e40.drawString(
            this.minecraft.font, local12_2_m9c505d6581187e40, arg3_m9c505d6581187e40 + 32 + 3, arg2_m9c505d6581187e40 + 9 + 3, -8355712
         );
         arg0_m9c505d6581187e40.drawString(
            this.minecraft.font, local15_6_m9c505d6581187e40, arg3_m9c505d6581187e40 + 32 + 3, arg2_m9c505d6581187e40 + 9 + 9 + 3, -8355712
         );
         arg0_m9c505d6581187e40.blit(
            RenderType::guiTextured, this.icon.textureLocation(), arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 0.0F, 0.0F, 32, 32, 32, 32
         );
         if (this.minecraft.options.touchscreen().get() || arg8_m9c505d6581187e40) {
            arg0_m9c505d6581187e40.fill(arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, arg3_m9c505d6581187e40 + 32, arg2_m9c505d6581187e40 + 32, -1601138544);
            int local16_8_m9c505d6581187e40 = arg6_m9c505d6581187e40 - arg3_m9c505d6581187e40;
            boolean local17_11_m9c505d6581187e40 = local16_8_m9c505d6581187e40 < 32;
            ResourceLocation local18_14_m9c505d6581187e40 = local17_11_m9c505d6581187e40
               ? WorldSelectionList.JOIN_HIGHLIGHTED_SPRITE
               : WorldSelectionList.JOIN_SPRITE;
            ResourceLocation local19_17_m9c505d6581187e40 = local17_11_m9c505d6581187e40
               ? WorldSelectionList.WARNING_HIGHLIGHTED_SPRITE
               : WorldSelectionList.WARNING_SPRITE;
            ResourceLocation local20_20_m9c505d6581187e40 = local17_11_m9c505d6581187e40
               ? WorldSelectionList.ERROR_HIGHLIGHTED_SPRITE
               : WorldSelectionList.ERROR_SPRITE;
            ResourceLocation local21_23_m9c505d6581187e40 = local17_11_m9c505d6581187e40
               ? WorldSelectionList.MARKED_JOIN_HIGHLIGHTED_SPRITE
               : WorldSelectionList.MARKED_JOIN_SPRITE;
            if (this.summary instanceof LevelSummary.SymlinkLevelSummary || this.summary instanceof LevelSummary.CorruptedLevelSummary) {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local20_20_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local21_23_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               return;
            }

            if (this.summary.isLocked()) {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local20_20_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               if (local17_11_m9c505d6581187e40) {
                  this.screen.setTooltipForNextRenderPass(this.minecraft.font.split(WorldSelectionList.WORLD_LOCKED_TOOLTIP, 175));
               }
            } else if (this.summary.requiresManualConversion()) {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local20_20_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               if (local17_11_m9c505d6581187e40) {
                  this.screen.setTooltipForNextRenderPass(this.minecraft.font.split(WorldSelectionList.WORLD_REQUIRES_CONVERSION, 175));
               }
            } else if (!this.summary.isCompatible()) {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local20_20_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               if (local17_11_m9c505d6581187e40) {
                  this.screen.setTooltipForNextRenderPass(this.minecraft.font.split(WorldSelectionList.INCOMPATIBLE_VERSION_TOOLTIP, 175));
               }
            } else if (this.summary.shouldBackup()) {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local21_23_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
               if (this.summary.isDowngrade()) {
                  arg0_m9c505d6581187e40.blitSprite(
                     RenderType::guiTextured, local20_20_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32
                  );
                  if (local17_11_m9c505d6581187e40) {
                     this.screen
                        .setTooltipForNextRenderPass(
                           ImmutableList.of(
                              WorldSelectionList.FROM_NEWER_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.FROM_NEWER_TOOLTIP_2.getVisualOrderText()
                           )
                        );
                  }
               } else if (!SharedConstants.getCurrentVersion().isStable()) {
                  arg0_m9c505d6581187e40.blitSprite(
                     RenderType::guiTextured, local19_17_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32
                  );
                  if (local17_11_m9c505d6581187e40) {
                     this.screen
                        .setTooltipForNextRenderPass(
                           ImmutableList.of(
                              WorldSelectionList.SNAPSHOT_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.SNAPSHOT_TOOLTIP_2.getVisualOrderText()
                           )
                        );
                  }
               }
            } else {
               arg0_m9c505d6581187e40.blitSprite(RenderType::guiTextured, local18_14_m9c505d6581187e40, arg3_m9c505d6581187e40, arg2_m9c505d6581187e40, 32, 32);
            }
         }
      }

      public void deleteWorld() {
         this.minecraft
            .setScreen(
               new ConfirmScreen(
                  arg0_me7ff1b5ab5daa631 -> {
                     if (arg0_me7ff1b5ab5daa631) {
                        this.minecraft.setScreen(new ProgressScreen(true));
                        this.doDeleteWorld();
                     }

                     this.minecraft.setScreen(this.screen);
                  },
                  Component.translatable("selectWorld.deleteQuestion"),
                  Component.translatable("selectWorld.deleteWarning", this.summary.getLevelName()),
                  Component.translatable("selectWorld.deleteButton"),
                  CommonComponents.GUI_CANCEL
               )
            );
      }

      public boolean canJoin() {
         return this.summary.primaryActionActive();
      }

      public WorldListEntry(WorldSelectionList arg1_m39e3e25cbf24fc78, LevelSummary arg2_m39e3e25cbf24fc78) {
         this.minecraft = arg1_m39e3e25cbf24fc78.minecraft;
         this.screen = arg1_m39e3e25cbf24fc78.getScreen();
         this.summary = arg2_m39e3e25cbf24fc78;
         this.icon = FaviconTexture.forWorld(this.minecraft.getTextureManager(), arg2_m39e3e25cbf24fc78.getLevelId());
         this.iconFile = arg2_m39e3e25cbf24fc78.getIcon();
         this.validateIconFile();
         this.loadIcon();
      }

      private void loadIcon() {
         boolean local1_3_m81bc1f0c2dcf72f2 = this.iconFile != null && Files.isRegularFile(this.iconFile);
         if (local1_3_m81bc1f0c2dcf72f2) {
            try (InputStream local2_5_m81bc1f0c2dcf72f2 = Files.newInputStream(this.iconFile)) {
               this.icon.upload(NativeImage.read(local2_5_m81bc1f0c2dcf72f2));
            } catch (Throwable local2_14_m81bc1f0c2dcf72f2) {
               WorldSelectionList.LOGGER.error("Invalid icon for world {}", this.summary.getLevelId(), local2_14_m81bc1f0c2dcf72f2);
               this.iconFile = null;
            }
         } else {
            this.icon.clear();
         }
      }

      private void queueLoadScreen() {
         this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("selectWorld.data_read")));
      }

      public void joinWorld() {
         if (this.summary.primaryActionActive()) {
            if (this.summary instanceof LevelSummary.SymlinkLevelSummary) {
               this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
            } else {
               this.minecraft.createWorldOpenFlows().openWorld(this.summary.getLevelId(), () -> {
                  WorldSelectionList.this.reloadWorldList();
                  this.minecraft.setScreen(this.screen);
               });
            }
         }
      }

      public void doDeleteWorld() {
         LevelStorageSource local1_1_m5583c34d099ae163 = this.minecraft.getLevelSource();
         String local2_2_m5583c34d099ae163 = this.summary.getLevelId();

         try (LevelStorageSource.LevelStorageAccess local3_3_m5583c34d099ae163 = local1_1_m5583c34d099ae163.createAccess(local2_2_m5583c34d099ae163)) {
            local3_3_m5583c34d099ae163.deleteLevel();
         } catch (IOException local3_12_m5583c34d099ae163) {
            SystemToast.onWorldDeleteFailure(this.minecraft, local2_2_m5583c34d099ae163);
            WorldSelectionList.LOGGER.error("Failed to delete world {}", local2_2_m5583c34d099ae163, local3_12_m5583c34d099ae163);
         }

         WorldSelectionList.this.reloadWorldList();
      }

      @Override
      public boolean mouseClicked(double arg0_m1ec0916a475c06ca, double arg1_m1ec0916a475c06ca, int arg2_m1ec0916a475c06ca) {
         if (!this.summary.primaryActionActive()) {
            return true;
         }

         WorldSelectionList.this.setSelected(this);
         if (!(arg0_m1ec0916a475c06ca - WorldSelectionList.this.getRowLeft() <= 32.0) && Util.getMillis() - this.lastClickTime >= 250L) {
            this.lastClickTime = Util.getMillis();
            return super.mouseClicked(arg0_m1ec0916a475c06ca, arg1_m1ec0916a475c06ca, arg2_m1ec0916a475c06ca);
         }

         if (this.canJoin()) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            this.joinWorld();
         }

         return true;
      }

      public void recreateWorld() {
         this.queueLoadScreen();

         try (LevelStorageSource.LevelStorageAccess local1_2_m50796f979388c04d = this.minecraft
               .getLevelSource()
               .validateAndCreateAccess(this.summary.getLevelId())) {
            Pair<LevelSettings, WorldCreationContext> local2_3_m50796f979388c04d = this.minecraft
               .createWorldOpenFlows()
               .recreateWorldData(local1_2_m50796f979388c04d);
            LevelSettings local3_4_m50796f979388c04d = local2_3_m50796f979388c04d.getFirst();
            WorldCreationContext local4_5_m50796f979388c04d = local2_3_m50796f979388c04d.getSecond();
            Path local5_6_m50796f979388c04d = CreateWorldScreen.createTempDataPackDirFromExistingWorld(
               local1_2_m50796f979388c04d.getLevelPath(LevelResource.DATAPACK_DIR), this.minecraft
            );
            local4_5_m50796f979388c04d.validate();
            if (local4_5_m50796f979388c04d.options().isOldCustomizedWorld()) {
               this.minecraft
                  .setScreen(
                     new ConfirmScreen(
                        arg3_m47d86c5ca401402f -> this.minecraft
                           .setScreen(
                              arg3_m47d86c5ca401402f
                                 ? CreateWorldScreen.createFromExisting(
                                    this.minecraft, this.screen, local3_4_m50796f979388c04d, local4_5_m50796f979388c04d, local5_6_m50796f979388c04d
                                 )
                                 : this.screen
                           ),
                        Component.translatable("selectWorld.recreate.customized.title"),
                        Component.translatable("selectWorld.recreate.customized.text"),
                        CommonComponents.GUI_PROCEED,
                        CommonComponents.GUI_CANCEL
                     )
                  );
            } else {
               this.minecraft
                  .setScreen(
                     CreateWorldScreen.createFromExisting(
                        this.minecraft, this.screen, local3_4_m50796f979388c04d, local4_5_m50796f979388c04d, local5_6_m50796f979388c04d
                     )
                  );
            }
         } catch (ContentValidationException local1_16_m50796f979388c04d) {
            WorldSelectionList.LOGGER.warn("{}", local1_16_m50796f979388c04d.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
         } catch (Exception local1_19_m50796f979388c04d) {
            WorldSelectionList.LOGGER.error("Unable to recreate world", local1_19_m50796f979388c04d);
            this.minecraft
               .setScreen(
                  new AlertScreen(
                     () -> this.minecraft.setScreen(this.screen),
                     Component.translatable("selectWorld.recreate.error.title"),
                     Component.translatable("selectWorld.recreate.error.text")
                  )
               );
         }
      }
   }
}
