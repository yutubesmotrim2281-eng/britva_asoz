package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class NonInteractiveResultSlot extends Slot {
   @Override
   public boolean mayPickup(Player arg0_m48fdbcb6d64b42f0) {
      return false;
   }

   public NonInteractiveResultSlot(Container arg0_m41417cda1da0f0c6, int arg1_m41417cda1da0f0c6, int arg2_m41417cda1da0f0c6, int arg3_m41417cda1da0f0c6) {
      super(arg0_m41417cda1da0f0c6, arg1_m41417cda1da0f0c6, arg2_m41417cda1da0f0c6, arg3_m41417cda1da0f0c6);
   }

   @Override
   public ItemStack safeInsert(ItemStack arg0_m0957a4804a7caec7, int arg1_m0957a4804a7caec7) {
      return this.safeInsert(arg0_m0957a4804a7caec7);
   }

   @Override
   public void onTake(Player arg0_m288771c5a0736883, ItemStack arg1_m288771c5a0736883) {
   }

   @Override
   public boolean mayPlace(ItemStack arg0_m5bde86e55468843c) {
      return false;
   }

   @Override
   public ItemStack safeTake(int arg0_me3fefd6356948225, int arg1_me3fefd6356948225, Player arg2_me3fefd6356948225) {
      return ItemStack.EMPTY;
   }

   @Override
   public Optional<ItemStack> tryRemove(int arg0_m2f49cd79e6c8c914, int arg1_m2f49cd79e6c8c914, Player arg2_m2f49cd79e6c8c914) {
      return Optional.empty();
   }

   @Override
   public boolean isFake() {
      return true;
   }

   @Override
   public ItemStack safeInsert(ItemStack arg0_m134bbe45fec0bffb) {
      return arg0_m134bbe45fec0bffb;
   }

   @Override
   public boolean isHighlightable() {
      return false;
   }

   @Override
   public boolean allowModification(Player arg0_m26c9747c92dcf962) {
      return false;
   }

   @Override
   public ItemStack remove(int arg0_m1af357c6ecc8f289) {
      return ItemStack.EMPTY;
   }

   @Override
   public void onQuickCraft(ItemStack arg0_m2656a2e044619233, ItemStack arg1_m2656a2e044619233) {
   }
}
