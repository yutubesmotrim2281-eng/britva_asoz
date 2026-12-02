package net.minecraft.world.item.crafting;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;

public interface RecipeType<T extends Recipe<?>> {
   RecipeType<CraftingRecipe> CRAFTING = register("crafting");
   RecipeType<net.minecraft.world.item.crafting.SmeltingRecipe> SMELTING = register("smelting");
   RecipeType<net.minecraft.world.item.crafting.BlastingRecipe> BLASTING = register("blasting");
   RecipeType<net.minecraft.world.item.crafting.SmokingRecipe> SMOKING = register("smoking");
   RecipeType<net.minecraft.world.item.crafting.CampfireCookingRecipe> CAMPFIRE_COOKING = register("campfire_cooking");
   RecipeType<StonecutterRecipe> STONECUTTING = register("stonecutting");
   RecipeType<SmithingRecipe> SMITHING = register("smithing");

   static <T extends Recipe<?>> RecipeType<T> register(final String var0) {
      return Registry.register(BuiltInRegistries.RECIPE_TYPE, ResourceLocation.withDefaultNamespace(var0), new RecipeType<T>() {
         @Override
         public String toString() {
            return var0;
         }
      });
   }
}
