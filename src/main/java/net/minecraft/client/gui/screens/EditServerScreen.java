package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EditServerScreen extends Screen {
   private static final Component NAME_LABEL = Component.translatable("addServer.enterName");
   private static final Component IP_LABEL = Component.translatable("addServer.enterIp");
   private Button addButton;
   private final BooleanConsumer callback;
   private final ServerData serverData;
   private EditBox ipEdit;
   private EditBox nameEdit;
   private final Screen lastScreen;

   @Override
   protected void init() {
      this.nameEdit = new EditBox(this.font, this.width / 2 - 100, 66, 200, 20, Component.translatable("addServer.enterName"));
      this.nameEdit.setValue(this.serverData.name);
      this.nameEdit.setResponder(arg0_m7b867c2e50206a69 -> this.updateAddButtonStatus());
      this.addWidget(this.nameEdit);
      this.ipEdit = new EditBox(this.font, this.width / 2 - 100, 106, 200, 20, Component.translatable("addServer.enterIp"));
      this.ipEdit.setMaxLength(128);
      this.ipEdit.setValue(this.serverData.ip);
      this.ipEdit.setResponder(arg0_md1c8f8790cb3273a -> this.updateAddButtonStatus());
      this.addWidget(this.ipEdit);
      this.addRenderableWidget(
         CycleButton.builder(ServerData.ServerPackStatus::getName)
            .withValues(ServerData.ServerPackStatus.values())
            .withInitialValue(this.serverData.getResourcePackStatus())
            .create(
               this.width / 2 - 100,
               this.height / 4 + 72,
               200,
               20,
               Component.translatable("addServer.resourcePack"),
               (arg0_m530247456dc13fce, arg1_m530247456dc13fce) -> this.serverData.setResourcePackStatus(arg1_m530247456dc13fce)
            )
      );
      this.addButton = this.addRenderableWidget(
         Button.builder(Component.translatable("addServer.add"), arg0_m276c1c6b86050434 -> this.onAdd())
            .bounds(this.width / 2 - 100, this.height / 4 + 96 + 18, 200, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m24710f8f63da622a -> this.callback.accept(false))
            .bounds(this.width / 2 - 100, this.height / 4 + 120 + 18, 200, 20)
            .build()
      );
      this.updateAddButtonStatus();
   }

   private void updateAddButtonStatus() {
      this.addButton.active = ServerAddress.isValidAddress(this.ipEdit.getValue()) && !this.nameEdit.getValue().isEmpty();
   }

   private void onAdd() {
      this.serverData.name = this.nameEdit.getValue();
      this.serverData.ip = this.ipEdit.getValue();
      this.callback.accept(true);
   }

   public EditServerScreen(Screen arg0_me270fe2a8a3dbc3a, BooleanConsumer arg1_me270fe2a8a3dbc3a, ServerData arg2_me270fe2a8a3dbc3a) {
      super(Component.translatable("addServer.title"));
      this.lastScreen = arg0_me270fe2a8a3dbc3a;
      this.callback = arg1_me270fe2a8a3dbc3a;
      this.serverData = arg2_me270fe2a8a3dbc3a;
   }

   @Override
   public void render(GuiGraphics arg0_m3d891dc4ae970e86, int arg1_m3d891dc4ae970e86, int arg2_m3d891dc4ae970e86, float arg3_m3d891dc4ae970e86) {
      super.render(arg0_m3d891dc4ae970e86, arg1_m3d891dc4ae970e86, arg2_m3d891dc4ae970e86, arg3_m3d891dc4ae970e86);
      arg0_m3d891dc4ae970e86.drawCenteredString(this.font, this.title, this.width / 2, 17, 16777215);
      arg0_m3d891dc4ae970e86.drawString(this.font, NAME_LABEL, this.width / 2 - 100 + 1, 53, 10526880);
      arg0_m3d891dc4ae970e86.drawString(this.font, IP_LABEL, this.width / 2 - 100 + 1, 94, 10526880);
      this.nameEdit.render(arg0_m3d891dc4ae970e86, arg1_m3d891dc4ae970e86, arg2_m3d891dc4ae970e86, arg3_m3d891dc4ae970e86);
      this.ipEdit.render(arg0_m3d891dc4ae970e86, arg1_m3d891dc4ae970e86, arg2_m3d891dc4ae970e86, arg3_m3d891dc4ae970e86);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void resize(Minecraft arg0_m1d7bedd42d762f7d, int arg1_m1d7bedd42d762f7d, int arg2_m1d7bedd42d762f7d) {
      String local4_1_m1d7bedd42d762f7d = this.ipEdit.getValue();
      String local5_2_m1d7bedd42d762f7d = this.nameEdit.getValue();
      this.init(arg0_m1d7bedd42d762f7d, arg1_m1d7bedd42d762f7d, arg2_m1d7bedd42d762f7d);
      this.ipEdit.setValue(local4_1_m1d7bedd42d762f7d);
      this.nameEdit.setValue(local5_2_m1d7bedd42d762f7d);
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameEdit);
   }
}
