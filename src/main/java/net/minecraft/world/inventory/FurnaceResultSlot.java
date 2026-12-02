package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public class FurnaceResultSlot extends Slot {
   private final Player player;
   private int removeCount;

   @Override
   protected void checkTakeAchievements(ItemStack arg0_mded7df33a664c442) {
      arg0_mded7df33a664c442.onCraftedBy(this.player.level(), this.player, this.removeCount);
      if (this.player instanceof ServerPlayer local2_1_mded7df33a664c442 && this.container instanceof AbstractFurnaceBlockEntity local3_2_mded7df33a664c442) {
         local3_2_mded7df33a664c442.awardUsedRecipesAndPopExperience(local2_1_mded7df33a664c442);
      }

      this.removeCount = 0;
   }

   @Override
   public void onTake(Player arg0_m76efbdd5aa6706f3, ItemStack arg1_m76efbdd5aa6706f3) {
      this.checkTakeAchievements(arg1_m76efbdd5aa6706f3);
      super.onTake(arg0_m76efbdd5aa6706f3, arg1_m76efbdd5aa6706f3);
   }

   @Override
   protected void onQuickCraft(ItemStack arg0_m145ffbdd6bbbaceb, int arg1_m145ffbdd6bbbaceb) {
      this.removeCount += arg1_m145ffbdd6bbbaceb;
      this.checkTakeAchievements(arg0_m145ffbdd6bbbaceb);
   }

   @Override
   public ItemStack remove(int arg0_mf81d92927ee62908) {
      if (this.hasItem()) {
         this.removeCount = this.removeCount + Math.min(arg0_mf81d92927ee62908, this.getItem().getCount());
      }

      return super.remove(arg0_mf81d92927ee62908);
   }

   public FurnaceResultSlot(
      Player arg0_m19529a1c1020f73a, Container arg1_m19529a1c1020f73a, int arg2_m19529a1c1020f73a, int arg3_m19529a1c1020f73a, int arg4_m19529a1c1020f73a
   ) {
      super(arg1_m19529a1c1020f73a, arg2_m19529a1c1020f73a, arg3_m19529a1c1020f73a, arg4_m19529a1c1020f73a);
      this.player = arg0_m19529a1c1020f73a;
   }

   @Override
   public boolean mayPlace(ItemStack arg0_m4317802a7c440db3) {
      return false;
   }
}
