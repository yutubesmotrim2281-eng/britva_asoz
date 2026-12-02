package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ResultContainer implements Container, RecipeCraftingHolder {
   private final NonNullList<ItemStack> itemStacks = NonNullList.withSize(1, ItemStack.EMPTY);
   @Nullable
   private RecipeHolder<?> recipeUsed;

   @Nullable
   @Override
   public RecipeHolder<?> getRecipeUsed() {
      return this.recipeUsed;
   }

   @Override
   public boolean stillValid(Player arg0_m984a6d7451bf1e20) {
      return true;
   }

   @Override
   public void clearContent() {
      this.itemStacks.clear();
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_mebf6f6b8332fa5ba : this.itemStacks) {
         if (!local2_2_mebf6f6b8332fa5ba.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void setChanged() {
   }

   @Override
   public ItemStack getItem(int arg0_mc83444f3e45d734d) {
      return this.itemStacks.get(0);
   }

   @Override
   public void setItem(int arg0_m28ae37ef7160e98f, ItemStack arg1_m28ae37ef7160e98f) {
      this.itemStacks.set(0, arg1_m28ae37ef7160e98f);
   }

   @Override
   public void setRecipeUsed(@Nullable RecipeHolder<?> arg0_m09f829e5980df937) {
      this.recipeUsed = arg0_m09f829e5980df937;
   }

   @Override
   public int getContainerSize() {
      return 1;
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_medc60adad3154a43) {
      return ContainerHelper.takeItem(this.itemStacks, 0);
   }

   @Override
   public ItemStack removeItem(int arg0_m0a92c3f7f5f01734, int arg1_m0a92c3f7f5f01734) {
      return ContainerHelper.takeItem(this.itemStacks, 0);
   }
}
