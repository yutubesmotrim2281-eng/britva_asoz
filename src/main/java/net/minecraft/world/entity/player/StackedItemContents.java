package net.minecraft.world.entity.player;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;

public class StackedItemContents {
   private final StackedContents<Holder<Item>> raw = new StackedContents<>();

   public int getBiggestCraftableStack(Recipe<?> arg0_m485ce630a75c23a6, @Nullable StackedContents.Output<Holder<Item>> arg1_m485ce630a75c23a6) {
      return this.getBiggestCraftableStack(arg0_m485ce630a75c23a6, Integer.MAX_VALUE, arg1_m485ce630a75c23a6);
   }

   public boolean canCraft(Recipe<?> arg0_mb31bfd536f0a8ed8, int arg1_mb31bfd536f0a8ed8, @Nullable StackedContents.Output<Holder<Item>> arg2_mb31bfd536f0a8ed8) {
      PlacementInfo local4_1_mb31bfd536f0a8ed8 = arg0_mb31bfd536f0a8ed8.placementInfo();
      return local4_1_mb31bfd536f0a8ed8.isImpossibleToPlace()
         ? false
         : this.canCraft(local4_1_mb31bfd536f0a8ed8.ingredients(), arg1_mb31bfd536f0a8ed8, arg2_mb31bfd536f0a8ed8);
   }

   public boolean canCraft(Recipe<?> arg0_m683c1a04b0a5f1bd, @Nullable StackedContents.Output<Holder<Item>> arg1_m683c1a04b0a5f1bd) {
      return this.canCraft(arg0_m683c1a04b0a5f1bd, 1, arg1_m683c1a04b0a5f1bd);
   }

   public void accountSimpleStack(ItemStack arg0_m90e191db9146867c) {
      if (Inventory.isUsableForCrafting(arg0_m90e191db9146867c)) {
         this.accountStack(arg0_m90e191db9146867c);
      }
   }

   public int getBiggestCraftableStack(
      Recipe<?> arg0_mb999e69e3cf2814e, int arg1_mb999e69e3cf2814e, @Nullable StackedContents.Output<Holder<Item>> arg2_mb999e69e3cf2814e
   ) {
      return this.raw.tryPickAll(arg0_mb999e69e3cf2814e.placementInfo().ingredients(), arg1_mb999e69e3cf2814e, arg2_mb999e69e3cf2814e);
   }

   public void clear() {
      this.raw.clear();
   }

   public boolean canCraft(
      List<? extends StackedContents.IngredientInfo<Holder<Item>>> arg0_m3eed73a1e2d90eae,
      @Nullable StackedContents.Output<Holder<Item>> arg1_m3eed73a1e2d90eae
   ) {
      return this.canCraft(arg0_m3eed73a1e2d90eae, 1, arg1_m3eed73a1e2d90eae);
   }

   public void accountStack(ItemStack arg0_m508452f604cfc55b, int arg1_m508452f604cfc55b) {
      if (!arg0_m508452f604cfc55b.isEmpty()) {
         int local3_1_m508452f604cfc55b = Math.min(arg1_m508452f604cfc55b, arg0_m508452f604cfc55b.getCount());
         this.raw.account(arg0_m508452f604cfc55b.getItemHolder(), local3_1_m508452f604cfc55b);
      }
   }

   public void accountStack(ItemStack arg0_me8bb8c6165707d2b) {
      this.accountStack(arg0_me8bb8c6165707d2b, arg0_me8bb8c6165707d2b.getMaxStackSize());
   }

   private boolean canCraft(
      List<? extends StackedContents.IngredientInfo<Holder<Item>>> arg0_m4b2ba0df32aad363,
      int arg1_m4b2ba0df32aad363,
      @Nullable StackedContents.Output<Holder<Item>> arg2_m4b2ba0df32aad363
   ) {
      return this.raw.tryPick(arg0_m4b2ba0df32aad363, arg1_m4b2ba0df32aad363, arg2_m4b2ba0df32aad363);
   }
}
