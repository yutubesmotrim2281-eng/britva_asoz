package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;

public class TransientCraftingContainer implements CraftingContainer {
   private final NonNullList<ItemStack> items;
   private final int width;
   private final int height;
   private final AbstractContainerMenu menu;

   @Override
   public void fillStackedContents(StackedItemContents arg0_m451f2028a878bfa5) {
      for (ItemStack local3_2_m451f2028a878bfa5 : this.items) {
         arg0_m451f2028a878bfa5.accountSimpleStack(local3_2_m451f2028a878bfa5);
      }
   }

   public TransientCraftingContainer(AbstractContainerMenu arg0_m9cb2fc8d58e555c7, int arg1_m9cb2fc8d58e555c7, int arg2_m9cb2fc8d58e555c7) {
      this(
         arg0_m9cb2fc8d58e555c7,
         arg1_m9cb2fc8d58e555c7,
         arg2_m9cb2fc8d58e555c7,
         NonNullList.withSize(arg1_m9cb2fc8d58e555c7 * arg2_m9cb2fc8d58e555c7, ItemStack.EMPTY)
      );
   }

   @Override
   public void setChanged() {
   }

   @Override
   public ItemStack removeItem(int arg0_m6cf1a720c0cb7341, int arg1_m6cf1a720c0cb7341) {
      ItemStack local3_1_m6cf1a720c0cb7341 = ContainerHelper.removeItem(this.items, arg0_m6cf1a720c0cb7341, arg1_m6cf1a720c0cb7341);
      if (!local3_1_m6cf1a720c0cb7341.isEmpty()) {
         this.menu.slotsChanged(this);
      }

      return local3_1_m6cf1a720c0cb7341;
   }

   @Override
   public void setItem(int arg0_m12174465247585f8, ItemStack arg1_m12174465247585f8) {
      this.items.set(arg0_m12174465247585f8, arg1_m12174465247585f8);
      this.menu.slotsChanged(this);
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_mbed6843b07bb7b84) {
      return ContainerHelper.takeItem(this.items, arg0_mbed6843b07bb7b84);
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public int getContainerSize() {
      return this.items.size();
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack local2_2_mdd78c799602d3bf9 : this.items) {
         if (!local2_2_mdd78c799602d3bf9.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void clearContent() {
      this.items.clear();
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public ItemStack getItem(int arg0_mcf5fddf21162bf7e) {
      return arg0_mcf5fddf21162bf7e >= this.getContainerSize() ? ItemStack.EMPTY : this.items.get(arg0_mcf5fddf21162bf7e);
   }

   private TransientCraftingContainer(
      AbstractContainerMenu arg0_mf477dbbdea00a21c, int arg1_mf477dbbdea00a21c, int arg2_mf477dbbdea00a21c, NonNullList<ItemStack> arg3_mf477dbbdea00a21c
   ) {
      this.items = arg3_mf477dbbdea00a21c;
      this.menu = arg0_mf477dbbdea00a21c;
      this.width = arg1_mf477dbbdea00a21c;
      this.height = arg2_mf477dbbdea00a21c;
   }

   @Override
   public boolean stillValid(Player arg0_md2b3b830d8fb973b) {
      return true;
   }

   @Override
   public List<ItemStack> getItems() {
      return List.copyOf(this.items);
   }
}
