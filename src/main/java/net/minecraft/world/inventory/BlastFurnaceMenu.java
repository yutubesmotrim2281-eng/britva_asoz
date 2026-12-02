package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

public class BlastFurnaceMenu extends AbstractFurnaceMenu {
   public BlastFurnaceMenu(int arg0_m4d6cce9e28ac3166, Inventory arg1_m4d6cce9e28ac3166, Container arg2_m4d6cce9e28ac3166, ContainerData arg3_m4d6cce9e28ac3166) {
      super(
         MenuType.BLAST_FURNACE,
         RecipeType.BLASTING,
         RecipePropertySet.BLAST_FURNACE_INPUT,
         RecipeBookType.BLAST_FURNACE,
         arg0_m4d6cce9e28ac3166,
         arg1_m4d6cce9e28ac3166,
         arg2_m4d6cce9e28ac3166,
         arg3_m4d6cce9e28ac3166
      );
   }

   public BlastFurnaceMenu(int arg0_m28c4695c6dcbbb75, Inventory arg1_m28c4695c6dcbbb75) {
      super(
         MenuType.BLAST_FURNACE,
         RecipeType.BLASTING,
         RecipePropertySet.BLAST_FURNACE_INPUT,
         RecipeBookType.BLAST_FURNACE,
         arg0_m28c4695c6dcbbb75,
         arg1_m28c4695c6dcbbb75
      );
   }
}
