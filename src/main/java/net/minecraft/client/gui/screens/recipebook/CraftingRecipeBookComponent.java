package net.minecraft.client.gui.screens.recipebook;

import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CraftingRecipeBookComponent extends RecipeBookComponent<AbstractCraftingMenu> {
   private static final WidgetSprites FILTER_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/filter_enabled"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_disabled"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_enabled_highlighted"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_disabled_highlighted")
   );
   private static final Component ONLY_CRAFTABLES_TOOLTIP = Component.translatable("gui.recipebook.toggleRecipes.craftable");
   private static final List<RecipeBookComponent.TabInfo> TABS = List.of(
      new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.CRAFTING),
      new RecipeBookComponent.TabInfo(Items.IRON_AXE, Items.GOLDEN_SWORD, RecipeBookCategories.CRAFTING_EQUIPMENT),
      new RecipeBookComponent.TabInfo(Items.BRICKS, RecipeBookCategories.CRAFTING_BUILDING_BLOCKS),
      new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.APPLE, RecipeBookCategories.CRAFTING_MISC),
      new RecipeBookComponent.TabInfo(Items.REDSTONE, RecipeBookCategories.CRAFTING_REDSTONE)
   );

   public CraftingRecipeBookComponent(AbstractCraftingMenu arg0_m2522935add27605f) {
      super(arg0_m2522935add27605f, TABS);
   }

   @Override
   protected boolean isCraftingSlot(Slot arg0_m81074d7d8309d263) {
      return this.menu.getResultSlot() == arg0_m81074d7d8309d263 || this.menu.getInputGridSlots().contains(arg0_m81074d7d8309d263);
   }

   @Override
   protected Component getRecipeFilterName() {
      return ONLY_CRAFTABLES_TOOLTIP;
   }

   @Override
   protected void fillGhostRecipe(GhostSlots arg0_m472b94a7360e01da, RecipeDisplay arg1_m472b94a7360e01da, ContextMap arg2_m472b94a7360e01da) {
      arg0_m472b94a7360e01da.setResult(this.menu.getResultSlot(), arg2_m472b94a7360e01da, arg1_m472b94a7360e01da.result());
      Objects.requireNonNull(arg1_m472b94a7360e01da);
      switch (arg1_m472b94a7360e01da) {
         case ShapedCraftingRecipeDisplay local6_3_m472b94a7360e01da:
            List<Slot> local7_4_m472b94a7360e01da = this.menu.getInputGridSlots();
            PlaceRecipeHelper.placeRecipe(
               this.menu.getGridWidth(),
               this.menu.getGridHeight(),
               local6_3_m472b94a7360e01da.width(),
               local6_3_m472b94a7360e01da.height(),
               local6_3_m472b94a7360e01da.ingredients(),
               (arg3_mb675b9926e36f3d8, arg4_mb675b9926e36f3d8, arg5_mb675b9926e36f3d8, arg6_mb675b9926e36f3d8) -> {
                  Slot local7_1_mb675b9926e36f3d8 = local7_4_m472b94a7360e01da.get(arg4_mb675b9926e36f3d8);
                  arg0_m472b94a7360e01da.setInput(local7_1_mb675b9926e36f3d8, arg2_m472b94a7360e01da, arg3_mb675b9926e36f3d8);
               }
            );
            break;
         case ShapelessCraftingRecipeDisplay local8_6_m472b94a7360e01da:
            label15: {
               List<Slot> local9_7_m472b94a7360e01da = this.menu.getInputGridSlots();
               int local10_8_m472b94a7360e01da = Math.min(local8_6_m472b94a7360e01da.ingredients().size(), local9_7_m472b94a7360e01da.size());

               for (int local11_9_m472b94a7360e01da = 0; local11_9_m472b94a7360e01da < local10_8_m472b94a7360e01da; local11_9_m472b94a7360e01da++) {
                  arg0_m472b94a7360e01da.setInput(
                     local9_7_m472b94a7360e01da.get(local11_9_m472b94a7360e01da),
                     arg2_m472b94a7360e01da,
                     local8_6_m472b94a7360e01da.ingredients().get(local11_9_m472b94a7360e01da)
                  );
               }
               break label15;
            }
         default:
      }
   }

   @Override
   protected void selectMatchingRecipes(RecipeCollection arg0_m9895cfcd61a5d5f4, StackedItemContents arg1_m9895cfcd61a5d5f4) {
      arg0_m9895cfcd61a5d5f4.selectRecipes(arg1_m9895cfcd61a5d5f4, this::canDisplay);
   }

   private boolean canDisplay(RecipeDisplay arg0_me09c7582f654bf25) {
      int local2_1_me09c7582f654bf25 = this.menu.getGridWidth();
      int local3_2_me09c7582f654bf25 = this.menu.getGridHeight();
      Objects.requireNonNull(arg0_me09c7582f654bf25);

      return switch (arg0_me09c7582f654bf25) {
         case ShapedCraftingRecipeDisplay local6_5_me09c7582f654bf25 -> local2_1_me09c7582f654bf25 >= local6_5_me09c7582f654bf25.width()
            && local3_2_me09c7582f654bf25 >= local6_5_me09c7582f654bf25.height();
         case ShapelessCraftingRecipeDisplay local7_8_me09c7582f654bf25 -> local2_1_me09c7582f654bf25 * local3_2_me09c7582f654bf25
            >= local7_8_me09c7582f654bf25.ingredients().size();
         default -> false;
      };
   }

   @Override
   protected void initFilterButtonTextures() {
      this.filterButton.initTextureValues(FILTER_BUTTON_SPRITES);
   }
}
