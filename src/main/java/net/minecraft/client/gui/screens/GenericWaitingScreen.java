package net.minecraft.client.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GenericWaitingScreen extends Screen {
   private static final int TITLE_Y = 80;
   private static final int MESSAGE_Y = 120;
   private static final int MESSAGE_MAX_WIDTH = 360;
   @Nullable
   private final Component messageText;
   private final Component buttonLabel;
   private final Runnable buttonCallback;
   @Nullable
   private MultiLineLabel message;
   private Button button;
   private int disableButtonTicks;

   public static GenericWaitingScreen createCompleted(
      Component arg0_m23b6f4be631db402, Component arg1_m23b6f4be631db402, Component arg2_m23b6f4be631db402, Runnable arg3_m23b6f4be631db402
   ) {
      return new GenericWaitingScreen(arg0_m23b6f4be631db402, arg1_m23b6f4be631db402, arg2_m23b6f4be631db402, arg3_m23b6f4be631db402, 20);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return this.message != null && this.button.active;
   }

   @Override
   protected void init() {
      super.init();
      if (this.messageText != null) {
         this.message = MultiLineLabel.create(this.font, this.messageText, 360);
      }

      int local1_2_m29cced03a7da5fd0 = 150;
      int local2_3_m29cced03a7da5fd0 = 20;
      int local3_6_m29cced03a7da5fd0 = this.message != null ? this.message.getLineCount() : 1;
      int local4_7_m29cced03a7da5fd0 = Math.max(local3_6_m29cced03a7da5fd0, 5) * 9;
      int local5_8_m29cced03a7da5fd0 = Math.min(120 + local4_7_m29cced03a7da5fd0, this.height - 40);
      this.button = this.addRenderableWidget(
         Button.builder(this.buttonLabel, arg0_m1710e46016bd0693 -> this.onClose()).bounds((this.width - 150) / 2, local5_8_m29cced03a7da5fd0, 150, 20).build()
      );
   }

   @Override
   public void tick() {
      if (this.disableButtonTicks > 0) {
         this.disableButtonTicks--;
      }

      this.button.active = this.disableButtonTicks == 0;
   }

   @Override
   public void onClose() {
      this.buttonCallback.run();
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.title, this.messageText != null ? this.messageText : CommonComponents.EMPTY);
   }

   protected GenericWaitingScreen(
      Component arg0_mc4ac55a8fd8711b0,
      @Nullable Component arg1_mc4ac55a8fd8711b0,
      Component arg2_mc4ac55a8fd8711b0,
      Runnable arg3_mc4ac55a8fd8711b0,
      int arg4_mc4ac55a8fd8711b0
   ) {
      super(arg0_mc4ac55a8fd8711b0);
      this.messageText = arg1_mc4ac55a8fd8711b0;
      this.buttonLabel = arg2_mc4ac55a8fd8711b0;
      this.buttonCallback = arg3_mc4ac55a8fd8711b0;
      this.disableButtonTicks = arg4_mc4ac55a8fd8711b0;
   }

   public static GenericWaitingScreen createWaiting(Component arg0_mbc369ced5544f3bc, Component arg1_mbc369ced5544f3bc, Runnable arg2_mbc369ced5544f3bc) {
      return new GenericWaitingScreen(arg0_mbc369ced5544f3bc, null, arg1_mbc369ced5544f3bc, arg2_mbc369ced5544f3bc, 0);
   }

   @Override
   public void render(GuiGraphics arg0_m4432e342fac158e0, int arg1_m4432e342fac158e0, int arg2_m4432e342fac158e0, float arg3_m4432e342fac158e0) {
      super.render(arg0_m4432e342fac158e0, arg1_m4432e342fac158e0, arg2_m4432e342fac158e0, arg3_m4432e342fac158e0);
      arg0_m4432e342fac158e0.drawCenteredString(this.font, this.title, this.width / 2, 80, 16777215);
      if (this.message == null) {
         String local5_1_m4432e342fac158e0 = LoadingDotsText.get(Util.getMillis());
         arg0_m4432e342fac158e0.drawCenteredString(this.font, local5_1_m4432e342fac158e0, this.width / 2, 120, 10526880);
      } else {
         this.message.renderCentered(arg0_m4432e342fac158e0, this.width / 2, 120);
      }
   }
}
