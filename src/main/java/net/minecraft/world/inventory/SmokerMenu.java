package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

public class SmokerMenu extends AbstractFurnaceMenu {
   public SmokerMenu(int arg0_m29805fe7a80ccab1, Inventory arg1_m29805fe7a80ccab1) {
      super(MenuType.SMOKER, RecipeType.SMOKING, RecipePropertySet.SMOKER_INPUT, RecipeBookType.SMOKER, arg0_m29805fe7a80ccab1, arg1_m29805fe7a80ccab1);
   }

   public SmokerMenu(int arg0_m30975e078ea3005e, Inventory arg1_m30975e078ea3005e, Container arg2_m30975e078ea3005e, ContainerData arg3_m30975e078ea3005e) {
      super(
         MenuType.SMOKER,
         RecipeType.SMOKING,
         RecipePropertySet.SMOKER_INPUT,
         RecipeBookType.SMOKER,
         arg0_m30975e078ea3005e,
         arg1_m30975e078ea3005e,
         arg2_m30975e078ea3005e,
         arg3_m30975e078ea3005e
      );
   }
}
