package net.minecraft.world.entity.npc;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public interface InventoryCarrier {
   String TAG_INVENTORY = "Inventory";

   static void pickUpItem(
      ServerLevel arg0_mf1a14333549b432a, Mob arg1_mf1a14333549b432a, InventoryCarrier arg2_mf1a14333549b432a, ItemEntity arg3_mf1a14333549b432a
   ) {
      ItemStack local4_1_mf1a14333549b432a = arg3_mf1a14333549b432a.getItem();
      if (arg1_mf1a14333549b432a.wantsToPickUp(arg0_mf1a14333549b432a, local4_1_mf1a14333549b432a)) {
         SimpleContainer local5_2_mf1a14333549b432a = arg2_mf1a14333549b432a.getInventory();
         boolean local6_3_mf1a14333549b432a = local5_2_mf1a14333549b432a.canAddItem(local4_1_mf1a14333549b432a);
         if (!local6_3_mf1a14333549b432a) {
            return;
         }

         arg1_mf1a14333549b432a.onItemPickup(arg3_mf1a14333549b432a);
         int local7_5_mf1a14333549b432a = local4_1_mf1a14333549b432a.getCount();
         ItemStack local8_6_mf1a14333549b432a = local5_2_mf1a14333549b432a.addItem(local4_1_mf1a14333549b432a);
         arg1_mf1a14333549b432a.take(arg3_mf1a14333549b432a, local7_5_mf1a14333549b432a - local8_6_mf1a14333549b432a.getCount());
         if (local8_6_mf1a14333549b432a.isEmpty()) {
            arg3_mf1a14333549b432a.discard();
         } else {
            local4_1_mf1a14333549b432a.setCount(local8_6_mf1a14333549b432a.getCount());
         }
      }
   }

   default void readInventoryFromTag(CompoundTag arg0_m16b0eee86881477b, HolderLookup.Provider arg1_m16b0eee86881477b) {
      if (arg0_m16b0eee86881477b.contains("Inventory", 9)) {
         this.getInventory().fromTag(arg0_m16b0eee86881477b.getList("Inventory", 10), arg1_m16b0eee86881477b);
      }
   }

   default void writeInventoryToTag(CompoundTag arg0_m201ed4eb584b0413, HolderLookup.Provider arg1_m201ed4eb584b0413) {
      arg0_m201ed4eb584b0413.put("Inventory", this.getInventory().createTag(arg1_m201ed4eb584b0413));
   }

   SimpleContainer getInventory();
}
