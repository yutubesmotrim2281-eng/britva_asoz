package net.minecraft.client.gui.screens.recipebook;

import java.util.List;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RecipeBookTabButton extends StateSwitchingButton {
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/tab"), ResourceLocation.withDefaultNamespace("recipe_book/tab_selected")
   );
   private final RecipeBookComponent.TabInfo tabInfo;
   private static final float ANIMATION_TIME = 15.0F;
   private float animationTime;

   public boolean updateVisibility(ClientRecipeBook arg0_m74e3f6afb5c78e59) {
      List<RecipeCollection> local2_1_m74e3f6afb5c78e59 = arg0_m74e3f6afb5c78e59.getCollection(this.tabInfo.category());
      this.visible = false;

      for (RecipeCollection local4_3_m74e3f6afb5c78e59 : local2_1_m74e3f6afb5c78e59) {
         if (local4_3_m74e3f6afb5c78e59.hasAnySelected()) {
            this.visible = true;
            break;
         }
      }

      return this.visible;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m74f3dd5b800955f4, int arg1_m74f3dd5b800955f4, int arg2_m74f3dd5b800955f4, float arg3_m74f3dd5b800955f4) {
      if (this.sprites != null) {
         if (this.animationTime > 0.0F) {
            float local5_1_m74f3dd5b800955f4 = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
            arg0_m74f3dd5b800955f4.pose().pushPose();
            arg0_m74f3dd5b800955f4.pose().translate(this.getX() + 8, this.getY() + 12, 0.0F);
            arg0_m74f3dd5b800955f4.pose().scale(1.0F, local5_1_m74f3dd5b800955f4, 1.0F);
            arg0_m74f3dd5b800955f4.pose().translate(-(this.getX() + 8), -(this.getY() + 12), 0.0F);
         }

         ResourceLocation local5_3_m74f3dd5b800955f4 = this.sprites.get(true, this.isStateTriggered);
         int local6_4_m74f3dd5b800955f4 = this.getX();
         if (this.isStateTriggered) {
            local6_4_m74f3dd5b800955f4 -= 2;
         }

         arg0_m74f3dd5b800955f4.blitSprite(
            RenderType::guiTextured, local5_3_m74f3dd5b800955f4, local6_4_m74f3dd5b800955f4, this.getY(), this.width, this.height
         );
         this.renderIcon(arg0_m74f3dd5b800955f4);
         if (this.animationTime > 0.0F) {
            arg0_m74f3dd5b800955f4.pose().popPose();
            this.animationTime -= arg3_m74f3dd5b800955f4;
         }
      }
   }

   public ExtendedRecipeBookCategory getCategory() {
      return this.tabInfo.category();
   }

   private void renderIcon(GuiGraphics arg0_m4518a374cfb47ab4) {
      int local2_3_m4518a374cfb47ab4 = this.isStateTriggered ? -2 : 0;
      if (this.tabInfo.secondaryIcon().isPresent()) {
         arg0_m4518a374cfb47ab4.renderFakeItem(this.tabInfo.primaryIcon(), this.getX() + 3 + local2_3_m4518a374cfb47ab4, this.getY() + 5);
         arg0_m4518a374cfb47ab4.renderFakeItem(this.tabInfo.secondaryIcon().get(), this.getX() + 14 + local2_3_m4518a374cfb47ab4, this.getY() + 5);
      } else {
         arg0_m4518a374cfb47ab4.renderFakeItem(this.tabInfo.primaryIcon(), this.getX() + 9 + local2_3_m4518a374cfb47ab4, this.getY() + 5);
      }
   }

   public RecipeBookTabButton(RecipeBookComponent.TabInfo arg0_mcb3026a3765c734c) {
      super(0, 0, 35, 27, false);
      this.tabInfo = arg0_mcb3026a3765c734c;
      this.initTextureValues(SPRITES);
   }

   public void startAnimation(ClientRecipeBook arg0_mc626593f891de6f6, boolean arg1_mc626593f891de6f6) {
      RecipeCollection.CraftableStatus local3_3_mc626593f891de6f6 = arg1_mc626593f891de6f6
         ? RecipeCollection.CraftableStatus.CRAFTABLE
         : RecipeCollection.CraftableStatus.ANY;

      for (RecipeCollection local5_5_mc626593f891de6f6 : arg0_mc626593f891de6f6.getCollection(this.tabInfo.category())) {
         for (RecipeDisplayEntry local7_7_mc626593f891de6f6 : local5_5_mc626593f891de6f6.getSelectedRecipes(local3_3_mc626593f891de6f6)) {
            if (arg0_mc626593f891de6f6.willHighlight(local7_7_mc626593f891de6f6.id())) {
               this.animationTime = 15.0F;
               return;
            }
         }
      }
   }
}
