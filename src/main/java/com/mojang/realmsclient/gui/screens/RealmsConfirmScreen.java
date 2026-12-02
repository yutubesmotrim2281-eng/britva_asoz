package com.mojang.realmsclient.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsConfirmScreen extends RealmsScreen {
   protected BooleanConsumer callback;
   private final Component title1;
   private final Component title2;

   @Override
   public void render(GuiGraphics arg0_m30e1d8189b18e712, int arg1_m30e1d8189b18e712, int arg2_m30e1d8189b18e712, float arg3_m30e1d8189b18e712) {
      super.render(arg0_m30e1d8189b18e712, arg1_m30e1d8189b18e712, arg2_m30e1d8189b18e712, arg3_m30e1d8189b18e712);
      arg0_m30e1d8189b18e712.drawCenteredString(this.font, this.title1, this.width / 2, row(3), -1);
      arg0_m30e1d8189b18e712.drawCenteredString(this.font, this.title2, this.width / 2, row(5), -1);
   }

   @Override
   public void init() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_YES, arg0_me53b49b5cbe1d1ba -> this.callback.accept(true)).bounds(this.width / 2 - 105, row(9), 100, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_NO, arg0_m0cf098c76ec50ba1 -> this.callback.accept(false)).bounds(this.width / 2 + 5, row(9), 100, 20).build()
      );
   }

   public RealmsConfirmScreen(BooleanConsumer arg0_m5c270435e5c77db9, Component arg1_m5c270435e5c77db9, Component arg2_m5c270435e5c77db9) {
      super(GameNarrator.NO_TITLE);
      this.callback = arg0_m5c270435e5c77db9;
      this.title1 = arg1_m5c270435e5c77db9;
      this.title2 = arg2_m5c270435e5c77db9;
   }
}
