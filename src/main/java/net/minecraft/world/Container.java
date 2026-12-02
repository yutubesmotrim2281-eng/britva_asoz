package net.minecraft.world;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface Container extends Clearable {
   float DEFAULT_DISTANCE_BUFFER = 4.0F;

   static boolean stillValidBlockEntity(BlockEntity arg0_mdce3b56d0ebc448a, Player arg1_mdce3b56d0ebc448a) {
      return stillValidBlockEntity(arg0_mdce3b56d0ebc448a, arg1_mdce3b56d0ebc448a, 4.0F);
   }

   default int getMaxStackSize() {
      return 99;
   }

   default boolean canPlaceItem(int arg0_m41f2cf5a3e8f0745, ItemStack arg1_m41f2cf5a3e8f0745) {
      return true;
   }

   ItemStack removeItemNoUpdate(int var1);

   static boolean stillValidBlockEntity(BlockEntity arg0_m2bc6cce55a039f5c, Player arg1_m2bc6cce55a039f5c, float arg2_m2bc6cce55a039f5c) {
      Level local3_1_m2bc6cce55a039f5c = arg0_m2bc6cce55a039f5c.getLevel();
      BlockPos local4_2_m2bc6cce55a039f5c = arg0_m2bc6cce55a039f5c.getBlockPos();
      if (local3_1_m2bc6cce55a039f5c == null) {
         return false;
      } else {
         return local3_1_m2bc6cce55a039f5c.getBlockEntity(local4_2_m2bc6cce55a039f5c) != arg0_m2bc6cce55a039f5c
            ? false
            : arg1_m2bc6cce55a039f5c.canInteractWithBlock(local4_2_m2bc6cce55a039f5c, arg2_m2bc6cce55a039f5c);
      }
   }

   default boolean hasAnyMatching(Predicate<ItemStack> arg0_m43ee14333b7c29ee) {
      for (int local2_1_m43ee14333b7c29ee = 0; local2_1_m43ee14333b7c29ee < this.getContainerSize(); local2_1_m43ee14333b7c29ee++) {
         ItemStack local3_2_m43ee14333b7c29ee = this.getItem(local2_1_m43ee14333b7c29ee);
         if (arg0_m43ee14333b7c29ee.test(local3_2_m43ee14333b7c29ee)) {
            return true;
         }
      }

      return false;
   }

   boolean isEmpty();

   ItemStack removeItem(int var1, int var2);

   int getContainerSize();

   default void startOpen(Player arg0_m001ab21dd04c021f) {
   }

   default boolean canTakeItem(Container arg0_m8e3733363a144ff7, int arg1_m8e3733363a144ff7, ItemStack arg2_m8e3733363a144ff7) {
      return true;
   }

   ItemStack getItem(int var1);

   default int countItem(Item arg0_m136c08036887d838) {
      int local2_1_m136c08036887d838 = 0;

      for (int local3_2_m136c08036887d838 = 0; local3_2_m136c08036887d838 < this.getContainerSize(); local3_2_m136c08036887d838++) {
         ItemStack local4_3_m136c08036887d838 = this.getItem(local3_2_m136c08036887d838);
         if (local4_3_m136c08036887d838.getItem().equals(arg0_m136c08036887d838)) {
            local2_1_m136c08036887d838 += local4_3_m136c08036887d838.getCount();
         }
      }

      return local2_1_m136c08036887d838;
   }

   default int getMaxStackSize(ItemStack arg0_mab4f8e8d329ba568) {
      return Math.min(this.getMaxStackSize(), arg0_mab4f8e8d329ba568.getMaxStackSize());
   }

   default void stopOpen(Player arg0_m0dab88591f9229ca) {
   }

   void setItem(int var1, ItemStack var2);

   void setChanged();

   default boolean hasAnyOf(Set<Item> arg0_mc969c89059a10f1b) {
      return this.hasAnyMatching(
         arg1_m986639f7041b23d4 -> !arg1_m986639f7041b23d4.isEmpty() && arg0_mc969c89059a10f1b.contains(arg1_m986639f7041b23d4.getItem())
      );
   }

   boolean stillValid(Player var1);
}
