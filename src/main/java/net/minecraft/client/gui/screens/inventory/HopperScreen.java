package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HopperScreen extends AbstractContainerScreen<HopperMenu> {
   private static final ResourceLocation HOPPER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/hopper.png");

   public HopperScreen(HopperMenu arg0_mc233c07b1757e6c8, Inventory arg1_mc233c07b1757e6c8, Component arg2_mc233c07b1757e6c8) {
      super(arg0_mc233c07b1757e6c8, arg1_mc233c07b1757e6c8, arg2_mc233c07b1757e6c8);
      this.imageHeight = 133;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   @Override
   public void render(GuiGraphics arg0_mb27aa4fbc7df4c72, int arg1_mb27aa4fbc7df4c72, int arg2_mb27aa4fbc7df4c72, float arg3_mb27aa4fbc7df4c72) {
      super.render(arg0_mb27aa4fbc7df4c72, arg1_mb27aa4fbc7df4c72, arg2_mb27aa4fbc7df4c72, arg3_mb27aa4fbc7df4c72);
      this.renderTooltip(arg0_mb27aa4fbc7df4c72, arg1_mb27aa4fbc7df4c72, arg2_mb27aa4fbc7df4c72);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_mc9b205a816730159, float arg1_mc9b205a816730159, int arg2_mc9b205a816730159, int arg3_mc9b205a816730159) {
      int local5_1_mc9b205a816730159 = (this.width - this.imageWidth) / 2;
      int local6_2_mc9b205a816730159 = (this.height - this.imageHeight) / 2;
      arg0_mc9b205a816730159.blit(
         RenderType::guiTextured,
         HOPPER_LOCATION,
         local5_1_mc9b205a816730159,
         local6_2_mc9b205a816730159,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
   }
}
