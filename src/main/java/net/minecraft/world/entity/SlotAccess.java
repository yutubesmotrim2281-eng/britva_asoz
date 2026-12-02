package net.minecraft.world.entity;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public interface SlotAccess {
   SlotAccess NULL = new SlotAccess() {
      @Override
      public ItemStack get() {
         return ItemStack.EMPTY;
      }

      @Override
      public boolean set(ItemStack var1) {
         return false;
      }
   };

   static SlotAccess forEquipmentSlot(
      final LivingEntity arg0_m488405bbab3afdd9, final EquipmentSlot arg1_m488405bbab3afdd9, final Predicate<ItemStack> arg2_m488405bbab3afdd9
   ) {
      return new SlotAccess() {
         @Override
         public boolean set(ItemStack var1) {
            if (!arg2_m488405bbab3afdd9.test(var1)) {
               return false;
            }

            arg0_m488405bbab3afdd9.setItemSlot(arg1_m488405bbab3afdd9, var1);
            return true;
         }

         @Override
         public ItemStack get() {
            return arg0_m488405bbab3afdd9.getItemBySlot(arg1_m488405bbab3afdd9);
         }
      };
   }

   ItemStack get();

   boolean set(ItemStack var1);

   static SlotAccess forEquipmentSlot(LivingEntity arg0_m4f07f9747d75ac6c, EquipmentSlot arg1_m4f07f9747d75ac6c) {
      return forEquipmentSlot(arg0_m4f07f9747d75ac6c, arg1_m4f07f9747d75ac6c, arg0_md1ab971ed8b74232 -> true);
   }

   static SlotAccess of(final Supplier<ItemStack> arg0_m23d0cbc778007aea, final Consumer<ItemStack> arg1_m23d0cbc778007aea) {
      return new SlotAccess() {
         @Override
         public ItemStack get() {
            return arg0_m23d0cbc778007aea.get();
         }

         @Override
         public boolean set(ItemStack var1) {
            arg1_m23d0cbc778007aea.accept(var1);
            return true;
         }
      };
   }

   static SlotAccess forContainer(final Container arg0_m81e38dacfb71a24a, final int arg1_m81e38dacfb71a24a, final Predicate<ItemStack> arg2_m81e38dacfb71a24a) {
      return new SlotAccess() {
         @Override
         public ItemStack get() {
            return arg0_m81e38dacfb71a24a.getItem(arg1_m81e38dacfb71a24a);
         }

         @Override
         public boolean set(ItemStack var1) {
            if (!arg2_m81e38dacfb71a24a.test(var1)) {
               return false;
            }

            arg0_m81e38dacfb71a24a.setItem(arg1_m81e38dacfb71a24a, var1);
            return true;
         }
      };
   }

   static SlotAccess forContainer(Container arg0_mae654bea097441cc, int arg1_mae654bea097441cc) {
      return forContainer(arg0_mae654bea097441cc, arg1_mae654bea097441cc, arg0_me9681038e54a026e -> true);
   }
}
