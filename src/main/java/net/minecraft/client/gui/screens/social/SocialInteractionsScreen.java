package net.minecraft.client.gui.screens.social;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SocialInteractionsScreen extends Screen {
   private static final Component TITLE = Component.translatable("gui.socialInteractions.title");
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("social_interactions/background");
   private static final ResourceLocation SEARCH_SPRITE = ResourceLocation.withDefaultNamespace("icon/search");
   private static final Component TAB_ALL = Component.translatable("gui.socialInteractions.tab_all");
   private static final Component TAB_HIDDEN = Component.translatable("gui.socialInteractions.tab_hidden");
   private static final Component TAB_BLOCKED = Component.translatable("gui.socialInteractions.tab_blocked");
   private static final Component TAB_ALL_SELECTED = TAB_ALL.plainCopy().withStyle(ChatFormatting.UNDERLINE);
   private static final Component TAB_HIDDEN_SELECTED = TAB_HIDDEN.plainCopy().withStyle(ChatFormatting.UNDERLINE);
   private static final Component TAB_BLOCKED_SELECTED = TAB_BLOCKED.plainCopy().withStyle(ChatFormatting.UNDERLINE);
   private static final Component SEARCH_HINT = Component.translatable("gui.socialInteractions.search_hint")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
   static final Component EMPTY_SEARCH = Component.translatable("gui.socialInteractions.search_empty").withStyle(ChatFormatting.GRAY);
   private static final Component EMPTY_HIDDEN = Component.translatable("gui.socialInteractions.empty_hidden").withStyle(ChatFormatting.GRAY);
   private static final Component EMPTY_BLOCKED = Component.translatable("gui.socialInteractions.empty_blocked").withStyle(ChatFormatting.GRAY);
   private static final Component BLOCKING_HINT = Component.translatable("gui.socialInteractions.blocking_hint");
   private static final int BG_BORDER_SIZE = 8;
   private static final int BG_WIDTH = 236;
   private static final int SEARCH_HEIGHT = 16;
   private static final int MARGIN_Y = 64;
   public static final int SEARCH_START = 72;
   public static final int LIST_START = 88;
   private static final int IMAGE_WIDTH = 238;
   private static final int BUTTON_HEIGHT = 20;
   private static final int ITEM_HEIGHT = 36;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   @Nullable
   private final Screen lastScreen;
   SocialInteractionsPlayerList socialInteractionsPlayerList;
   EditBox searchBox;
   private String lastSearch = "";
   private SocialInteractionsScreen.Page page = SocialInteractionsScreen.Page.ALL;
   private Button allButton;
   private Button hiddenButton;
   private Button blockedButton;
   private Button blockingHintButton;
   @Nullable
   private Component serverLabel;
   private int playerCount;

   @Override
   public void render(GuiGraphics arg0_made277f146eed04d, int arg1_made277f146eed04d, int arg2_made277f146eed04d, float arg3_made277f146eed04d) {
      super.render(arg0_made277f146eed04d, arg1_made277f146eed04d, arg2_made277f146eed04d, arg3_made277f146eed04d);
      this.updateServerLabel(this.minecraft);
      if (this.serverLabel != null) {
         arg0_made277f146eed04d.drawString(this.minecraft.font, this.serverLabel, this.marginX() + 8, 35, -1);
      }

      if (!this.socialInteractionsPlayerList.isEmpty()) {
         this.socialInteractionsPlayerList.render(arg0_made277f146eed04d, arg1_made277f146eed04d, arg2_made277f146eed04d, arg3_made277f146eed04d);
      } else if (!this.searchBox.getValue().isEmpty()) {
         arg0_made277f146eed04d.drawCenteredString(this.minecraft.font, EMPTY_SEARCH, this.width / 2, (72 + this.listEnd()) / 2, -1);
      } else if (this.page == SocialInteractionsScreen.Page.HIDDEN) {
         arg0_made277f146eed04d.drawCenteredString(this.minecraft.font, EMPTY_HIDDEN, this.width / 2, (72 + this.listEnd()) / 2, -1);
      } else if (this.page == SocialInteractionsScreen.Page.BLOCKED) {
         arg0_made277f146eed04d.drawCenteredString(this.minecraft.font, EMPTY_BLOCKED, this.width / 2, (72 + this.listEnd()) / 2, -1);
      }

      this.blockingHintButton.visible = this.page == SocialInteractionsScreen.Page.BLOCKED;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private int windowHeight() {
      return Math.max(52, this.height - 128 - 16);
   }

   private void showPage(SocialInteractionsScreen.Page arg0_mdddf4b247e852a97) {
      this.page = arg0_mdddf4b247e852a97;
      this.allButton.setMessage(TAB_ALL);
      this.hiddenButton.setMessage(TAB_HIDDEN);
      this.blockedButton.setMessage(TAB_BLOCKED);
      boolean local2_1_mdddf4b247e852a97 = false;
      switch (arg0_mdddf4b247e852a97) {
         case ALL:
            this.allButton.setMessage(TAB_ALL_SELECTED);
            Collection<UUID> local3_3_mdddf4b247e852a97 = this.minecraft.player.connection.getOnlinePlayerIds();
            this.socialInteractionsPlayerList.updatePlayerList(local3_3_mdddf4b247e852a97, this.socialInteractionsPlayerList.scrollAmount(), true);
            break;
         case HIDDEN:
            this.hiddenButton.setMessage(TAB_HIDDEN_SELECTED);
            Set<UUID> local4_5_mdddf4b247e852a97 = this.minecraft.getPlayerSocialManager().getHiddenPlayers();
            local2_1_mdddf4b247e852a97 = local4_5_mdddf4b247e852a97.isEmpty();
            this.socialInteractionsPlayerList.updatePlayerList(local4_5_mdddf4b247e852a97, this.socialInteractionsPlayerList.scrollAmount(), false);
            break;
         case BLOCKED:
            this.blockedButton.setMessage(TAB_BLOCKED_SELECTED);
            PlayerSocialManager local5_7_mdddf4b247e852a97 = this.minecraft.getPlayerSocialManager();
            Set<UUID> local6_8_mdddf4b247e852a97 = this.minecraft
               .player
               .connection
               .getOnlinePlayerIds()
               .stream()
               .filter(local5_7_mdddf4b247e852a97::isBlocked)
               .collect(Collectors.toSet());
            local2_1_mdddf4b247e852a97 = local6_8_mdddf4b247e852a97.isEmpty();
            this.socialInteractionsPlayerList.updatePlayerList(local6_8_mdddf4b247e852a97, this.socialInteractionsPlayerList.scrollAmount(), false);
      }

      GameNarrator local3_10_mdddf4b247e852a97 = this.minecraft.getNarrator();
      if (!this.searchBox.getValue().isEmpty() && this.socialInteractionsPlayerList.isEmpty() && !this.searchBox.isFocused()) {
         local3_10_mdddf4b247e852a97.sayNow(EMPTY_SEARCH);
      } else if (local2_1_mdddf4b247e852a97) {
         if (arg0_mdddf4b247e852a97 == SocialInteractionsScreen.Page.HIDDEN) {
            local3_10_mdddf4b247e852a97.sayNow(EMPTY_HIDDEN);
         } else if (arg0_mdddf4b247e852a97 == SocialInteractionsScreen.Page.BLOCKED) {
            local3_10_mdddf4b247e852a97.sayNow(EMPTY_BLOCKED);
         }
      }
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      this.socialInteractionsPlayerList.updateSizeAndPosition(this.width, this.listEnd() - 88, 88);
      this.searchBox.setPosition(this.marginX() + 28, 74);
      int local1_1_m1823211d66bd1562 = this.socialInteractionsPlayerList.getRowLeft();
      int local2_2_m1823211d66bd1562 = this.socialInteractionsPlayerList.getRowRight();
      int local3_3_m1823211d66bd1562 = this.socialInteractionsPlayerList.getRowWidth() / 3;
      this.allButton.setPosition(local1_1_m1823211d66bd1562, 45);
      this.hiddenButton.setPosition((local1_1_m1823211d66bd1562 + local2_2_m1823211d66bd1562 - local3_3_m1823211d66bd1562) / 2 + 1, 45);
      this.blockedButton.setPosition(local2_2_m1823211d66bd1562 - local3_3_m1823211d66bd1562 + 1, 45);
      this.blockingHintButton.setPosition(this.width / 2 - 100, 64 + this.windowHeight());
   }

   private void checkSearchStringUpdate(String arg0_m6b4d4dfebc2a4865) {
      arg0_m6b4d4dfebc2a4865 = arg0_m6b4d4dfebc2a4865.toLowerCase(Locale.ROOT);
      if (!arg0_m6b4d4dfebc2a4865.equals(this.lastSearch)) {
         this.socialInteractionsPlayerList.setFilter(arg0_m6b4d4dfebc2a4865);
         this.lastSearch = arg0_m6b4d4dfebc2a4865;
         this.showPage(this.page);
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   public void onRemovePlayer(UUID arg0_m88833742c1171aee) {
      this.socialInteractionsPlayerList.removePlayer(arg0_m88833742c1171aee);
   }

   private void updateServerLabel(Minecraft arg0_m466b5677470922f1) {
      int local2_1_m466b5677470922f1 = arg0_m466b5677470922f1.getConnection().getOnlinePlayers().size();
      if (this.playerCount != local2_1_m466b5677470922f1) {
         String local3_2_m466b5677470922f1 = "";
         ServerData local4_3_m466b5677470922f1 = arg0_m466b5677470922f1.getCurrentServer();
         if (arg0_m466b5677470922f1.isLocalServer()) {
            local3_2_m466b5677470922f1 = arg0_m466b5677470922f1.getSingleplayerServer().getMotd();
         } else if (local4_3_m466b5677470922f1 != null) {
            local3_2_m466b5677470922f1 = local4_3_m466b5677470922f1.name;
         }

         if (local2_1_m466b5677470922f1 > 1) {
            this.serverLabel = Component.translatable("gui.socialInteractions.server_label.multiple", local3_2_m466b5677470922f1, local2_1_m466b5677470922f1);
         } else {
            this.serverLabel = Component.translatable("gui.socialInteractions.server_label.single", local3_2_m466b5677470922f1, local2_1_m466b5677470922f1);
         }

         this.playerCount = local2_1_m466b5677470922f1;
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.socialInteractionsPlayerList = new SocialInteractionsPlayerList(this, this.minecraft, this.width, this.listEnd() - 88, 88, 36);
      int local1_1_ma6ed2d4feb752109 = this.socialInteractionsPlayerList.getRowWidth() / 3;
      int local2_2_ma6ed2d4feb752109 = this.socialInteractionsPlayerList.getRowLeft();
      int local3_3_ma6ed2d4feb752109 = this.socialInteractionsPlayerList.getRowRight();
      this.allButton = this.addRenderableWidget(
         Button.builder(TAB_ALL, arg0_md2db24cb22ae32ae -> this.showPage(SocialInteractionsScreen.Page.ALL))
            .bounds(local2_2_ma6ed2d4feb752109, 45, local1_1_ma6ed2d4feb752109, 20)
            .build()
      );
      this.hiddenButton = this.addRenderableWidget(
         Button.builder(TAB_HIDDEN, arg0_m5d5a5913ffc75d46 -> this.showPage(SocialInteractionsScreen.Page.HIDDEN))
            .bounds((local2_2_ma6ed2d4feb752109 + local3_3_ma6ed2d4feb752109 - local1_1_ma6ed2d4feb752109) / 2 + 1, 45, local1_1_ma6ed2d4feb752109, 20)
            .build()
      );
      this.blockedButton = this.addRenderableWidget(
         Button.builder(TAB_BLOCKED, arg0_ma99993561471f767 -> this.showPage(SocialInteractionsScreen.Page.BLOCKED))
            .bounds(local3_3_ma6ed2d4feb752109 - local1_1_ma6ed2d4feb752109 + 1, 45, local1_1_ma6ed2d4feb752109, 20)
            .build()
      );
      String local4_6_ma6ed2d4feb752109 = this.searchBox != null ? this.searchBox.getValue() : "";
      this.searchBox = new EditBox(this.font, this.marginX() + 28, 74, 200, 15, SEARCH_HINT) {
         @Override
         protected MutableComponent createNarrationMessage() {
            return !SocialInteractionsScreen.this.searchBox.getValue().isEmpty() && SocialInteractionsScreen.this.socialInteractionsPlayerList.isEmpty()
               ? super.createNarrationMessage().append(", ").append(SocialInteractionsScreen.EMPTY_SEARCH)
               : super.createNarrationMessage();
         }
      };
      this.searchBox.setMaxLength(16);
      this.searchBox.setVisible(true);
      this.searchBox.setTextColor(-1);
      this.searchBox.setValue(local4_6_ma6ed2d4feb752109);
      this.searchBox.setHint(SEARCH_HINT);
      this.searchBox.setResponder(this::checkSearchStringUpdate);
      this.addRenderableWidget(this.searchBox);
      this.addWidget(this.socialInteractionsPlayerList);
      this.blockingHintButton = this.addRenderableWidget(
         Button.builder(BLOCKING_HINT, ConfirmLinkScreen.confirmLink(this, CommonLinks.BLOCKING_HELP))
            .bounds(this.width / 2 - 100, 64 + this.windowHeight(), 200, 20)
            .build()
      );
      this.showPage(this.page);
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, arg0_ma5f994f91ee855b0 -> this.onClose()).width(200).build());
      this.layout.visitWidgets(arg0_m0878c0121cfbbd12 -> {
         AbstractWidget local2_1_m0878c0121cfbbd12 = this.addRenderableWidget(arg0_m0878c0121cfbbd12);
      });
      this.repositionElements();
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.searchBox);
   }

   public void onAddPlayer(PlayerInfo arg0_m4018268957ba523f) {
      this.socialInteractionsPlayerList.addPlayer(arg0_m4018268957ba523f, this.page);
   }

   @Override
   public Component getNarrationMessage() {
      return this.serverLabel != null ? CommonComponents.joinForNarration(super.getNarrationMessage(), this.serverLabel) : super.getNarrationMessage();
   }

   private int listEnd() {
      return 80 + this.windowHeight() - 8;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m5a8ef7b5f3d9f35e, int arg1_m5a8ef7b5f3d9f35e, int arg2_m5a8ef7b5f3d9f35e, float arg3_m5a8ef7b5f3d9f35e) {
      super.renderBackground(arg0_m5a8ef7b5f3d9f35e, arg1_m5a8ef7b5f3d9f35e, arg2_m5a8ef7b5f3d9f35e, arg3_m5a8ef7b5f3d9f35e);
      int local5_1_m5a8ef7b5f3d9f35e = this.marginX() + 3;
      arg0_m5a8ef7b5f3d9f35e.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, local5_1_m5a8ef7b5f3d9f35e, 64, 236, this.windowHeight() + 16);
      arg0_m5a8ef7b5f3d9f35e.blitSprite(RenderType::guiTextured, SEARCH_SPRITE, local5_1_m5a8ef7b5f3d9f35e + 10, 76, 12, 12);
   }

   private int marginX() {
      return (this.width - 238) / 2;
   }

   public SocialInteractionsScreen(@Nullable Screen arg0_m2244d168a86c912d) {
      super(TITLE);
      this.lastScreen = arg0_m2244d168a86c912d;
      this.updateServerLabel(Minecraft.getInstance());
   }

   @Override
   public boolean keyPressed(int arg0_m70f092b4dbfb6874, int arg1_m70f092b4dbfb6874, int arg2_m70f092b4dbfb6874) {
      if (!this.searchBox.isFocused() && this.minecraft.options.keySocialInteractions.matches(arg0_m70f092b4dbfb6874, arg1_m70f092b4dbfb6874)) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(arg0_m70f092b4dbfb6874, arg1_m70f092b4dbfb6874, arg2_m70f092b4dbfb6874);
      }
   }

   public SocialInteractionsScreen() {
      this(null);
   }

   @OnlyIn(Dist.CLIENT)
   public enum Page {
      ALL,
      HIDDEN,
      BLOCKED;
   }
}
