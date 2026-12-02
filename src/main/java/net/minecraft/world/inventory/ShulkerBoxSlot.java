package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class ShulkerBoxSlot extends Slot {
   @Override
   public boolean mayPlace(ItemStack arg0_m13c401ecca18281a) {
      return arg0_m13c401ecca18281a.getItem().canFitInsideContainerItems();
   }

   public ShulkerBoxSlot(Container arg0_mb370d32a76b87b1a, int arg1_mb370d32a76b87b1a, int arg2_mb370d32a76b87b1a, int arg3_mb370d32a76b87b1a) {
      super(arg0_mb370d32a76b87b1a, arg1_mb370d32a76b87b1a, arg2_mb370d32a76b87b1a, arg3_mb370d32a76b87b1a);
   }
}
