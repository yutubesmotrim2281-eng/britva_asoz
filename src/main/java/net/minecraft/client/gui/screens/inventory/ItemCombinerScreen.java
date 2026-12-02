package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ItemCombinerScreen<T extends ItemCombinerMenu> extends AbstractContainerScreen<T> implements ContainerListener {
   private final ResourceLocation menuResource;

   protected abstract void renderErrorIcon(GuiGraphics var1, int var2, int var3);

   @Override
   public void slotChanged(AbstractContainerMenu arg0_m0aa55050841546b5, int arg1_m0aa55050841546b5, ItemStack arg2_m0aa55050841546b5) {
   }

   @Override
   public void render(GuiGraphics arg0_m803f8d0d8c4f4a90, int arg1_m803f8d0d8c4f4a90, int arg2_m803f8d0d8c4f4a90, float arg3_m803f8d0d8c4f4a90) {
      super.render(arg0_m803f8d0d8c4f4a90, arg1_m803f8d0d8c4f4a90, arg2_m803f8d0d8c4f4a90, arg3_m803f8d0d8c4f4a90);
      this.renderFg(arg0_m803f8d0d8c4f4a90, arg1_m803f8d0d8c4f4a90, arg2_m803f8d0d8c4f4a90, arg3_m803f8d0d8c4f4a90);
      this.renderTooltip(arg0_m803f8d0d8c4f4a90, arg1_m803f8d0d8c4f4a90, arg2_m803f8d0d8c4f4a90);
   }

   @Override
   protected void init() {
      super.init();
      this.subInit();
      this.menu.addSlotListener(this);
   }

   @Override
   public void removed() {
      super.removed();
      this.menu.removeSlotListener(this);
   }

   @Override
   public void dataChanged(AbstractContainerMenu arg0_m2866ed5af68cbd44, int arg1_m2866ed5af68cbd44, int arg2_m2866ed5af68cbd44) {
   }

   protected void renderFg(GuiGraphics arg0_maba798abad915c0f, int arg1_maba798abad915c0f, int arg2_maba798abad915c0f, float arg3_maba798abad915c0f) {
   }

   protected void subInit() {
   }

   public ItemCombinerScreen(
      T arg0_m5993cf99844f5e60, Inventory arg1_m5993cf99844f5e60, Component arg2_m5993cf99844f5e60, ResourceLocation arg3_m5993cf99844f5e60
   ) {
      super(arg0_m5993cf99844f5e60, arg1_m5993cf99844f5e60, arg2_m5993cf99844f5e60);
      this.menuResource = arg3_m5993cf99844f5e60;
   }

   @Override
   protected void renderBg(GuiGraphics arg0_maecccbfd398974de, float arg1_maecccbfd398974de, int arg2_maecccbfd398974de, int arg3_maecccbfd398974de) {
      arg0_maecccbfd398974de.blit(
         RenderType::guiTextured, this.menuResource, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      this.renderErrorIcon(arg0_maecccbfd398974de, this.leftPos, this.topPos);
   }
}
