package net.minecraft.world.item.crafting;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public class RecipeCache {
   private final RecipeCache.Entry[] entries;
   private WeakReference<RecipeManager> cachedRecipeManager = new WeakReference<>(null);

   public RecipeCache(int arg0_m11ba0ef4223a9810) {
      this.entries = new RecipeCache.Entry[arg0_m11ba0ef4223a9810];
   }

   private void validateRecipeManager(ServerLevel arg0_m7daf54d3abe3a14a) {
      RecipeManager local2_1_m7daf54d3abe3a14a = arg0_m7daf54d3abe3a14a.recipeAccess();
      if (local2_1_m7daf54d3abe3a14a != this.cachedRecipeManager.get()) {
         this.cachedRecipeManager = new WeakReference<>(local2_1_m7daf54d3abe3a14a);
         Arrays.fill(this.entries, null);
      }
   }

   private Optional<RecipeHolder<CraftingRecipe>> compute(CraftingInput arg0_mc7abf5520f6e82b0, ServerLevel arg1_mc7abf5520f6e82b0) {
      Optional<RecipeHolder<CraftingRecipe>> local3_1_mc7abf5520f6e82b0 = arg1_mc7abf5520f6e82b0.recipeAccess()
         .getRecipeFor(RecipeType.CRAFTING, arg0_mc7abf5520f6e82b0, arg1_mc7abf5520f6e82b0);
      this.insert(arg0_mc7abf5520f6e82b0, local3_1_mc7abf5520f6e82b0.orElse(null));
      return local3_1_mc7abf5520f6e82b0;
   }

   private void moveEntryToFront(int arg0_m2f1a988cb9e6341e) {
      if (arg0_m2f1a988cb9e6341e > 0) {
         RecipeCache.Entry local2_1_m2f1a988cb9e6341e = this.entries[arg0_m2f1a988cb9e6341e];
         System.arraycopy(this.entries, 0, this.entries, 1, arg0_m2f1a988cb9e6341e);
         this.entries[0] = local2_1_m2f1a988cb9e6341e;
      }
   }

   private void insert(CraftingInput arg0_me440845d5215ba6d, @Nullable RecipeHolder<CraftingRecipe> arg1_me440845d5215ba6d) {
      NonNullList<ItemStack> local3_1_me440845d5215ba6d = NonNullList.withSize(arg0_me440845d5215ba6d.size(), ItemStack.EMPTY);

      for (int local4_2_me440845d5215ba6d = 0; local4_2_me440845d5215ba6d < arg0_me440845d5215ba6d.size(); local4_2_me440845d5215ba6d++) {
         local3_1_me440845d5215ba6d.set(local4_2_me440845d5215ba6d, arg0_me440845d5215ba6d.getItem(local4_2_me440845d5215ba6d).copyWithCount(1));
      }

      System.arraycopy(this.entries, 0, this.entries, 1, this.entries.length - 1);
      this.entries[0] = new RecipeCache.Entry(
         local3_1_me440845d5215ba6d, arg0_me440845d5215ba6d.width(), arg0_me440845d5215ba6d.height(), arg1_me440845d5215ba6d
      );
   }

   public Optional<RecipeHolder<CraftingRecipe>> get(ServerLevel arg0_mec43426e2a0797bd, CraftingInput arg1_mec43426e2a0797bd) {
      if (arg1_mec43426e2a0797bd.isEmpty()) {
         return Optional.empty();
      }

      this.validateRecipeManager(arg0_mec43426e2a0797bd);

      for (int local3_2_mec43426e2a0797bd = 0; local3_2_mec43426e2a0797bd < this.entries.length; local3_2_mec43426e2a0797bd++) {
         RecipeCache.Entry local4_3_mec43426e2a0797bd = this.entries[local3_2_mec43426e2a0797bd];
         if (local4_3_mec43426e2a0797bd != null && local4_3_mec43426e2a0797bd.matches(arg1_mec43426e2a0797bd)) {
            this.moveEntryToFront(local3_2_mec43426e2a0797bd);
            return Optional.ofNullable(local4_3_mec43426e2a0797bd.value());
         }
      }

      return this.compute(arg1_mec43426e2a0797bd, arg0_mec43426e2a0797bd);
   }

   record Entry(NonNullList<ItemStack> key, int width, int height, @Nullable RecipeHolder<CraftingRecipe> value) {
      public boolean matches(CraftingInput arg0_mfb6d764cb2e4b4c5) {
         if (this.width == arg0_mfb6d764cb2e4b4c5.width() && this.height == arg0_mfb6d764cb2e4b4c5.height()) {
            for (int local2_1_mfb6d764cb2e4b4c5 = 0; local2_1_mfb6d764cb2e4b4c5 < this.key.size(); local2_1_mfb6d764cb2e4b4c5++) {
               if (!ItemStack.isSameItemSameComponents(this.key.get(local2_1_mfb6d764cb2e4b4c5), arg0_mfb6d764cb2e4b4c5.getItem(local2_1_mfb6d764cb2e4b4c5))) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }
}
