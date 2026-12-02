package net.minecraft.client.gui.screens.inventory;

import britva.client.module.impl.utils.BetterMinecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractRecipeBookScreen<T extends RecipeBookMenu> extends AbstractContainerScreen<T> implements RecipeUpdateListener {
   private final RecipeBookComponent<?> recipeBookComponent;
   private boolean widthTooNarrow;

   @Override
   public void render(GuiGraphics arg0_mc060215f8cbe9a09, int arg1_mc060215f8cbe9a09, int arg2_mc060215f8cbe9a09, float arg3_mc060215f8cbe9a09) {
      boolean var9;
      label29: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")) {
               var9 = true;
               break label29;
            }
         }

         var9 = false;
      }

      boolean local5_3_mc060215f8cbe9a09 = var9;
      if (local5_3_mc060215f8cbe9a09) {
         float local6_4_mc060215f8cbe9a09 = 0.6F + this.openAnim.floatValue() * 0.4F;
         float local7_5_mc060215f8cbe9a09 = this.width / 2.0F;
         float local8_6_mc060215f8cbe9a09 = this.height / 2.0F;
         arg0_mc060215f8cbe9a09.pose().pushPose();
         arg0_mc060215f8cbe9a09.pose().translate(local7_5_mc060215f8cbe9a09, local8_6_mc060215f8cbe9a09, 0.0F);
         arg0_mc060215f8cbe9a09.pose().scale(local6_4_mc060215f8cbe9a09, local6_4_mc060215f8cbe9a09, 1.0F);
         arg0_mc060215f8cbe9a09.pose().translate(-local7_5_mc060215f8cbe9a09, -local8_6_mc060215f8cbe9a09, 0.0F);
      }

      if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
         this.renderBackground(arg0_mc060215f8cbe9a09, arg1_mc060215f8cbe9a09, arg2_mc060215f8cbe9a09, arg3_mc060215f8cbe9a09);
      } else {
         super.render(arg0_mc060215f8cbe9a09, arg1_mc060215f8cbe9a09, arg2_mc060215f8cbe9a09, arg3_mc060215f8cbe9a09);
      }

      this.recipeBookComponent.render(arg0_mc060215f8cbe9a09, arg1_mc060215f8cbe9a09, arg2_mc060215f8cbe9a09, arg3_mc060215f8cbe9a09);
      this.renderTooltip(arg0_mc060215f8cbe9a09, arg1_mc060215f8cbe9a09, arg2_mc060215f8cbe9a09);
      this.recipeBookComponent.renderTooltip(arg0_mc060215f8cbe9a09, arg1_mc060215f8cbe9a09, arg2_mc060215f8cbe9a09, this.hoveredSlot);
      if (local5_3_mc060215f8cbe9a09) {
         arg0_mc060215f8cbe9a09.pose().popPose();
      }
   }

   @Override
   public void containerTick() {
      super.containerTick();
      this.recipeBookComponent.tick();
   }

   @Override
   protected void init() {
      super.init();
      this.widthTooNarrow = this.width < 379;
      this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow);
      this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
      this.initButton();
   }

   @Override
   protected void slotClicked(Slot arg0_m35b48f8325779014, int arg1_m35b48f8325779014, int arg2_m35b48f8325779014, ClickType arg3_m35b48f8325779014) {
      super.slotClicked(arg0_m35b48f8325779014, arg1_m35b48f8325779014, arg2_m35b48f8325779014, arg3_m35b48f8325779014);
      this.recipeBookComponent.slotClicked(arg0_m35b48f8325779014);
   }

   @Override
   public void recipesUpdated() {
      this.recipeBookComponent.recipesUpdated();
   }

   @Override
   public boolean mouseClicked(double arg0_mbdb0cd27c3ab6891, double arg1_mbdb0cd27c3ab6891, int arg2_mbdb0cd27c3ab6891) {
      if (this.recipeBookComponent.mouseClicked(arg0_mbdb0cd27c3ab6891, arg1_mbdb0cd27c3ab6891, arg2_mbdb0cd27c3ab6891)) {
         this.setFocused(this.recipeBookComponent);
         return true;
      } else {
         return this.widthTooNarrow && this.recipeBookComponent.isVisible()
            ? true
            : super.mouseClicked(arg0_mbdb0cd27c3ab6891, arg1_mbdb0cd27c3ab6891, arg2_mbdb0cd27c3ab6891);
      }
   }

   public AbstractRecipeBookScreen(
      T arg0_m1640318e29ebc128, RecipeBookComponent<?> arg1_m1640318e29ebc128, Inventory arg2_m1640318e29ebc128, Component arg3_m1640318e29ebc128
   ) {
      super(arg0_m1640318e29ebc128, arg2_m1640318e29ebc128, arg3_m1640318e29ebc128);
      this.recipeBookComponent = arg1_m1640318e29ebc128;
   }

   @Override
   public boolean keyPressed(int arg0_md0e810189f8a6d49, int arg1_md0e810189f8a6d49, int arg2_md0e810189f8a6d49) {
      return this.recipeBookComponent.keyPressed(arg0_md0e810189f8a6d49, arg1_md0e810189f8a6d49, arg2_md0e810189f8a6d49)
         ? true
         : super.keyPressed(arg0_md0e810189f8a6d49, arg1_md0e810189f8a6d49, arg2_md0e810189f8a6d49);
   }

   private void initButton() {
      ScreenPosition local1_1_m230a383e333c73de = this.getRecipeBookButtonPosition();
      this.addRenderableWidget(
         new ImageButton(
            local1_1_m230a383e333c73de.x(), local1_1_m230a383e333c73de.y(), 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, arg0_mcac150318cda0717 -> {
               this.recipeBookComponent.toggleVisibility();
               this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
               ScreenPosition local2_1_mcac150318cda0717 = this.getRecipeBookButtonPosition();
               arg0_mcac150318cda0717.setPosition(local2_1_mcac150318cda0717.x(), local2_1_mcac150318cda0717.y());
               this.onRecipeBookButtonClick();
            }
         )
      );
      this.addWidget(this.recipeBookComponent);
   }

   protected void onRecipeBookButtonClick() {
   }

   @Override
   public boolean charTyped(char arg0_m5799fd5117206a67, int arg1_m5799fd5117206a67) {
      return this.recipeBookComponent.charTyped(arg0_m5799fd5117206a67, arg1_m5799fd5117206a67)
         ? true
         : super.charTyped(arg0_m5799fd5117206a67, arg1_m5799fd5117206a67);
   }

   @Override
   protected boolean isHovering(
      int arg0_m73e833cbeb963b34,
      int arg1_m73e833cbeb963b34,
      int arg2_m73e833cbeb963b34,
      int arg3_m73e833cbeb963b34,
      double arg4_m73e833cbeb963b34,
      double arg5_m73e833cbeb963b34
   ) {
      return (!this.widthTooNarrow || !this.recipeBookComponent.isVisible())
         && super.isHovering(
            arg0_m73e833cbeb963b34, arg1_m73e833cbeb963b34, arg2_m73e833cbeb963b34, arg3_m73e833cbeb963b34, arg4_m73e833cbeb963b34, arg5_m73e833cbeb963b34
         );
   }

   @Override
   protected void renderSlots(GuiGraphics arg0_m3dbd163f348c7b05) {
      super.renderSlots(arg0_m3dbd163f348c7b05);
      this.recipeBookComponent.renderGhostRecipe(arg0_m3dbd163f348c7b05, this.isBiggerResultSlot());
   }

   @Override
   public void fillGhostRecipe(RecipeDisplay arg0_m6bd5f8787ff366f7) {
      this.recipeBookComponent.fillGhostRecipe(arg0_m6bd5f8787ff366f7);
   }

   protected boolean isBiggerResultSlot() {
      return true;
   }

   @Override
   protected boolean hasClickedOutside(
      double arg0_m2161c657cea74a85, double arg1_m2161c657cea74a85, int arg2_m2161c657cea74a85, int arg3_m2161c657cea74a85, int arg4_m2161c657cea74a85
   ) {
      boolean local8_4_m2161c657cea74a85 = arg0_m2161c657cea74a85 < arg2_m2161c657cea74a85
         || arg1_m2161c657cea74a85 < arg3_m2161c657cea74a85
         || arg0_m2161c657cea74a85 >= arg2_m2161c657cea74a85 + this.imageWidth
         || arg1_m2161c657cea74a85 >= arg3_m2161c657cea74a85 + this.imageHeight;
      return this.recipeBookComponent
            .hasClickedOutside(
               arg0_m2161c657cea74a85, arg1_m2161c657cea74a85, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, arg4_m2161c657cea74a85
            )
         && local8_4_m2161c657cea74a85;
   }

   protected abstract ScreenPosition getRecipeBookButtonPosition();
}
