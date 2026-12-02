package net.minecraft.world.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class ResultSlot extends Slot {
   private final CraftingContainer craftSlots;
   private final Player player;
   private int removeCount;

   @Override
   protected void onSwapCraft(int arg0_me1642b2e8b3d50e5) {
      this.removeCount += arg0_me1642b2e8b3d50e5;
   }

   @Override
   public void onTake(Player arg0_mfea8c9ea6a31c70a, ItemStack arg1_mfea8c9ea6a31c70a) {
      this.checkTakeAchievements(arg1_mfea8c9ea6a31c70a);
      CraftingInput.Positioned local3_1_mfea8c9ea6a31c70a = this.craftSlots.asPositionedCraftInput();
      CraftingInput local4_2_mfea8c9ea6a31c70a = local3_1_mfea8c9ea6a31c70a.input();
      int local5_3_mfea8c9ea6a31c70a = local3_1_mfea8c9ea6a31c70a.left();
      int local6_4_mfea8c9ea6a31c70a = local3_1_mfea8c9ea6a31c70a.top();
      NonNullList<ItemStack> local7_5_mfea8c9ea6a31c70a = this.getRemainingItems(local4_2_mfea8c9ea6a31c70a, arg0_mfea8c9ea6a31c70a.level());

      for (int local8_6_mfea8c9ea6a31c70a = 0; local8_6_mfea8c9ea6a31c70a < local4_2_mfea8c9ea6a31c70a.height(); local8_6_mfea8c9ea6a31c70a++) {
         for (int local9_7_mfea8c9ea6a31c70a = 0; local9_7_mfea8c9ea6a31c70a < local4_2_mfea8c9ea6a31c70a.width(); local9_7_mfea8c9ea6a31c70a++) {
            int local10_8_mfea8c9ea6a31c70a = local9_7_mfea8c9ea6a31c70a
               + local5_3_mfea8c9ea6a31c70a
               + (local8_6_mfea8c9ea6a31c70a + local6_4_mfea8c9ea6a31c70a) * this.craftSlots.getWidth();
            ItemStack local11_9_mfea8c9ea6a31c70a = this.craftSlots.getItem(local10_8_mfea8c9ea6a31c70a);
            ItemStack local12_10_mfea8c9ea6a31c70a = local7_5_mfea8c9ea6a31c70a.get(
               local9_7_mfea8c9ea6a31c70a + local8_6_mfea8c9ea6a31c70a * local4_2_mfea8c9ea6a31c70a.width()
            );
            if (!local11_9_mfea8c9ea6a31c70a.isEmpty()) {
               this.craftSlots.removeItem(local10_8_mfea8c9ea6a31c70a, 1);
               local11_9_mfea8c9ea6a31c70a = this.craftSlots.getItem(local10_8_mfea8c9ea6a31c70a);
            }

            if (!local12_10_mfea8c9ea6a31c70a.isEmpty()) {
               if (local11_9_mfea8c9ea6a31c70a.isEmpty()) {
                  this.craftSlots.setItem(local10_8_mfea8c9ea6a31c70a, local12_10_mfea8c9ea6a31c70a);
               } else if (ItemStack.isSameItemSameComponents(local11_9_mfea8c9ea6a31c70a, local12_10_mfea8c9ea6a31c70a)) {
                  local12_10_mfea8c9ea6a31c70a.grow(local11_9_mfea8c9ea6a31c70a.getCount());
                  this.craftSlots.setItem(local10_8_mfea8c9ea6a31c70a, local12_10_mfea8c9ea6a31c70a);
               } else if (!this.player.getInventory().add(local12_10_mfea8c9ea6a31c70a)) {
                  this.player.drop(local12_10_mfea8c9ea6a31c70a, false);
               }
            }
         }
      }
   }

   @Override
   protected void onQuickCraft(ItemStack arg0_m63711acaca64b604, int arg1_m63711acaca64b604) {
      this.removeCount += arg1_m63711acaca64b604;
      this.checkTakeAchievements(arg0_m63711acaca64b604);
   }

   @Override
   public boolean isFake() {
      return true;
   }

   @Override
   public boolean mayPlace(ItemStack arg0_m6bc545789909aea2) {
      return false;
   }

   @Override
   protected void checkTakeAchievements(ItemStack arg0_m3da3756439483685) {
      if (this.removeCount > 0) {
         arg0_m3da3756439483685.onCraftedBy(this.player.level(), this.player, this.removeCount);
      }

      if (this.container instanceof RecipeCraftingHolder local2_2_m3da3756439483685) {
         local2_2_m3da3756439483685.awardUsedRecipes(this.player, this.craftSlots.getItems());
      }

      this.removeCount = 0;
   }

   public ResultSlot(
      Player arg0_m376751192a2a2ad9,
      CraftingContainer arg1_m376751192a2a2ad9,
      Container arg2_m376751192a2a2ad9,
      int arg3_m376751192a2a2ad9,
      int arg4_m376751192a2a2ad9,
      int arg5_m376751192a2a2ad9
   ) {
      super(arg2_m376751192a2a2ad9, arg3_m376751192a2a2ad9, arg4_m376751192a2a2ad9, arg5_m376751192a2a2ad9);
      this.player = arg0_m376751192a2a2ad9;
      this.craftSlots = arg1_m376751192a2a2ad9;
   }

   @Override
   public ItemStack remove(int arg0_m4fa4f76ee0dc84e3) {
      if (this.hasItem()) {
         this.removeCount = this.removeCount + Math.min(arg0_m4fa4f76ee0dc84e3, this.getItem().getCount());
      }

      return super.remove(arg0_m4fa4f76ee0dc84e3);
   }

   private static NonNullList<ItemStack> copyAllInputItems(CraftingInput arg0_m1871779e3ef0b224) {
      NonNullList<ItemStack> local1_1_m1871779e3ef0b224 = NonNullList.withSize(arg0_m1871779e3ef0b224.size(), ItemStack.EMPTY);

      for (int local2_2_m1871779e3ef0b224 = 0; local2_2_m1871779e3ef0b224 < local1_1_m1871779e3ef0b224.size(); local2_2_m1871779e3ef0b224++) {
         local1_1_m1871779e3ef0b224.set(local2_2_m1871779e3ef0b224, arg0_m1871779e3ef0b224.getItem(local2_2_m1871779e3ef0b224));
      }

      return local1_1_m1871779e3ef0b224;
   }

   private NonNullList<ItemStack> getRemainingItems(CraftingInput arg0_m34260c1a01390c99, Level arg1_m34260c1a01390c99) {
      return arg1_m34260c1a01390c99 instanceof ServerLevel local3_1_m34260c1a01390c99
         ? local3_1_m34260c1a01390c99.recipeAccess()
            .getRecipeFor(RecipeType.CRAFTING, arg0_m34260c1a01390c99, local3_1_m34260c1a01390c99)
            .map(arg1_m0c88c8e86ba67b9f -> arg1_m0c88c8e86ba67b9f.value().getRemainingItems(arg0_m34260c1a01390c99))
            .orElseGet(() -> copyAllInputItems(arg0_m34260c1a01390c99))
         : CraftingRecipe.defaultCraftingReminder(arg0_m34260c1a01390c99);
   }
}
