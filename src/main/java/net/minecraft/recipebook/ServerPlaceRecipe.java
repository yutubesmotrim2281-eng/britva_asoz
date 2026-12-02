package net.minecraft.recipebook;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;

public class ServerPlaceRecipe<R extends Recipe<?>> {
   private static final int ITEM_NOT_FOUND = -1;
   private final Inventory inventory;
   private final ServerPlaceRecipe.CraftingMenuAccess<R> menu;
   private final boolean useMaxItems;
   private final int gridWidth;
   private final int gridHeight;
   private final List<Slot> inputGridSlots;
   private final List<Slot> slotsToClear;

   private void placeRecipe(RecipeHolder<R> arg0_m525023eb753dd8bd, StackedItemContents arg1_m525023eb753dd8bd) {
      boolean local3_1_m525023eb753dd8bd = this.menu.recipeMatches(arg0_m525023eb753dd8bd);
      int local4_2_m525023eb753dd8bd = arg1_m525023eb753dd8bd.getBiggestCraftableStack(arg0_m525023eb753dd8bd.value(), null);
      if (local3_1_m525023eb753dd8bd) {
         for (Slot local6_4_m525023eb753dd8bd : this.inputGridSlots) {
            ItemStack local7_5_m525023eb753dd8bd = local6_4_m525023eb753dd8bd.getItem();
            if (!local7_5_m525023eb753dd8bd.isEmpty()
               && Math.min(local4_2_m525023eb753dd8bd, local7_5_m525023eb753dd8bd.getMaxStackSize()) < local7_5_m525023eb753dd8bd.getCount() + 1) {
               return;
            }
         }
      }

      int local5_8_m525023eb753dd8bd = this.calculateAmountToCraft(local4_2_m525023eb753dd8bd, local3_1_m525023eb753dd8bd);
      List<Holder<Item>> local6_9_m525023eb753dd8bd = new ArrayList<>();
      if (arg1_m525023eb753dd8bd.canCraft(arg0_m525023eb753dd8bd.value(), local5_8_m525023eb753dd8bd, local6_9_m525023eb753dd8bd::add)) {
         int local7_10_m525023eb753dd8bd = clampToMaxStackSize(local5_8_m525023eb753dd8bd, local6_9_m525023eb753dd8bd);
         if (local7_10_m525023eb753dd8bd != local5_8_m525023eb753dd8bd) {
            local6_9_m525023eb753dd8bd.clear();
            if (!arg1_m525023eb753dd8bd.canCraft(arg0_m525023eb753dd8bd.value(), local7_10_m525023eb753dd8bd, local6_9_m525023eb753dd8bd::add)) {
               return;
            }
         }

         this.clearGrid();
         PlaceRecipeHelper.placeRecipe(
            this.gridWidth,
            this.gridHeight,
            arg0_m525023eb753dd8bd.value(),
            arg0_m525023eb753dd8bd.value().placementInfo().slotsToIngredientIndex(),
            (arg2_m6153a24a490e9576, arg3_m6153a24a490e9576, arg4_m6153a24a490e9576, arg5_m6153a24a490e9576) -> {
               if (arg2_m6153a24a490e9576 != -1) {
                  Slot local7_1_m6153a24a490e9576 = this.inputGridSlots.get(arg3_m6153a24a490e9576);
                  Holder<Item> local8_2_m6153a24a490e9576 = local6_9_m525023eb753dd8bd.get(arg2_m6153a24a490e9576);
                  int local9_3_m6153a24a490e9576 = local7_10_m525023eb753dd8bd;

                  while (local9_3_m6153a24a490e9576 > 0) {
                     local9_3_m6153a24a490e9576 = this.moveItemToGrid(local7_1_m6153a24a490e9576, local8_2_m6153a24a490e9576, local9_3_m6153a24a490e9576);
                     if (local9_3_m6153a24a490e9576 == -1) {
                        return;
                     }
                  }
               }
            }
         );
      }
   }

   private static int clampToMaxStackSize(int arg0_m55a93f5f206e0a7d, List<Holder<Item>> arg1_m55a93f5f206e0a7d) {
      for (Holder<Item> local3_2_m55a93f5f206e0a7d : arg1_m55a93f5f206e0a7d) {
         arg0_m55a93f5f206e0a7d = Math.min(arg0_m55a93f5f206e0a7d, local3_2_m55a93f5f206e0a7d.value().getDefaultMaxStackSize());
      }

      return arg0_m55a93f5f206e0a7d;
   }

   private RecipeBookMenu.PostPlaceAction tryPlaceRecipe(RecipeHolder<R> arg0_m1d7a7c18c53b21ff, StackedItemContents arg1_m1d7a7c18c53b21ff) {
      if (arg1_m1d7a7c18c53b21ff.canCraft(arg0_m1d7a7c18c53b21ff.value(), null)) {
         this.placeRecipe(arg0_m1d7a7c18c53b21ff, arg1_m1d7a7c18c53b21ff);
         this.inventory.setChanged();
         return RecipeBookMenu.PostPlaceAction.NOTHING;
      } else {
         this.clearGrid();
         this.inventory.setChanged();
         return RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE;
      }
   }

   private int calculateAmountToCraft(int arg0_mace77eb7c3a8f525, boolean arg1_mace77eb7c3a8f525) {
      if (this.useMaxItems) {
         return arg0_mace77eb7c3a8f525;
      }

      if (arg1_mace77eb7c3a8f525) {
         int local3_2_mace77eb7c3a8f525 = Integer.MAX_VALUE;

         for (Slot local5_4_mace77eb7c3a8f525 : this.inputGridSlots) {
            ItemStack local6_5_mace77eb7c3a8f525 = local5_4_mace77eb7c3a8f525.getItem();
            if (!local6_5_mace77eb7c3a8f525.isEmpty() && local3_2_mace77eb7c3a8f525 > local6_5_mace77eb7c3a8f525.getCount()) {
               local3_2_mace77eb7c3a8f525 = local6_5_mace77eb7c3a8f525.getCount();
            }
         }

         if (local3_2_mace77eb7c3a8f525 != Integer.MAX_VALUE) {
            local3_2_mace77eb7c3a8f525++;
         }

         return local3_2_mace77eb7c3a8f525;
      } else {
         return 1;
      }
   }

   public static <I extends RecipeInput, R extends Recipe<I>> RecipeBookMenu.PostPlaceAction placeRecipe(
      ServerPlaceRecipe.CraftingMenuAccess<R> arg0_mbb260fddbe91071f,
      int arg1_mbb260fddbe91071f,
      int arg2_mbb260fddbe91071f,
      List<Slot> arg3_mbb260fddbe91071f,
      List<Slot> arg4_mbb260fddbe91071f,
      Inventory arg5_mbb260fddbe91071f,
      RecipeHolder<R> arg6_mbb260fddbe91071f,
      boolean arg7_mbb260fddbe91071f,
      boolean arg8_mbb260fddbe91071f
   ) {
      ServerPlaceRecipe<R> local9_1_mbb260fddbe91071f = new ServerPlaceRecipe<>(
         arg0_mbb260fddbe91071f,
         arg5_mbb260fddbe91071f,
         arg7_mbb260fddbe91071f,
         arg1_mbb260fddbe91071f,
         arg2_mbb260fddbe91071f,
         arg3_mbb260fddbe91071f,
         arg4_mbb260fddbe91071f
      );
      if (!arg8_mbb260fddbe91071f && !local9_1_mbb260fddbe91071f.testClearGrid()) {
         return RecipeBookMenu.PostPlaceAction.NOTHING;
      }

      StackedItemContents local10_3_mbb260fddbe91071f = new StackedItemContents();
      arg5_mbb260fddbe91071f.fillStackedContents(local10_3_mbb260fddbe91071f);
      arg0_mbb260fddbe91071f.fillCraftSlotsStackedContents(local10_3_mbb260fddbe91071f);
      return local9_1_mbb260fddbe91071f.tryPlaceRecipe(arg6_mbb260fddbe91071f, local10_3_mbb260fddbe91071f);
   }

   private boolean testClearGrid() {
      List<ItemStack> local1_1_m27b3844250d01a71 = Lists.newArrayList();
      int local2_2_m27b3844250d01a71 = this.getAmountOfFreeSlotsInInventory();

      for (Slot local4_4_m27b3844250d01a71 : this.inputGridSlots) {
         ItemStack local5_5_m27b3844250d01a71 = local4_4_m27b3844250d01a71.getItem().copy();
         if (!local5_5_m27b3844250d01a71.isEmpty()) {
            int local6_6_m27b3844250d01a71 = this.inventory.getSlotWithRemainingSpace(local5_5_m27b3844250d01a71);
            if (local6_6_m27b3844250d01a71 == -1 && local1_1_m27b3844250d01a71.size() <= local2_2_m27b3844250d01a71) {
               for (ItemStack local8_8_m27b3844250d01a71 : local1_1_m27b3844250d01a71) {
                  if (ItemStack.isSameItem(local8_8_m27b3844250d01a71, local5_5_m27b3844250d01a71)
                     && local8_8_m27b3844250d01a71.getCount() != local8_8_m27b3844250d01a71.getMaxStackSize()
                     && local8_8_m27b3844250d01a71.getCount() + local5_5_m27b3844250d01a71.getCount() <= local8_8_m27b3844250d01a71.getMaxStackSize()) {
                     local8_8_m27b3844250d01a71.grow(local5_5_m27b3844250d01a71.getCount());
                     local5_5_m27b3844250d01a71.setCount(0);
                     break;
                  }
               }

               if (!local5_5_m27b3844250d01a71.isEmpty()) {
                  if (local1_1_m27b3844250d01a71.size() >= local2_2_m27b3844250d01a71) {
                     return false;
                  }

                  local1_1_m27b3844250d01a71.add(local5_5_m27b3844250d01a71);
               }
            } else if (local6_6_m27b3844250d01a71 == -1) {
               return false;
            }
         }
      }

      return true;
   }

   private int moveItemToGrid(Slot arg0_m005b6d49af2b52a7, Holder<Item> arg1_m005b6d49af2b52a7, int arg2_m005b6d49af2b52a7) {
      ItemStack local4_1_m005b6d49af2b52a7 = arg0_m005b6d49af2b52a7.getItem();
      int local5_2_m005b6d49af2b52a7 = this.inventory.findSlotMatchingCraftingIngredient(arg1_m005b6d49af2b52a7, local4_1_m005b6d49af2b52a7);
      if (local5_2_m005b6d49af2b52a7 == -1) {
         return -1;
      }

      ItemStack local6_4_m005b6d49af2b52a7 = this.inventory.getItem(local5_2_m005b6d49af2b52a7);
      ItemStack local7_5_m005b6d49af2b52a7;
      if (arg2_m005b6d49af2b52a7 < local6_4_m005b6d49af2b52a7.getCount()) {
         local7_5_m005b6d49af2b52a7 = this.inventory.removeItem(local5_2_m005b6d49af2b52a7, arg2_m005b6d49af2b52a7);
      } else {
         local7_5_m005b6d49af2b52a7 = this.inventory.removeItemNoUpdate(local5_2_m005b6d49af2b52a7);
      }

      int local8_8_m005b6d49af2b52a7 = local7_5_m005b6d49af2b52a7.getCount();
      if (local4_1_m005b6d49af2b52a7.isEmpty()) {
         arg0_m005b6d49af2b52a7.set(local7_5_m005b6d49af2b52a7);
      } else {
         local4_1_m005b6d49af2b52a7.grow(local8_8_m005b6d49af2b52a7);
      }

      return arg2_m005b6d49af2b52a7 - local8_8_m005b6d49af2b52a7;
   }

   private ServerPlaceRecipe(
      ServerPlaceRecipe.CraftingMenuAccess<R> arg0_m1cd9c43d1100b850,
      Inventory arg1_m1cd9c43d1100b850,
      boolean arg2_m1cd9c43d1100b850,
      int arg3_m1cd9c43d1100b850,
      int arg4_m1cd9c43d1100b850,
      List<Slot> arg5_m1cd9c43d1100b850,
      List<Slot> arg6_m1cd9c43d1100b850
   ) {
      this.menu = arg0_m1cd9c43d1100b850;
      this.inventory = arg1_m1cd9c43d1100b850;
      this.useMaxItems = arg2_m1cd9c43d1100b850;
      this.gridWidth = arg3_m1cd9c43d1100b850;
      this.gridHeight = arg4_m1cd9c43d1100b850;
      this.inputGridSlots = arg5_m1cd9c43d1100b850;
      this.slotsToClear = arg6_m1cd9c43d1100b850;
   }

   private int getAmountOfFreeSlotsInInventory() {
      int local1_1_m8796f30e5201b75d = 0;

      for (ItemStack local3_3_m8796f30e5201b75d : this.inventory.items) {
         if (local3_3_m8796f30e5201b75d.isEmpty()) {
            local1_1_m8796f30e5201b75d++;
         }
      }

      return local1_1_m8796f30e5201b75d;
   }

   private void clearGrid() {
      for (Slot local2_2_m171bf7cb2e05ef8d : this.slotsToClear) {
         ItemStack local3_3_m171bf7cb2e05ef8d = local2_2_m171bf7cb2e05ef8d.getItem().copy();
         this.inventory.placeItemBackInInventory(local3_3_m171bf7cb2e05ef8d, false);
         local2_2_m171bf7cb2e05ef8d.set(local3_3_m171bf7cb2e05ef8d);
      }

      this.menu.clearCraftingContent();
   }

   public interface CraftingMenuAccess<T extends Recipe<?>> {
      boolean recipeMatches(RecipeHolder<T> var1);

      void fillCraftSlotsStackedContents(StackedItemContents var1);

      void clearCraftingContent();
   }
}
