package net.minecraft.client.gui.screens;

import net.minecraft.Util;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonLinks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DemoIntroScreen extends Screen {
   private static final ResourceLocation DEMO_BACKGROUND_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/demo_background.png");
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   private MultiLineLabel movementMessage = MultiLineLabel.EMPTY;
   private MultiLineLabel durationMessage = MultiLineLabel.EMPTY;

   public DemoIntroScreen() {
      super(Component.translatable("demo.help.title"));
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m1a2e90c258a7d029, int arg1_m1a2e90c258a7d029, int arg2_m1a2e90c258a7d029, float arg3_m1a2e90c258a7d029) {
      super.renderBackground(arg0_m1a2e90c258a7d029, arg1_m1a2e90c258a7d029, arg2_m1a2e90c258a7d029, arg3_m1a2e90c258a7d029);
      int local5_1_m1a2e90c258a7d029 = (this.width - 248) / 2;
      int local6_2_m1a2e90c258a7d029 = (this.height - 166) / 2;
      arg0_m1a2e90c258a7d029.blit(
         RenderType::guiTextured, DEMO_BACKGROUND_LOCATION, local5_1_m1a2e90c258a7d029, local6_2_m1a2e90c258a7d029, 0.0F, 0.0F, 248, 166, 256, 256
      );
   }

   @Override
   public void render(GuiGraphics arg0_m3a79aecc6ed916d5, int arg1_m3a79aecc6ed916d5, int arg2_m3a79aecc6ed916d5, float arg3_m3a79aecc6ed916d5) {
      super.render(arg0_m3a79aecc6ed916d5, arg1_m3a79aecc6ed916d5, arg2_m3a79aecc6ed916d5, arg3_m3a79aecc6ed916d5);
      int local5_1_m3a79aecc6ed916d5 = (this.width - 248) / 2 + 10;
      int local6_2_m3a79aecc6ed916d5 = (this.height - 166) / 2 + 8;
      arg0_m3a79aecc6ed916d5.drawString(this.font, this.title, local5_1_m3a79aecc6ed916d5, local6_2_m3a79aecc6ed916d5, 2039583, false);
      local6_2_m3a79aecc6ed916d5 = this.movementMessage
         .renderLeftAlignedNoShadow(arg0_m3a79aecc6ed916d5, local5_1_m3a79aecc6ed916d5, local6_2_m3a79aecc6ed916d5 + 12, 12, 5197647);
      this.durationMessage.renderLeftAlignedNoShadow(arg0_m3a79aecc6ed916d5, local5_1_m3a79aecc6ed916d5, local6_2_m3a79aecc6ed916d5 + 20, 9, 2039583);
   }

   @Override
   protected void init() {
      int local1_1_m695f680406271531 = -16;
      this.addRenderableWidget(Button.builder(Component.translatable("demo.help.buy"), arg0_mc6f9356aeac14cb1 -> {
         arg0_mc6f9356aeac14cb1.active = false;
         Util.getPlatform().openUri(CommonLinks.BUY_MINECRAFT_JAVA);
      }).bounds(this.width / 2 - 116, this.height / 2 + 62 + -16, 114, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("demo.help.later"), arg0_mdb21229126e11997 -> {
         this.minecraft.setScreen(null);
         this.minecraft.mouseHandler.grabMouse();
      }).bounds(this.width / 2 + 2, this.height / 2 + 62 + -16, 114, 20).build());
      Options local2_2_m695f680406271531 = this.minecraft.options;
      this.movementMessage = MultiLineLabel.create(
         this.font,
         Component.translatable(
            "demo.help.movementShort",
            local2_2_m695f680406271531.keyUp.getTranslatedKeyMessage(),
            local2_2_m695f680406271531.keyLeft.getTranslatedKeyMessage(),
            local2_2_m695f680406271531.keyDown.getTranslatedKeyMessage(),
            local2_2_m695f680406271531.keyRight.getTranslatedKeyMessage()
         ),
         Component.translatable("demo.help.movementMouse"),
         Component.translatable("demo.help.jump", local2_2_m695f680406271531.keyJump.getTranslatedKeyMessage()),
         Component.translatable("demo.help.inventory", local2_2_m695f680406271531.keyInventory.getTranslatedKeyMessage())
      );
      this.durationMessage = MultiLineLabel.create(this.font, Component.translatable("demo.help.fullWrapped"), 218);
   }
}
