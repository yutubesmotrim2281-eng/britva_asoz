package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DispenserScreen extends AbstractContainerScreen<DispenserMenu> {
   private static final ResourceLocation CONTAINER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/dispenser.png");

   @Override
   protected void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   public DispenserScreen(DispenserMenu arg0_m3267b11d849da518, Inventory arg1_m3267b11d849da518, Component arg2_m3267b11d849da518) {
      super(arg0_m3267b11d849da518, arg1_m3267b11d849da518, arg2_m3267b11d849da518);
   }

   @Override
   public void render(GuiGraphics arg0_m068b69dda5884550, int arg1_m068b69dda5884550, int arg2_m068b69dda5884550, float arg3_m068b69dda5884550) {
      super.render(arg0_m068b69dda5884550, arg1_m068b69dda5884550, arg2_m068b69dda5884550, arg3_m068b69dda5884550);
      this.renderTooltip(arg0_m068b69dda5884550, arg1_m068b69dda5884550, arg2_m068b69dda5884550);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m7ccb1a92f81859ba, float arg1_m7ccb1a92f81859ba, int arg2_m7ccb1a92f81859ba, int arg3_m7ccb1a92f81859ba) {
      int local5_1_m7ccb1a92f81859ba = (this.width - this.imageWidth) / 2;
      int local6_2_m7ccb1a92f81859ba = (this.height - this.imageHeight) / 2;
      arg0_m7ccb1a92f81859ba.blit(
         RenderType::guiTextured,
         CONTAINER_LOCATION,
         local5_1_m7ccb1a92f81859ba,
         local6_2_m7ccb1a92f81859ba,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
   }
}
