package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

public class FurnaceMenu extends AbstractFurnaceMenu {
   public FurnaceMenu(int arg0_mbcc8a638b7e7bb5a, Inventory arg1_mbcc8a638b7e7bb5a) {
      super(MenuType.FURNACE, RecipeType.SMELTING, RecipePropertySet.FURNACE_INPUT, RecipeBookType.FURNACE, arg0_mbcc8a638b7e7bb5a, arg1_mbcc8a638b7e7bb5a);
   }

   public FurnaceMenu(int arg0_m014d2cbec83c5116, Inventory arg1_m014d2cbec83c5116, Container arg2_m014d2cbec83c5116, ContainerData arg3_m014d2cbec83c5116) {
      super(
         MenuType.FURNACE,
         RecipeType.SMELTING,
         RecipePropertySet.FURNACE_INPUT,
         RecipeBookType.FURNACE,
         arg0_m014d2cbec83c5116,
         arg1_m014d2cbec83c5116,
         arg2_m014d2cbec83c5116,
         arg3_m014d2cbec83c5116
      );
   }
}
