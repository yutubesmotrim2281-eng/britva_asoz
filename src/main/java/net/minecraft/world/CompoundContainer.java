package net.minecraft.world;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CompoundContainer implements Container {
   private final Container container1;
   private final Container container2;

   @Override
   public void setChanged() {
      this.container1.setChanged();
      this.container2.setChanged();
   }

   @Override
   public void setItem(int arg0_mab94f2789f034e7b, ItemStack arg1_mab94f2789f034e7b) {
      if (arg0_mab94f2789f034e7b >= this.container1.getContainerSize()) {
         this.container2.setItem(arg0_mab94f2789f034e7b - this.container1.getContainerSize(), arg1_mab94f2789f034e7b);
      } else {
         this.container1.setItem(arg0_mab94f2789f034e7b, arg1_mab94f2789f034e7b);
      }
   }

   @Override
   public void stopOpen(Player arg0_meda536c42eb39353) {
      this.container1.stopOpen(arg0_meda536c42eb39353);
      this.container2.stopOpen(arg0_meda536c42eb39353);
   }

   @Override
   public boolean canPlaceItem(int arg0_m8c29f6679cc98b2f, ItemStack arg1_m8c29f6679cc98b2f) {
      return arg0_m8c29f6679cc98b2f >= this.container1.getContainerSize()
         ? this.container2.canPlaceItem(arg0_m8c29f6679cc98b2f - this.container1.getContainerSize(), arg1_m8c29f6679cc98b2f)
         : this.container1.canPlaceItem(arg0_m8c29f6679cc98b2f, arg1_m8c29f6679cc98b2f);
   }

   @Override
   public void startOpen(Player arg0_mff86ac34657b8316) {
      this.container1.startOpen(arg0_mff86ac34657b8316);
      this.container2.startOpen(arg0_mff86ac34657b8316);
   }

   @Override
   public ItemStack getItem(int arg0_m2bb083c81d9d0027) {
      return arg0_m2bb083c81d9d0027 >= this.container1.getContainerSize()
         ? this.container2.getItem(arg0_m2bb083c81d9d0027 - this.container1.getContainerSize())
         : this.container1.getItem(arg0_m2bb083c81d9d0027);
   }

   @Override
   public int getContainerSize() {
      return this.container1.getContainerSize() + this.container2.getContainerSize();
   }

   @Override
   public void clearContent() {
      this.container1.clearContent();
      this.container2.clearContent();
   }

   @Override
   public boolean stillValid(Player arg0_m39f4b65db9a9b6cd) {
      return this.container1.stillValid(arg0_m39f4b65db9a9b6cd) && this.container2.stillValid(arg0_m39f4b65db9a9b6cd);
   }

   public boolean contains(Container arg0_ma6688de62e48ac19) {
      return this.container1 == arg0_ma6688de62e48ac19 || this.container2 == arg0_ma6688de62e48ac19;
   }

   @Override
   public ItemStack removeItemNoUpdate(int arg0_mb0967d8abd7b20ad) {
      return arg0_mb0967d8abd7b20ad >= this.container1.getContainerSize()
         ? this.container2.removeItemNoUpdate(arg0_mb0967d8abd7b20ad - this.container1.getContainerSize())
         : this.container1.removeItemNoUpdate(arg0_mb0967d8abd7b20ad);
   }

   @Override
   public boolean isEmpty() {
      return this.container1.isEmpty() && this.container2.isEmpty();
   }

   @Override
   public int getMaxStackSize() {
      return this.container1.getMaxStackSize();
   }

   @Override
   public ItemStack removeItem(int arg0_m592413a4cb7f4fee, int arg1_m592413a4cb7f4fee) {
      return arg0_m592413a4cb7f4fee >= this.container1.getContainerSize()
         ? this.container2.removeItem(arg0_m592413a4cb7f4fee - this.container1.getContainerSize(), arg1_m592413a4cb7f4fee)
         : this.container1.removeItem(arg0_m592413a4cb7f4fee, arg1_m592413a4cb7f4fee);
   }

   public CompoundContainer(Container arg0_m8e85a7cfe65b1df0, Container arg1_m8e85a7cfe65b1df0) {
      this.container1 = arg0_m8e85a7cfe65b1df0;
      this.container2 = arg1_m8e85a7cfe65b1df0;
   }
}
