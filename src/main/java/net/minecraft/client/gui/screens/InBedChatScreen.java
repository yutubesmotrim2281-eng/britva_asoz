package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class InBedChatScreen extends ChatScreen {
   private Button leaveBedButton;

   @Override
   protected void init() {
      super.init();
      this.leaveBedButton = Button.builder(Component.translatable("multiplayer.stopSleeping"), arg0_m024158a48fc253f6 -> this.sendWakeUp())
         .bounds(this.width / 2 - 100, this.height - 40, 200, 20)
         .build();
      this.addRenderableWidget(this.leaveBedButton);
   }

   @Override
   public boolean charTyped(char arg0_m8082030e1340cdb1, int arg1_m8082030e1340cdb1) {
      return !this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())
         ? true
         : super.charTyped(arg0_m8082030e1340cdb1, arg1_m8082030e1340cdb1);
   }

   public void onPlayerWokeUp() {
      if (this.input.getValue().isEmpty()) {
         this.minecraft.setScreen(null);
      } else {
         this.minecraft.setScreen(new ChatScreen(this.input.getValue()));
      }
   }

   private void sendWakeUp() {
      ClientPacketListener local1_1_m41241559f92fdbbb = this.minecraft.player.connection;
      local1_1_m41241559f92fdbbb.send(new ServerboundPlayerCommandPacket(this.minecraft.player, ServerboundPlayerCommandPacket.Action.STOP_SLEEPING));
   }

   @Override
   public void render(GuiGraphics arg0_mdc7b1f410799206f, int arg1_mdc7b1f410799206f, int arg2_mdc7b1f410799206f, float arg3_mdc7b1f410799206f) {
      if (!this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())) {
         this.leaveBedButton.render(arg0_mdc7b1f410799206f, arg1_mdc7b1f410799206f, arg2_mdc7b1f410799206f, arg3_mdc7b1f410799206f);
      } else {
         super.render(arg0_mdc7b1f410799206f, arg1_mdc7b1f410799206f, arg2_mdc7b1f410799206f, arg3_mdc7b1f410799206f);
      }
   }

   public InBedChatScreen() {
      super("");
   }

   @Override
   public void onClose() {
      this.sendWakeUp();
   }

   @Override
   public boolean keyPressed(int arg0_m12eee20a356deddd, int arg1_m12eee20a356deddd, int arg2_m12eee20a356deddd) {
      if (arg0_m12eee20a356deddd == 256) {
         this.sendWakeUp();
      }

      if (!this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())) {
         return true;
      }

      if (arg0_m12eee20a356deddd != 257 && arg0_m12eee20a356deddd != 335) {
         return super.keyPressed(arg0_m12eee20a356deddd, arg1_m12eee20a356deddd, arg2_m12eee20a356deddd);
      }

      this.handleChatInput(this.input.getValue(), true);
      this.input.setValue("");
      this.minecraft.gui.getChat().resetChatScroll();
      return true;
   }
}
