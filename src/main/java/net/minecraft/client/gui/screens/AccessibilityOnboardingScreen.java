package net.minecraft.client.gui.screens;

import com.mojang.text2speech.Narrator;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AccessibilityOnboardingScreen extends Screen {
   private static final Component TITLE = Component.translatable("accessibility.onboarding.screen.title");
   private static final Component ONBOARDING_NARRATOR_MESSAGE = Component.translatable("accessibility.onboarding.screen.narrator");
   private static final int PADDING = 4;
   private static final int TITLE_PADDING = 16;
   private final LogoRenderer logoRenderer;
   private final Options options;
   private final boolean narratorAvailable;
   private boolean hasNarrated;
   private float timer;
   private final Runnable onClose;
   @Nullable
   private FocusableTextWidget textWidget;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, this.initTitleYPos(), 33);

   private int initTitleYPos() {
      return 90;
   }

   @Override
   protected void setInitialFocus() {
      if (this.narratorAvailable && this.narratorButton != null) {
         this.setInitialFocus(this.narratorButton);
      } else {
         super.setInitialFocus();
      }
   }

   private void handleInitialNarrationDelay() {
      if (!this.hasNarrated && this.narratorAvailable) {
         if (this.timer < 40.0F) {
            this.timer++;
         } else if (this.minecraft.isWindowActive()) {
            Narrator.getNarrator().say(ONBOARDING_NARRATOR_MESSAGE.getString(), true);
            this.hasNarrated = true;
         }
      }
   }

   @Override
   protected void renderPanorama(GuiGraphics arg0_m3478d58878639e0e, float arg1_m3478d58878639e0e) {
      PANORAMA.render(arg0_m3478d58878639e0e, this.width, this.height, 1.0F, 0.0F);
   }

   @Override
   public void render(GuiGraphics arg0_ma7860e7e78cd4a65, int arg1_ma7860e7e78cd4a65, int arg2_ma7860e7e78cd4a65, float arg3_ma7860e7e78cd4a65) {
      super.render(arg0_ma7860e7e78cd4a65, arg1_ma7860e7e78cd4a65, arg2_ma7860e7e78cd4a65, arg3_ma7860e7e78cd4a65);
      this.handleInitialNarrationDelay();
      this.logoRenderer.renderLogo(arg0_ma7860e7e78cd4a65, this.width, 1.0F);
   }

   @Override
   protected void repositionElements() {
      if (this.textWidget != null) {
         this.textWidget.containWithin(this.width);
      }

      this.layout.arrangeElements();
   }

   @Override
   public void onClose() {
      this.close(true, this.onClose);
   }

   private void close(boolean arg0_mb833cf469a1ff5f2, Runnable arg1_mb833cf469a1ff5f2) {
      if (arg0_mb833cf469a1ff5f2) {
         this.options.onboardingAccessibilityFinished();
      }

      Narrator.getNarrator().clear();
      arg1_mb833cf469a1ff5f2.run();
   }

   private void closeAndSetScreen(Screen arg0_mdbd5a2dafe4d7837) {
      this.close(false, () -> this.minecraft.setScreen(arg0_mdbd5a2dafe4d7837));
   }

   @Override
   public void init() {
      LinearLayout local1_1_md238580d1bdcdf17 = this.layout.addToContents(LinearLayout.vertical());
      local1_1_md238580d1bdcdf17.defaultCellSetting().alignHorizontallyCenter().padding(4);
      this.textWidget = local1_1_md238580d1bdcdf17.addChild(
         new FocusableTextWidget(this.width, this.title, this.font), arg0_m03182db84ae227db -> arg0_m03182db84ae227db.padding(8)
      );
      if (this.options.narrator().createButton(this.options) instanceof CycleButton local2_2_md238580d1bdcdf17) {
         this.narratorButton = local2_2_md238580d1bdcdf17;
         this.narratorButton.active = this.narratorAvailable;
         local1_1_md238580d1bdcdf17.addChild(this.narratorButton);
      }

      local1_1_md238580d1bdcdf17.addChild(
         CommonButtons.accessibility(150, arg0_m35d455841028cbad -> this.closeAndSetScreen(new AccessibilityOptionsScreen(this, this.minecraft.options)), false)
      );
      local1_1_md238580d1bdcdf17.addChild(
         CommonButtons.language(
            150,
            arg0_m196c3d7905e66ed6 -> this.closeAndSetScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())),
            false
         )
      );
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_CONTINUE, arg0_m7863d4e996fa13da -> this.onClose()).build());
      this.layout.visitWidgets(this::addRenderableWidget);
      this.repositionElements();
   }

   public AccessibilityOnboardingScreen(Options arg0_m89a49db71f80f6cd, Runnable arg1_m89a49db71f80f6cd) {
      super(TITLE);
      this.options = arg0_m89a49db71f80f6cd;
      this.onClose = arg1_m89a49db71f80f6cd;
      this.logoRenderer = new LogoRenderer(true);
      this.narratorAvailable = Minecraft.getInstance().getNarrator().isActive();
   }
}
