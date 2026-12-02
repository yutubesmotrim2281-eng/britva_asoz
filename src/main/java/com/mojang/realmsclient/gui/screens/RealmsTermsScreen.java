package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsTermsScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.terms.title");
   private static final Component TERMS_STATIC_TEXT = Component.translatable("mco.terms.sentence.1");
   private static final Component TERMS_LINK_TEXT = CommonComponents.space()
      .append(Component.translatable("mco.terms.sentence.2").withStyle(Style.EMPTY.withUnderlined(true)));
   private final Screen lastScreen;
   private final RealmsServer realmsServer;
   private boolean onLink;

   @Override
   public boolean mouseClicked(double arg0_mc596a491ff3ee745, double arg1_mc596a491ff3ee745, int arg2_mc596a491ff3ee745) {
      if (this.onLink) {
         this.minecraft.keyboardHandler.setClipboard(CommonLinks.REALMS_TERMS.toString());
         Util.getPlatform().openUri(CommonLinks.REALMS_TERMS);
         return true;
      } else {
         return super.mouseClicked(arg0_mc596a491ff3ee745, arg1_mc596a491ff3ee745, arg2_mc596a491ff3ee745);
      }
   }

   @Override
   public void render(GuiGraphics arg0_ma07edf6904ec9640, int arg1_ma07edf6904ec9640, int arg2_ma07edf6904ec9640, float arg3_ma07edf6904ec9640) {
      super.render(arg0_ma07edf6904ec9640, arg1_ma07edf6904ec9640, arg2_ma07edf6904ec9640, arg3_ma07edf6904ec9640);
      arg0_ma07edf6904ec9640.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
      arg0_ma07edf6904ec9640.drawString(this.font, TERMS_STATIC_TEXT, this.width / 2 - 120, row(5), -1);
      int local5_1_ma07edf6904ec9640 = this.font.width(TERMS_STATIC_TEXT);
      int local6_2_ma07edf6904ec9640 = this.width / 2 - 121 + local5_1_ma07edf6904ec9640;
      int local7_3_ma07edf6904ec9640 = row(5);
      int local8_4_ma07edf6904ec9640 = local6_2_ma07edf6904ec9640 + this.font.width(TERMS_LINK_TEXT) + 1;
      int local9_5_ma07edf6904ec9640 = local7_3_ma07edf6904ec9640 + 1 + 9;
      this.onLink = local6_2_ma07edf6904ec9640 <= arg1_ma07edf6904ec9640
         && arg1_ma07edf6904ec9640 <= local8_4_ma07edf6904ec9640
         && local7_3_ma07edf6904ec9640 <= arg2_ma07edf6904ec9640
         && arg2_ma07edf6904ec9640 <= local9_5_ma07edf6904ec9640;
      arg0_ma07edf6904ec9640.drawString(this.font, TERMS_LINK_TEXT, this.width / 2 - 120 + local5_1_ma07edf6904ec9640, row(5), this.onLink ? 7107012 : 3368635);
   }

   @Override
   public boolean keyPressed(int arg0_m3e8381c779bae39b, int arg1_m3e8381c779bae39b, int arg2_m3e8381c779bae39b) {
      if (arg0_m3e8381c779bae39b == 256) {
         this.minecraft.setScreen(this.lastScreen);
         return true;
      } else {
         return super.keyPressed(arg0_m3e8381c779bae39b, arg1_m3e8381c779bae39b, arg2_m3e8381c779bae39b);
      }
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), TERMS_STATIC_TEXT).append(CommonComponents.SPACE).append(TERMS_LINK_TEXT);
   }

   private void agreedToTos() {
      RealmsClient local1_1_m8e8a559a39d1e6da = RealmsClient.create();

      try {
         local1_1_m8e8a559a39d1e6da.agreeToTos();
         this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, new GetServerDetailsTask(this.lastScreen, this.realmsServer)));
      } catch (RealmsServiceException local2_4_m8e8a559a39d1e6da) {
         LOGGER.error("Couldn't agree to TOS", local2_4_m8e8a559a39d1e6da);
      }
   }

   public RealmsTermsScreen(Screen arg0_me94be7a05ad70b11, RealmsServer arg1_me94be7a05ad70b11) {
      super(TITLE);
      this.lastScreen = arg0_me94be7a05ad70b11;
      this.realmsServer = arg1_me94be7a05ad70b11;
   }

   @Override
   public void init() {
      int local1_1_maae640c316656ea8 = this.width / 4 - 2;
      this.addRenderableWidget(
         Button.builder(Component.translatable("mco.terms.buttons.agree"), arg0_md399074938279b78 -> this.agreedToTos())
            .bounds(this.width / 4, row(12), local1_1_maae640c316656ea8, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("mco.terms.buttons.disagree"), arg0_m7a564c7d3d842ff9 -> this.minecraft.setScreen(this.lastScreen))
            .bounds(this.width / 2 + 4, row(12), local1_1_maae640c316656ea8, 20)
            .build()
      );
   }
}
