package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class CrafterSlot extends Slot {
   private final CrafterMenu menu;

   public CrafterSlot(
      Container arg0_m14f6e585557221aa, int arg1_m14f6e585557221aa, int arg2_m14f6e585557221aa, int arg3_m14f6e585557221aa, CrafterMenu arg4_m14f6e585557221aa
   ) {
      super(arg0_m14f6e585557221aa, arg1_m14f6e585557221aa, arg2_m14f6e585557221aa, arg3_m14f6e585557221aa);
      this.menu = arg4_m14f6e585557221aa;
   }

   @Override
   public void setChanged() {
      super.setChanged();
      this.menu.slotsChanged(this.container);
   }

   @Override
   public boolean mayPlace(ItemStack arg0_m31577f16583b709f) {
      return !this.menu.isSlotDisabled(this.index) && super.mayPlace(arg0_m31577f16583b709f);
   }
}
