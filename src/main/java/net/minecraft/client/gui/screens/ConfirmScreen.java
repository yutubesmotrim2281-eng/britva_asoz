package net.minecraft.client.gui.screens;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ConfirmScreen extends Screen {
   private static final int MARGIN = 20;
   private final Component message;
   private MultiLineLabel multilineMessage = MultiLineLabel.EMPTY;
   protected Component yesButton;
   protected Component noButton;
   private int delayTicker;
   protected final BooleanConsumer callback;
   private final List<Button> exitButtons = Lists.newArrayList();

   @Override
   public void render(GuiGraphics arg0_m53be1aa057dc63af, int arg1_m53be1aa057dc63af, int arg2_m53be1aa057dc63af, float arg3_m53be1aa057dc63af) {
      super.render(arg0_m53be1aa057dc63af, arg1_m53be1aa057dc63af, arg2_m53be1aa057dc63af, arg3_m53be1aa057dc63af);
      arg0_m53be1aa057dc63af.drawCenteredString(this.font, this.title, this.width / 2, this.titleTop(), 16777215);
      this.multilineMessage.renderCentered(arg0_m53be1aa057dc63af, this.width / 2, this.messageTop());
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public void setDelay(int arg0_m4126b410b63f937f) {
      this.delayTicker = arg0_m4126b410b63f937f;

      for (Button local3_2_m4126b410b63f937f : this.exitButtons) {
         local3_2_m4126b410b63f937f.active = false;
      }
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), this.message);
   }

   private int titleTop() {
      int local1_1_m02634c41bc41fde3 = (this.height - this.messageHeight()) / 2;
      return Mth.clamp(local1_1_m02634c41bc41fde3 - 20 - 9, 10, 80);
   }

   public ConfirmScreen(
      BooleanConsumer arg0_m062bda76d73d7f4e,
      Component arg1_m062bda76d73d7f4e,
      Component arg2_m062bda76d73d7f4e,
      Component arg3_m062bda76d73d7f4e,
      Component arg4_m062bda76d73d7f4e
   ) {
      super(arg1_m062bda76d73d7f4e);
      this.callback = arg0_m062bda76d73d7f4e;
      this.message = arg2_m062bda76d73d7f4e;
      this.yesButton = arg3_m062bda76d73d7f4e;
      this.noButton = arg4_m062bda76d73d7f4e;
   }

   @Override
   public void tick() {
      super.tick();
      if (--this.delayTicker == 0) {
         for (Button local2_2_m58d4b22a6a0e5b38 : this.exitButtons) {
            local2_2_m58d4b22a6a0e5b38.active = true;
         }
      }
   }

   protected void addButtons(int arg0_mec13534cbd9ce708) {
      this.addExitButton(
         Button.builder(this.yesButton, arg0_m7688ef593c579ce0 -> this.callback.accept(true))
            .bounds(this.width / 2 - 155, arg0_mec13534cbd9ce708, 150, 20)
            .build()
      );
      this.addExitButton(
         Button.builder(this.noButton, arg0_mf385cb62ef75a2e4 -> this.callback.accept(false))
            .bounds(this.width / 2 - 155 + 160, arg0_mec13534cbd9ce708, 150, 20)
            .build()
      );
   }

   public ConfirmScreen(BooleanConsumer arg0_m79bcedb2ae75e160, Component arg1_m79bcedb2ae75e160, Component arg2_m79bcedb2ae75e160) {
      this(arg0_m79bcedb2ae75e160, arg1_m79bcedb2ae75e160, arg2_m79bcedb2ae75e160, CommonComponents.GUI_YES, CommonComponents.GUI_NO);
   }

   private int messageHeight() {
      return this.multilineMessage.getLineCount() * 9;
   }

   @Override
   public boolean keyPressed(int arg0_me8ad29be2ec2d963, int arg1_me8ad29be2ec2d963, int arg2_me8ad29be2ec2d963) {
      if (arg0_me8ad29be2ec2d963 == 256) {
         this.callback.accept(false);
         return true;
      } else {
         return super.keyPressed(arg0_me8ad29be2ec2d963, arg1_me8ad29be2ec2d963, arg2_me8ad29be2ec2d963);
      }
   }

   protected void addExitButton(Button arg0_ma64781609ae2abb2) {
      this.exitButtons.add(this.addRenderableWidget(arg0_ma64781609ae2abb2));
   }

   @Override
   protected void init() {
      super.init();
      this.multilineMessage = MultiLineLabel.create(this.font, this.message, this.width - 50);
      int local1_1_m45821fce68db5d42 = Mth.clamp(this.messageTop() + this.messageHeight() + 20, this.height / 6 + 96, this.height - 24);
      this.exitButtons.clear();
      this.addButtons(local1_1_m45821fce68db5d42);
   }

   private int messageTop() {
      return this.titleTop() + 20;
   }
}
