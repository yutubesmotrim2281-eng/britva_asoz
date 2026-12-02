package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
   private final Component reason;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private final Screen parent;
   private int textHeight;

   public DisconnectedRealmsScreen(Screen arg0_mbc02f47d6b091a99, Component arg1_mbc02f47d6b091a99, Component arg2_mbc02f47d6b091a99) {
      super(arg1_mbc02f47d6b091a99);
      this.parent = arg0_mbc02f47d6b091a99;
      this.reason = arg2_mbc02f47d6b091a99;
   }

   @Override
   public void render(GuiGraphics arg0_m4935653a6da8b781, int arg1_m4935653a6da8b781, int arg2_m4935653a6da8b781, float arg3_m4935653a6da8b781) {
      super.render(arg0_m4935653a6da8b781, arg1_m4935653a6da8b781, arg2_m4935653a6da8b781, arg3_m4935653a6da8b781);
      arg0_m4935653a6da8b781.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - this.textHeight / 2 - 18, 11184810);
      this.message.renderCentered(arg0_m4935653a6da8b781, this.width / 2, this.height / 2 - this.textHeight / 2);
   }

   @Override
   public void init() {
      this.minecraft.getDownloadedPackSource().cleanupAfterDisconnect();
      this.message = MultiLineLabel.create(this.font, this.reason, this.width - 50);
      this.textHeight = this.message.getLineCount() * 9;
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m4003d8c29dc151af -> this.minecraft.setScreen(this.parent))
            .bounds(this.width / 2 - 100, this.height / 2 + this.textHeight / 2 + 9, 200, 20)
            .build()
      );
   }

   @Override
   public void onClose() {
      Minecraft.getInstance().setScreen(this.parent);
   }

   @Override
   public Component getNarrationMessage() {
      return Component.empty().append(this.title).append(": ").append(this.reason);
   }
}
