package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StonecutterScreen extends AbstractContainerScreen<StonecutterMenu> {
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");
   private static final ResourceLocation RECIPE_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_selected");
   private static final ResourceLocation RECIPE_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_highlighted");
   private static final ResourceLocation RECIPE_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe");
   private static final ResourceLocation BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/stonecutter.png");
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   private static final int RECIPES_COLUMNS = 4;
   private static final int RECIPES_ROWS = 3;
   private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
   private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
   private static final int SCROLLER_FULL_HEIGHT = 54;
   private static final int RECIPES_X = 52;
   private static final int RECIPES_Y = 14;
   private float scrollOffs;
   private boolean scrolling;
   private int startIndex;
   private boolean displayRecipes;

   private void containerChanged() {
      this.displayRecipes = this.menu.hasInputItem();
      if (!this.displayRecipes) {
         this.scrollOffs = 0.0F;
         this.startIndex = 0;
      }
   }

   private void renderButtons(
      GuiGraphics arg0_m9d960bba603eddca,
      int arg1_m9d960bba603eddca,
      int arg2_m9d960bba603eddca,
      int arg3_m9d960bba603eddca,
      int arg4_m9d960bba603eddca,
      int arg5_m9d960bba603eddca
   ) {
      for (int local7_1_m9d960bba603eddca = this.startIndex;
         local7_1_m9d960bba603eddca < arg5_m9d960bba603eddca && local7_1_m9d960bba603eddca < this.menu.getNumberOfVisibleRecipes();
         local7_1_m9d960bba603eddca++
      ) {
         int local8_2_m9d960bba603eddca = local7_1_m9d960bba603eddca - this.startIndex;
         int local9_3_m9d960bba603eddca = arg3_m9d960bba603eddca + local8_2_m9d960bba603eddca % 4 * 16;
         int local10_4_m9d960bba603eddca = local8_2_m9d960bba603eddca / 4;
         int local11_5_m9d960bba603eddca = arg4_m9d960bba603eddca + local10_4_m9d960bba603eddca * 18 + 2;
         ResourceLocation local12_6_m9d960bba603eddca;
         if (local7_1_m9d960bba603eddca == this.menu.getSelectedRecipeIndex()) {
            local12_6_m9d960bba603eddca = RECIPE_SELECTED_SPRITE;
         } else if (arg1_m9d960bba603eddca >= local9_3_m9d960bba603eddca
            && arg2_m9d960bba603eddca >= local11_5_m9d960bba603eddca
            && arg1_m9d960bba603eddca < local9_3_m9d960bba603eddca + 16
            && arg2_m9d960bba603eddca < local11_5_m9d960bba603eddca + 18) {
            local12_6_m9d960bba603eddca = RECIPE_HIGHLIGHTED_SPRITE;
         } else {
            local12_6_m9d960bba603eddca = RECIPE_SPRITE;
         }

         arg0_m9d960bba603eddca.blitSprite(
            RenderType::guiTextured, local12_6_m9d960bba603eddca, local9_3_m9d960bba603eddca, local11_5_m9d960bba603eddca - 1, 16, 18
         );
      }
   }

   @Override
   public boolean mouseDragged(
      double arg0_mad56d175b0d09976, double arg1_mad56d175b0d09976, int arg2_mad56d175b0d09976, double arg3_mad56d175b0d09976, double arg4_mad56d175b0d09976
   ) {
      if (this.scrolling && this.isScrollBarActive()) {
         int local10_1_mad56d175b0d09976 = this.topPos + 14;
         int local11_2_mad56d175b0d09976 = local10_1_mad56d175b0d09976 + 54;
         this.scrollOffs = ((float)arg1_mad56d175b0d09976 - local10_1_mad56d175b0d09976 - 7.5F)
            / (local11_2_mad56d175b0d09976 - local10_1_mad56d175b0d09976 - 15.0F);
         this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
         this.startIndex = (int)(this.scrollOffs * this.getOffscreenRows() + 0.5) * 4;
         return true;
      } else {
         return super.mouseDragged(arg0_mad56d175b0d09976, arg1_mad56d175b0d09976, arg2_mad56d175b0d09976, arg3_mad56d175b0d09976, arg4_mad56d175b0d09976);
      }
   }

   @Override
   public boolean mouseScrolled(double arg0_m3d72a98fd28bccbe, double arg1_m3d72a98fd28bccbe, double arg2_m3d72a98fd28bccbe, double arg3_m3d72a98fd28bccbe) {
      if (super.mouseScrolled(arg0_m3d72a98fd28bccbe, arg1_m3d72a98fd28bccbe, arg2_m3d72a98fd28bccbe, arg3_m3d72a98fd28bccbe)) {
         return true;
      }

      if (this.isScrollBarActive()) {
         int local9_2_m3d72a98fd28bccbe = this.getOffscreenRows();
         float local10_3_m3d72a98fd28bccbe = (float)arg3_m3d72a98fd28bccbe / local9_2_m3d72a98fd28bccbe;
         this.scrollOffs = Mth.clamp(this.scrollOffs - local10_3_m3d72a98fd28bccbe, 0.0F, 1.0F);
         this.startIndex = (int)(this.scrollOffs * local9_2_m3d72a98fd28bccbe + 0.5) * 4;
      }

      return true;
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m1bb0685311edfde8, float arg1_m1bb0685311edfde8, int arg2_m1bb0685311edfde8, int arg3_m1bb0685311edfde8) {
      int local5_1_m1bb0685311edfde8 = this.leftPos;
      int local6_2_m1bb0685311edfde8 = this.topPos;
      arg0_m1bb0685311edfde8.blit(
         RenderType::guiTextured, BG_LOCATION, local5_1_m1bb0685311edfde8, local6_2_m1bb0685311edfde8, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      int local7_3_m1bb0685311edfde8 = (int)(41.0F * this.scrollOffs);
      ResourceLocation local8_6_m1bb0685311edfde8 = this.isScrollBarActive() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
      arg0_m1bb0685311edfde8.blitSprite(
         RenderType::guiTextured,
         local8_6_m1bb0685311edfde8,
         local5_1_m1bb0685311edfde8 + 119,
         local6_2_m1bb0685311edfde8 + 15 + local7_3_m1bb0685311edfde8,
         12,
         15
      );
      int local9_7_m1bb0685311edfde8 = this.leftPos + 52;
      int local10_8_m1bb0685311edfde8 = this.topPos + 14;
      int local11_9_m1bb0685311edfde8 = this.startIndex + 12;
      this.renderButtons(
         arg0_m1bb0685311edfde8,
         arg2_m1bb0685311edfde8,
         arg3_m1bb0685311edfde8,
         local9_7_m1bb0685311edfde8,
         local10_8_m1bb0685311edfde8,
         local11_9_m1bb0685311edfde8
      );
      this.renderRecipes(arg0_m1bb0685311edfde8, local9_7_m1bb0685311edfde8, local10_8_m1bb0685311edfde8, local11_9_m1bb0685311edfde8);
   }

   private void renderRecipes(GuiGraphics arg0_mc8de61a487c3557b, int arg1_mc8de61a487c3557b, int arg2_mc8de61a487c3557b, int arg3_mc8de61a487c3557b) {
      SelectableRecipe.SingleInputSet<StonecutterRecipe> local5_1_mc8de61a487c3557b = this.menu.getVisibleRecipes();
      ContextMap local6_2_mc8de61a487c3557b = SlotDisplayContext.fromLevel(this.minecraft.level);

      for (int local7_3_mc8de61a487c3557b = this.startIndex;
         local7_3_mc8de61a487c3557b < arg3_mc8de61a487c3557b && local7_3_mc8de61a487c3557b < local5_1_mc8de61a487c3557b.size();
         local7_3_mc8de61a487c3557b++
      ) {
         int local8_4_mc8de61a487c3557b = local7_3_mc8de61a487c3557b - this.startIndex;
         int local9_5_mc8de61a487c3557b = arg1_mc8de61a487c3557b + local8_4_mc8de61a487c3557b % 4 * 16;
         int local10_6_mc8de61a487c3557b = local8_4_mc8de61a487c3557b / 4;
         int local11_7_mc8de61a487c3557b = arg2_mc8de61a487c3557b + local10_6_mc8de61a487c3557b * 18 + 2;
         SlotDisplay local12_8_mc8de61a487c3557b = local5_1_mc8de61a487c3557b.entries().get(local7_3_mc8de61a487c3557b).recipe().optionDisplay();
         arg0_mc8de61a487c3557b.renderItem(
            local12_8_mc8de61a487c3557b.resolveForFirstStack(local6_2_mc8de61a487c3557b), local9_5_mc8de61a487c3557b, local11_7_mc8de61a487c3557b
         );
      }
   }

   @Override
   public void render(GuiGraphics arg0_m5dbf3b9af459d012, int arg1_m5dbf3b9af459d012, int arg2_m5dbf3b9af459d012, float arg3_m5dbf3b9af459d012) {
      super.render(arg0_m5dbf3b9af459d012, arg1_m5dbf3b9af459d012, arg2_m5dbf3b9af459d012, arg3_m5dbf3b9af459d012);
      this.renderTooltip(arg0_m5dbf3b9af459d012, arg1_m5dbf3b9af459d012, arg2_m5dbf3b9af459d012);
   }

   @Override
   protected void renderTooltip(GuiGraphics arg0_mac8f6f190816c251, int arg1_mac8f6f190816c251, int arg2_mac8f6f190816c251) {
      super.renderTooltip(arg0_mac8f6f190816c251, arg1_mac8f6f190816c251, arg2_mac8f6f190816c251);
      if (this.displayRecipes) {
         int local4_1_mac8f6f190816c251 = this.leftPos + 52;
         int local5_2_mac8f6f190816c251 = this.topPos + 14;
         int local6_3_mac8f6f190816c251 = this.startIndex + 12;
         SelectableRecipe.SingleInputSet<StonecutterRecipe> local7_4_mac8f6f190816c251 = this.menu.getVisibleRecipes();

         for (int local8_5_mac8f6f190816c251 = this.startIndex;
            local8_5_mac8f6f190816c251 < local6_3_mac8f6f190816c251 && local8_5_mac8f6f190816c251 < local7_4_mac8f6f190816c251.size();
            local8_5_mac8f6f190816c251++
         ) {
            int local9_6_mac8f6f190816c251 = local8_5_mac8f6f190816c251 - this.startIndex;
            int local10_7_mac8f6f190816c251 = local4_1_mac8f6f190816c251 + local9_6_mac8f6f190816c251 % 4 * 16;
            int local11_8_mac8f6f190816c251 = local5_2_mac8f6f190816c251 + local9_6_mac8f6f190816c251 / 4 * 18 + 2;
            if (arg1_mac8f6f190816c251 >= local10_7_mac8f6f190816c251
               && arg1_mac8f6f190816c251 < local10_7_mac8f6f190816c251 + 16
               && arg2_mac8f6f190816c251 >= local11_8_mac8f6f190816c251
               && arg2_mac8f6f190816c251 < local11_8_mac8f6f190816c251 + 18) {
               ContextMap local12_9_mac8f6f190816c251 = SlotDisplayContext.fromLevel(this.minecraft.level);
               SlotDisplay local13_10_mac8f6f190816c251 = local7_4_mac8f6f190816c251.entries().get(local8_5_mac8f6f190816c251).recipe().optionDisplay();
               arg0_mac8f6f190816c251.renderTooltip(
                  this.font, local13_10_mac8f6f190816c251.resolveForFirstStack(local12_9_mac8f6f190816c251), arg1_mac8f6f190816c251, arg2_mac8f6f190816c251
               );
            }
         }
      }
   }

   @Override
   public boolean mouseClicked(double arg0_m53102c5ef45ca230, double arg1_m53102c5ef45ca230, int arg2_m53102c5ef45ca230) {
      this.scrolling = false;
      if (this.displayRecipes) {
         int local6_1_m53102c5ef45ca230 = this.leftPos + 52;
         int local7_2_m53102c5ef45ca230 = this.topPos + 14;
         int local8_3_m53102c5ef45ca230 = this.startIndex + 12;

         for (int local9_4_m53102c5ef45ca230 = this.startIndex; local9_4_m53102c5ef45ca230 < local8_3_m53102c5ef45ca230; local9_4_m53102c5ef45ca230++) {
            int local10_5_m53102c5ef45ca230 = local9_4_m53102c5ef45ca230 - this.startIndex;
            double local11_6_m53102c5ef45ca230 = arg0_m53102c5ef45ca230 - (local6_1_m53102c5ef45ca230 + local10_5_m53102c5ef45ca230 % 4 * 16);
            double local13_7_m53102c5ef45ca230 = arg1_m53102c5ef45ca230 - (local7_2_m53102c5ef45ca230 + local10_5_m53102c5ef45ca230 / 4 * 18);
            if (local11_6_m53102c5ef45ca230 >= 0.0
               && local13_7_m53102c5ef45ca230 >= 0.0
               && local11_6_m53102c5ef45ca230 < 16.0
               && local13_7_m53102c5ef45ca230 < 18.0
               && this.menu.clickMenuButton(this.minecraft.player, local9_4_m53102c5ef45ca230)) {
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
               this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, local9_4_m53102c5ef45ca230);
               return true;
            }
         }

         local6_1_m53102c5ef45ca230 = this.leftPos + 119;
         local7_2_m53102c5ef45ca230 = this.topPos + 9;
         if (arg0_m53102c5ef45ca230 >= local6_1_m53102c5ef45ca230
            && arg0_m53102c5ef45ca230 < local6_1_m53102c5ef45ca230 + 12
            && arg1_m53102c5ef45ca230 >= local7_2_m53102c5ef45ca230
            && arg1_m53102c5ef45ca230 < local7_2_m53102c5ef45ca230 + 54) {
            this.scrolling = true;
         }
      }

      return super.mouseClicked(arg0_m53102c5ef45ca230, arg1_m53102c5ef45ca230, arg2_m53102c5ef45ca230);
   }

   public StonecutterScreen(StonecutterMenu arg0_m7070685a732b5c91, Inventory arg1_m7070685a732b5c91, Component arg2_m7070685a732b5c91) {
      super(arg0_m7070685a732b5c91, arg1_m7070685a732b5c91, arg2_m7070685a732b5c91);
      arg0_m7070685a732b5c91.registerUpdateListener(this::containerChanged);
      this.titleLabelY--;
   }

   private boolean isScrollBarActive() {
      return this.displayRecipes && this.menu.getNumberOfVisibleRecipes() > 12;
   }

   protected int getOffscreenRows() {
      return (this.menu.getNumberOfVisibleRecipes() + 4 - 1) / 4 - 3;
   }
}
