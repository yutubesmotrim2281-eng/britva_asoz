package net.minecraft.world.ticks;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ContainerSingleItem extends Container {
   @Override
   default ItemStack getItem(int arg0_mc24b864feb1b5770) {
      return arg0_mc24b864feb1b5770 == 0 ? this.getTheItem() : ItemStack.EMPTY;
   }

   default ItemStack removeTheItem() {
      return this.splitTheItem(this.getMaxStackSize());
   }

   @Override
   default ItemStack removeItem(int arg0_m96bd1bdcabc5fda6, int arg1_m96bd1bdcabc5fda6) {
      return arg0_m96bd1bdcabc5fda6 != 0 ? ItemStack.EMPTY : this.splitTheItem(arg1_m96bd1bdcabc5fda6);
   }

   void setTheItem(ItemStack var1);

   default ItemStack splitTheItem(int arg0_m428e8922b107e96a) {
      return this.getTheItem().split(arg0_m428e8922b107e96a);
   }

   @Override
   default boolean isEmpty() {
      return this.getTheItem().isEmpty();
   }

   ItemStack getTheItem();

   @Override
   default ItemStack removeItemNoUpdate(int arg0_m9c705b8358596785) {
      return this.removeItem(arg0_m9c705b8358596785, this.getMaxStackSize());
   }

   @Override
   default int getContainerSize() {
      return 1;
   }

   @Override
   default void setItem(int arg0_m488dd463e8034283, ItemStack arg1_m488dd463e8034283) {
      if (arg0_m488dd463e8034283 == 0) {
         this.setTheItem(arg1_m488dd463e8034283);
      }
   }

   @Override
   default void clearContent() {
      this.removeTheItem();
   }

   interface BlockContainerSingleItem extends ContainerSingleItem {
      @Override
      default boolean stillValid(Player var1) {
         return Container.stillValidBlockEntity(this.getContainerBlockEntity(), var1);
      }

      BlockEntity getContainerBlockEntity();
   }
}
