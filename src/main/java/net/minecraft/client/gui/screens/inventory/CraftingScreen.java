package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CraftingScreen extends AbstractRecipeBookScreen<CraftingMenu> {
   private static final ResourceLocation CRAFTING_TABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/crafting_table.png");

   @Override
   protected ScreenPosition getRecipeBookButtonPosition() {
      return new ScreenPosition(this.leftPos + 5, this.height / 2 - 49);
   }

   @Override
   protected void init() {
      super.init();
      this.titleLabelX = 29;
   }

   public CraftingScreen(CraftingMenu arg0_m735e68d98f66cf72, Inventory arg1_m735e68d98f66cf72, Component arg2_m735e68d98f66cf72) {
      super(arg0_m735e68d98f66cf72, new CraftingRecipeBookComponent(arg0_m735e68d98f66cf72), arg1_m735e68d98f66cf72, arg2_m735e68d98f66cf72);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m0d538260ecc77c0d, float arg1_m0d538260ecc77c0d, int arg2_m0d538260ecc77c0d, int arg3_m0d538260ecc77c0d) {
      int local5_1_m0d538260ecc77c0d = this.leftPos;
      int local6_2_m0d538260ecc77c0d = (this.height - this.imageHeight) / 2;
      arg0_m0d538260ecc77c0d.blit(
         RenderType::guiTextured,
         CRAFTING_TABLE_LOCATION,
         local5_1_m0d538260ecc77c0d,
         local6_2_m0d538260ecc77c0d,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
   }
}
