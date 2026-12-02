package net.minecraft.client.gui.screens.social;

import com.google.common.collect.ImmutableList;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.reporting.ReportPlayerScreen;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerEntry extends ContainerObjectSelectionList.Entry<PlayerEntry> {
   private static final ResourceLocation DRAFT_REPORT_SPRITE = ResourceLocation.withDefaultNamespace("icon/draft_report");
   private static final Duration TOOLTIP_DELAY = Duration.ofMillis(500L);
   private static final WidgetSprites REPORT_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("social_interactions/report_button"),
      ResourceLocation.withDefaultNamespace("social_interactions/report_button_disabled"),
      ResourceLocation.withDefaultNamespace("social_interactions/report_button_highlighted")
   );
   private static final WidgetSprites MUTE_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("social_interactions/mute_button"),
      ResourceLocation.withDefaultNamespace("social_interactions/mute_button_highlighted")
   );
   private static final WidgetSprites UNMUTE_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("social_interactions/unmute_button"),
      ResourceLocation.withDefaultNamespace("social_interactions/unmute_button_highlighted")
   );
   private final Minecraft minecraft;
   private final List<AbstractWidget> children;
   private final UUID id;
   private final String playerName;
   private final Supplier<PlayerSkin> skinGetter;
   private boolean isRemoved;
   private boolean hasRecentMessages;
   private final boolean reportingEnabled;
   private final boolean hasDraftReport;
   private final boolean chatReportable;
   @Nullable
   private Button hideButton;
   @Nullable
   private Button showButton;
   @Nullable
   private Button reportButton;
   private float tooltipHoverTime;
   private static final Component HIDDEN = Component.translatable("gui.socialInteractions.status_hidden").withStyle(ChatFormatting.ITALIC);
   private static final Component BLOCKED = Component.translatable("gui.socialInteractions.status_blocked").withStyle(ChatFormatting.ITALIC);
   private static final Component OFFLINE = Component.translatable("gui.socialInteractions.status_offline").withStyle(ChatFormatting.ITALIC);
   private static final Component HIDDEN_OFFLINE = Component.translatable("gui.socialInteractions.status_hidden_offline").withStyle(ChatFormatting.ITALIC);
   private static final Component BLOCKED_OFFLINE = Component.translatable("gui.socialInteractions.status_blocked_offline").withStyle(ChatFormatting.ITALIC);
   private static final Component REPORT_DISABLED_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report.disabled");
   private static final Component HIDE_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.hide");
   private static final Component SHOW_TEXT_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.show");
   private static final Component REPORT_PLAYER_TOOLTIP = Component.translatable("gui.socialInteractions.tooltip.report");
   private static final int SKIN_SIZE = 24;
   private static final int PADDING = 4;
   public static final int SKIN_SHADE = ARGB.color(190, 0, 0, 0);
   private static final int CHAT_TOGGLE_ICON_SIZE = 20;
   public static final int BG_FILL = ARGB.color(255, 74, 74, 74);
   public static final int BG_FILL_REMOVED = ARGB.color(255, 48, 48, 48);
   public static final int PLAYERNAME_COLOR = ARGB.color(255, 255, 255, 255);
   public static final int PLAYER_STATUS_COLOR = ARGB.color(140, 255, 255, 255);

   @Override
   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   public void setHasRecentMessages(boolean arg0_m54b4e85cf56b58e5) {
      this.hasRecentMessages = arg0_m54b4e85cf56b58e5;
   }

   public boolean hasRecentMessages() {
      return this.hasRecentMessages;
   }

   MutableComponent getEntryNarationMessage(MutableComponent arg0_me3fa5ead76b95e3a) {
      Component local2_1_me3fa5ead76b95e3a = this.getStatusComponent();
      return local2_1_me3fa5ead76b95e3a == CommonComponents.EMPTY
         ? Component.literal(this.playerName).append(", ").append(arg0_me3fa5ead76b95e3a)
         : Component.literal(this.playerName).append(", ").append(local2_1_me3fa5ead76b95e3a).append(", ").append(arg0_me3fa5ead76b95e3a);
   }

   public boolean isRemoved() {
      return this.isRemoved;
   }

   private Component getStatusComponent() {
      boolean local1_1_me6d867e3f7297787 = this.minecraft.getPlayerSocialManager().isHidden(this.id);
      boolean local2_2_me6d867e3f7297787 = this.minecraft.getPlayerSocialManager().isBlocked(this.id);
      if (local2_2_me6d867e3f7297787 && this.isRemoved) {
         return BLOCKED_OFFLINE;
      } else if (local1_1_me6d867e3f7297787 && this.isRemoved) {
         return HIDDEN_OFFLINE;
      } else if (local2_2_me6d867e3f7297787) {
         return BLOCKED;
      } else if (local1_1_me6d867e3f7297787) {
         return HIDDEN;
      } else {
         return this.isRemoved ? OFFLINE : CommonComponents.EMPTY;
      }
   }

   @Override
   public void render(
      GuiGraphics arg0_m3d8c5f8f2c62ef1a,
      int arg1_m3d8c5f8f2c62ef1a,
      int arg2_m3d8c5f8f2c62ef1a,
      int arg3_m3d8c5f8f2c62ef1a,
      int arg4_m3d8c5f8f2c62ef1a,
      int arg5_m3d8c5f8f2c62ef1a,
      int arg6_m3d8c5f8f2c62ef1a,
      int arg7_m3d8c5f8f2c62ef1a,
      boolean arg8_m3d8c5f8f2c62ef1a,
      float arg9_m3d8c5f8f2c62ef1a
   ) {
      int local11_1_m3d8c5f8f2c62ef1a = arg3_m3d8c5f8f2c62ef1a + 4;
      int local12_2_m3d8c5f8f2c62ef1a = arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - 24) / 2;
      int local13_3_m3d8c5f8f2c62ef1a = local11_1_m3d8c5f8f2c62ef1a + 24 + 4;
      Component local14_4_m3d8c5f8f2c62ef1a = this.getStatusComponent();
      int local15_5_m3d8c5f8f2c62ef1a;
      if (local14_4_m3d8c5f8f2c62ef1a == CommonComponents.EMPTY) {
         arg0_m3d8c5f8f2c62ef1a.fill(
            arg3_m3d8c5f8f2c62ef1a,
            arg2_m3d8c5f8f2c62ef1a,
            arg3_m3d8c5f8f2c62ef1a + arg4_m3d8c5f8f2c62ef1a,
            arg2_m3d8c5f8f2c62ef1a + arg5_m3d8c5f8f2c62ef1a,
            BG_FILL
         );
         local15_5_m3d8c5f8f2c62ef1a = arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - 9) / 2;
      } else {
         arg0_m3d8c5f8f2c62ef1a.fill(
            arg3_m3d8c5f8f2c62ef1a,
            arg2_m3d8c5f8f2c62ef1a,
            arg3_m3d8c5f8f2c62ef1a + arg4_m3d8c5f8f2c62ef1a,
            arg2_m3d8c5f8f2c62ef1a + arg5_m3d8c5f8f2c62ef1a,
            BG_FILL_REMOVED
         );
         local15_5_m3d8c5f8f2c62ef1a = arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - 18) / 2;
         arg0_m3d8c5f8f2c62ef1a.drawString(
            this.minecraft.font, local14_4_m3d8c5f8f2c62ef1a, local13_3_m3d8c5f8f2c62ef1a, local15_5_m3d8c5f8f2c62ef1a + 12, PLAYER_STATUS_COLOR
         );
      }

      PlayerFaceRenderer.draw(arg0_m3d8c5f8f2c62ef1a, this.skinGetter.get(), local11_1_m3d8c5f8f2c62ef1a, local12_2_m3d8c5f8f2c62ef1a, 24);
      arg0_m3d8c5f8f2c62ef1a.drawString(this.minecraft.font, this.playerName, local13_3_m3d8c5f8f2c62ef1a, local15_5_m3d8c5f8f2c62ef1a, PLAYERNAME_COLOR);
      if (this.isRemoved) {
         arg0_m3d8c5f8f2c62ef1a.fill(
            local11_1_m3d8c5f8f2c62ef1a, local12_2_m3d8c5f8f2c62ef1a, local11_1_m3d8c5f8f2c62ef1a + 24, local12_2_m3d8c5f8f2c62ef1a + 24, SKIN_SHADE
         );
      }

      if (this.hideButton != null && this.showButton != null && this.reportButton != null) {
         float local16_10_m3d8c5f8f2c62ef1a = this.tooltipHoverTime;
         this.hideButton.setX(arg3_m3d8c5f8f2c62ef1a + (arg4_m3d8c5f8f2c62ef1a - this.hideButton.getWidth() - 4) - 20 - 4);
         this.hideButton.setY(arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - this.hideButton.getHeight()) / 2);
         this.hideButton.render(arg0_m3d8c5f8f2c62ef1a, arg6_m3d8c5f8f2c62ef1a, arg7_m3d8c5f8f2c62ef1a, arg9_m3d8c5f8f2c62ef1a);
         this.showButton.setX(arg3_m3d8c5f8f2c62ef1a + (arg4_m3d8c5f8f2c62ef1a - this.showButton.getWidth() - 4) - 20 - 4);
         this.showButton.setY(arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - this.showButton.getHeight()) / 2);
         this.showButton.render(arg0_m3d8c5f8f2c62ef1a, arg6_m3d8c5f8f2c62ef1a, arg7_m3d8c5f8f2c62ef1a, arg9_m3d8c5f8f2c62ef1a);
         this.reportButton.setX(arg3_m3d8c5f8f2c62ef1a + (arg4_m3d8c5f8f2c62ef1a - this.showButton.getWidth() - 4));
         this.reportButton.setY(arg2_m3d8c5f8f2c62ef1a + (arg5_m3d8c5f8f2c62ef1a - this.showButton.getHeight()) / 2);
         this.reportButton.render(arg0_m3d8c5f8f2c62ef1a, arg6_m3d8c5f8f2c62ef1a, arg7_m3d8c5f8f2c62ef1a, arg9_m3d8c5f8f2c62ef1a);
         if (local16_10_m3d8c5f8f2c62ef1a == this.tooltipHoverTime) {
            this.tooltipHoverTime = 0.0F;
         }
      }

      if (this.hasDraftReport && this.reportButton != null) {
         arg0_m3d8c5f8f2c62ef1a.blitSprite(RenderType::guiTextured, DRAFT_REPORT_SPRITE, this.reportButton.getX() + 5, this.reportButton.getY() + 1, 15, 15);
      }
   }

   public void setRemoved(boolean arg0_mc2e9350025690b37) {
      this.isRemoved = arg0_mc2e9350025690b37;
   }

   public String getPlayerName() {
      return this.playerName;
   }

   public Supplier<PlayerSkin> getSkinGetter() {
      return this.skinGetter;
   }

   private void onHiddenOrShown(boolean arg0_m47a8d0672809a2ce, Component arg1_m47a8d0672809a2ce) {
      this.updateHideAndShowButton(arg0_m47a8d0672809a2ce);
      this.minecraft.gui.getChat().addMessage(arg1_m47a8d0672809a2ce);
      this.minecraft.getNarrator().sayNow(arg1_m47a8d0672809a2ce);
   }

   private void updateHideAndShowButton(boolean arg0_m697b45ea618f9ab5) {
      this.showButton.visible = arg0_m697b45ea618f9ab5;
      this.hideButton.visible = !arg0_m697b45ea618f9ab5;
      this.children.set(0, arg0_m697b45ea618f9ab5 ? this.showButton : this.hideButton);
   }

   public boolean isChatReportable() {
      return this.chatReportable;
   }

   private Tooltip createReportButtonTooltip() {
      return !this.reportingEnabled
         ? Tooltip.create(REPORT_DISABLED_TOOLTIP)
         : Tooltip.create(REPORT_PLAYER_TOOLTIP, Component.translatable("gui.socialInteractions.narration.report", this.playerName));
   }

   @Override
   public List<? extends NarratableEntry> narratables() {
      return this.children;
   }

   public UUID getPlayerId() {
      return this.id;
   }

   public PlayerEntry(
      Minecraft arg0_m2d83e5201613dc50,
      SocialInteractionsScreen arg1_m2d83e5201613dc50,
      UUID arg2_m2d83e5201613dc50,
      String arg3_m2d83e5201613dc50,
      Supplier<PlayerSkin> arg4_m2d83e5201613dc50,
      boolean arg5_m2d83e5201613dc50
   ) {
      this.minecraft = arg0_m2d83e5201613dc50;
      this.id = arg2_m2d83e5201613dc50;
      this.playerName = arg3_m2d83e5201613dc50;
      this.skinGetter = arg4_m2d83e5201613dc50;
      ReportingContext local7_1_m2d83e5201613dc50 = arg0_m2d83e5201613dc50.getReportingContext();
      this.reportingEnabled = local7_1_m2d83e5201613dc50.sender().isEnabled();
      this.chatReportable = arg5_m2d83e5201613dc50;
      this.hasDraftReport = local7_1_m2d83e5201613dc50.hasDraftReportFor(arg2_m2d83e5201613dc50);
      Component local8_2_m2d83e5201613dc50 = Component.translatable("gui.socialInteractions.narration.hide", arg3_m2d83e5201613dc50);
      Component local9_3_m2d83e5201613dc50 = Component.translatable("gui.socialInteractions.narration.show", arg3_m2d83e5201613dc50);
      PlayerSocialManager local10_4_m2d83e5201613dc50 = arg0_m2d83e5201613dc50.getPlayerSocialManager();
      boolean local11_5_m2d83e5201613dc50 = arg0_m2d83e5201613dc50.getChatStatus().isChatAllowed(arg0_m2d83e5201613dc50.isLocalServer());
      boolean local12_8_m2d83e5201613dc50 = !arg0_m2d83e5201613dc50.player.getUUID().equals(arg2_m2d83e5201613dc50);
      if (local12_8_m2d83e5201613dc50 && local11_5_m2d83e5201613dc50 && !local10_4_m2d83e5201613dc50.isBlocked(arg2_m2d83e5201613dc50)) {
         this.reportButton = new ImageButton(
            0,
            0,
            20,
            20,
            REPORT_BUTTON_SPRITES,
            arg3_m9fa5a785b63a325c -> local7_1_m2d83e5201613dc50.draftReportHandled(
               arg0_m2d83e5201613dc50,
               arg1_m2d83e5201613dc50,
               () -> arg0_m2d83e5201613dc50.setScreen(new ReportPlayerScreen(arg1_m2d83e5201613dc50, local7_1_m2d83e5201613dc50, this)),
               false
            ),
            Component.translatable("gui.socialInteractions.report")
         ) {
            @Override
            protected MutableComponent createNarrationMessage() {
               return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
            }
         };
         this.reportButton.active = this.reportingEnabled;
         this.reportButton.setTooltip(this.createReportButtonTooltip());
         this.reportButton.setTooltipDelay(TOOLTIP_DELAY);
         this.hideButton = new ImageButton(0, 0, 20, 20, MUTE_BUTTON_SPRITES, arg3_mb5cdd689d179f798 -> {
            local10_4_m2d83e5201613dc50.hidePlayer(arg2_m2d83e5201613dc50);
            this.onHiddenOrShown(true, Component.translatable("gui.socialInteractions.hidden_in_chat", arg3_m2d83e5201613dc50));
         }, Component.translatable("gui.socialInteractions.hide")) {
            @Override
            protected MutableComponent createNarrationMessage() {
               return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
            }
         };
         this.hideButton.setTooltip(Tooltip.create(HIDE_TEXT_TOOLTIP, local8_2_m2d83e5201613dc50));
         this.hideButton.setTooltipDelay(TOOLTIP_DELAY);
         this.showButton = new ImageButton(0, 0, 20, 20, UNMUTE_BUTTON_SPRITES, arg3_m7de84273475e32c8 -> {
            local10_4_m2d83e5201613dc50.showPlayer(arg2_m2d83e5201613dc50);
            this.onHiddenOrShown(false, Component.translatable("gui.socialInteractions.shown_in_chat", arg3_m2d83e5201613dc50));
         }, Component.translatable("gui.socialInteractions.show")) {
            @Override
            protected MutableComponent createNarrationMessage() {
               return PlayerEntry.this.getEntryNarationMessage(super.createNarrationMessage());
            }
         };
         this.showButton.setTooltip(Tooltip.create(SHOW_TEXT_TOOLTIP, local9_3_m2d83e5201613dc50));
         this.showButton.setTooltipDelay(TOOLTIP_DELAY);
         this.children = new ArrayList<>();
         this.children.add(this.hideButton);
         this.children.add(this.reportButton);
         this.updateHideAndShowButton(local10_4_m2d83e5201613dc50.isHidden(this.id));
      } else {
         this.children = ImmutableList.of();
      }
   }
}
