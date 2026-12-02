package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FurnaceFuelSlot extends Slot {
   private final AbstractFurnaceMenu menu;

   public FurnaceFuelSlot(
      AbstractFurnaceMenu arg0_m9b701ff13f7e9818,
      Container arg1_m9b701ff13f7e9818,
      int arg2_m9b701ff13f7e9818,
      int arg3_m9b701ff13f7e9818,
      int arg4_m9b701ff13f7e9818
   ) {
      super(arg1_m9b701ff13f7e9818, arg2_m9b701ff13f7e9818, arg3_m9b701ff13f7e9818, arg4_m9b701ff13f7e9818);
      this.menu = arg0_m9b701ff13f7e9818;
   }

   @Override
   public boolean mayPlace(ItemStack arg0_m83b254570603973c) {
      return this.menu.isFuel(arg0_m83b254570603973c) || isBucket(arg0_m83b254570603973c);
   }

   public static boolean isBucket(ItemStack arg0_m037a19d7cdf8d94a) {
      return arg0_m037a19d7cdf8d94a.is(Items.BUCKET);
   }

   @Override
   public int getMaxStackSize(ItemStack arg0_md8377500bee04f38) {
      return isBucket(arg0_md8377500bee04f38) ? 1 : super.getMaxStackSize(arg0_md8377500bee04f38);
   }
}
