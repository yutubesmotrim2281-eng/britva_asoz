package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShulkerBoxScreen extends AbstractContainerScreen<ShulkerBoxMenu> {
   private static final ResourceLocation CONTAINER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/shulker_box.png");

   @Override
   protected void renderBg(GuiGraphics arg0_m1753ed92e5fb50ab, float arg1_m1753ed92e5fb50ab, int arg2_m1753ed92e5fb50ab, int arg3_m1753ed92e5fb50ab) {
      int local5_1_m1753ed92e5fb50ab = (this.width - this.imageWidth) / 2;
      int local6_2_m1753ed92e5fb50ab = (this.height - this.imageHeight) / 2;
      arg0_m1753ed92e5fb50ab.blit(
         RenderType::guiTextured,
         CONTAINER_TEXTURE,
         local5_1_m1753ed92e5fb50ab,
         local6_2_m1753ed92e5fb50ab,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
   }

   public ShulkerBoxScreen(ShulkerBoxMenu arg0_mda8337372bfc7c6f, Inventory arg1_mda8337372bfc7c6f, Component arg2_mda8337372bfc7c6f) {
      super(arg0_mda8337372bfc7c6f, arg1_mda8337372bfc7c6f, arg2_mda8337372bfc7c6f);
      this.imageHeight++;
   }

   @Override
   public void render(GuiGraphics arg0_mc4259ccdc19c8071, int arg1_mc4259ccdc19c8071, int arg2_mc4259ccdc19c8071, float arg3_mc4259ccdc19c8071) {
      super.render(arg0_mc4259ccdc19c8071, arg1_mc4259ccdc19c8071, arg2_mc4259ccdc19c8071, arg3_mc4259ccdc19c8071);
      this.renderTooltip(arg0_mc4259ccdc19c8071, arg1_mc4259ccdc19c8071, arg2_mc4259ccdc19c8071);
   }
}
