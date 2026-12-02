package net.minecraft.world.item.crafting;

import java.util.Optional;
import net.minecraft.world.level.Level;

public interface SmithingRecipe extends Recipe<SmithingRecipeInput> {
   default boolean matches(SmithingRecipeInput var1, Level var2) {
      return Ingredient.testOptionalIngredient(this.templateIngredient(), var1.template())
         && Ingredient.testOptionalIngredient(this.baseIngredient(), var1.base())
         && Ingredient.testOptionalIngredient(this.additionIngredient(), var1.addition());
   }

   Optional<Ingredient> additionIngredient();

   @Override
   RecipeSerializer<? extends SmithingRecipe> getSerializer();

   Optional<Ingredient> templateIngredient();

   @Override
   default RecipeType<SmithingRecipe> getType() {
      return RecipeType.SMITHING;
   }

   @Override
   default RecipeBookCategory recipeBookCategory() {
      return RecipeBookCategories.SMITHING;
   }

   Optional<Ingredient> baseIngredient();
}
