package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GrindstoneScreen extends AbstractContainerScreen<GrindstoneMenu> {
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/grindstone/error");
   private static final ResourceLocation GRINDSTONE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/grindstone.png");

   @Override
   protected void renderBg(GuiGraphics arg0_m37c7aabd308c43fc, float arg1_m37c7aabd308c43fc, int arg2_m37c7aabd308c43fc, int arg3_m37c7aabd308c43fc) {
      int local5_1_m37c7aabd308c43fc = (this.width - this.imageWidth) / 2;
      int local6_2_m37c7aabd308c43fc = (this.height - this.imageHeight) / 2;
      arg0_m37c7aabd308c43fc.blit(
         RenderType::guiTextured,
         GRINDSTONE_LOCATION,
         local5_1_m37c7aabd308c43fc,
         local6_2_m37c7aabd308c43fc,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
         arg0_m37c7aabd308c43fc.blitSprite(RenderType::guiTextured, ERROR_SPRITE, local5_1_m37c7aabd308c43fc + 92, local6_2_m37c7aabd308c43fc + 31, 28, 21);
      }
   }

   public GrindstoneScreen(GrindstoneMenu arg0_m0db798a28a140d00, Inventory arg1_m0db798a28a140d00, Component arg2_m0db798a28a140d00) {
      super(arg0_m0db798a28a140d00, arg1_m0db798a28a140d00, arg2_m0db798a28a140d00);
   }

   @Override
   public void render(GuiGraphics arg0_mf238eb7b1988e6d8, int arg1_mf238eb7b1988e6d8, int arg2_mf238eb7b1988e6d8, float arg3_mf238eb7b1988e6d8) {
      super.render(arg0_mf238eb7b1988e6d8, arg1_mf238eb7b1988e6d8, arg2_mf238eb7b1988e6d8, arg3_mf238eb7b1988e6d8);
      this.renderTooltip(arg0_mf238eb7b1988e6d8, arg1_mf238eb7b1988e6d8, arg2_mf238eb7b1988e6d8);
   }
}
