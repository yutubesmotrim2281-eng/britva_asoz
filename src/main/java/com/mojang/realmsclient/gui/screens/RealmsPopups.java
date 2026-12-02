package com.mojang.realmsclient.gui.screens;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsPopups {
   private static final int COLOR_INFO = 8226750;
   private static final Component INFO = Component.translatable("mco.info").withColor(8226750);
   private static final Component WARNING = Component.translatable("mco.warning").withColor(-65536);

   public static PopupScreen infoPopupScreen(Screen arg0_m3b76730143f104cd, Component arg1_m3b76730143f104cd, Consumer<PopupScreen> arg2_m3b76730143f104cd) {
      return new PopupScreen.Builder(arg0_m3b76730143f104cd, INFO)
         .setMessage(arg1_m3b76730143f104cd)
         .addButton(CommonComponents.GUI_CONTINUE, arg2_m3b76730143f104cd)
         .addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose)
         .build();
   }

   public static PopupScreen warningAcknowledgePopupScreen(
      Screen arg0_mfecca118c0c3e0de, Component arg1_mfecca118c0c3e0de, Consumer<PopupScreen> arg2_mfecca118c0c3e0de
   ) {
      return new PopupScreen.Builder(arg0_mfecca118c0c3e0de, WARNING)
         .setMessage(arg1_mfecca118c0c3e0de)
         .addButton(CommonComponents.GUI_OK, arg2_mfecca118c0c3e0de)
         .build();
   }

   public static PopupScreen warningPopupScreen(Screen arg0_m7e66c0d2ba335c93, Component arg1_m7e66c0d2ba335c93, Consumer<PopupScreen> arg2_m7e66c0d2ba335c93) {
      return new PopupScreen.Builder(arg0_m7e66c0d2ba335c93, WARNING)
         .setMessage(arg1_m7e66c0d2ba335c93)
         .addButton(CommonComponents.GUI_CONTINUE, arg2_m7e66c0d2ba335c93)
         .addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose)
         .build();
   }
}
