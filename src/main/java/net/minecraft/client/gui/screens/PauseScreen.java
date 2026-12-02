package net.minecraft.client.gui.screens;

import com.mojang.realmsclient.RealmsMainScreen;
import java.net.URI;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerLinksScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.GameOptionsScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import sg.ServerBrowserScreen;

@OnlyIn(Dist.CLIENT)
public class PauseScreen extends Screen {
   private static final ResourceLocation DRAFT_REPORT_SPRITE = ResourceLocation.withDefaultNamespace("icon/draft_report");
   private static final int COLUMNS = 2;
   private static final int MENU_PADDING_TOP = 50;
   private static final int BUTTON_PADDING = 4;
   private static final int BUTTON_WIDTH_FULL = 204;
   private static final int BUTTON_WIDTH_HALF = 98;
   private static final Component RETURN_TO_GAME = Component.translatable("menu.returnToGame");
   private static final Component ADVANCEMENTS = Component.translatable("gui.advancements");
   private static final Component STATS = Component.translatable("gui.stats");
   private static final Component SEND_FEEDBACK = Component.translatable("menu.sendFeedback");
   private static final Component REPORT_BUGS = Component.translatable("menu.reportBugs");
   private static final Component FEEDBACK_SUBSCREEN = Component.translatable("menu.feedback");
   private static final Component SERVER_LINKS = Component.translatable("menu.server_links");
   private static final Component OPTIONS = Component.translatable("menu.options");
   private static final Component SHARE_TO_LAN = Component.translatable("menu.shareToLan");
   private static final Component PLAYER_REPORTING = Component.translatable("menu.playerReporting");
   private static final Component RETURN_TO_MENU = Component.translatable("menu.returnToMenu");
   private static final Component SAVING_LEVEL = Component.translatable("menu.savingLevel");
   private static final Component GAME = Component.translatable("menu.game");
   private static final Component PAUSED = Component.translatable("menu.paused");
   private final boolean showPauseMenu;
   @Nullable
   private Button disconnectButton;

   public boolean showsPauseMenu() {
      return this.showPauseMenu;
   }

   private void onDisconnect() {
      boolean local1_1_ma7d0f30a4dcfe93c = this.minecraft.isLocalServer();
      ServerData local2_2_ma7d0f30a4dcfe93c = this.minecraft.getCurrentServer();
      this.minecraft.level.disconnect();
      TitleScreen local3_3_ma7d0f30a4dcfe93c = new TitleScreen();
      if (local1_1_ma7d0f30a4dcfe93c) {
         this.minecraft.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(SAVING_LEVEL));
         this.minecraft.setScreen(local3_3_ma7d0f30a4dcfe93c);
      } else {
         Screen local4_7_ma7d0f30a4dcfe93c = local2_2_ma7d0f30a4dcfe93c != null && local2_2_ma7d0f30a4dcfe93c.isRealm()
            ? new RealmsMainScreen(local3_3_ma7d0f30a4dcfe93c)
            : new sg.ServerBrowserScreen(local3_3_ma7d0f30a4dcfe93c);
         this.minecraft.disconnect(local4_7_ma7d0f30a4dcfe93c, false);
      }
   }

   private Button openScreenButton(Component arg0_ma049ddebdfebe2c8, Supplier<Screen> arg1_ma049ddebdfebe2c8) {
      return Button.builder(arg0_ma049ddebdfebe2c8, arg1_m067776c6125af4c8 -> this.minecraft.setScreen(arg1_ma049ddebdfebe2c8.get())).width(98).build();
   }

   static void addFeedbackButtons(Screen arg0_m4307752b1e3e56d6, GridLayout.RowHelper arg1_m4307752b1e3e56d6) {
      arg1_m4307752b1e3e56d6.addChild(
         openLinkButton(
            arg0_m4307752b1e3e56d6,
            SEND_FEEDBACK,
            SharedConstants.getCurrentVersion().isStable() ? CommonLinks.RELEASE_FEEDBACK : CommonLinks.SNAPSHOT_FEEDBACK
         )
      );
      arg1_m4307752b1e3e56d6.addChild(openLinkButton(arg0_m4307752b1e3e56d6, REPORT_BUGS, CommonLinks.SNAPSHOT_BUGS_FEEDBACK)).active = !SharedConstants.getCurrentVersion()
         .getDataVersion()
         .isSideSeries();
   }

   private void createPauseMenu() {
      GridLayout local1_1_m05d7eb84b7d1b194 = new GridLayout();
      local1_1_m05d7eb84b7d1b194.defaultCellSetting().padding(4, 4, 4, 0);
      GridLayout.RowHelper local2_2_m05d7eb84b7d1b194 = local1_1_m05d7eb84b7d1b194.createRowHelper(2);
      local2_2_m05d7eb84b7d1b194.addChild(Button.builder(RETURN_TO_GAME, arg0_mcf920233410bac39 -> {
         this.minecraft.setScreen(null);
         this.minecraft.mouseHandler.grabMouse();
      }).width(204).build(), 2, local1_1_m05d7eb84b7d1b194.newCellSettings().paddingTop(50));
      local2_2_m05d7eb84b7d1b194.addChild(
         this.openScreenButton(ADVANCEMENTS, () -> new AdvancementsScreen(this.minecraft.player.connection.getAdvancements(), this))
      );
      local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(STATS, () -> new StatsScreen(this, this.minecraft.player.getStats())));
      ServerLinks local3_3_m05d7eb84b7d1b194 = this.minecraft.player.connection.serverLinks();
      if (local3_3_m05d7eb84b7d1b194.isEmpty()) {
         addFeedbackButtons(this, local2_2_m05d7eb84b7d1b194);
      } else {
         local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(FEEDBACK_SUBSCREEN, () -> new PauseScreen.FeedbackSubScreen(this)));
         local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(SERVER_LINKS, () -> new ServerLinksScreen(this, local3_3_m05d7eb84b7d1b194)));
      }

      local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(OPTIONS, () -> new sg.GameOptionsScreen(this)));
      if (this.minecraft.hasSingleplayerServer() && !this.minecraft.getSingleplayerServer().isPublished()) {
         local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(SHARE_TO_LAN, () -> new ShareToLanScreen(this)));
      } else {
         local2_2_m05d7eb84b7d1b194.addChild(this.openScreenButton(PLAYER_REPORTING, () -> new SocialInteractionsScreen(this)));
      }

      Component local4_10_m05d7eb84b7d1b194 = this.minecraft.isLocalServer() ? RETURN_TO_MENU : CommonComponents.GUI_DISCONNECT;
      this.disconnectButton = local2_2_m05d7eb84b7d1b194.addChild(Button.builder(local4_10_m05d7eb84b7d1b194, arg0_m0bfd363cce04725c -> {
         arg0_m0bfd363cce04725c.active = false;
         this.minecraft.getReportingContext().draftReportHandled(this.minecraft, this, this::onDisconnect, true);
      }).width(204).build(), 2);
      local1_1_m05d7eb84b7d1b194.arrangeElements();
      FrameLayout.alignInRectangle(local1_1_m05d7eb84b7d1b194, 0, 0, this.width, this.height, 0.5F, 0.25F);
      local1_1_m05d7eb84b7d1b194.visitWidgets(this::addRenderableWidget);
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m62e9572de9af4bee, int arg1_m62e9572de9af4bee, int arg2_m62e9572de9af4bee, float arg3_m62e9572de9af4bee) {
      if (this.showPauseMenu) {
         super.renderBackground(arg0_m62e9572de9af4bee, arg1_m62e9572de9af4bee, arg2_m62e9572de9af4bee, arg3_m62e9572de9af4bee);
      }
   }

   private static Button openLinkButton(Screen arg0_m12839d78629033ed, Component arg1_m12839d78629033ed, URI arg2_m12839d78629033ed) {
      return Button.builder(arg1_m12839d78629033ed, ConfirmLinkScreen.confirmLink(arg0_m12839d78629033ed, arg2_m12839d78629033ed)).width(98).build();
   }

   @Override
   public void render(GuiGraphics arg0_ma645c6a8b6d76db6, int arg1_ma645c6a8b6d76db6, int arg2_ma645c6a8b6d76db6, float arg3_ma645c6a8b6d76db6) {
      super.render(arg0_ma645c6a8b6d76db6, arg1_ma645c6a8b6d76db6, arg2_ma645c6a8b6d76db6, arg3_ma645c6a8b6d76db6);
      if (this.showPauseMenu && this.minecraft != null && this.minecraft.getReportingContext().hasDraftReport() && this.disconnectButton != null) {
         arg0_ma645c6a8b6d76db6.blitSprite(
            RenderType::guiTextured,
            DRAFT_REPORT_SPRITE,
            this.disconnectButton.getX() + this.disconnectButton.getWidth() - 17,
            this.disconnectButton.getY() + 3,
            15,
            15
         );
      }
   }

   @Override
   public void tick() {
      super.tick();
   }

   @Override
   protected void init() {
      if (this.showPauseMenu) {
         this.createPauseMenu();
      }

      this.addRenderableWidget(new StringWidget(0, this.showPauseMenu ? 40 : 10, this.width, 9, this.title, this.font));
   }

   public PauseScreen(boolean arg0_m47cfcd5a4ba70963) {
      super(arg0_m47cfcd5a4ba70963 ? GAME : PAUSED);
      this.showPauseMenu = arg0_m47cfcd5a4ba70963;
   }

   @OnlyIn(Dist.CLIENT)
   static class FeedbackSubScreen extends Screen {
      private static final Component TITLE = Component.translatable("menu.feedback.title");
      public final Screen parent;
      private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

      @Override
      public void onClose() {
         this.minecraft.setScreen(this.parent);
      }

      @Override
      protected void repositionElements() {
         this.layout.arrangeElements();
      }

      @Override
      protected void init() {
         this.layout.addTitleHeader(TITLE, this.font);
         GridLayout var1 = this.layout.addToContents(new GridLayout());
         var1.defaultCellSetting().padding(4, 4, 4, 0);
         GridLayout.RowHelper var2 = var1.createRowHelper(2);
         PauseScreen.addFeedbackButtons(this, var2);
         this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, var1x -> this.onClose()).width(200).build());
         this.layout.visitWidgets(this::addRenderableWidget);
         this.repositionElements();
      }

      protected FeedbackSubScreen(Screen var1) {
         super(TITLE);
         this.parent = var1;
      }
   }
}
