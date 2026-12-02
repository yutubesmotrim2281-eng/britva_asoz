package com.mojang.realmsclient.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsParentalConsentScreen extends RealmsScreen {
   private static final Component MESSAGE = Component.translatable("mco.account.privacy.information");
   private static final int SPACING = 15;
   private final LinearLayout layout = LinearLayout.vertical();
   private final Screen lastScreen;
   @Nullable
   private MultiLineTextWidget textWidget;

   public RealmsParentalConsentScreen(Screen arg0_m38e71801f6abf9ed) {
      super(GameNarrator.NO_TITLE);
      this.lastScreen = arg0_m38e71801f6abf9ed;
   }

   @Override
   public Component getNarrationMessage() {
      return MESSAGE;
   }

   @Override
   public void init() {
      this.layout.spacing(15).defaultCellSetting().alignHorizontallyCenter();
      this.textWidget = new MultiLineTextWidget(MESSAGE, this.font).setCentered(true);
      this.layout.addChild(this.textWidget);
      LinearLayout local1_1_maab22a6ccec32602 = this.layout.addChild(LinearLayout.horizontal().spacing(8));
      Component local2_2_maab22a6ccec32602 = Component.translatable("mco.account.privacy.info.button");
      local1_1_maab22a6ccec32602.addChild(Button.builder(local2_2_maab22a6ccec32602, ConfirmLinkScreen.confirmLink(this, CommonLinks.GDPR)).build());
      local1_1_maab22a6ccec32602.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_m2e47e3994b22e0b2 -> this.onClose()).build());
      this.layout.visitWidgets(arg0_m7a84f7f4e7b12a37 -> {
         AbstractWidget local2_1_m7a84f7f4e7b12a37 = this.addRenderableWidget(arg0_m7a84f7f4e7b12a37);
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      if (this.textWidget != null) {
         this.textWidget.setMaxWidth(this.width - 15);
      }

      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }
}
