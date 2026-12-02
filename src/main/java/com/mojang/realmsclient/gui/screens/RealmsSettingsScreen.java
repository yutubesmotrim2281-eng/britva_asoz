package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.dto.RealmsServer;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsSettingsScreen extends RealmsScreen {
   private static final int COMPONENT_WIDTH = 212;
   private static final Component NAME_LABEL = Component.translatable("mco.configure.world.name");
   private static final Component DESCRIPTION_LABEL = Component.translatable("mco.configure.world.description");
   private final RealmsConfigureWorldScreen configureWorldScreen;
   private final RealmsServer serverData;
   private EditBox descEdit;
   private EditBox nameEdit;

   public void save() {
      this.configureWorldScreen.saveSettings(this.nameEdit.getValue(), this.descEdit.getValue());
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameEdit);
   }

   public RealmsSettingsScreen(RealmsConfigureWorldScreen arg0_m04e6d6b4e0cde5e9, RealmsServer arg1_m04e6d6b4e0cde5e9) {
      super(Component.translatable("mco.configure.world.settings.title"));
      this.configureWorldScreen = arg0_m04e6d6b4e0cde5e9;
      this.serverData = arg1_m04e6d6b4e0cde5e9;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.configureWorldScreen);
   }

   @Override
   public void render(GuiGraphics arg0_mb70facfdb993afbb, int arg1_mb70facfdb993afbb, int arg2_mb70facfdb993afbb, float arg3_mb70facfdb993afbb) {
      super.render(arg0_mb70facfdb993afbb, arg1_mb70facfdb993afbb, arg2_mb70facfdb993afbb, arg3_mb70facfdb993afbb);
      arg0_mb70facfdb993afbb.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
      arg0_mb70facfdb993afbb.drawString(this.font, NAME_LABEL, this.width / 2 - 106, row(3), -1);
      arg0_mb70facfdb993afbb.drawString(this.font, DESCRIPTION_LABEL, this.width / 2 - 106, row(7), -1);
   }

   @Override
   public void init() {
      int local1_1_m404c3534e6af665a = this.width / 2 - 106;
      String local2_4_m404c3534e6af665a = this.serverData.state == RealmsServer.State.OPEN
         ? "mco.configure.world.buttons.close"
         : "mco.configure.world.buttons.open";
      Button local3_5_m404c3534e6af665a = Button.builder(
            Component.translatable(local2_4_m404c3534e6af665a),
            arg0_m31897aa0c840bd58 -> {
               if (this.serverData.state == RealmsServer.State.OPEN) {
                  this.minecraft
                     .setScreen(
                        RealmsPopups.infoPopupScreen(
                           this, Component.translatable("mco.configure.world.close.question.line1"), arg0_mee949e71c5e458b5 -> this.configureWorldScreen.closeTheWorld()
                        )
                     );
               } else {
                  this.configureWorldScreen.openTheWorld(false);
               }
            }
         )
         .bounds(this.width / 2 - 53, row(0), 106, 20)
         .build();
      this.addRenderableWidget(local3_5_m404c3534e6af665a);
      this.nameEdit = new EditBox(this.minecraft.font, local1_1_m404c3534e6af665a, row(4), 212, 20, Component.translatable("mco.configure.world.name"));
      this.nameEdit.setMaxLength(32);
      this.nameEdit.setValue(Objects.requireNonNullElse(this.serverData.getName(), ""));
      this.addRenderableWidget(this.nameEdit);
      this.descEdit = new EditBox(this.minecraft.font, local1_1_m404c3534e6af665a, row(8), 212, 20, Component.translatable("mco.configure.world.description"));
      this.descEdit.setMaxLength(32);
      this.descEdit.setValue(this.serverData.getDescription());
      this.addRenderableWidget(this.descEdit);
      Button local4_6_m404c3534e6af665a = this.addRenderableWidget(
         Button.builder(Component.translatable("mco.configure.world.buttons.done"), arg0_m158f5b8d1cef41eb -> this.save())
            .bounds(local1_1_m404c3534e6af665a - 2, row(12), 106, 20)
            .build()
      );
      this.nameEdit.setResponder(arg1_m3d05fe0ec747d13e -> local4_6_m404c3534e6af665a.active = !StringUtil.isBlank(arg1_m3d05fe0ec747d13e));
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, arg0_m5c57f851124e4926 -> this.onClose()).bounds(this.width / 2 + 2, row(12), 106, 20).build()
      );
   }
}
