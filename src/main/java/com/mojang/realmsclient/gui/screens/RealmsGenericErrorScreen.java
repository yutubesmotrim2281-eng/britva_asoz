package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsGenericErrorScreen extends RealmsScreen {
   private final Screen nextScreen;
   private final RealmsGenericErrorScreen.ErrorMessage lines;
   private MultiLineLabel line2Split = MultiLineLabel.EMPTY;

   @Override
   public Component getNarrationMessage() {
      return Component.empty().append(this.lines.title).append(": ").append(this.lines.detail);
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(Component arg0_mebfe6dd9bc5cb511) {
      return errorMessage(Component.translatable("mco.errorMessage.generic"), arg0_mebfe6dd9bc5cb511);
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(RealmsServiceException arg0_m5bd843257d44f75f) {
      RealmsError local1_1_m5bd843257d44f75f = arg0_m5bd843257d44f75f.realmsError;
      return errorMessage(
         Component.translatable("mco.errorMessage.realmsService.realmsError", local1_1_m5bd843257d44f75f.errorCode()),
         local1_1_m5bd843257d44f75f.errorMessage()
      );
   }

   @Override
   public void init() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_OK, arg0_m510753b2673f5d84 -> this.onClose()).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build()
      );
      this.line2Split = MultiLineLabel.create(this.font, this.lines.detail, this.width * 3 / 4);
   }

   public RealmsGenericErrorScreen(Component arg0_m750ca997d8584c9b, Component arg1_m750ca997d8584c9b, Screen arg2_m750ca997d8584c9b) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = arg2_m750ca997d8584c9b;
      this.lines = errorMessage(arg0_m750ca997d8584c9b, arg1_m750ca997d8584c9b);
   }

   public RealmsGenericErrorScreen(RealmsServiceException arg0_mc8603ef203731ed9, Screen arg1_mc8603ef203731ed9) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = arg1_mc8603ef203731ed9;
      this.lines = errorMessage(arg0_mc8603ef203731ed9);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.nextScreen);
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(Component arg0_m845d6086fbbec828, Component arg1_m845d6086fbbec828) {
      return new RealmsGenericErrorScreen.ErrorMessage(arg0_m845d6086fbbec828, arg1_m845d6086fbbec828);
   }

   public RealmsGenericErrorScreen(Component arg0_m1da7805e75655d64, Screen arg1_m1da7805e75655d64) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = arg1_m1da7805e75655d64;
      this.lines = errorMessage(arg0_m1da7805e75655d64);
   }

   @Override
   public void render(GuiGraphics arg0_m6d093e6094e749c1, int arg1_m6d093e6094e749c1, int arg2_m6d093e6094e749c1, float arg3_m6d093e6094e749c1) {
      super.render(arg0_m6d093e6094e749c1, arg1_m6d093e6094e749c1, arg2_m6d093e6094e749c1, arg3_m6d093e6094e749c1);
      arg0_m6d093e6094e749c1.drawCenteredString(this.font, this.lines.title, this.width / 2, 80, -1);
      this.line2Split.renderCentered(arg0_m6d093e6094e749c1, this.width / 2, 100, 9, -2142128);
   }

   @OnlyIn(Dist.CLIENT)
   record ErrorMessage(Component title, Component detail) {
   }
}
