package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.RecipeHolder;

public abstract class RecipeBookMenu extends AbstractContainerMenu {
   public abstract void fillCraftSlotsStackedContents(StackedItemContents var1);

   public RecipeBookMenu(MenuType<?> arg0_m3d9a2bc890bc95b6, int arg1_m3d9a2bc890bc95b6) {
      super(arg0_m3d9a2bc890bc95b6, arg1_m3d9a2bc890bc95b6);
   }

   public abstract RecipeBookMenu.PostPlaceAction handlePlacement(boolean var1, boolean var2, RecipeHolder<?> var3, ServerLevel var4, Inventory var5);

   public abstract RecipeBookType getRecipeBookType();

   public enum PostPlaceAction {
      NOTHING,
      PLACE_GHOST_RECIPE;
   }
}
