package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DirectJoinServerScreen extends Screen {
   private static final Component ENTER_IP_LABEL = Component.translatable("addServer.enterIp");
   private Button selectButton;
   private final ServerData serverData;
   private EditBox ipEdit;
   private final BooleanConsumer callback;
   private final Screen lastScreen;

   @Override
   protected void init() {
      this.ipEdit = new EditBox(this.font, this.width / 2 - 100, 116, 200, 20, Component.translatable("addServer.enterIp"));
      this.ipEdit.setMaxLength(128);
      this.ipEdit.setValue(this.minecraft.options.lastMpIp);
      this.ipEdit.setResponder(arg0_mb7fa21f0ad5248ba -> this.updateSelectButtonStatus());
      this.addWidget(this.ipEdit);
      this.selectButton = this.addRenderableWidget(
         Button.builder(Component.translatable("selectServer.select"), arg0_mc481d90d0b560f27 -> this.onSelect())
            .bounds(this.width / 2 - 100, this.height / 4 + 96 + 12, 200, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m68787f05bb54f83e -> this.callback.accept(false))
            .bounds(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20)
            .build()
      );
      this.updateSelectButtonStatus();
   }

   @Override
   public void resize(Minecraft arg0_mc258ba4b9a4297fa, int arg1_mc258ba4b9a4297fa, int arg2_mc258ba4b9a4297fa) {
      String local4_1_mc258ba4b9a4297fa = this.ipEdit.getValue();
      this.init(arg0_mc258ba4b9a4297fa, arg1_mc258ba4b9a4297fa, arg2_mc258ba4b9a4297fa);
      this.ipEdit.setValue(local4_1_mc258ba4b9a4297fa);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public boolean keyPressed(int arg0_mefd76a0aea62f90c, int arg1_mefd76a0aea62f90c, int arg2_mefd76a0aea62f90c) {
      if (this.selectButton.active && this.getFocused() == this.ipEdit && (arg0_mefd76a0aea62f90c == 257 || arg0_mefd76a0aea62f90c == 335)) {
         this.onSelect();
         return true;
      } else {
         return super.keyPressed(arg0_mefd76a0aea62f90c, arg1_mefd76a0aea62f90c, arg2_mefd76a0aea62f90c);
      }
   }

   @Override
   public void render(GuiGraphics arg0_ma0b146d34b659a64, int arg1_ma0b146d34b659a64, int arg2_ma0b146d34b659a64, float arg3_ma0b146d34b659a64) {
      super.render(arg0_ma0b146d34b659a64, arg1_ma0b146d34b659a64, arg2_ma0b146d34b659a64, arg3_ma0b146d34b659a64);
      arg0_ma0b146d34b659a64.drawCenteredString(this.font, this.title, this.width / 2, 20, 16777215);
      arg0_ma0b146d34b659a64.drawString(this.font, ENTER_IP_LABEL, this.width / 2 - 100 + 1, 100, 10526880);
      this.ipEdit.render(arg0_ma0b146d34b659a64, arg1_ma0b146d34b659a64, arg2_ma0b146d34b659a64, arg3_ma0b146d34b659a64);
   }

   private void onSelect() {
      this.serverData.ip = this.ipEdit.getValue();
      this.callback.accept(true);
   }

   @Override
   public void removed() {
      this.minecraft.options.lastMpIp = this.ipEdit.getValue();
      this.minecraft.options.save();
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.ipEdit);
   }

   private void updateSelectButtonStatus() {
      this.selectButton.active = ServerAddress.isValidAddress(this.ipEdit.getValue());
   }

   public DirectJoinServerScreen(Screen arg0_ma08e937039ad4253, BooleanConsumer arg1_ma08e937039ad4253, ServerData arg2_ma08e937039ad4253) {
      super(Component.translatable("selectServer.direct"));
      this.lastScreen = arg0_ma08e937039ad4253;
      this.serverData = arg2_ma08e937039ad4253;
      this.callback = arg1_ma08e937039ad4253;
   }
}
