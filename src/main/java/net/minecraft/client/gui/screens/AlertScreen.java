package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AlertScreen extends Screen {
   private static final int LABEL_Y = 90;
   private final Component messageText;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   private final Runnable callback;
   private final Component okButton;
   private final boolean shouldCloseOnEsc;

   public AlertScreen(
      Runnable arg0_m9289c06781e759b6,
      Component arg1_m9289c06781e759b6,
      Component arg2_m9289c06781e759b6,
      Component arg3_m9289c06781e759b6,
      boolean arg4_m9289c06781e759b6
   ) {
      super(arg1_m9289c06781e759b6);
      this.callback = arg0_m9289c06781e759b6;
      this.messageText = arg2_m9289c06781e759b6;
      this.okButton = arg3_m9289c06781e759b6;
      this.shouldCloseOnEsc = arg4_m9289c06781e759b6;
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), this.messageText);
   }

   @Override
   protected void init() {
      super.init();
      this.message = MultiLineLabel.create(this.font, this.messageText, this.width - 50);
      int local1_1_m38cfb6e62aec6e5b = this.message.getLineCount() * 9;
      int local2_2_m38cfb6e62aec6e5b = Mth.clamp(90 + local1_1_m38cfb6e62aec6e5b + 12, this.height / 6 + 96, this.height - 24);
      int local3_3_m38cfb6e62aec6e5b = 150;
      this.addRenderableWidget(
         Button.builder(this.okButton, arg0_m08eb69a43bf917e4 -> this.callback.run())
            .bounds((this.width - 150) / 2, local2_2_m38cfb6e62aec6e5b, 150, 20)
            .build()
      );
   }

   @Override
   public void render(GuiGraphics arg0_mf310f6cd084a5c13, int arg1_mf310f6cd084a5c13, int arg2_mf310f6cd084a5c13, float arg3_mf310f6cd084a5c13) {
      super.render(arg0_mf310f6cd084a5c13, arg1_mf310f6cd084a5c13, arg2_mf310f6cd084a5c13, arg3_mf310f6cd084a5c13);
      arg0_mf310f6cd084a5c13.drawCenteredString(this.font, this.title, this.width / 2, 70, 16777215);
      this.message.renderCentered(arg0_mf310f6cd084a5c13, this.width / 2, 90);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return this.shouldCloseOnEsc;
   }

   public AlertScreen(Runnable arg0_m35556b1546783822, Component arg1_m35556b1546783822, Component arg2_m35556b1546783822) {
      this(arg0_m35556b1546783822, arg1_m35556b1546783822, arg2_m35556b1546783822, CommonComponents.GUI_BACK, true);
   }
}
