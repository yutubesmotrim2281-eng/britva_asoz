package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AddRealmPopupScreen extends RealmsScreen {
   private static final Component POPUP_TEXT = Component.translatable("mco.selectServer.popup");
   private static final Component CLOSE_TEXT = Component.translatable("mco.selectServer.close");
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("popup/background");
   private static final ResourceLocation TRIAL_AVAILABLE_SPRITE = ResourceLocation.withDefaultNamespace("icon/trial_available");
   private static final WidgetSprites CROSS_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/cross_button"), ResourceLocation.withDefaultNamespace("widget/cross_button_highlighted")
   );
   private static final int BG_TEXTURE_WIDTH = 236;
   private static final int BG_TEXTURE_HEIGHT = 34;
   private static final int BG_BORDER_SIZE = 6;
   private static final int IMAGE_WIDTH = 195;
   private static final int IMAGE_HEIGHT = 152;
   private static final int BUTTON_SPACING = 4;
   private static final int PADDING = 10;
   private static final int WIDTH = 320;
   private static final int HEIGHT = 172;
   private static final int intValue11 = 100;
   private static final int BUTTON_WIDTH = 99;
   private static final int intValue9 = 100;
   private static List<ResourceLocation> carouselImages = List.of();
   private final Screen backgroundScreen;
   private final boolean trialAvailable;
   @Nullable
   private Button createTrialButton;
   private int carouselIndex;
   private int carouselTick;

   public static void renderDiamond(GuiGraphics arg0_m86ff1ae08a269fd1, Button arg1_m86ff1ae08a269fd1) {
      int local2_1_m86ff1ae08a269fd1 = 8;
      arg0_m86ff1ae08a269fd1.pose().pushPose();
      arg0_m86ff1ae08a269fd1.pose().translate(0.0F, 0.0F, 110.0F);
      arg0_m86ff1ae08a269fd1.blitSprite(
         RenderType::guiTextured,
         TRIAL_AVAILABLE_SPRITE,
         arg1_m86ff1ae08a269fd1.getX() + arg1_m86ff1ae08a269fd1.getWidth() - 8 - 4,
         arg1_m86ff1ae08a269fd1.getY() + arg1_m86ff1ae08a269fd1.getHeight() / 2 - 4,
         8,
         8
      );
      arg0_m86ff1ae08a269fd1.pose().popPose();
   }

   private int top() {
      return (this.height - 172) / 2;
   }

   @Override
   public void tick() {
      super.tick();
      if (++this.carouselTick > 100) {
         this.carouselTick = 0;
         this.carouselIndex = (this.carouselIndex + 1) % carouselImages.size();
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.backgroundScreen);
   }

   @Override
   public void render(GuiGraphics arg0_m5604098f8b142ae7, int arg1_m5604098f8b142ae7, int arg2_m5604098f8b142ae7, float arg3_m5604098f8b142ae7) {
      super.render(arg0_m5604098f8b142ae7, arg1_m5604098f8b142ae7, arg2_m5604098f8b142ae7, arg3_m5604098f8b142ae7);
      if (this.createTrialButton != null) {
         renderDiamond(arg0_m5604098f8b142ae7, this.createTrialButton);
      }
   }

   private int left() {
      return (this.width - 320) / 2;
   }

   private int right() {
      return this.left() + 320;
   }

   public static void updateCarouselImages(ResourceManager arg0_ma61453176341cf39) {
      Collection<ResourceLocation> local1_1_ma61453176341cf39 = arg0_ma61453176341cf39.listResources(
            "textures/gui/images", arg0_m375eb4145e184dcd -> arg0_m375eb4145e184dcd.getPath().endsWith(".png")
         )
         .keySet();
      carouselImages = local1_1_ma61453176341cf39.stream().filter(arg0_m324caa3b7613ff9d -> arg0_m324caa3b7613ff9d.getNamespace().equals("realms")).toList();
   }

   public AddRealmPopupScreen(Screen arg0_mddff81e265da2a88, boolean arg1_mddff81e265da2a88) {
      super(POPUP_TEXT);
      this.backgroundScreen = arg0_mddff81e265da2a88;
      this.trialAvailable = arg1_mddff81e265da2a88;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m1016afa0a1995889, int arg1_m1016afa0a1995889, int arg2_m1016afa0a1995889, float arg3_m1016afa0a1995889) {
      this.backgroundScreen.render(arg0_m1016afa0a1995889, -1, -1, arg3_m1016afa0a1995889);
      arg0_m1016afa0a1995889.flush();
      RenderSystem.clear(256);
      this.clearTooltipForNextRenderPass();
      this.renderTransparentBackground(arg0_m1016afa0a1995889);
      arg0_m1016afa0a1995889.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, this.left(), this.top(), 320, 172);
      if (!carouselImages.isEmpty()) {
         arg0_m1016afa0a1995889.blit(RenderType::guiTextured, carouselImages.get(this.carouselIndex), this.left() + 10, this.top() + 10, 0.0F, 0.0F, 195, 152, 195, 152);
      }
   }

   private int bottom() {
      return this.top() + 172;
   }

   @Override
   protected void init() {
      this.backgroundScreen.resize(this.minecraft, this.width, this.height);
      if (this.trialAvailable) {
         this.createTrialButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.selectServer.trial"), ConfirmLinkScreen.confirmLink(this, CommonLinks.START_REALMS_TRIAL))
               .bounds(this.right() - 10 - 99, this.bottom() - 10 - 4 - 40, 99, 20)
               .build()
         );
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("mco.selectServer.buy"), ConfirmLinkScreen.confirmLink(this, CommonLinks.BUY_REALMS))
            .bounds(this.right() - 10 - 99, this.bottom() - 10 - 20, 99, 20)
            .build()
      );
      ImageButton local1_2_mb73d2af2bc38dea2 = this.addRenderableWidget(
         new ImageButton(this.left() + 4, this.top() + 4, 14, 14, CROSS_BUTTON_SPRITES, arg0_m2328ee6316bb7f1f -> this.onClose(), CLOSE_TEXT)
      );
      local1_2_mb73d2af2bc38dea2.setTooltip(Tooltip.create(CLOSE_TEXT));
      int local2_5_mb73d2af2bc38dea2 = 142 - (this.trialAvailable ? 40 : 20);
      FittingMultiLineTextWidget local3_6_mb73d2af2bc38dea2 = new FittingMultiLineTextWidget(
         this.right() - 10 - 100, this.top() + 10, 100, local2_5_mb73d2af2bc38dea2, POPUP_TEXT, this.font
      );
      if (local3_6_mb73d2af2bc38dea2.showingScrollBar()) {
         local3_6_mb73d2af2bc38dea2.setWidth(94);
      }

      this.addRenderableWidget(local3_6_mb73d2af2bc38dea2);
   }
}
